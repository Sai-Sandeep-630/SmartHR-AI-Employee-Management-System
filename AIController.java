package com.smarthr;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/ai")
@CrossOrigin("*")
public class AIController {

    @Autowired
    private GeminiService geminiService;

    @PostMapping("/query")
    public String askAI(@RequestBody AIRequest request) {

        if (request.getQuestion() == null || request.getQuestion().isBlank()) {
            return "Please enter a question.";
        }

        return geminiService.askGemini(request.getQuestion());
    }
}