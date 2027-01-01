package com.vlr.address.service.impl;

import com.vlr.address.mapper.AddressMapper;
import com.vlr.address.model.Address;
import com.vlr.address.repository.AddressRepository;
import com.vlr.address.service.AddressService;
import com.vlr.enums.AddressOwnerType;
import com.vlr.payload.request.CustomerAddressRequest;
import com.vlr.payload.request.VendorAddressRequest;
import com.vlr.payload.response.CustomerAddressResponse;
import com.vlr.payload.response.VendorAddressResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
public class AddressServiceImpl implements AddressService {

    private final AddressRepository repository;
    private final AddressMapper mapper;

    public AddressServiceImpl(
            AddressRepository repository,
            AddressMapper mapper
    ) {
        this.repository = repository;
        this.mapper = mapper;
    }

    // =========================================================
    // CUSTOMER ADDRESS APIs
    // =========================================================

    @Override
    @Transactional
    public CustomerAddressResponse addCustomerAddress(
            UUID customerAuthUserId,
            CustomerAddressRequest request
    ) {
        validateCustomerOwnerType(request.ownerType());

        String ownerId = customerAuthUserId.toString();

        List<Address> existingAddresses =
                getOwnedCustomerAddresses(ownerId);

        boolean makeDefault =
                Boolean.TRUE.equals(request.defaultAddress())
                        || existingAddresses.isEmpty();

        if (makeDefault) {
            clearCustomerDefaultAddresses(ownerId);
        }

        Address address = mapper.toCustomerEntity(request, ownerId);

        address.setDefaultAddress(makeDefault);

        Address savedAddress = repository.save(address);

        return mapper.toCustomerResponse(savedAddress);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CustomerAddressResponse> getCustomerAddresses(
            UUID customerAuthUserId
    ) {
        String ownerId = customerAuthUserId.toString();

        return getOwnedCustomerAddresses(ownerId)
                .stream()
                .map(mapper::toCustomerResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerAddressResponse getCustomerAddress(
            UUID customerAuthUserId,
            Long addressId
    ) {
        Address address = findCustomerAddress(
                customerAuthUserId.toString(),
                addressId
        );

        return mapper.toCustomerResponse(address);
    }

    @Override
    @Transactional
    public CustomerAddressResponse updateCustomerAddress(
            UUID customerAuthUserId,
            Long addressId,
            CustomerAddressRequest request
    ) {
        Address address = findCustomerAddress(
                customerAuthUserId.toString(),
                addressId
        );

        mapper.updateCustomerEntity(address, request);

        Address updatedAddress = repository.save(address);

        return mapper.toCustomerResponse(updatedAddress);
    }

    @Override
    @Transactional
    public CustomerAddressResponse setDefaultCustomerAddress(
            UUID customerAuthUserId,
            Long addressId
    ) {
        String ownerId = customerAuthUserId.toString();

        Address selectedAddress = findCustomerAddress(
                ownerId,
                addressId
        );

        clearCustomerDefaultAddresses(ownerId);

        selectedAddress.setDefaultAddress(true);

        Address savedAddress = repository.save(selectedAddress);

        return mapper.toCustomerResponse(savedAddress);
    }

    @Override
    @Transactional
    public void deleteCustomerAddress(
            UUID customerAuthUserId,
            Long addressId
    ) {
        String ownerId = customerAuthUserId.toString();

        Address address = findCustomerAddress(ownerId, addressId);

        boolean wasDefault = address.isDefaultAddress();

        repository.delete(address);
        repository.flush();

        // Choose another address as default if needed.
        if (wasDefault) {
            List<Address> remainingAddresses =
                    getOwnedCustomerAddresses(ownerId);

            if (!remainingAddresses.isEmpty()) {
                Address nextDefault = remainingAddresses.get(0);
                nextDefault.setDefaultAddress(true);
                repository.save(nextDefault);
            }
        }
    }

    // =========================================================
    // VENDOR ADDRESS APIs
    // =========================================================

    @Override
    @Transactional
    public VendorAddressResponse addVendorAddress(
            String vendorId,
            VendorAddressRequest request
    ) {
        validateVendorOwnerType(request.ownerType());

        if (repository.existsByOwnerId(vendorId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Vendor address already exists. Update the existing address."
            );
        }

        Address address = mapper.toVendorEntity(request, vendorId);

        Address savedAddress = repository.save(address);

        return mapper.toVendorResponse(savedAddress);
    }

    @Override
    @Transactional(readOnly = true)
    public VendorAddressResponse getVendorAddress(String vendorId) {
        Address address = findVendorAddress(vendorId);

        return mapper.toVendorResponse(address);
    }

    @Override
    @Transactional
    public VendorAddressResponse updateVendorAddress(
            String vendorId,
            VendorAddressRequest request
    ) {
        validateVendorOwnerType(request.ownerType());

        Address address = findVendorAddress(vendorId);

        mapper.updateVendorEntity(address, request);

        Address updatedAddress = repository.save(address);

        return mapper.toVendorResponse(updatedAddress);
    }

    @Override
    @Transactional
    public void deleteVendorAddress(String vendorId) {
        Address address = findVendorAddress(vendorId);

        repository.delete(address);
    }

    // =========================================================
    // COMMON PRIVATE METHODS
    // =========================================================

    private List<Address> getOwnedCustomerAddresses(String ownerId) {

        return repository
                .findAllByOwnerIdOrderByDefaultAddressDescCreatedAtDesc(
                        ownerId
                )
                .stream()
                .filter(address -> isCustomerOwnerType(address.getOwnerType()))
                .toList();
    }

    private Address findCustomerAddress(
            String ownerId,
            Long addressId
    ) {
        Address address = repository
                .findByIdAndOwnerId(addressId, ownerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Customer address not found"
                ));

        if (!isCustomerOwnerType(address.getOwnerType())) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Customer address not found"
            );
        }

        return address;
    }

    private Address findVendorAddress(String vendorId) {
        Address address = repository
                .findByOwnerId(vendorId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Vendor address not found"
                ));

        if (address.getOwnerType()
                != AddressOwnerType.VENDOR_BUSINESS_BRANCH) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Vendor address not found"
            );
        }

        return address;
    }

    private void clearCustomerDefaultAddresses(String ownerId) {

        List<Address> addresses = getOwnedCustomerAddresses(ownerId);

        addresses.forEach(address -> address.setDefaultAddress(false));

        repository.saveAll(addresses);
    }

    private boolean isCustomerOwnerType(AddressOwnerType ownerType) {
        return ownerType == AddressOwnerType.CUSTOMER_HOME
                || ownerType == AddressOwnerType.CUSTOMER_OFFICE;
    }

    private void validateCustomerOwnerType(AddressOwnerType ownerType) {
        if (!isCustomerOwnerType(ownerType)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Customer address type must be CUSTOMER_HOME or CUSTOMER_OFFICE"
            );
        }
    }

    private void validateVendorOwnerType(AddressOwnerType ownerType) {
        if (ownerType != AddressOwnerType.VENDOR_BUSINESS_BRANCH) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Vendor address type must be VENDOR_BUSINESS_BRANCH"
            );
        }
    }
}