
package com.ecommerce.controller;

import com.ecommerce.dto.request.RegisterRequest;
import com.ecommerce.dto.response.SellerResponse;
import com.ecommerce.dto.response.UserResponse;
import com.ecommerce.service.SellerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/v1/sellers")
@RequiredArgsConstructor
public class SellerController {

    private final SellerService sellerService;

    @PostMapping("/register")
    public ResponseEntity<UserResponse> registerSeller(
            @Valid @RequestBody RegisterRequest request) {
        log.info("Received request to register seller with email: {}",
                request.getEmail());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(sellerService.registerSeller(request));
    }

    @PreAuthorize("hasRole('SELLER')")
    @GetMapping("/me/status")
    public ResponseEntity<SellerResponse> getSellerStatus() {
        log.info("Received request to retrieve seller application status");
        return ResponseEntity.ok(
                sellerService.getSellerStatus()
        );
    }
}
