package com.findit.backend.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.findit.backend.dto.ProductHistoryResponse;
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
public class ProductHistoryService {

    @Value("${serpapi.api.key}")
    private String apiKey;

    public ProductHistoryResponse getProductHistory(
            String productId,
            String productToken,
            String productName) {

        ProductHistoryResponse result = new ProductHistoryResponse();

        result.setProductName(productName);
        result.setPriceHistory(new ArrayList<>());

        try {

            String identifier;

            if (productId != null && !productId.isBlank()) {

                identifier = "&product_id=" +
                        URLEncoder.encode(productId, StandardCharsets.UTF_8);

            } else if (productToken != null && !productToken.isBlank()) {

                identifier = "&page_token=" +
                        URLEncoder.encode(productToken, StandardCharsets.UTF_8);

            } else {
                throw new IllegalArgumentException(
                        "Product ID or product token is required."
                );
            }

            String url = "https://serpapi.com/search.json?engine=google_product"
                    + identifier
                    + "&gl=in&hl=en&api_key=" + apiKey;

            HttpClient client = HttpClient.newHttpClient();

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .GET()
                    .build();

            HttpResponse<String> response =
                    client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                throw new RuntimeException(
                        "SerpAPI request failed: " + response.statusCode()
                );
            }

            ObjectMapper mapper = new ObjectMapper();

            JsonNode root = mapper.readTree(response.body());

            if (root.has("error")) {
                throw new RuntimeException(
                        root.path("error").asText()
                );
            }

            JsonNode product = root.path("product_results");

            if (!product.isObject()) {
                return result;
            }

            result.setProductName(
                    product.path("title").asText(productName)
            );

            JsonNode insights = product.path("price_insights");

            if (insights.isObject()) {

                result.setCurrency(
                        insights.path("currency").asText()
                );

                JsonNode history = insights.path("price_history");

                if (history.isArray()) {

                    List<ProductHistoryResponse.PriceHistory> historyList =
                            new ArrayList<>();

                    for (JsonNode entry : history) {

                        if (entry.hasNonNull("price")
                                && entry.hasNonNull("date")) {

                            historyList.add(
                                    new ProductHistoryResponse.PriceHistory(
                                            entry.path("date").asText(),
                                            entry.path("price").asDouble()
                                    )
                            );
                        }
                    }

                    result.setPriceHistory(historyList);
                }
            }

            JsonNode stores = product.path("stores");

            if (stores.isArray() && !stores.isEmpty()) {

                JsonNode store = stores.get(0);

                result.setCurrentPrice(
                        store.path("price").asText()
                );

                result.setCurrentDiscount(
                        store.path("discount").asText()
                );
            }

            result.setRating(
                    product.path("rating").asText()
            );

            result.setReviewCount(
                    product.path("reviews").asText()
            );

            // Exact purchase count is not assumed or fabricated.
            result.setPurchaseCount(null);

        } catch (Exception e) {

            System.err.println(
                    "Product history error: " + e.getMessage()
            );
        }

        return result;
    }
}