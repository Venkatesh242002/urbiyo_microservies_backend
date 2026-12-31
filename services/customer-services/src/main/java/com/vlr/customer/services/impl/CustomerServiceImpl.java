package com.vlr.customer.services.impl;

import com.vlr.customer.model.Customer;
import com.vlr.customer.repository.CustomerRepository;
import com.vlr.customer.services.CustomerService;
import com.vlr.events.UserRegisteredEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
}
