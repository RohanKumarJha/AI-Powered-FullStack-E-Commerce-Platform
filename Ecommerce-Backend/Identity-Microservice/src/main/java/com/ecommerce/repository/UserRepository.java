package com.ecommerce.repository;

import com.ecommerce.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    boolean existsByEmail(String email);

    boolean existsByPhoneNumber(String phoneNumber);

    boolean existsByPhoneNumberAndUserIdNot(
            String phoneNumber,
            Long userId
    );

    Optional<User> findByEmailAndEnabledTrue(String email);

    Optional<User> findByUserIdAndEnabledTrue(Long userId);

    Page<User> findByEnabledTrue(Pageable pageable);
}