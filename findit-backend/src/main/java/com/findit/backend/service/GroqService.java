package com.findit.backend.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Base64;

@Service
public class GroqService {

    @Value("${groq.api.key}")
    private String apiKey;

    private static final String MODEL_NAME = "qwen/qwen3.8-27b";

    private final ObjectMapper mapper = new ObjectMapper();
    private final HttpClient client = HttpClient.newHttpClient();

    // PRODUCT DETECTION
    public String detectProduct(byte[] imageBytes) {

        try {
            String base64Image =
                    Base64.getEncoder().encodeToString(imageBytes);

            ObjectNode requestBody = mapper.createObjectNode();
            requestBody.put("model", MODEL_NAME);
            requestBody.put("temperature", 0.2);
            requestBody.put("max_tokens", 200);

            ArrayNode messages = requestBody.putArray("messages");

            ObjectNode userMessage = messages.addObject();
            userMessage.put("role", "user");

            ArrayNode content = userMessage.putArray("content");

            ObjectNode textContent = content.addObject();
            textContent.put("type", "text");
            textContent.put("text",
                    """
                    Identify the product shown in this image.

                    Return the exact brand and model if recognizable.
                    Otherwise, describe the product using its visible
                    color, material, type and style.

                    Return UNKNOWN only if no identifiable product
                    is visible.

                    Return only the product name, without explanations.
                    """);

            ObjectNode imageContent = content.addObject();
            imageContent.put("type", "image_url");

            ObjectNode imageUrl = imageContent.putObject("image_url");
            imageUrl.put(
                    "url",
                    "data:image/jpeg;base64," + base64Image
            );

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(
                            "https://api.groq.com/openai/v1/chat/completions"
                    ))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + apiKey)
                    .POST(HttpRequest.BodyPublishers.ofString(
                            mapper.writeValueAsString(requestBody)
                    ))
                    .build();

            HttpResponse<String> response = client.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );

            if (response.statusCode() != 200) {
                System.err.println("Groq status: " + response.statusCode());
                return "SERVICE_UNAVAILABLE";
            }

            JsonNode root = mapper.readTree(response.body());

            String result = root.path("choices")
                    .path(0)
                    .path("message")
                    .path("content")
                    .asText();

            return result == null || result.isBlank()
                    ? "UNKNOWN" : result.trim();

        } catch (Exception e) {
            System.err.println("Groq detection failed: " + e.getMessage());
            return "SERVICE_UNAVAILABLE";
        }
    }

    // REALITY CHECK FALLBACK
    public String compareImages(
            byte[] sellerImageBytes,
            byte[] customerImageBytes
    ) {

        try {
            String sellerImage =
                    Base64.getEncoder().encodeToString(sellerImageBytes);

            String customerImage =
                    Base64.getEncoder().encodeToString(customerImageBytes);

            ObjectNode requestBody = mapper.createObjectNode();
            requestBody.put("model", MODEL_NAME);
            requestBody.put("temperature", 0.2);
            requestBody.put("max_tokens", 700);

            ArrayNode messages = requestBody.putArray("messages");

            ObjectNode userMessage = messages.addObject();
            userMessage.put("role", "user");

            ArrayNode content = userMessage.putArray("content");

            ObjectNode textContent = content.addObject();
            textContent.put("type", "text");
            textContent.put("text",
                    """
                    Compare these two images for a shopping product
                    visual comparison.

                    Image 1 is the seller's listing image.
                    Image 2 is the customer's received-product image.

                    Compare visible product characteristics:
                    - Colour
                    - Shape and design
                    - Material and texture
                    - Patterns and visible details
                    - Major differences

                    Ignore differences caused only by camera angle,
                    lighting, background, or image quality.

                    Do not claim that a product is genuine or fake.
                    Judge only visible similarities and differences.

                    Return ONLY valid JSON in this format:

                    {
                      "visualAccuracyScore": 85,
                      "verdict": "Looks Similar",
                      "differences": ["Small visible difference"]
                    }

                    The score must be an integer from 0 to 100.
                    Include only actual visible differences.
                    If the images cannot be compared, do not invent
                    a score or differences.

                    Do not include markdown or explanations.
                    """);

            ObjectNode sellerContent = content.addObject();
            sellerContent.put("type", "image_url");
            sellerContent.putObject("image_url")
                    .put("url", "data:image/jpeg;base64," + sellerImage);

            ObjectNode customerContent = content.addObject();
            customerContent.put("type", "image_url");
            customerContent.putObject("image_url")
                    .put("url", "data:image/jpeg;base64," + customerImage);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(
                            "https://api.groq.com/openai/v1/chat/completions"
                    ))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + apiKey)
                    .POST(HttpRequest.BodyPublishers.ofString(
                            mapper.writeValueAsString(requestBody)
                    ))
                    .build();

            HttpResponse<String> response = client.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );

            if (response.statusCode() != 200) {
                System.err.println(
                        "Groq comparison status: " + response.statusCode()
                );
                return null;
            }

            JsonNode root = mapper.readTree(response.body());

            String result = root.path("choices")
                    .path(0)
                    .path("message")
                    .path("content")
                    .asText();

            if (result == null || result.isBlank()) {
                return null;
            }

            return result.trim()
                    .replace("```json", "")
                    .replace("```", "")
                    .trim();

        } catch (Exception e) {
            System.err.println(
                    "Groq comparison failed: " + e.getMessage()
            );
            return null;
        }
    }
}