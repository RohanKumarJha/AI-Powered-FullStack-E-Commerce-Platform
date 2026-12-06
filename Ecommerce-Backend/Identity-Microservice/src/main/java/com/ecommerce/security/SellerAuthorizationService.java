
package com.ecommerce.security;

import com.ecommerce.model.Seller;
import com.ecommerce.model.User;
import com.ecommerce.model.enums.SellerStatus;
import com.ecommerce.repository.SellerRepository;
import com.ecommerce.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component("sellerAuthorizationService")
@RequiredArgsConstructor
public class SellerAuthorizationService {

    private final UserRepository userRepository;
    private final SellerRepository sellerRepository;

    public boolean isApprovedSeller() {

        String email = UserContext.getCurrentUserEmail();

        User user = userRepository
                .findByEmailAndEnabledTrue(email)
                .orElse(null);

        if (user == null) {
            return false;
        }

        Seller seller = sellerRepository
                .findById(user.getUserId())
                .orElse(null);

        return seller != null
                && seller.getStatus() == SellerStatus.APPROVED;
    }
}
