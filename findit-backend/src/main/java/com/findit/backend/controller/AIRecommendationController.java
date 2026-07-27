package com.findit.backend.controller;

import com.findit.backend.dto.AIRecommendationResponse;
import com.findit.backend.dto.SearchResponse;
import com.findit.backend.service.AIRecommendationService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai")
@CrossOrigin(origins = "http://localhost:5173")
public class AIRecommendationController {

    private final AIRecommendationService aiRecommendationService;

    public AIRecommendationController(
            AIRecommendationService aiRecommendationService
    ) {
        this.aiRecommendationService = aiRecommendationService;
    }

    @PostMapping("/recommend")
    public AIRecommendationResponse recommend(
            @RequestBody SearchResponse request
    ) {

        System.out.println("AI Recommend API called!");

        return aiRecommendationService.generateRecommendations(
                request.getDetectedProduct(),
                request.getResults()
        );

    }

}