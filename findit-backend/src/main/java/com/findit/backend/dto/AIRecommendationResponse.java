package com.findit.backend.dto;

public class AIRecommendationResponse {

    private AIRecommendation bestOverall;

    private AIRecommendation bestBudget;

    private AIRecommendation premiumChoice;

    public AIRecommendationResponse() {}

    public AIRecommendationResponse(

            AIRecommendation bestOverall,

            AIRecommendation bestBudget,

            AIRecommendation premiumChoice

    ) {

        this.bestOverall = bestOverall;

        this.bestBudget = bestBudget;

        this.premiumChoice = premiumChoice;

    }

    public AIRecommendation getBestOverall() {
        return bestOverall;
    }

    public void setBestOverall(AIRecommendation bestOverall) {
        this.bestOverall = bestOverall;
    }

    public AIRecommendation getBestBudget() {
        return bestBudget;
    }

    public void setBestBudget(AIRecommendation bestBudget) {
        this.bestBudget = bestBudget;
    }

    public AIRecommendation getPremiumChoice() {
        return premiumChoice;
    }

    public void setPremiumChoice(AIRecommendation premiumChoice) {
        this.premiumChoice = premiumChoice;
    }

}