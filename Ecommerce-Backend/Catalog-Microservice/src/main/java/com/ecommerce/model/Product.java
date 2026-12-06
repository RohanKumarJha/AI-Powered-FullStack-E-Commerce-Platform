
package com.ecommerce.model;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Document(collection = "products")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Product {

    @Id
    private Long productId;

    @NotBlank
    @Size(max = 200)
    private String name;

    @Size(max = 5000)
    private String description;

    @NotBlank
    @Indexed(unique = true, name = "product_sku_unique_idx")
    private String sku;

    @NotNull
    @DecimalMin("0.01")
    private BigDecimal price;

    // Discount percentage: 0 to 100
    @Builder.Default
    @DecimalMin("0.0")
    @DecimalMax("100.0")
    private BigDecimal discount = BigDecimal.ZERO;

    // Final selling price, when explicitly configured
    @DecimalMin("0.0")
    private BigDecimal specialPrice;

    @NotNull
    @Indexed(name = "product_category_idx")
    private Long categoryId;

    @Indexed(name = "product_brand_idx")
    private Long brandId;

    @NotNull
    @Indexed(name = "product_seller_idx")
    private Long sellerId;

    @Builder.Default
    private Double averageRating = 0.0;

    @Builder.Default
    private Integer reviewCount = 0;

    @Builder.Default
    private Boolean active = true;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private Long createdBy;

    private Long updatedBy;
}
