
package com.ecommerce.controller;

import com.ecommerce.dto.request.RegisterRequest;
import com.ecommerce.dto.request.SellerStatusRequest;
import com.ecommerce.dto.response.PageResponse;
import com.ecommerce.dto.response.SellerResponse;
import com.ecommerce.dto.response.UserResponse;
import com.ecommerce.service.AdminService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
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
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(adminService.registerAdmin(request));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/users")
    public ResponseEntity<PageResponse<UserResponse>> getAllUsers(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false) String direction) {
        log.info("Received request to retrieve all users");
        return ResponseEntity.ok(
                adminService.getAllUsers(
                        page,
                        size,
                        sortBy,
                        direction
                )
        );
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/sellers/pending")
    public ResponseEntity<PageResponse<SellerResponse>> getPendingSellers(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false) String direction) {
        log.info("Received request to retrieve pending sellers");
        return ResponseEntity.ok(
                adminService.getPendingSellers(
                        page,
                        size,
                        sortBy,
                        direction
                )
        );
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/sellers/{sellerId}/status")
    public ResponseEntity<SellerResponse> updateSellerStatus(
            @PathVariable Long sellerId,
            @Valid @RequestBody SellerStatusRequest request) {
        log.info("Received request to update seller status for sellerId: {}",
                sellerId);
        return ResponseEntity.ok(
                adminService.updateSellerStatus(sellerId, request)
        );
    }
}
