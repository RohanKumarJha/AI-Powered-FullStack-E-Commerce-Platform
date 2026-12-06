
package com.ecommerce.service.impl;

import com.ecommerce.dto.request.RegisterRequest;
import com.ecommerce.dto.request.SellerStatusRequest;
import com.ecommerce.dto.response.PageResponse;
import com.ecommerce.dto.response.SellerResponse;
import com.ecommerce.dto.response.UserResponse;
import com.ecommerce.exception.BusinessRuleViolationException;
import com.ecommerce.exception.ResourceAlreadyExistsException;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.mapper.UserMapper;
import com.ecommerce.model.Role;
import com.ecommerce.model.Seller;
import com.ecommerce.model.User;
import com.ecommerce.model.enums.RoleType;
import com.ecommerce.model.enums.SellerStatus;
import com.ecommerce.repository.RoleRepository;
import com.ecommerce.repository.SellerRepository;
import com.ecommerce.repository.UserRepository;
import com.ecommerce.service.AdminService;
import com.ecommerce.service.factory.UserFactory;
import com.ecommerce.util.PageRequestUtil;
import com.ecommerce.util.PageResponseUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final SellerRepository sellerRepository;

    private final UserMapper userMapper;
    private final UserFactory userFactory;

    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public UserResponse registerAdmin(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ResourceAlreadyExistsException(
                    "User",
                    "email",
                    request.getEmail()
            );
        }
        if (userRepository.existsByPhoneNumber(request.getPhoneNumber())) {
            throw new ResourceAlreadyExistsException(
                    "User",
                    "phoneNumber",
                    request.getPhoneNumber()
            );
        }
        Role adminRole = roleRepository
                .findByRoleType(RoleType.ADMIN)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Default ADMIN role not found"
                        )
                );
        User user = userFactory.createUser(request);
        user.setPassword(
                passwordEncoder.encode(request.getPassword())
        );
        user.setRoles(Set.of(adminRole));
        User savedUser = userRepository.save(user);
        log.info(
                "Registered admin successfully with userId: {}",
                savedUser.getUserId()
        );
        return userMapper.toResponse(savedUser);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<UserResponse> getAllUsers(
            Integer page,
            Integer size,
            String sortBy,
            String direction) {
        Pageable pageable = PageRequestUtil.createPageRequest(
                page,
                size,
                sortBy,
                direction
        );
        Page<UserResponse> userPage = userRepository
                .findByEnabledTrue(pageable)
                .map(userMapper::toResponse);
        log.info("Retrieved all active users successfully");
        return PageResponseUtil.from(userPage);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<SellerResponse> getPendingSellers(
            Integer page,
            Integer size,
            String sortBy,
            String direction) {
        Pageable pageable = PageRequestUtil.createPageRequest(
                page,
                size,
                sortBy,
                direction
        );
        Page<SellerResponse> sellerPage = sellerRepository
                .findByStatusAndUserEnabledTrue(
                        SellerStatus.PENDING,
                        pageable
                )
                .map(this::toSellerResponse);
        log.info("Retrieved pending sellers successfully");
        return PageResponseUtil.from(sellerPage);
    }

    @Override
    @Transactional
    public SellerResponse updateSellerStatus(
            Long sellerId,
            SellerStatusRequest request) {
        Seller seller = sellerRepository.findById(sellerId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Seller",
                                "sellerId",
                                sellerId
                        )
                );
        SellerStatus newStatus = request.getStatus();
        if (newStatus != SellerStatus.APPROVED
                && newStatus != SellerStatus.REJECTED) {
            throw new BusinessRuleViolationException(
                    "Seller status can only be APPROVED or REJECTED"
            );
        }
        if (seller.getStatus() != SellerStatus.PENDING) {
            throw new BusinessRuleViolationException(
                    "Only pending sellers can have their status updated"
            );
        }
        seller.setStatus(newStatus);
        log.info(
                "Updated seller status successfully. sellerId: {}, status: {}",
                sellerId,
                newStatus
        );
        return toSellerResponse(seller);
    }

    private SellerResponse toSellerResponse(Seller seller) {
        User user = seller.getUser();
        return SellerResponse.builder()
                .sellerId(seller.getSellerId())
                .userId(user.getUserId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .phoneNumber(user.getPhoneNumber())
                .status(seller.getStatus())
                .createdAt(seller.getCreatedAt())
                .updatedAt(seller.getUpdatedAt())
                .build();
    }
}
