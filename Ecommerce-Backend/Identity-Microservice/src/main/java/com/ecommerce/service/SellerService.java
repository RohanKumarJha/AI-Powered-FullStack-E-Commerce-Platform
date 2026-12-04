
package com.ecommerce.service;

import com.ecommerce.dto.request.RegisterRequest;
import com.ecommerce.dto.response.SellerResponse;
import com.ecommerce.dto.response.UserResponse;

public interface SellerService {

    UserResponse registerSeller(RegisterRequest request);

    SellerResponse getSellerStatus();

}
