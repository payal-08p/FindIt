package com.findit.backend.repository;

import com.findit.backend.model.WishlistItem;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WishlistRepository extends MongoRepository<WishlistItem, String> {

    List<WishlistItem> findByUserEmail(String userEmail);

    boolean existsByUserEmailAndProductNameAndSource(
            String userEmail,
            String productName,
            String source
    );

    void deleteByIdAndUserEmail(String id, String userEmail);
}