package com.vlr.customer.services;

import com.vlr.customer.model.Customer;
import com.vlr.events.UserRegisteredEvent;

public interface CustomerService {
    Customer createCustomer(UserRegisteredEvent event);
}
