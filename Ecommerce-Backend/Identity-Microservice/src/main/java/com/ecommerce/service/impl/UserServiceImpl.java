package com.ecommerce.service.impl;

import com.ecommerce.dto.request.RegisterRequest;
import com.ecommerce.dto.request.UpdateUserRequest;
import com.ecommerce.dto.response.UserResponse;
import com.ecommerce.exception.AccessDeniedException;
import com.ecommerce.exception.ResourceAlreadyExistsException;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.mapper.UserMapper;
import com.ecommerce.model.Role;
import com.ecommerce.model.User;
import com.ecommerce.model.enums.RoleType;
import com.ecommerce.repository.RoleRepository;
import com.ecommerce.repository.UserRepository;
import com.ecommerce.security.UserContext;
import com.ecommerce.service.UserService;
import com.ecommerce.service.factory.UserFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;

    private final UserMapper userMapper;
    private final UserFactory userFactory;

    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public UserResponse registerUser(RegisterRequest request) {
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
        Role customerRole = roleRepository
                .findByRoleType(RoleType.CUSTOMER)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Default CUSTOMER role not found"
                        )
                );
        User user = userFactory.createUser(request);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRoles(Set.of(customerRole));
        User savedUser = userRepository.save(user);
        log.info(
                "Registered user successfully with userId : {}",
                savedUser.getUserId()
        );
        return userMapper.toResponse(savedUser);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getUserById(Long userId) {
        User user = userFactory.getUserById(userId);
        boolean isAdmin = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN")
                );
        boolean isOwner = user.getEmail()
                .equals(UserContext.getCurrentUserEmail());
        if (!isAdmin && !isOwner) {
            throw new AccessDeniedException(
                    "You are not authorized to get this user with userId : " + userId
            );
        }
        log.info("Get user successfully with userId : {}", userId);
        return userMapper.toResponse(user);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getUserByEmail(String email) {
        User user = userRepository.findByEmailAndEnabledTrue(email)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User","email ",email
                ));
        boolean isAdmin = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN")
                );
        boolean isOwner = user.getEmail()
                .equals(UserContext.getCurrentUserEmail());
        if (!isAdmin && !isOwner) {
            throw new AccessDeniedException(
                    "You are not authorized to get user details with email : " + email
            );
        }
        log.info("Get user successfully with email : {}", email);
        return userMapper.toResponse(user);
    }



    @Override
    @Transactional
    public UserResponse updateUser(
            Long userId,
            UpdateUserRequest request) {
        User user = userFactory.getUserById(userId);
        boolean isAdmin = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN")
                );
        boolean isOwner = user.getEmail()
                .equals(UserContext.getCurrentUserEmail());
        if (!isAdmin && !isOwner) {
            throw new AccessDeniedException(
                    "You are not authorized to update this user with userId : " + userId
            );
        }
        boolean phoneNumberExists = userRepository
                .existsByPhoneNumberAndUserIdNot(
                        request.getPhoneNumber(),
                        userId
                );
        if (phoneNumberExists) {
            throw new ResourceAlreadyExistsException(
                    "User","phone number",request.getPhoneNumber()
            );
        }
        userMapper.updateEntity(request, user);
        User savedUser = userRepository.save(user);
        log.info(
                "Updated user successfully with userId : {}",
                userId
        );
        return userMapper.toResponse(savedUser);
    }



    @Override
    @Transactional
    public void deleteUser(Long userId) {
        User user = userFactory.getUserById(userId);
        boolean isAdmin = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN")
                );
        boolean isOwner = user.getEmail()
                .equals(UserContext.getCurrentUserEmail());
        if (!isAdmin && !isOwner) {
            throw new AccessDeniedException(
                    "You are not authorized to delete this user with userId : " + userId
            );
        }
        user.setEnabled(false);
        userRepository.save(user);
        log.info(
                "User deactivated successfully with userId : {}",
                userId
        );
    }


    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {
        List<UserResponse> responses = userRepository.findAll()
                .stream()
                .filter(User::getEnabled)
                .map(userMapper::toResponse)
                .toList();
        log.info("Get all active users successfully");
        return responses;
    }
}
