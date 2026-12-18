package com.campus.secondhand.service;

import com.campus.secondhand.dto.ProductRequest;
import com.campus.secondhand.entity.Product;

import java.util.List;

public interface ProductService {
    Product add(ProductRequest request);
    Product update(ProductRequest request);
    void delete(Long id);
    List<Product> list(String keyword, Integer status);
    Product detail(Long id);
    List<Product> mine();
}
