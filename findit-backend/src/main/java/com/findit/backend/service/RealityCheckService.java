package com.findit.backend.service;

import com.findit.backend.dto.RealityCheckResponse;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Optional;

@Service
public class RealityCheckService {

    private final GeminiService geminiService;
    private final ProductReviewService productReviewService;

    public RealityCheckService(
            GeminiService geminiService,
            ProductReviewService productReviewService
    ) {
        this.geminiService = geminiService;
        this.productReviewService = productReviewService;
    }

    public RealityCheckResponse compare(
            String pageToken,
            String sellerImageUrl
    ) {

        Optional<String> customerImageUrl =
                productReviewService.findCustomerReviewImage(pageToken);

        if (customerImageUrl.isEmpty()) {

            return new RealityCheckResponse(
                    false,
                    "not available",
                    null,
                    0,
                    null,
                    List.of()
            );
        }

        try {

            byte[] sellerBytes = downloadImage(sellerImageUrl);
            byte[] customerBytes = downloadImage(customerImageUrl.get());

            if (sellerBytes == null || customerBytes == null) {

                return new RealityCheckResponse(
                        false,
                        "not available",
                        null,
                        0,
                        null,
                        List.of()
                );
            }

            RealityCheckResponse aiResult =
                    geminiService.compareImages(sellerBytes, customerBytes);

            aiResult.setAvailable(true);
            aiResult.setCustomerImageUrl(customerImageUrl.get());

            return aiResult;

        } catch (Exception e) {

            e.printStackTrace();

            return new RealityCheckResponse(
                    false,
                    "not available",
                    null,
                    0,
                    null,
                    List.of()
            );
        }
    }

    private byte[] downloadImage(String imageUrl) {

        try {

            HttpClient client = HttpClient.newHttpClient();

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(imageUrl))
                    .GET()
                    .build();

            HttpResponse<byte[]> response =
                    client.send(request, HttpResponse.BodyHandlers.ofByteArray());

            if (response.statusCode() == 200) {
                return response.body();
            }

            return null;

        } catch (Exception e) {

            e.printStackTrace();
            return null;
        }
    }
}