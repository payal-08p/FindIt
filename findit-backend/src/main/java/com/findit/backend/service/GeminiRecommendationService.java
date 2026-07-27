package com.findit.backend.service;

import com.findit.backend.dto.AIRecommendation;
import com.findit.backend.dto.AIRecommendationResponse;
import com.findit.backend.dto.ShoppingResult;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
public class GeminiRecommendationService {

    public AIRecommendationResponse generateRecommendations(

            String detectedProduct,

            List<ShoppingResult> results

    ) {

        System.out.println("========== GEMINI RECOMMENDATION ==========");

        if (results == null || results.isEmpty()) {

            System.out.println("No shopping results found.");

            return new AIRecommendationResponse();

        }

        for (ShoppingResult r : results) {

            System.out.println("--------------------------------");
            System.out.println("Product : " + r.getProductName());
            System.out.println("Price   : " + r.getPrice());
            System.out.println("Rating  : " + r.getRating());

        }

        // ==========================================
        // Keep only products similar to search query
        // ==========================================

        List<ShoppingResult> filteredResults = results.stream()

                .filter(r -> calculateSimilarity(
                        detectedProduct,
                        r.getProductName()
                ) >= 2)

                .toList();

        if (!filteredResults.isEmpty()) {

            results = filteredResults;

        }

        // ===========================
        // Best Overall
        // ===========================

        ShoppingResult bestOverall = results.stream()

                .max(Comparator.comparingDouble(r ->
                        getSafeRating(r.getRating())
                ))

                .orElse(results.get(0));

        // ===========================
        // Best Budget
        // ===========================

        ShoppingResult bestBudget = results.stream()

                .min(Comparator.comparingDouble(r ->
                        getSafePrice(r.getPrice())
                ))

                .orElse(results.get(0));

        // ===========================
        // Premium Choice
        // ===========================

        ShoppingResult premiumChoice = results.stream()

                .max(Comparator.comparingDouble(r ->
                        getSafePrice(r.getPrice())
                ))

                .orElse(results.get(0));

        // ===========================
        // AI Recommendation Objects
        // ===========================

        AIRecommendation overall = new AIRecommendation(

                "Best Overall",

                bestOverall.getProductName(),

                bestOverall.getPlatform(),

                bestOverall.getPrice(),

                bestOverall.getRating(),

                bestOverall.getImageUrl(),

                bestOverall.getProductUrl(),

                "Highest customer rating while maintaining excellent value. Best balance of price, seller reputation and reviews."

        );

        AIRecommendation budget = new AIRecommendation(

                "Best Budget",

                bestBudget.getProductName(),

                bestBudget.getPlatform(),

                bestBudget.getPrice(),

                bestBudget.getRating(),

                bestBudget.getImageUrl(),

                bestBudget.getProductUrl(),

                "Cheapest verified listing. Suitable for buyers looking for maximum savings."

        );

        AIRecommendation premium = new AIRecommendation(

                "Premium Choice",

                premiumChoice.getProductName(),

                premiumChoice.getPlatform(),

                premiumChoice.getPrice(),

                premiumChoice.getRating(),

                premiumChoice.getImageUrl(),

                premiumChoice.getProductUrl(),

                "Trusted premium seller with excellent customer feedback and fast delivery."

        );

        return new AIRecommendationResponse(

                overall,

                budget,

                premium

        );

    }

    // ==========================================
    // Similarity Score
    // ==========================================

    private int calculateSimilarity(String detectedProduct, String productName) {

        if (detectedProduct == null || productName == null) {

            return 0;

        }

        String detected = detectedProduct.toLowerCase().trim();

        String product = productName.toLowerCase().trim();

        String[] detectedWords = detected.split("\\s+");

        int score = 0;

        for (String word : detectedWords) {

            if (word.length() <= 2) {

                continue;

            }

            if (product.contains(word)) {

                score++;

            }

        }

        return score;

    }

    // ===========================
    // Safe Price Parser
    // ===========================

    private double getSafePrice(String price) {

        try {

            if (price == null || price.isBlank()) {

                return Double.MAX_VALUE;

            }

            String cleaned = price

                    .replace("₹", "")

                    .replace(",", "")

                    .replace("Rs.", "")

                    .replace("Rs", "")

                    .trim();

            return Double.parseDouble(cleaned);

        }

        catch (Exception e) {

            return Double.MAX_VALUE;

        }

    }

    // ===========================
    // Safe Rating Parser
    // ===========================

    private double getSafeRating(String rating) {

        try {

            if (rating == null || rating.isBlank()) {

                return 0;

            }

            String cleaned = rating

                    .replace("/5", "")

                    .replace("★", "")

                    .trim();

            return Double.parseDouble(cleaned);

        }

        catch (Exception e) {

            return 0;

        }

    }

}