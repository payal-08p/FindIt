package com.findit.backend.dto;

import java.util.List;

public class RecommendationResponse {

    private List<AIRecommendation> recommendations;

    public RecommendationResponse() {
    }

    public RecommendationResponse(List<AIRecommendation> recommendations) {
        this.recommendations = recommendations;
    }

    public List<AIRecommendation> getRecommendations() {
        return recommendations;
    }

    public void setRecommendations(List<AIRecommendation> recommendations) {
        this.recommendations = recommendations;
    }
}