package com.nocompany.foodordering.service;

import com.nocompany.foodordering.model.Customer;
import com.nocompany.foodordering.repository.CustomerRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthService {
    private final CustomerRepository customers;
    private final PasswordEncoder passwordEncoder;

    public AuthService(CustomerRepository customers, PasswordEncoder passwordEncoder) {
        this.customers = customers;
        this.passwordEncoder = passwordEncoder;
    }

    public Customer register(String username, String rawPassword, String fullName, String email) {
        Optional<Customer> existing = customers.findByUsername(username);
        if (existing.isPresent()) throw new IllegalArgumentException("username_taken");
        Customer c = new Customer();
        c.username = username;
        c.password = passwordEncoder.encode(rawPassword);
        c.fullName = fullName;
        c.email = email;
        return customers.save(c);
    }

    public Customer login(String username, String rawPassword) {
        Customer c = customers.findByUsername(username).orElseThrow(() -> new IllegalArgumentException("invalid_credentials"));
        if (!passwordEncoder.matches(rawPassword, c.password)) throw new IllegalArgumentException("invalid_credentials");
        return c;
    }
}
