package com.findit.backend.service;

import com.findit.backend.dto.WishlistRequest;
import com.findit.backend.model.WishlistItem;
import com.findit.backend.repository.WishlistRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WishlistService {

    private final WishlistRepository wishlistRepository;

    public WishlistService(WishlistRepository wishlistRepository) {
        this.wishlistRepository = wishlistRepository;
    }

    public List<WishlistItem> getWishlist(String userEmail) {
        return wishlistRepository.findByUserEmail(userEmail);
    }

    public WishlistItem addToWishlist(String userEmail, WishlistRequest request) {

        boolean alreadyExists =
                wishlistRepository.existsByUserEmailAndProductNameAndSource(
                        userEmail,
                        request.getProductName(),
                        request.getSource()
                );

        if (alreadyExists) {
            throw new IllegalStateException("This product is already in your wishlist.");
        }

        WishlistItem item = new WishlistItem(
                userEmail,
                request.getProductName(),
                request.getBrand(),
                request.getPrice(),
                request.getRating(),
                request.getImageUrl(),
                request.getProductUrl(),
                request.getSource()
        );

        return wishlistRepository.save(item);
    }

    public void removeFromWishlist(String userEmail, String itemId) {
        wishlistRepository.deleteByIdAndUserEmail(itemId, userEmail);
    }
}