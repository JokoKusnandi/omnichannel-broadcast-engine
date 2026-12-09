package com.omnichannel.broadcast.service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.omnichannel.broadcast.entity.Customer;
import com.omnichannel.broadcast.repository.CustomerRepository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class CustomerService {

    @Inject
    private CustomerRepository customerRepository;

     public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    public List<Customer> getActiveCustomers() {
        return customerRepository.findActiveCustomers();
    }

    public Optional<Customer> getCustomerById(UUID id) {
        return customerRepository.findById(id);
    }

    public long countCustomers() {
        return customerRepository.count();
    }

    @Transactional
    public Customer createCustomer(Customer customer) {
        if (customer == null) {
            throw new IllegalArgumentException(
                "Customer cannot be null"
            );
        }

        if (customer.getName() == null ||
            customer.getName().isBlank()) {
            throw new IllegalArgumentException(
                "Customer name is required"
            );
        }

        if (customer.getPhoneNumber() == null ||
            customer.getPhoneNumber().isBlank()) {
            throw new IllegalArgumentException(
                "Customer phone number is required"
            );
        }

        return customerRepository.save(customer);
    }
}
