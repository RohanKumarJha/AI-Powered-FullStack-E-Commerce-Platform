
package com.ecommerce.service.factory;

import com.ecommerce.dto.request.RegisterRequest;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.mapper.UserMapper;
import com.ecommerce.model.User;
import com.ecommerce.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class UserFactory {

    private final UserMapper userMapper;
    private final UserRepository userRepository;

    public User createUser(RegisterRequest request) {
        log.debug("Creating user entity for request");
        return userMapper.toEntity(request);
    }

    public User getUserByEmail(String email) {
        return userRepository.findByEmailAndEnabledTrue(email)
                .orElseThrow(() -> {
                    log.warn("Active user not found with email: {}", email);
                    return new ResourceNotFoundException(
                            "User", "email", email
                    );
                });
    }

    public User getUserById(Long userId) {
        return userRepository.findByUserIdAndEnabledTrue(userId)
                .orElseThrow(() -> {
                    log.warn("Active user not found with userId: {}", userId);
                    return new ResourceNotFoundException(
                            "User", "userId", userId
                    );
                });
    }
}
