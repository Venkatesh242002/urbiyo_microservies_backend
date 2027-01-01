package com.vlr.customer.services;

import com.vlr.customer.model.Customer;
import com.vlr.events.UserRegisteredEvent;
import com.vlr.payload.request.UpdateCustomerRequest;
import com.vlr.payload.response.CustomerResponse;

import java.util.UUID;

public interface CustomerService {
    Customer createCustomer(UserRegisteredEvent event);
    CustomerResponse getMyProfile(UUID authUserId);
    void deleteMyCustomerProfile(UUID authUserId);
    CustomerResponse updateMyProfile(
            UUID authUserId,
            UpdateCustomerRequest request
    );

}
