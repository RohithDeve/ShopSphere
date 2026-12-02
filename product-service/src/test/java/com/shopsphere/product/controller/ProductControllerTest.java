
package com.shopsphere.product.controller;

import com.shopsphere.product.dto.ProductPageResponse;
import com.shopsphere.product.dto.ProductResponse;
import com.shopsphere.product.service.ProductService;

import org.junit.jupiter.api.Test;

//import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

//@WebMvcTest(ProductController.class)
class ProductControllerTest {

    //@Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductService productService;

    @Test
    void getAllProducts_shouldReturnProducts() throws Exception {

        ProductResponse product = new ProductResponse(
                1L,
                "Gaming Laptop",
                new BigDecimal("85000.00"),
                "Electronics",
                true
        );

        ProductPageResponse response = new ProductPageResponse(
                List.of(product),
                0,
                10,
                1,
                1,
                true,
                true
        );

        when(productService.getAllProducts(
                0, 10, "name", "asc", null
        )).thenReturn(response);

        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].name")
                        .value("Gaming Laptop"))
                .andExpect(jsonPath("$.content[0].category")
                        .value("Electronics"))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.totalPages").value(1));
    }
}
