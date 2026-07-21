package com.findit.backend.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class ImageRecognitionService {

    public String detectProduct(MultipartFile file) {

        // Temporary AI Simulation
        return "iPhone 15";

    }

}