
package com.ecommerce.service.impl;

import com.ecommerce.dto.request.RegisterRequest;
import com.ecommerce.dto.response.UserResponse;
import com.ecommerce.exception.ResourceAlreadyExistsException;
import com.ecommerce.mapper.UserMapper;
import com.ecommerce.model.Role;
import com.ecommerce.model.Seller;
import com.ecommerce.model.User;
import com.ecommerce.model.enums.RoleType;
import com.ecommerce.model.enums.SellerStatus;
import com.ecommerce.repository.RoleRepository;
import com.ecommerce.repository.UserRepository;
import com.ecommerce.service.SellerService;
import com.ecommerce.service.factory.UserFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class SellerServiceImpl implements SellerService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;

    private final UserMapper userMapper;
    private final UserFactory userFactory;

    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public UserResponse registerSeller(RegisterRequest request) {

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

        Role sellerRole = roleRepository
                .findByRoleType(RoleType.SELLER)
                .orElseThrow(() ->
                        new IllegalStateException(
                                "Default SELLER role not found"
                        )
                );

        User user = userFactory.createUser(request);

        user.setPassword(
                passwordEncoder.encode(request.getPassword())
        );

        user.setRoles(Set.of(sellerRole));

        Seller seller = Seller.builder()
                .status(SellerStatus.PENDING)
                .build();

        user.addSeller(seller);

        User savedUser = userRepository.save(user);

        log.info(
                "Registered seller successfully with userId: {}",
                savedUser.getUserId()
        );

        return userMapper.toResponse(savedUser);
    }
}
