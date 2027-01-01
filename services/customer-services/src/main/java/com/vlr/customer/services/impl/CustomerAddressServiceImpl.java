package com.vlr.customer.services.impl;

import com.vlr.customer.services.CustomerAddressService;
import com.vlr.payload.request.CustomAddressRequest;
import com.vlr.payload.response.AddressResponse;
import com.vlr.customer.model.Customer;
import com.vlr.customer.model.CustomerAddress;
import com.vlr.customer.repository.CustomerAddressRepository;
import com.vlr.customer.repository.CustomerRepository;

import jakarta.persistence.EntityNotFoundException;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class CustomerAddressServiceImpl
        implements CustomerAddressService {

    private final CustomerRepository customerRepository;
    private final CustomerAddressRepository addressRepository;

    @Override
    @Transactional(readOnly = true)
    public List<AddressResponse> getAddresses(UUID authUserId) {

        Customer customer = getCustomer(authUserId);

        return addressRepository
                .findAllByCustomerIdOrderByDefaultAddressDescIdDesc(
                        customer.getId()
                )
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public AddressResponse getAddress(
            UUID authUserId,
            Long addressId
    ) {

        Customer customer = getCustomer(authUserId);

        return mapToResponse(getOwnedAddress(addressId, customer.getId()));
    }

    @Override
    public AddressResponse addAddress(
            UUID authUserId,
            CustomAddressRequest request
    ) {

        Customer customer = getCustomer(authUserId);

        boolean makeDefault = Boolean.TRUE.equals(request.defaultAddress());

        // First address automatically becomes default.
        if (!addressRepository.existsByCustomerId(customer.getId())) {
            makeDefault = true;
        }

        if (makeDefault) {
            clearDefaultAddress(customer.getId());
        }

        CustomerAddress address = CustomerAddress.builder()
                .customer(customer)
                .fullName(request.fullName().trim())
                .mobile(request.mobile().trim())
                .addressLine1(request.addressLine1().trim())
                .addressLine2(request.addressLine2())
                .landmark(request.landmark())
                .city(request.city().trim())
                .state(request.state().trim())
                .postalCode(request.postalCode().trim())
                .country(request.country().trim())
                .addressType(request.addressType())
                .defaultAddress(makeDefault)
                .build();

        return mapToResponse(addressRepository.save(address));
    }

    @Override
    public AddressResponse updateAddress(
            UUID authUserId,
            Long addressId,
            CustomAddressRequest request
    ) {

        Customer customer = getCustomer(authUserId);

        CustomerAddress address = getOwnedAddress(
                addressId,
                customer.getId()
        );

        boolean makeDefault = Boolean.TRUE.equals(request.defaultAddress());

        if (makeDefault) {
            clearDefaultAddress(customer.getId());
            address.setDefaultAddress(true);
        }

        address.setFullName(request.fullName().trim());
        address.setMobile(request.mobile().trim());
        address.setAddressLine1(request.addressLine1().trim());
        address.setAddressLine2(request.addressLine2());
        address.setLandmark(request.landmark());
        address.setCity(request.city().trim());
        address.setState(request.state().trim());
        address.setPostalCode(request.postalCode().trim());
        address.setCountry(request.country().trim());
        address.setAddressType(request.addressType());

        return mapToResponse(addressRepository.save(address));
    }

    @Override
    public void deleteAddress(UUID authUserId, Long addressId) {

        Customer customer = getCustomer(authUserId);

        CustomerAddress address = getOwnedAddress(
                addressId,
                customer.getId()
        );

        boolean wasDefault = address.isDefaultAddress();

        addressRepository.delete(address);

        if (wasDefault) {
            addressRepository
                    .findAllByCustomerIdOrderByDefaultAddressDescIdDesc(
                            customer.getId()
                    )
                    .stream()
                    .findFirst()
                    .ifPresent(nextAddress -> {
                        nextAddress.setDefaultAddress(true);
                        addressRepository.save(nextAddress);
                    });
        }
    }

    @Override
    public AddressResponse setDefaultAddress(
            UUID authUserId,
            Long addressId
    ) {

        Customer customer = getCustomer(authUserId);

        CustomerAddress address = getOwnedAddress(
                addressId,
                customer.getId()
        );

        clearDefaultAddress(customer.getId());

        address.setDefaultAddress(true);

        return mapToResponse(addressRepository.save(address));
    }

    private void clearDefaultAddress(Long customerId) {

        addressRepository
                .findByCustomerIdAndDefaultAddressTrue(customerId)
                .ifPresent(existing -> {
                    existing.setDefaultAddress(false);
                    addressRepository.save(existing);
                });
    }

    private Customer getCustomer(UUID authUserId) {

        return customerRepository.findByAuthUserId(authUserId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Customer profile not found"
                ));
    }

    private CustomerAddress getOwnedAddress(
            Long addressId,
            Long customerId
    ) {

        return addressRepository.findByIdAndCustomerId(
                        addressId,
                        customerId
                )
                .orElseThrow(() -> new EntityNotFoundException(
                        "Address not found"
                ));
    }

    private AddressResponse mapToResponse(CustomerAddress address) {

        return new AddressResponse(
                address.getId(),
                address.getFullName(),
                address.getMobile(),
                address.getAddressLine1(),
                address.getAddressLine2(),
                address.getLandmark(),
                address.getCity(),
                address.getState(),
                address.getPostalCode(),
                address.getCountry(),
                address.getAddressType(),
                address.isDefaultAddress(),
                address.getCreatedAt(),
                address.getUpdatedAt()
        );
    }
}