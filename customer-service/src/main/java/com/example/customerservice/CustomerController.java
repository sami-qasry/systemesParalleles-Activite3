package com.example.customerservice;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/customers")
public class CustomerController {

    private static final Map<Long, Customer> DATA = new HashMap<>();
    static {
        DATA.put(1L, new Customer(1L, "Alice"));
        DATA.put(2L, new Customer(2L, "Bob"));
    }

    @GetMapping
    public Map<Long, Customer> all() {
        return DATA;
    }

    @GetMapping("/{id}")
    public Customer getById(@PathVariable Long id) {
        return DATA.get(id);
    }
}
