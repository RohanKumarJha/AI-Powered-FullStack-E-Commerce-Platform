package com.ecommerce.service.factory;

import com.ecommerce.dto.request.RegisterRequest;
import com.ecommerce.mapper.UserMapper;
import com.ecommerce.model.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class UserFactory {

    private final UserMapper userMapper;

    public User createUser(RegisterRequest request) {
        log.debug("Creating user entity for request");
        return userMapper.toEntity(request);
    }
}
