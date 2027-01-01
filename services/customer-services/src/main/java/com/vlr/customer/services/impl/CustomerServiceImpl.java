package com.vlr.customer.services.impl;

import com.vlr.customer.mapper.CustomerMapper;
import com.vlr.customer.model.Customer;
import com.vlr.customer.repository.CustomerRepository;
import com.vlr.customer.services.CustomerService;
import com.vlr.events.UserRegisteredEvent;
import com.vlr.payload.request.UpdateCustomerRequest;
import com.vlr.payload.response.CustomerResponse;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerService {
    private final CustomerRepository customerRepository;



    @Override
    @Transactional
    public Customer createCustomer(UserRegisteredEvent event) {

        // Check whether customer profile already exists
        return customerRepository
                .findByAuthUserId(event.userId())
                .orElseGet(() -> {

                    Customer customer = Customer.builder()
                            .authUserId(event.userId())
                            .firstName(event.firstName())
                            .lastName(event.lastName())
                            .email(event.email())
                            .mobile(event.mobile())
                            .build();

                    return customerRepository.save(customer);
                });
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerResponse getMyProfile(UUID authUserId) {

        Customer customer = getCustomer(authUserId);

        return  CustomerMapper.mapToResponse(customer);
//        return  CustomerMapper (customer);
    }

    @Override
    public CustomerResponse updateMyProfile(
            UUID authUserId,
            UpdateCustomerRequest request
    ) {

        Customer customer = getCustomer(authUserId);

        if (request.firstName() != null) {
            customer.setFirstName(request.firstName().trim());
        }

        if (request.lastName() != null) {
            customer.setLastName(request.lastName().trim());
        }

        if (request.gender() != null) {
            customer.setGender(request.gender());
        }

        if (request.dateOfBirth() != null) {

            if (request.dateOfBirth().isAfter(LocalDate.now())) {
                throw new IllegalArgumentException(
                        "Date of birth cannot be in the future"
                );
            }

            customer.setDateOfBirth(request.dateOfBirth());
        }

        if (request.profileImageUrl() != null) {
            customer.setProfileImageUrl(
                    request.profileImageUrl().trim()
            );
        }

        Customer saved = customerRepository.save(customer);

        return CustomerMapper.mapToResponse(saved);
    }

    @Override
    public void deleteMyCustomerProfile(UUID authUserId) {

        Customer customer = getCustomer(authUserId);

        customerRepository.delete(customer);
    }

    private Customer getCustomer(UUID authUserId) {

        return customerRepository.findByAuthUserId(authUserId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Customer profile not found"
                ));
    }


}
