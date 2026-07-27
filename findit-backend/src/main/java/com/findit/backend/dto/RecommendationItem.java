package com.findit.backend.dto;

public class RecommendationItem {

    private String productName;
    private String platform;
    private String price;
    private String rating;
    private String imageUrl;
    private String reason;

    public RecommendationItem() {
    }

    public RecommendationItem(
            String productName,
            String platform,
            String price,
            String rating,
            String imageUrl,
            String reason
    ) {
        this.productName = productName;
        this.platform = platform;
        this.price = price;
        this.rating = rating;
        this.imageUrl = imageUrl;
        this.reason = reason;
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

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}