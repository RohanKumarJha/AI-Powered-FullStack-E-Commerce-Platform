package com.ecommerce.repository;

import com.ecommerce.model.Address;
import com.ecommerce.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AddressRepository extends JpaRepository<Address, Long> {

    List<Address> findByUserAndIsActiveTrue(User user);

    Optional<Address> findByAddressIdAndIsActiveTrue(Long addressId);

    Optional<Address> findByUserUserIdAndIsDefaultTrueAndIsActiveTrue(
            Long userId
    );

    boolean existsByUserUserIdAndAddressLine1IgnoreCaseAndCityIgnoreCaseAndStateIgnoreCaseAndPostalCodeAndIsActiveTrue(
            Long userId,
            String addressLine1,
            String city,
            String state,
            String postalCode
    );

    boolean existsByUserUserIdAndAddressLine1IgnoreCaseAndCityIgnoreCaseAndStateIgnoreCaseAndPostalCodeAndAddressIdNotAndIsActiveTrue(
            Long userId,
            String addressLine1,
            String city,
            String state,
            String postalCode,
            Long addressId
    );

    boolean existsByUserUserIdAndIsActiveTrue(Long userId);

    Optional<Address> findFirstByUserUserIdAndIsActiveTrueAndAddressIdNotOrderByUpdatedAtDescAddressIdDesc(
            Long userId,
            Long addressId
    );
}