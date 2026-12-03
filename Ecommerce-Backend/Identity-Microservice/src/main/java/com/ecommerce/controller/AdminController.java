
package com.ecommerce.controller;

import com.ecommerce.dto.request.RegisterRequest;
import com.ecommerce.dto.response.UserResponse;
import com.ecommerce.service.AdminService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/v1/admins")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    @PostMapping("/register")
    public ResponseEntity<UserResponse> registerAdmin(
            @Valid @RequestBody RegisterRequest request) {
        log.info("Received request to register admin with email: {}",
                request.getEmail());
        return new ResponseEntity<>(
                adminService.registerAdmin(request),
                HttpStatus.CREATED
        );
    }
}
