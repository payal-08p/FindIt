package com.findit.backend.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.findit.backend.dto.RealityCheckResponse;
import com.findit.backend.dto.RecommendationResponse;
import com.findit.backend.dto.ShoppingResult;
import com.google.genai.Client;
import com.google.genai.types.Content;
import com.google.genai.types.GenerateContentResponse;
import com.google.genai.types.Part;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GeminiService {

    @Value("${gemini.api.key}")
    private String apiKey;

    private static final String MODEL_NAME = "gemini-flash-latest";

    // ==========================
    // PRODUCT DETECTION
    // ==========================
    public String detectProduct(byte[] imageBytes) {

        System.out.println("========== GEMINI ==========");
        System.out.println("API KEY = " + apiKey);

        int maxAttempts = 2;

        for (int attempt = 1; attempt <= maxAttempts; attempt++) {

            try (Client client = Client.builder()
                    .apiKey(apiKey)
                    .build()) {

                System.out.println("Attempt " + attempt + "...");

               GenerateContentResponse response =
        client.models.generateContent(
                MODEL_NAME,
                Content.fromParts(
                        Part.fromText(
                                """
                                You are a product recognition AI for a shopping search engine.

                                Look carefully at the uploaded image and identify the product
                                being shown, so it can be used as a search query on an online
                                shopping site.

                                CASE 1 — Branded product (logo, packaging, or clearly recognizable
                                model visible):
                                Return the exact brand + model name.
                                Examples:
                                Apple iPhone 15
                                Samsung Galaxy S25
                                Nike Air Force 1
                                Sony WH-1000XM5

                                CASE 2 — Generic/unbranded product (no visible brand or logo,
                                e.g. clothing, accessories, home goods):
                                Return a short, descriptive, search-friendly name based on what
                                you can see: color, material, type, and style.
                                Examples:
                                Blue Floral A-Line Dress
                                Black Leather Crossbody Bag
                                Beige Knit Wool Sweater
                                Brown Wooden Dining Chair

                                Only return UNKNOWN if the image genuinely does not contain any
                                identifiable product at all (e.g. a blank wall, random scenery,
                                or the object is too unclear to describe).

                                Do not write explanations.
                                Do not write sentences.
                                Return only the product name on its own.
                                """
                        ),
                        Part.fromBytes(imageBytes, "image/jpeg")
                ),
                null
        );

                String result = response.text();

                System.out.println("========== RAW GEMINI TEXT ==========");
                System.out.println(result);

                if (result == null || result.isBlank()) {
                    return null;
                }

                return result.trim();

            } catch (Exception e) {

                System.out.println("========== GEMINI ERROR ==========");
                e.printStackTrace();

                if (isQuotaError(e)) {

                    System.out.println("Quota exceeded — retrying won't help right now. Stopping.");
                    return "SERVICE_UNAVAILABLE";

                }

                if (attempt < maxAttempts) {

                    try {
                        System.out.println("Retrying in 3 seconds...");
                        Thread.sleep(3000);
                    } catch (InterruptedException ex) {
                        Thread.currentThread().interrupt();
                    }

                } else {

                    System.out.println("All retries failed.");
                    return "SERVICE_UNAVAILABLE";

                }
            }
        }

        return null;
    }

    // ==========================
    // AI RECOMMENDATION
    // ==========================
    public RecommendationResponse generateRecommendations(
        String detectedProduct,
        List<ShoppingResult> results
) {

    try (Client client = Client.builder()
            .apiKey(apiKey)
            .build()) {

        ObjectMapper mapper = new ObjectMapper();

        String shoppingJson = mapper
                .writerWithDefaultPrettyPrinter()
                .writeValueAsString(results);

        String prompt = """
You are an AI Shopping Assistant.

The user searched for:

%s

Below is the shopping data in JSON.

%s

Your job:

1. Recommend ONLY 3 products.
2. Every recommendation MUST be selected from the given JSON.
3. NEVER invent any data.
4. Ignore accessories unless the searched product itself is an accessory.
5. Copy EXACTLY:
   - productName
   - platform
   - price
   - rating
   - imageUrl
   - productUrl
6. Give one short reason (max 20 words).

Return ONLY valid JSON.

{
  "recommendations":[
    {
      "productName":"",
      "platform":"",
      "price":"",
      "rating":"",
      "imageUrl":"",
      "productUrl":"",
      "reason":""
    },
    {
      "productName":"",
      "platform":"",
      "price":"",
      "rating":"",
      "imageUrl":"",
      "productUrl":"",
      "reason":""
    },
    {
      "productName":"",
      "platform":"",
      "price":"",
      "rating":"",
      "imageUrl":"",
      "productUrl":"",
      "reason":""
    }
  ]
}

DO NOT use markdown.
DO NOT write explanations.
DO NOT write anything before or after the JSON.
"""
                .formatted(detectedProduct, shoppingJson);

        GenerateContentResponse response =
                client.models.generateContent(
                        MODEL_NAME,
                        Content.fromParts(
                                Part.fromText(prompt)
                        ),
                        null
                );

        String raw = response.text();

        System.out.println("\n================ RAW GEMINI RESPONSE ================");
        System.out.println(raw);
        System.out.println("=====================================================\n");

        if (raw == null || raw.isBlank()) {
            return new RecommendationResponse(List.of());
        }

        raw = raw.replace("```json", "")
                 .replace("```", "")
                 .trim();

        int start = raw.indexOf('{');
        int end = raw.lastIndexOf('}');

        if (start == -1 || end == -1) {
            System.out.println("JSON NOT FOUND");
            return new RecommendationResponse(List.of());
        }

        String json = raw.substring(start, end + 1);

        System.out.println("\n================ CLEAN JSON ================");
        System.out.println(json);
        System.out.println("============================================\n");

        RecommendationResponse recommendationResponse =
                mapper.readValue(json, RecommendationResponse.class);

        System.out.println("\n================ PARSED OBJECT ================");
        System.out.println(recommendationResponse.getRecommendations());
        System.out.println("===============================================\n");

        return recommendationResponse;

    } catch (Exception e) {

        System.out.println("\n============= GEMINI ERROR =============");
        e.printStackTrace();
        System.out.println("========================================\n");

        return new RecommendationResponse(List.of());
    }
}

    // ==========================
    // REALITY CHECK (image comparison)
    // ==========================
    public RealityCheckResponse compareImages(
            byte[] sellerImageBytes,
            byte[] customerImageBytes
    ) {

        try (Client client = Client.builder()
                .apiKey(apiKey)
                .build()) {

            String prompt = """
You are a Visual Reality Check AI.

You will be shown TWO images:
1. The SELLER'S product image (as listed online)
2. The CUSTOMER'S actual photo of the product they received

Compare them carefully and determine how visually accurate the seller's
listing is compared to reality.

Return ONLY valid JSON in this exact format:

{
  "visualAccuracyScore": 0,
  "verdict": "",
  "differences": ["", ""]
}

Rules:
- visualAccuracyScore is an integer from 0 to 100 (100 = identical).
- verdict is a short phrase like "Looks Genuine", "Minor Differences Found",
  or "Significant Differences Found".
- differences is a list of short, specific observations (color, size,
  packaging, condition, angle, etc). If there are no meaningful
  differences, return an empty list.
- DO NOT use markdown.
- DO NOT write anything before or after the JSON.
""";

            ObjectMapper mapper = new ObjectMapper();

            GenerateContentResponse response =
                    client.models.generateContent(
                            MODEL_NAME,
                            Content.fromParts(
                                    Part.fromText(prompt),
                                    Part.fromText("SELLER IMAGE:"),
                                    Part.fromBytes(sellerImageBytes, "image/jpeg"),
                                    Part.fromText("CUSTOMER IMAGE:"),
                                    Part.fromBytes(customerImageBytes, "image/jpeg")
                            ),
                            null
                    );

            String raw = response.text();

            System.out.println("\n================ RAW REALITY CHECK RESPONSE ================");
            System.out.println(raw);
            System.out.println("=============================================================\n");

            if (raw == null || raw.isBlank()) {

                return new RealityCheckResponse(
                        true,
                        "No response from AI.",
                        null,
                        0,
                        "Unknown",
                        List.of()
                );
            }

            raw = raw.replace("```json", "")
                     .replace("```", "")
                     .trim();

            int start = raw.indexOf('{');
            int end = raw.lastIndexOf('}');

            if (start == -1 || end == -1) {

                return new RealityCheckResponse(
                        true,
                        "Could not parse AI response.",
                        null,
                        0,
                        "Unknown",
                        List.of()
                );
            }

            String json = raw.substring(start, end + 1);

            return mapper.readValue(json, RealityCheckResponse.class);

        } catch (Exception e) {

            System.out.println("\n============= REALITY CHECK ERROR =============");
            e.printStackTrace();
            System.out.println("================================================\n");

            String message = e.getMessage() == null ? "" : e.getMessage();

            if (message.contains("429") || message.contains("RESOURCE_EXHAUSTED")) {

                return new RealityCheckResponse(
                        true,
                        "Gemini servers are busy. Please try again in a minute.",
                        null,
                        0,
                        "Unknown",
                        List.of()
                );
            }

            return new RealityCheckResponse(
                    true,
                    "Comparison failed. Please try again.",
                    null,
                    0,
                    "Unknown",
                    List.of()
            );
        }
    }

    // ==========================
    // HELPER
    // ==========================
    private boolean isQuotaError(Exception e) {

        String message = e.getMessage() == null ? "" : e.getMessage();

        return message.contains("429")
                || message.contains("RESOURCE_EXHAUSTED")
                || message.contains("exceeded your current quota");
    }
}