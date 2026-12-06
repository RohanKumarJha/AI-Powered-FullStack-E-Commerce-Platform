
package com.ecommerce.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "categories")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Category {

    @Id
    private Long categoryId;

    @NotBlank
    @Size(max = 150)
    @Indexed(name = "category_name_idx")
    private String name;

    @Size(max = 1000)
    private String description;

    // Self-reference for parent-child category hierarchy
    @Indexed(name = "category_parent_idx")
    private Long parentCategoryId;

    private String imageUrl;

    @Builder.Default
    private Boolean active = true;

    private Long createdBy;

    private Long updatedBy;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
