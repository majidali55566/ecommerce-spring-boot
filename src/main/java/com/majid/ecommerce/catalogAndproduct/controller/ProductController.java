package com.majid.ecommerce.catalogAndproduct.controller;


import com.majid.ecommerce.catalogAndproduct.entity.Product;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/products")
public class ProductController {

    @PostMapping
    public void createProduct(){

    }
}
