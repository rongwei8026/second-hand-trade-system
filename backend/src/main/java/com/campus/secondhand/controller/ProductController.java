package com.campus.secondhand.controller;

import com.campus.secondhand.annotation.RequireRole;
import com.campus.secondhand.common.Result;
import com.campus.secondhand.dto.ProductRequest;
import com.campus.secondhand.entity.Product;
import com.campus.secondhand.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/product")
@RequiredArgsConstructor
public class ProductController {
    private final ProductService productService;

    @PostMapping("/add")
    @RequireRole("seller")
    public Result<Product> add(@Valid @RequestBody ProductRequest request) {
        return Result.success(productService.add(request));
    }

    @PutMapping("/update")
    @RequireRole("seller")
    public Result<Product> update(@Valid @RequestBody ProductRequest request) {
        return Result.success(productService.update(request));
    }

    @DeleteMapping("/delete/{id}")
    @RequireRole("seller")
    public Result<Void> delete(@PathVariable Long id) {
        productService.delete(id);
        return Result.success();
    }

    @GetMapping("/list")
    public Result<List<Product>> list(@RequestParam(required = false) String keyword,
                                      @RequestParam(required = false) Integer status) {
        return Result.success(productService.list(keyword, status));
    }

    @GetMapping("/detail/{id}")
    public Result<Product> detail(@PathVariable Long id) {
        return Result.success(productService.detail(id));
    }

    @GetMapping("/mine")
    @RequireRole("seller")
    public Result<List<Product>> mine() {
        return Result.success(productService.mine());
    }
}
