package com.example.billingservice;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/bills")
public class BillingController {

    private final CustomerClient customerClient;
    private final ProductClient productClient;

    public BillingController(CustomerClient customerClient, ProductClient productClient) {
        this.customerClient = customerClient;
        this.productClient = productClient;
    }

    @GetMapping("/create/{customerId}/{productId}")
    public Map<String, Object> createBill(@PathVariable Long customerId, @PathVariable Long productId) {
        Customer c = customerClient.getCustomer(customerId);
        Product p = productClient.getProduct(productId);
        Map<String, Object> bill = new HashMap<>();
        bill.put("customer", c);
        bill.put("product", p);
        bill.put("total", p != null ? p.getPrice() : 0);
        return bill;
    }
}
