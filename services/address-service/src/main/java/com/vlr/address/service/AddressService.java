package com.vlr.address.service;

import com.vlr.payload.request.CustomerAddressRequest;
import com.vlr.payload.request.VendorAddressRequest;
import com.vlr.payload.response.CustomerAddressResponse;
import com.vlr.payload.response.VendorAddressResponse;
import java.util.List;
import java.util.UUID;

public interface AddressService {

    // Customer APIs
    CustomerAddressResponse addCustomerAddress(
            UUID customerAuthUserId,
            CustomerAddressRequest request
    );

    List<CustomerAddressResponse> getCustomerAddresses(
            UUID customerAuthUserId
    );

    CustomerAddressResponse getCustomerAddress(
            UUID customerAuthUserId,
            Long addressId
    );

    CustomerAddressResponse updateCustomerAddress(
            UUID customerAuthUserId,
            Long addressId,
            CustomerAddressRequest request
    );

    CustomerAddressResponse setDefaultCustomerAddress(
            UUID customerAuthUserId,
            Long addressId
    );

    void deleteCustomerAddress(
            UUID customerAuthUserId,
            Long addressId
    );

    // Vendor APIs
    VendorAddressResponse addVendorAddress(
            String vendorId,
            VendorAddressRequest request
    );

    VendorAddressResponse getVendorAddress(
            String vendorId
    );

    VendorAddressResponse updateVendorAddress(
            String vendorId,
            VendorAddressRequest request
    );

    void deleteVendorAddress(
            String vendorId
    );
}