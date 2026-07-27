package com.findit.backend.controller;

import com.findit.backend.dto.RealityCheckResponse;
import com.findit.backend.service.RealityCheckService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reality")
@CrossOrigin(origins = "http://localhost:5173")
public class RealityCheckController {

    private final RealityCheckService realityCheckService;

    public RealityCheckController(RealityCheckService realityCheckService) {
        this.realityCheckService = realityCheckService;
    }

    @GetMapping("/check")
    public ResponseEntity<RealityCheckResponse> check(
            @RequestParam("pageToken") String pageToken,
            @RequestParam("sellerImageUrl") String sellerImageUrl
    ) {

        RealityCheckResponse response =
                realityCheckService.compare(pageToken, sellerImageUrl);

        return ResponseEntity.ok(response);
    }
}