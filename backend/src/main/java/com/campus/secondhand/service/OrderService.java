package com.campus.secondhand.service;

import com.campus.secondhand.dto.OrderCreateRequest;
import com.campus.secondhand.entity.Order;

import java.util.List;

public interface OrderService {
    Order create(OrderCreateRequest request);
    List<Order> buyerList();
    List<Order> sellerList();
    void ship(Long orderId);
    void confirm(Long orderId);
}