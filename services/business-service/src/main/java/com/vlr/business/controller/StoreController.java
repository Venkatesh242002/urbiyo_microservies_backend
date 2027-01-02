package com.vlr.business.controller;

import com.vlr.business.service.StoreService;
import com.vlr.payload.request.StoreOnboardingRequest;
import com.vlr.payload.response.ApiResponse;
import com.vlr.payload.response.StoreResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/business/stores")
public class StoreController {

    private final StoreService storeService;

    public StoreController(StoreService storeService) {
        this.storeService = storeService;
    }

    // =====================================================
    // ONBOARD STORE
    // =====================================================

    @PostMapping("/onboard")
    public ResponseEntity<ApiResponse<StoreResponse>> onboardStore(
            @RequestHeader("X-User-Id") UUID ownerId,
            @Valid @RequestBody StoreOnboardingRequest request
    ) {

        StoreResponse response =
                storeService.onboardStore(ownerId, request);

        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.success(
                        HttpStatus.CREATED.value(),
                        "Store onboarded successfully",
                        "Success",
                        response
                )
        );
    }

    // =====================================================
    // GET MY STORE
    // =====================================================

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<StoreResponse>> getMyStore(
            @RequestHeader("X-User-Id") UUID ownerId
    ) {

        StoreResponse response =
                storeService.getMyStore(ownerId);

        return ResponseEntity.ok(
                ApiResponse.success(
                        HttpStatus.OK.value(),
                        "Store fetched successfully",
                        "Success",
                        response
                )
        );
    }

    // =====================================================
    // UPDATE MY STORE
    // =====================================================

    @PutMapping("/me")
    public ResponseEntity<ApiResponse<StoreResponse>> updateMyStore(
            @RequestHeader("X-User-Id") UUID ownerId,
            @Valid @RequestBody StoreOnboardingRequest request
    ) {

        StoreResponse response =
                storeService.updateMyStore(ownerId, request);

        return ResponseEntity.ok(
                ApiResponse.success(
                        HttpStatus.OK.value(),
                        "Store updated successfully",
                        "Success",
                        response
                )
        );
    }
}