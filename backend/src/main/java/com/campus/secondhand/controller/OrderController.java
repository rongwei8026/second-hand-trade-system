package com.campus.secondhand.controller;

import com.campus.secondhand.annotation.RequireRole;
import com.campus.secondhand.common.Result;
import com.campus.secondhand.dto.OrderCreateRequest;
import com.campus.secondhand.entity.Order;
import com.campus.secondhand.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/order")
@RequiredArgsConstructor
public class OrderController {
    private final OrderService orderService;

    @PostMapping("/create")
    @RequireRole("buyer")
    public Result<Order> create(@Valid @RequestBody OrderCreateRequest request) {
        return Result.success(orderService.create(request));
    }

    @GetMapping("/buyer/list")
    @RequireRole("buyer")
    public Result<List<Order>> buyerList() {
        return Result.success(orderService.buyerList());
    }

    @GetMapping("/seller/list")
    @RequireRole("seller")
    public Result<List<Order>> sellerList() {
        return Result.success(orderService.sellerList());
    }

    @PutMapping("/ship/{orderId}")
    @RequireRole("seller")
    public Result<Void> ship(@PathVariable Long orderId) {
        orderService.ship(orderId);
        return Result.success();
    }

    @PutMapping("/confirm/{orderId}")
    @RequireRole("buyer")
    public Result<Void> confirm(@PathVariable Long orderId) {
        orderService.confirm(orderId);
        return Result.success();
    }
}