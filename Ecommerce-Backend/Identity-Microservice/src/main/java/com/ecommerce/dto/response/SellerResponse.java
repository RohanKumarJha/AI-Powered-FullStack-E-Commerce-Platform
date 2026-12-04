package com.ecommerce.dto.response;

import com.ecommerce.model.enums.SellerStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class SellerResponse {

    private Long sellerId;

    private Long userId;

    private String firstName;

    private String lastName;

    private String email;

    private String phoneNumber;

    private SellerStatus status;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}