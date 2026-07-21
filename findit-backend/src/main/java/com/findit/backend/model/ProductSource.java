package com.findit.backend.model;

public class ProductSource {

    private String platform;
    private double price;
    private double rating;
    private String link;


    public ProductSource() {
    }


    public ProductSource(String platform, double price, double rating, String link) {
        this.platform = platform;
        this.price = price;
        this.rating = rating;
        this.link = link;
    }


    public String getPlatform() {
        return platform;
    }


    public void setPlatform(String platform) {
        this.platform = platform;
    }


    public double getPrice() {
        return price;
    }


    public void setPrice(double price) {
        this.price = price;
    }


    public double getRating() {
        return rating;
    }


    public void setRating(double rating) {
        this.rating = rating;
    }


    public String getLink() {
        return link;
    }


    public void setLink(String link) {
        this.link = link;
    }
}