package com.findit.backend.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class ImageRecognitionService {

    private final GeminiService geminiService;

    public ImageRecognitionService(GeminiService geminiService) {
        this.geminiService = geminiService;
    }

    public String detectProduct(MultipartFile file) {

        try {

            byte[] imageBytes = file.getBytes();

            String result = geminiService.detectProduct(imageBytes);

            System.out.println("ImageRecognitionService Result = " + result);

            return result;

        } catch (Exception e) {

            e.printStackTrace();
            return null;

        }
    }
}