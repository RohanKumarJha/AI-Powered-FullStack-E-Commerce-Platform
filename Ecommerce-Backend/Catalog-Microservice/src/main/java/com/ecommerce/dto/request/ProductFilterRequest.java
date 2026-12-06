
package com.ecommerce.dto.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductFilterRequest {

    @Size(max = 100, message = "Keyword cannot exceed 100 characters.")
    private String keyword;

    @Positive(message = "Category ID must be greater than 0.")
    private Long categoryId;

    @Positive(message = "Brand ID must be greater than 0.")
    private Long brandId;

    @DecimalMin(
            value = "0.0",
            message = "Minimum price cannot be negative."
    )
    private BigDecimal minPrice;

    @DecimalMin(
            value = "0.0",
            message = "Maximum price cannot be negative."
    )
    private BigDecimal maxPrice;

    @DecimalMin(
            value = "1.0",
            message = "Minimum rating must be at least 1."
    )
    @DecimalMax(
            value = "5.0",
            message = "Minimum rating cannot exceed 5."
    )
    private Double minimumRating;

    private Boolean active;
}
