package com.vlr.customer.mapper;

import com.vlr.customer.model.Customer;
import com.vlr.payload.response.CustomerResponse;

public class CustomerMapper {
   static public CustomerResponse mapToResponse(Customer customer) {

        return new CustomerResponse(
                customer.getId(),
                customer.getAuthUserId(),
                customer.getFirstName(),
                customer.getLastName(),
                customer.getEmail(),
                customer.getMobile(),
                customer.getGender(),
                customer.getDateOfBirth(),
                customer.getProfileImageUrl(),
                customer.getKycStatus(),
                customer.getCreatedAt(),
                customer.getUpdatedAt()
        );
    }
}
