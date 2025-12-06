package com.example.inventoryservice;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/products")
public class ProductController {

    private static final Map<Long, Product> DATA = new HashMap<>();
    static {
        DATA.put(1L, new Product(1L, "Pen", 1.5));
        DATA.put(2L, new Product(2L, "Notebook", 3.0));
    }

    @GetMapping
    public Map<Long, Product> all() { return DATA; }

    @GetMapping("/{id}")
    public Product getById(@PathVariable Long id) { return DATA.get(id); }
}
