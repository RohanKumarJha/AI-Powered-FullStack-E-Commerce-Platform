
package com.ecommerce.config;

import com.ecommerce.dto.response.UserResponse;
import com.ecommerce.model.User;
import org.modelmapper.ModelMapper;
import org.modelmapper.convention.MatchingStrategies;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AppConfig {

    @Bean
    public ModelMapper modelMapper() {
        ModelMapper modelMapper = new ModelMapper();

        modelMapper
                .getConfiguration()
                .setMatchingStrategy(MatchingStrategies.STRICT)
                .setSkipNullEnabled(true);

        // Let UserMapper handle roles manually.
        modelMapper.typeMap(User.class, UserResponse.class).addMappings(
                mapper -> mapper.skip(UserResponse::setRoles));
        return modelMapper;
    }
}
