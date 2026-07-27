package com.findit.backend.dto;

import java.util.List;

public class AIRecommendationResult {

    private List<AIRecommendation> recommendations;

    public AIRecommendationResult() {
    }

    public List<AIRecommendation> getRecommendations() {
        return recommendations;
    }

    public void setRecommendations(List<AIRecommendation> recommendations) {
        this.recommendations = recommendations;
    }
}