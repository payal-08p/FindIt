package com.findit.backend.dto;

public class AIRecommendation {

    private String title;
    private String productName;
    private String platform;
    private String price;
    private String rating;
    private String imageUrl;
    private String productUrl;
    private String reason;

    public AIRecommendation() {
    }

    public AIRecommendation(
            String title,
            String productName,
            String platform,
            String price,
            String rating,
            String imageUrl,
            String productUrl,
            String reason
    ) {
        this.title = title;
        this.productName = productName;
        this.platform = platform;
        this.price = price;
        this.rating = rating;
        this.imageUrl = imageUrl;
        this.productUrl = productUrl;
        this.reason = reason;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getPlatform() {
        return platform;
    }

    public void setPlatform(String platform) {
        this.platform = platform;
    }

    public String getPrice() {
        return price;
    }

    public void setPrice(String price) {
        this.price = price;
    }

    public String getRating() {
        return rating;
    }

    public void setRating(String rating) {
        this.rating = rating;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getProductUrl() {
        return productUrl;
    }

    public void setProductUrl(String productUrl) {
        this.productUrl = productUrl;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}