
package com.ecommerce.service.impl;

import com.ecommerce.dto.request.AddressRequest;
import com.ecommerce.dto.response.AddressResponse;
import com.ecommerce.exception.AccessDeniedException;
import com.ecommerce.mapper.AddressMapper;
import com.ecommerce.model.Address;
import com.ecommerce.model.User;
import com.ecommerce.repository.AddressRepository;
import com.ecommerce.security.UserContext;
import com.ecommerce.service.AddressService;
import com.ecommerce.service.factory.AddressFactory;
import com.ecommerce.service.factory.UserFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AddressServiceImpl implements AddressService {

    private final AddressRepository addressRepository;
    private final AddressMapper addressMapper;
    private final AddressFactory addressFactory;
    private final UserFactory userFactory;

    @Override
    @Transactional
    public AddressResponse addAddress(
            Long userId,
            AddressRequest request) {

        User user = userFactory.getUserById(userId);

        validateOwnership(user);

        if (Boolean.TRUE.equals(request.getIsDefault())) {
            unsetDefaultAddress(userId, null);
        }

        Address address = addressFactory.createAddress(request);
        address.setUser(user);

        Address savedAddress = addressRepository.save(address);

        log.info("Address created successfully for userId: {}", userId);

        return addressMapper.toResponse(savedAddress);
    }

    @Override
    @Transactional
    public AddressResponse updateAddress(
            Long addressId,
            AddressRequest request) {

        Address address = addressFactory.getAddressById(addressId);

        validateOwnership(address.getUser());

        Long userId = address.getUser().getUserId();

        if (Boolean.TRUE.equals(request.getIsDefault())) {
            unsetDefaultAddress(userId, addressId);
        }

        addressMapper.updateEntity(request, address);

        Address updatedAddress = addressRepository.save(address);

        log.info("Address updated successfully with addressId: {}", addressId);

        return addressMapper.toResponse(updatedAddress);
    }

    @Override
    @Transactional
    public void deleteAddress(Long addressId) {

        Address address = addressFactory.getAddressById(addressId);

        validateOwnership(address.getUser());

        addressRepository.delete(address);

        log.info("Address deleted successfully with addressId: {}", addressId);
    }

    @Override
    @Transactional(readOnly = true)
    public AddressResponse getAddressById(Long addressId) {

        Address address = addressFactory.getAddressById(addressId);

        validateOwnership(address.getUser());

        log.info("Retrieved address successfully with addressId: {}", addressId);

        return addressMapper.toResponse(address);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AddressResponse> getUserAddresses(Long userId) {

        User user = userFactory.getUserById(userId);

        validateOwnership(user);

        List<AddressResponse> addressResponses =
                addressRepository.findByUser(user)
                        .stream()
                        .map(addressMapper::toResponse)
                        .toList();

        log.info("Retrieved all addresses successfully for userId: {}", userId);

        return addressResponses;
    }

    private void validateOwnership(User user) {

        if (!user.getEmail().equals(UserContext.getCurrentUserEmail())) {
            throw new AccessDeniedException(
                    "You are not authorized to access this user's address."
            );
        }
    }

    private void unsetDefaultAddress(
            Long userId,
            Long excludedAddressId) {
        addressRepository
                .findByUserUserIdAndIsDefaultTrue(userId)
                .ifPresent(address -> {
                    if (!address.getAddressId().equals(excludedAddressId)) {
                        address.setIsDefault(false);
                    }
                });
    }
}
