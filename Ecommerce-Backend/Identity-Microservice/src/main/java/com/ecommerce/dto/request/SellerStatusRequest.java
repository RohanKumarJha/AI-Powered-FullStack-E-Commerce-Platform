package com.ecommerce.dto.request;

import com.ecommerce.model.enums.SellerStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SellerStatusRequest {

    @NotNull(message = "Seller status is required")
    private SellerStatus status;
}