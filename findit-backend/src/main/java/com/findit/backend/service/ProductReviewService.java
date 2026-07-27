package com.findit.backend.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

@Service
public class ProductReviewService {

    @Value("${serpapi.api.key}")
    private String apiKey;

    /**
     * Looks up a product's reviews via SerpAPI's Google Immersive Product
     * engine and returns the URL of the first customer-submitted review
     * photo, if one exists.
     */
    public Optional<String> findCustomerReviewImage(String pageToken) {

        if (pageToken == null || pageToken.isBlank()) {
            return Optional.empty();
        }

        try {

            String url =
                    "https://serpapi.com/search.json?engine=google_immersive_product&page_token="
                            + URLEncoder.encode(pageToken, StandardCharsets.UTF_8)
                            + "&gl=in&hl=en&api_key="
                            + apiKey;

            HttpClient client = HttpClient.newHttpClient();

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .GET()
                    .build();

            HttpResponse<String> response =
                    client.send(request, HttpResponse.BodyHandlers.ofString());

            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(response.body());

            JsonNode productResults = root.get("product_results");

            if (productResults == null) {
                return Optional.empty();
            }

            JsonNode reviewsImages = productResults.get("reviews_images");

            if (reviewsImages != null
                    && reviewsImages.isArray()
                    && reviewsImages.size() > 0) {

                String imageUrl = reviewsImages.get(0).asText();

                if (imageUrl != null && !imageUrl.isBlank()) {
                    return Optional.of(imageUrl);
                }
            }

            return Optional.empty();

        } catch (Exception e) {

            e.printStackTrace();
            return Optional.empty();
        }
    }
}