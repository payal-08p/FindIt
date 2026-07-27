package com.findit.backend.dto;

import java.util.List;

public class ProductAnalysis {

    private String productName;
    private String brand;
    private String category;
    private int confidence;
    private String description;
    private boolean authentic;
    private String realityCheck;

    private List<Recommendation> recommendations;

    public ProductAnalysis() {
    }

    // getters & setters
}