package com.ecommerce.repository;

import com.ecommerce.model.Seller;
import com.ecommerce.model.enums.SellerStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SellerRepository extends JpaRepository<Seller, Long> {

    Page<Seller> findByStatusAndUserEnabledTrue(
            SellerStatus status,
            Pageable pageable
    );
}