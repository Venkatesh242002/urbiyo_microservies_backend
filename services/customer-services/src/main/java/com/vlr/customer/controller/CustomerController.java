package com.vlr.customer.controller;

import com.vlr.customer.services.CustomerService;
import com.vlr.payload.request.UpdateCustomerRequest;
import com.vlr.payload.response.ApiResponse;
import com.vlr.payload.response.CustomerResponse;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;

    // GET MY PROFILE
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<CustomerResponse>> getMyProfile(
            @RequestHeader("X-User-Id") UUID authUserId
    ) {

        CustomerResponse response =
                customerService.getMyProfile(authUserId);

        ApiResponse<CustomerResponse> apiResponse =
                ApiResponse.success(
                        HttpStatus.OK.value(),
                        "Customer profile retrieved successfully",
                        "Customer profile",
                        response
                );

        return ResponseEntity.ok(apiResponse);
    }

    // UPDATE MY PROFILE
    @PatchMapping("/me")
    public ResponseEntity<ApiResponse<CustomerResponse>> updateMyProfile(
            @RequestHeader("X-User-Id") UUID authUserId,
            @Valid @RequestBody UpdateCustomerRequest request
    ) {

        CustomerResponse response =
                customerService.updateMyProfile(authUserId, request);

        ApiResponse<CustomerResponse> apiResponse =
                ApiResponse.success(
                        HttpStatus.OK.value(),
                        "Customer profile updated successfully",
                        "Profile updated",
                        response
                );

        return ResponseEntity.ok(apiResponse);
    }

    // DELETE MY PROFILE
    @DeleteMapping("/me")
    public ResponseEntity<ApiResponse<Void>> deleteMyProfile(
            @RequestHeader("X-User-Id") UUID authUserId
    ) {

        customerService.deleteMyCustomerProfile(authUserId);

        ApiResponse<Void> apiResponse =
                ApiResponse.success(
                        HttpStatus.OK.value(),
                        "Customer profile deleted successfully",
                        "Profile deleted",
                        null
                );

        return ResponseEntity.ok(apiResponse);
    }
}