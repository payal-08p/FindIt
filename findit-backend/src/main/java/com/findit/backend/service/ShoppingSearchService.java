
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
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class ShoppingSearchService {

    @Value("${serpapi.api.key}")
    private String apiKey;

    private final HttpClient client = HttpClient.newHttpClient();

    private final ObjectMapper mapper = new ObjectMapper();

    private static final long CACHE_DURATION =
            30 * 60 * 1000; // 30 minutes

    private final Map<String, CachedSearch> searchCache =
            new ConcurrentHashMap<>();

    public List<ShoppingResult> searchProduct(String productName) {

        String cacheKey = productName.trim().toLowerCase();

        // Check cached results first
        CachedSearch cached = searchCache.get(cacheKey);

        if (cached != null) {

            long age = System.currentTimeMillis() - cached.timestamp;

            if (age < CACHE_DURATION) {
                System.out.println("Using cached SerpAPI results for: "
                        + productName);

                return cached.results;
            }

            searchCache.remove(cacheKey);
        }

        List<ShoppingResult> results = new ArrayList<>();

        try {

            String url =
                    "https://serpapi.com/search.json?engine=google_shopping&q="
                            + URLEncoder.encode(productName, StandardCharsets.UTF_8)
                            + "&gl=in&hl=en&api_key="
                            + apiKey;

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .GET()
                    .build();

            HttpResponse<String> response =
                    client.send(request,
                            HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                System.err.println("SerpAPI HTTP error: "
                        + response.statusCode());
                return results;
            }

            JsonNode root = mapper.readTree(response.body());

            if (root.has("error")) {
                System.err.println("SerpAPI error: "
                        + root.path("error").asText());
                return results;
            }

            JsonNode shoppingResults = root.path("shopping_results");

            if (shoppingResults.isArray()) {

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

            // Save successful results in cache
            if (!results.isEmpty()) {

                if (searchCache.size() >= 500) {
                    searchCache.clear();
                }

                searchCache.put(
                        cacheKey,
                        new CachedSearch(
                                List.copyOf(results),
                                System.currentTimeMillis()
                        )
                );
            }

        } catch (Exception e) {

            System.err.println("Shopping search failed: "
                    + e.getMessage());

        }

        return results;
    }

    private static class CachedSearch {

        private final List<ShoppingResult> results;
        private final long timestamp;

        private CachedSearch(
                List<ShoppingResult> results,
                long timestamp
        ) {
            this.results = results;
            this.timestamp = timestamp;
        }
    }
}
