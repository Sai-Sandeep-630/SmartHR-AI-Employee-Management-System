package com.smarthr;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class GeminiService {

    @Value("${gemini.api.key}")
    private String apiKey;

    private final RestTemplate restTemplate = new RestTemplate();

    private final EmployeeRepository employeeRepository;

    public GeminiService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    public String askGemini(String question) {

        // Fetch all employees from database
        List<Employee> employees = employeeRepository.findAll();

        // Build employee data
        StringBuilder employeeData = new StringBuilder();

        employeeData.append("Employee Records:\n\n");

        for (Employee emp : employees) {

            employeeData.append("Employee Code: ").append(emp.getEmployeeCode()).append("\n");
            employeeData.append("Name: ").append(emp.getName()).append("\n");
            employeeData.append("Email: ").append(emp.getEmail()).append("\n");
            employeeData.append("Department: ").append(emp.getDepartment()).append("\n");
            employeeData.append("Designation: ").append(emp.getDesignation()).append("\n");
            employeeData.append("Salary: ").append(emp.getSalary()).append("\n");
            employeeData.append("Experience: ").append(emp.getExperience()).append(" years\n\n");
        }

        String prompt = """
                You are an AI HR Assistant.

                Use ONLY the employee records provided below.

                If the answer is not available in the records,
                reply:
                "No matching employees found."

                %s

                User Question:
                %s
                """.formatted(employeeData.toString(), question);

        String url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-flash-latest:generateContent?key=" + apiKey;

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        Map<String, Object> body = Map.of(
                "contents",
                new Object[] {
                        Map.of(
                                "parts",
                                new Object[] {
                                        Map.of("text", prompt)
                                })
                });

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

        try {

            Map response = restTemplate.postForObject(url, entity, Map.class);

            var candidates = (java.util.List<?>) response.get("candidates");

            if (candidates == null || candidates.isEmpty()) {
                return "No response received from Gemini.";
            }

            Map candidate = (Map) candidates.get(0);
            Map content = (Map) candidate.get("content");

            var parts = (java.util.List<?>) content.get("parts");

            if (parts == null || parts.isEmpty()) {
                return "No response received from Gemini.";
            }

            Map part = (Map) parts.get(0);

            return part.get("text").toString();

        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
    }
}