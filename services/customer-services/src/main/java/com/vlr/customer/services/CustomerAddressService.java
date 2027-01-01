package com.vlr.customer.services;

import com.vlr.payload.request.AddressRequest;
import com.vlr.payload.response.AddressResponse;

import java.util.List;
import java.util.UUID;

public interface CustomerAddressService {

    List<AddressResponse> getAddresses(UUID authUserId);

    AddressResponse getAddress(UUID authUserId, Long addressId);

    AddressResponse addAddress(
            UUID authUserId,
            AddressRequest request
    );

    AddressResponse updateAddress(
            UUID authUserId,
            Long addressId,
            AddressRequest request
    );

    void deleteAddress(UUID authUserId, Long addressId);

    AddressResponse setDefaultAddress(
            UUID authUserId,
            Long addressId
    );
}