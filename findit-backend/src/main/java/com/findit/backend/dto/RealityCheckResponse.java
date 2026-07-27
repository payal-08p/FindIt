package com.findit.backend.dto;

import java.util.List;

public class RealityCheckResponse {

    private boolean available;
    private String message;
    private String customerImageUrl;
    private int visualAccuracyScore;
    private String verdict;
    private List<String> differences;

    public RealityCheckResponse() {
    }

    public RealityCheckResponse(
            boolean available,
            String message,
            String customerImageUrl,
            int visualAccuracyScore,
            String verdict,
            List<String> differences
    ) {
        this.available = available;
        this.message = message;
        this.customerImageUrl = customerImageUrl;
        this.visualAccuracyScore = visualAccuracyScore;
        this.verdict = verdict;
        this.differences = differences;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getCustomerImageUrl() {
        return customerImageUrl;
    }

    public void setCustomerImageUrl(String customerImageUrl) {
        this.customerImageUrl = customerImageUrl;
    }

    public int getVisualAccuracyScore() {
        return visualAccuracyScore;
    }

    public void setVisualAccuracyScore(int visualAccuracyScore) {
        this.visualAccuracyScore = visualAccuracyScore;
    }

    public String getVerdict() {
        return verdict;
    }

    public void setVerdict(String verdict) {
        this.verdict = verdict;
    }

    public List<String> getDifferences() {
        return differences;
    }

    public void setDifferences(List<String> differences) {
        this.differences = differences;
    }
}