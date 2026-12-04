package com.ecommerce.service;

import com.ecommerce.dto.request.RegisterRequest;
import com.ecommerce.dto.request.SellerStatusRequest;
import com.ecommerce.dto.response.PageResponse;
import com.ecommerce.dto.response.SellerResponse;
import com.ecommerce.dto.response.UserResponse;

public interface AdminService {

    UserResponse registerAdmin(RegisterRequest request);

    PageResponse<UserResponse> getAllUsers(
            Integer page,
            Integer size,
            String sortBy,
            String direction
    );

    PageResponse<SellerResponse> getPendingSellers(
            Integer page,
            Integer size,
            String sortBy,
            String direction
    );

    SellerResponse updateSellerStatus(
            Long sellerId,
            SellerStatusRequest request
    );
}