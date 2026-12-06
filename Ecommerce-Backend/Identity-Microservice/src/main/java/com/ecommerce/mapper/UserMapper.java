
package com.ecommerce.mapper;

import com.ecommerce.dto.request.RegisterRequest;
import com.ecommerce.dto.request.UpdateUserRequest;
import com.ecommerce.dto.response.RoleResponse;
import com.ecommerce.dto.response.UserResponse;
import com.ecommerce.model.User;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class UserMapper {

    private final ModelMapper modelMapper;

    public User toEntity(RegisterRequest request) {
        return modelMapper.map(request, User.class);
    }

    public UserResponse toResponse(User user) {

        UserResponse response = modelMapper.map(user, UserResponse.class);

        response.setRoles(
                user.getRoles()
                        .stream()
                        .map(role -> modelMapper.map(role, RoleResponse.class))
                        .collect(Collectors.toSet())
        );

        return response;
    }

    public void updateEntity(UpdateUserRequest request, User user) {
        modelMapper.map(request, user);
    }
}
