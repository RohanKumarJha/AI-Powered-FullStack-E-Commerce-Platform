
package com.ecommerce.service;

import com.ecommerce.dto.request.RegisterRequest;
import com.ecommerce.dto.response.UserResponse;

public interface AdminService {

    UserResponse registerAdmin(RegisterRequest request);

}
