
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

    private final GroqService groqService;

    public GeminiService(GroqService groqService) {
        this.groqService = groqService;
    }

    // ==========================
    // PRODUCT DETECTION
    // ==========================
    public String detectProduct(byte[] imageBytes) {

        System.out.println("========== GEMINI ==========");

        try (Client client = Client.builder()
                .apiKey(apiKey)
                .build()) {

            System.out.println("Trying Gemini...");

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

                                            CASE 2 — Generic/unbranded product:
                                            Return a short, descriptive, search-friendly name based on what
                                            you can see: color, material, type, and style.
                                            Examples:
                                            Blue Floral A-Line Dress
                                            Black Leather Crossbody Bag
                                            Beige Knit Wool Sweater
                                            Brown Wooden Dining Chair

                                            Only return UNKNOWN if the image genuinely does not contain any
                                            identifiable product.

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

            if (result != null && !result.isBlank()) {
                return result.trim();
            }

            System.out.println("Gemini returned an empty response.");

        } catch (Exception e) {

            System.out.println("========== GEMINI ERROR ==========");
            System.err.println(e.getMessage());

        }

        System.out.println("Switching to Groq immediately...");

        return groqService.detectProduct(imageBytes);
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
                            Content.fromParts(Part.fromText(prompt)),
                            null
                    );

            String raw = response.text();

            System.out.println(
                    "\n================ RAW GEMINI RESPONSE ================"
            );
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

            System.out.println(
                    "\n================ PARSED OBJECT ================"
            );
            System.out.println(
                    recommendationResponse.getRecommendations()
            );
            System.out.println("===============================================\n");

            return recommendationResponse;

        } catch (Exception e) {

            System.out.println("\n============= GEMINI ERROR =============");
            System.err.println(e.getMessage());
            System.out.println("========================================\n");

            return new RecommendationResponse(List.of());
        }
    }

// ==========================
// REALITY CHECK
// ==========================
public RealityCheckResponse compareImages(
        byte[] sellerImageBytes,
        byte[] customerImageBytes
) {

    // Try Gemini first
    try (Client client = Client.builder()
            .apiKey(apiKey)
            .build()) {

        String prompt = """
                You are a Visual Product Comparison AI.

                Image 1 is the seller's product image.
                Image 2 is the customer's received-product image.

                Compare visible colour, shape, design, material,
                texture, patterns and major product features.

                Ignore differences caused only by lighting,
                camera angle, background or image quality.

                Do not claim that a product is genuine or fake.

                Return ONLY valid JSON:

                {
                  "visualAccuracyScore": 85,
                  "verdict": "Looks Similar",
                  "differences": ["Small visible difference"]
                }

                Score must be an integer from 0 to 100.
                Do not invent differences.
                Do not use markdown.
                """;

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

        RealityCheckResponse result = parseRealityCheckResponse(raw);

        if (result != null) {
            System.out.println("Reality Check completed using Gemini.");
            return result;
        }

        System.out.println("Gemini returned an invalid response.");

    } catch (Exception e) {
        System.err.println("Gemini Reality Check failed: " + e.getMessage());
    }

    // Gemini failed: try Groq
    System.out.println("Switching Reality Check to Groq...");

    try {
        String groqResult = groqService.compareImages(
                sellerImageBytes,
                customerImageBytes
        );

        RealityCheckResponse result =
                parseRealityCheckResponse(groqResult);

        if (result != null) {
            System.out.println("Reality Check completed using Groq.");
            return result;
        }

    } catch (Exception e) {
        System.err.println("Groq Reality Check failed: " + e.getMessage());
    }

    return new RealityCheckResponse(
            true,
            "Both AI services are currently unavailable. Please try again.",
            null,
            0,
            "Unknown",
            List.of()
    );
}


// ==========================
// REALITY CHECK JSON PARSER
// ==========================
private RealityCheckResponse parseRealityCheckResponse(String raw) {

    try {
        if (raw == null || raw.isBlank()) {
            return null;
        }

        raw = raw.replace("```json", "")
                .replace("```", "")
                .trim();

        int start = raw.indexOf('{');
        int end = raw.lastIndexOf('}');

        if (start == -1 || end == -1 || end < start) {
            return null;
        }

        String json = raw.substring(start, end + 1);

        ObjectMapper mapper = new ObjectMapper();

        return mapper.readValue(json, RealityCheckResponse.class);

    } catch (Exception e) {
        System.err.println("Reality Check JSON parsing failed: " + e.getMessage());
        return null;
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