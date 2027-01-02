package com.vlr.address.controller;

import com.vlr.address.service.AddressService;
import com.vlr.payload.request.CustomerAddressRequest;
import com.vlr.payload.request.VendorAddressRequest;
import com.vlr.payload.response.ApiResponse;
import com.vlr.payload.response.CustomerAddressResponse;
import com.vlr.payload.response.VendorAddressResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class AddressController {

    private final AddressService addressService;

    public AddressController(AddressService addressService) {
        this.addressService = addressService;
    }

    // =========================================================
    // CUSTOMER ADDRESS APIs
    // =========================================================

    @PostMapping("/customer-addresses/me")
    public ResponseEntity<ApiResponse<CustomerAddressResponse>> addCustomerAddress(
            @RequestHeader("X-User-Id") UUID customerAuthUserId,
            @Valid @RequestBody CustomerAddressRequest request
    ) {
        CustomerAddressResponse response =
                addressService.addCustomerAddress(
                        customerAuthUserId,
                        request
                );

        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.success(
                        HttpStatus.CREATED.value(),
                        "Customer address added successfully",
                        "Success",
                        response
                )
        );
    }

    @GetMapping("/customer-addresses/me")
    public ResponseEntity<ApiResponse<List<CustomerAddressResponse>>> getCustomerAddresses(
            @RequestHeader("X-User-Id") UUID customerAuthUserId
    ) {
        List<CustomerAddressResponse> response =
                addressService.getCustomerAddresses(customerAuthUserId);

        return ResponseEntity.ok(
                ApiResponse.success(
                        HttpStatus.OK.value(),
                        "Customer addresses fetched successfully",
                        "Success",
                        response
                )
        );
    }

    @GetMapping("/customer-addresses/{addressId}")
    public ResponseEntity<ApiResponse<CustomerAddressResponse>> getCustomerAddress(
            @RequestHeader("X-User-Id") UUID customerAuthUserId,
            @PathVariable Long addressId
    ) {
        CustomerAddressResponse response =
                addressService.getCustomerAddress(
                        customerAuthUserId,
                        addressId
                );

        return ResponseEntity.ok(
                ApiResponse.success(
                        HttpStatus.OK.value(),
                        "Customer address fetched successfully",
                        "Success",
                        response
                )
        );
    }

    @PatchMapping("/customer-addresses/{addressId}")
    public ResponseEntity<ApiResponse<CustomerAddressResponse>> updateCustomerAddress(
            @RequestHeader("X-User-Id") UUID customerAuthUserId,
            @PathVariable Long addressId,
            @Valid @RequestBody CustomerAddressRequest request
    ) {
        CustomerAddressResponse response =
                addressService.updateCustomerAddress(
                        customerAuthUserId,
                        addressId,
                        request
                );

        return ResponseEntity.ok(
                ApiResponse.success(
                        HttpStatus.OK.value(),
                        "Customer address updated successfully",
                        "Success",
                        response
                )
        );
    }

    @PatchMapping("/customer-addresses/{addressId}/default")
    public ResponseEntity<ApiResponse<CustomerAddressResponse>> setDefaultCustomerAddress(
            @RequestHeader("X-User-Id") UUID customerAuthUserId,
            @PathVariable Long addressId
    ) {
        CustomerAddressResponse response =
                addressService.setDefaultCustomerAddress(
                        customerAuthUserId,
                        addressId
                );

        return ResponseEntity.ok(
                ApiResponse.success(
                        HttpStatus.OK.value(),
                        "Default customer address updated successfully",
                        "Success",
                        response
                )
        );
    }

    @DeleteMapping("/customer-addresses/{addressId}")
    public ResponseEntity<ApiResponse<Void>> deleteCustomerAddress(
            @RequestHeader("X-User-Id") UUID customerAuthUserId,
            @PathVariable Long addressId
    ) {
        addressService.deleteCustomerAddress(
                customerAuthUserId,
                addressId
        );

        return ResponseEntity.ok(
                ApiResponse.<Void>success(
                        HttpStatus.OK.value(),
                        "Customer address deleted successfully",
                        "Success",
                        null
                )
        );
    }

    // =========================================================
    // VENDOR ADDRESS APIs
    // =========================================================

    @PostMapping("/vendor-addresses/me")
    public ResponseEntity<ApiResponse<VendorAddressResponse>> addVendorAddress(
            @Valid @RequestBody VendorAddressRequest request
    ) {
        VendorAddressResponse response =
                addressService.addVendorAddress( request);

        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.success(
                        HttpStatus.CREATED.value(),
                        "Vendor address added successfully",
                        "Success",
                        response
                )
        );
    }

    @GetMapping("/vendor-addresses/{vendorId}")
    public ResponseEntity<ApiResponse<VendorAddressResponse>> getVendorAddress(
            @PathVariable("vendorId") String vendorId
    ) {
        VendorAddressResponse response =
                addressService.getVendorAddress(vendorId);

        return ResponseEntity.ok(
                ApiResponse.success(
                        HttpStatus.OK.value(),
                        "Vendor address fetched successfully",
                        "Success",
                        response
                )
        );
    }

    @PutMapping("/vendor-addresses/me")
    public ResponseEntity<ApiResponse<VendorAddressResponse>> updateVendorAddress(

            @Valid @RequestBody VendorAddressRequest request
    ) {
        VendorAddressResponse response =
                addressService.updateVendorAddress(

                        request
                );

        return ResponseEntity.ok(
                ApiResponse.success(
                        HttpStatus.OK.value(),
                        "Vendor address updated successfully",
                        "Success",
                        response
                )
        );
    }

    @DeleteMapping("/vendor-addresses/{vendorId}")
    public ResponseEntity<ApiResponse<Void>> deleteVendorAddress(
            @PathVariable("vendorId")  String vendorId
    ) {
        addressService.deleteVendorAddress(vendorId);

        return ResponseEntity.ok(
                ApiResponse.<Void>success(
                        HttpStatus.OK.value(),
                        "Vendor address deleted successfully",
                        "Success",
                        null
                )
        );
    }
}