
package com.ecommerce.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CategoryRequest {

    @NotBlank(message = "Category name is required.")
    @Size(min = 3, max = 150,
            message = "Category name must be between 3 and 150 characters.")
    private String name;

    @Size(max = 1000,
            message = "Description cannot exceed 1000 characters.")
    private String description;

    @Positive(message = "Parent category ID must be greater than 0.")
    private Long parentCategoryId;

    @Size(max = 500,
            message = "Image URL cannot exceed 500 characters.")
    @Pattern(
            regexp = "^(https?://\\S+)?$",
            message = "Image URL must be a valid HTTP or HTTPS URL."
    )
    private String imageUrl;

    private Boolean active;
}
