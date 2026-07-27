package com.findit.backend.controller;

import com.findit.backend.dto.WishlistRequest;
import com.findit.backend.model.WishlistItem;
import com.findit.backend.service.WishlistService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/wishlist")
@CrossOrigin(origins = "http://localhost:5173")
public class WishlistController {

    private final WishlistService wishlistService;

    public WishlistController(WishlistService wishlistService) {
        this.wishlistService = wishlistService;
    }

    @GetMapping
    public List<WishlistItem> getWishlist(Authentication authentication) {

        String userEmail = authentication.getName();
        return wishlistService.getWishlist(userEmail);
    }

    @PostMapping
    public ResponseEntity<?> addToWishlist(
            Authentication authentication,
            @RequestBody WishlistRequest request
    ) {

        try {

            String userEmail = authentication.getName();
            WishlistItem item = wishlistService.addToWishlist(userEmail, request);
            return ResponseEntity.ok(item);

        } catch (IllegalStateException e) {

            return ResponseEntity.status(409).body(Map.of("message", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> removeFromWishlist(
            Authentication authentication,
            @PathVariable String id
    ) {

        String userEmail = authentication.getName();
        wishlistService.removeFromWishlist(userEmail, id);
        return ResponseEntity.ok(Map.of("message", "Removed from wishlist."));
    }
}