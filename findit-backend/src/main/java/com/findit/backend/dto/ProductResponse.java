package com.findit.backend.dto;

import com.findit.backend.model.Product;

public class ProductResponse {

    private boolean found;
    private String detectedProduct;
    private Product product;

    public ProductResponse() {
    }

    public ProductResponse(boolean found, String detectedProduct, Product product) {
        this.found = found;
        this.detectedProduct = detectedProduct;
        this.product = product;
    }

    public boolean isFound() {
        return found;
    }

    public void setFound(boolean found) {
        this.found = found;
    }

    public String getDetectedProduct() {
        return detectedProduct;
    }

    public void setDetectedProduct(String detectedProduct) {
        this.detectedProduct = detectedProduct;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }
}