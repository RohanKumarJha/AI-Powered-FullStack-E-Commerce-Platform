package com.ecommerce.repository;

import com.ecommerce.model.ProductImage;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductImageRepository extends MongoRepository<ProductImage, Long> {

    List<ProductImage> findByProductIdOrderByDisplayOrderAsc(
            Long productId
    );

    boolean existsByProductIdAndPrimaryImageTrue(Long productId);

    Optional<ProductImage> findByProductIdAndPrimaryImageTrue(
            Long productId
    );

    void deleteByProductId(Long productId);
}