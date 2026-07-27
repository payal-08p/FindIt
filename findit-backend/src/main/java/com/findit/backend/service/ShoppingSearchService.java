package com.findit.backend.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.findit.backend.dto.ShoppingResult;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Service
public class ShoppingSearchService {

    @Value("${serpapi.api.key}")
    private String apiKey;

    public List<ShoppingResult> searchProduct(String productName) {

        List<ShoppingResult> results = new ArrayList<>();

        try {

            String url =
                    "https://serpapi.com/search.json?engine=google_shopping&q="
                            + URLEncoder.encode(productName, StandardCharsets.UTF_8)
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

            JsonNode shoppingResults = root.get("shopping_results");

            if (shoppingResults != null) {

                for (JsonNode item : shoppingResults) {

                    results.add(new ShoppingResult(
                            item.path("source").asText(),
                            item.path("title").asText(),
                            item.path("price").asText(),
                            item.path("rating").asText(),
                            item.path("product_link").asText(),
                            item.path("thumbnail").asText(),
                            item.path("product_id").asText(),
                            item.path("immersive_product_page_token").asText()
                    ));
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return results;
    }
}