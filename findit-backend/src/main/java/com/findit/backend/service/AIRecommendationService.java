package com.findit.backend.service;

import com.findit.backend.dto.AIRecommendation;
import com.findit.backend.dto.AIRecommendationResponse;
import com.findit.backend.dto.RecommendationResponse;
import com.findit.backend.dto.ShoppingResult;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AIRecommendationService {

    private final GeminiService geminiService;
    private final GeminiRecommendationService fallbackService;

    public AIRecommendationService(
            GeminiService geminiService,
            GeminiRecommendationService fallbackService
    ) {
        this.geminiService = geminiService;
        this.fallbackService = fallbackService;
    }

    public AIRecommendationResponse generateRecommendations(
            String detectedProduct,
            List<ShoppingResult> results
    ) {

        List<ShoppingResult> relevantResults =
                filterBySimilarity(detectedProduct, results);

        if (relevantResults.isEmpty()) {
            relevantResults = results;
        }

        try {

            RecommendationResponse response =
                    geminiService.generateRecommendations(
                            detectedProduct,
                            relevantResults
                    );

            if (response != null
                    && response.getRecommendations() != null
                    && response.getRecommendations().size() >= 3) {

                AIRecommendation overall = response.getRecommendations().get(0);
                overall.setTitle("Best Overall");

                AIRecommendation budget = response.getRecommendations().get(1);
                budget.setTitle("Best Budget");

                AIRecommendation premium = response.getRecommendations().get(2);
                premium.setTitle("Premium Choice");

                return new AIRecommendationResponse(
                        overall,
                        budget,
                        premium
                );
            }

            System.out.println("Gemini recommendation incomplete. Using fallback logic...");

        } catch (Exception e) {

            System.out.println("Gemini recommendation failed (likely rate limit). Using fallback logic...");
            e.printStackTrace();

        }

        return fallbackService.generateRecommendations(
                detectedProduct,
                relevantResults
        );
    }

    /**
     * Keeps only listings whose product name shares meaningful words
     * with the detected product name. Category-agnostic: works the
     * same whether the search was a phone, shoes, a case, headphones, etc.
     *
     * Example: detected = "Apple iPhone 15"
     *   - "Apple iPhone 15 128GB Blue"      -> shares "apple", "iphone", "15" -> KEPT
     *   - "Wired Earphones for iPhone 15"   -> shares only "iphone", "15", missing "apple" -> may be filtered depending on threshold
     */
    private List<ShoppingResult> filterBySimilarity(
            String detectedProduct,
            List<ShoppingResult> results
    ) {

        if (results == null || results.isEmpty() || detectedProduct == null) {
            return List.of();
        }

        String[] detectedWords = detectedProduct
                .toLowerCase()
                .trim()
                .split("\\s+");

        // require at least half of the significant words to match
        long significantWordCount = java.util.Arrays.stream(detectedWords)
                .filter(w -> w.length() > 2)
                .count();

        int requiredMatches = Math.max(
                1,
                (int) Math.ceil(significantWordCount * 0.6)
        );

        return results.stream()
                .filter(item -> {

                    if (item.getProductName() == null) {
                        return false;
                    }

                    String nameLower = item.getProductName().toLowerCase();

                    int matchCount = 0;

                    for (String word : detectedWords) {

                        if (word.length() <= 2) {
                            continue;
                        }

                        if (nameLower.contains(word)) {
                            matchCount++;
                        }
                    }

                    return matchCount >= requiredMatches;
                })
                .toList();
    }
}