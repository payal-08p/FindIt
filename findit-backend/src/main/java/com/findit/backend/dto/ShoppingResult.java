package com.findit.backend.dto;

public class ShoppingResult {

    private String platform;
    private String productName;
    private String price;
    private String rating;
    private String productUrl;
    private String imageUrl;
    private String productId;
    private String immersiveProductPageToken;

    public ShoppingResult() {
    }

    public ShoppingResult(String platform,
                          String productName,
                          String price,
                          String rating,
                          String productUrl,
                          String imageUrl,
                          String productId,
                          String immersiveProductPageToken) {
        this.platform = platform;
        this.productName = productName;
        this.price = price;
        this.rating = rating;
        this.productUrl = productUrl;
        this.imageUrl = imageUrl;
        this.productId = productId;
        this.immersiveProductPageToken = immersiveProductPageToken;
    }

    public String getPlatform() {
        return platform;
    }

    public void setPlatform(String platform) {
        this.platform = platform;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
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

    public String getProductUrl() {
        return productUrl;
    }

    public void setProductUrl(String productUrl) {
        this.productUrl = productUrl;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public String getImmersiveProductPageToken() {
        return immersiveProductPageToken;
    }

    public void setImmersiveProductPageToken(String immersiveProductPageToken) {
        this.immersiveProductPageToken = immersiveProductPageToken;
    }
}