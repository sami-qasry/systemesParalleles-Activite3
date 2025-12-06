package com.example.billingservice;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(BillingController.class)
public class BillingControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockBean
    private CustomerClient customerClient;

    @MockBean
    private ProductClient productClient;

    @Test
    public void createBill_happyPath() throws Exception {
        Customer c = new Customer(); c.setId(1L); c.setName("Alice");
        Product p = new Product(); p.setId(2L); p.setName("Pen"); p.setPrice(1.5);

        Mockito.when(customerClient.getCustomer(1L)).thenReturn(c);
        Mockito.when(productClient.getProduct(2L)).thenReturn(p);

        mvc.perform(get("/bills/create/1/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customer.name").value("Alice"))
                .andExpect(jsonPath("$.product.name").value("Pen"))
                .andExpect(jsonPath("$.total").value(1.5));
    }
}
