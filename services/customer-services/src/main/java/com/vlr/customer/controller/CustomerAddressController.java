package com.vlr.customer.controller;

import com.vlr.customer.services.CustomerAddressService;
import com.vlr.payload.request.CustomAddressRequest;
import com.vlr.payload.response.AddressResponse;
import com.vlr.payload.response.ApiResponse;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/customers/me/addresses")
@RequiredArgsConstructor
public class CustomerAddressController {

    private final CustomerAddressService addressService;

    // GET ALL ADDRESSES
    @GetMapping
    public ResponseEntity<ApiResponse<List<AddressResponse>>> getAddresses(
            @RequestHeader("X-User-Id") UUID authUserId
    ) {

        List<AddressResponse> response =
                addressService.getAddresses(authUserId);

        ApiResponse<List<AddressResponse>> apiResponse =
                ApiResponse.success(
                        HttpStatus.OK.value(),
                        "Addresses retrieved successfully",
                        "Customer addresses",
                        response
                );

        return ResponseEntity.ok(apiResponse);
    }

    // GET ADDRESS BY ID
    @GetMapping("/{addressId}")
    public ResponseEntity<ApiResponse<AddressResponse>> getAddress(
            @RequestHeader("X-User-Id") UUID authUserId,
            @PathVariable Long addressId
    ) {

        AddressResponse response =
                addressService.getAddress(authUserId, addressId);

        ApiResponse<AddressResponse> apiResponse =
                ApiResponse.success(
                        HttpStatus.OK.value(),
                        "Address retrieved successfully",
                        "Address details",
                        response
                );

        return ResponseEntity.ok(apiResponse);
    }

    // ADD ADDRESS
    @PostMapping
    public ResponseEntity<ApiResponse<AddressResponse>> addAddress(
            @RequestHeader("X-User-Id") UUID authUserId,
            @Valid @RequestBody CustomAddressRequest request
    ) {

        AddressResponse response =
                addressService.addAddress(authUserId, request);

        ApiResponse<AddressResponse> apiResponse =
                ApiResponse.success(
                        HttpStatus.CREATED.value(),
                        "Address added successfully",
                        "Address added",
                        response
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(apiResponse);
    }

    // UPDATE ADDRESS
    @PatchMapping("/{addressId}")
    public ResponseEntity<ApiResponse<AddressResponse>> updateAddress(
            @RequestHeader("X-User-Id") UUID authUserId,
            @PathVariable Long addressId,
            @Valid @RequestBody CustomAddressRequest request
    ) {

        AddressResponse response =
                addressService.updateAddress(
                        authUserId,
                        addressId,
                        request
                );

        ApiResponse<AddressResponse> apiResponse =
                ApiResponse.success(
                        HttpStatus.OK.value(),
                        "Address updated successfully",
                        "Address updated",
                        response
                );

        return ResponseEntity.ok(apiResponse);
    }

    // DELETE ADDRESS
    @DeleteMapping("/{addressId}")
    public ResponseEntity<ApiResponse<Void>> deleteAddress(
            @RequestHeader("X-User-Id") UUID authUserId,
            @PathVariable Long addressId
    ) {

        addressService.deleteAddress(authUserId, addressId);

        ApiResponse<Void> apiResponse =
                ApiResponse.success(
                        HttpStatus.OK.value(),
                        "Address deleted successfully",
                        "Address deleted",
                        null
                );

        return ResponseEntity.ok(apiResponse);
    }

    // SET DEFAULT ADDRESS
    @PatchMapping("/{addressId}/default")
    public ResponseEntity<ApiResponse<AddressResponse>> setDefaultAddress(
            @RequestHeader("X-User-Id") UUID authUserId,
            @PathVariable Long addressId
    ) {

        AddressResponse response =
                addressService.setDefaultAddress(
                        authUserId,
                        addressId
                );

        ApiResponse<AddressResponse> apiResponse =
                ApiResponse.success(
                        HttpStatus.OK.value(),
                        "Default address updated successfully",
                        "Default address updated",
                        response
                );

        return ResponseEntity.ok(apiResponse);
    }
}