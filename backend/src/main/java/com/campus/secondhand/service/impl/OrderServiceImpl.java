package com.campus.secondhand.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.secondhand.dto.OrderCreateRequest;
import com.campus.secondhand.entity.Message;
import com.campus.secondhand.entity.Order;
import com.campus.secondhand.entity.OrderItem;
import com.campus.secondhand.entity.Product;
import com.campus.secondhand.exception.BusinessException;
import com.campus.secondhand.mapper.MessageMapper;
import com.campus.secondhand.mapper.OrderItemMapper;
import com.campus.secondhand.mapper.OrderMapper;
import com.campus.secondhand.mapper.ProductMapper;
import com.campus.secondhand.service.OrderService;
import com.campus.secondhand.util.UserContext;
import com.campus.secondhand.ws.WebSocketManager;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {
    private final ProductMapper productMapper;
    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final MessageMapper messageMapper;
    private final WebSocketManager webSocketManager;
    private final ObjectMapper objectMapper;
    private final StringRedisTemplate stringRedisTemplate;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Order create(OrderCreateRequest request) {
        Long buyerId = UserContext.getUserId();
        Product product = productMapper.selectById(request.getProductId());
        if (product == null) {
            throw new BusinessException("商品不存在");
        }
        if (product.getStatus() == null || product.getStatus() != 1) {
            throw new BusinessException("商品已下架");
        }
        int updated = productMapper.reduceStock(product.getId(), request.getQuantity());
        if (updated == 0) {
            throw new BusinessException("库存不足");
        }

        BigDecimal total = product.getPrice().multiply(BigDecimal.valueOf(request.getQuantity()));
        Order order = new Order();
        order.setOrderNo(generateOrderNo());
        order.setBuyerId(buyerId);
        order.setSellerId(product.getSellerId());
        order.setTotalAmount(total);
        order.setStatus(0);
        order.setCreatedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());
        orderMapper.insert(order);

        OrderItem item = new OrderItem();
        item.setOrderId(order.getId());
        item.setProductId(product.getId());
        item.setProductTitle(product.getTitle());
        item.setPrice(product.getPrice());
        item.setQuantity(request.getQuantity());
        item.setTotalPrice(total);
        orderItemMapper.insert(item);

        Message message = new Message();
        message.setFromUserId(buyerId);
        message.setToUserId(product.getSellerId());
        message.setType("new_order");
        message.setContent("您收到一条新订单！");
        message.setOrderId(order.getId());
        message.setIsRead(0);
        message.setCreatedAt(LocalDateTime.now());
        messageMapper.insert(message);

        push(product.getSellerId(), "new_order", "您收到一条新订单！", order.getId());
        try {
            stringRedisTemplate.opsForValue().increment("stats:order:total");
        } catch (Exception e) {
            log.warn("Redis 统计写入失败（不影响下单）: {}", e.getMessage());
        }
        return order;
    }

    @Override
    public List<Order> buyerList() {
        return orderMapper.selectList(new LambdaQueryWrapper<Order>()
                .eq(Order::getBuyerId, UserContext.getUserId())
                .orderByDesc(Order::getCreatedAt));
    }

    @Override
    public List<Order> sellerList() {
        return orderMapper.selectList(new LambdaQueryWrapper<Order>()
                .eq(Order::getSellerId, UserContext.getUserId())
                .orderByDesc(Order::getCreatedAt));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void ship(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null || !order.getSellerId().equals(UserContext.getUserId())) {
            throw new BusinessException(403, "只能操作自己的订单");
        }
        if (order.getStatus() != 0) {
            throw new BusinessException("订单状态已变更，不能重复发货");
        }
        order.setStatus(1);
        order.setUpdatedAt(LocalDateTime.now());
        orderMapper.updateById(order);

        Message message = new Message();
        message.setFromUserId(order.getSellerId());
        message.setToUserId(order.getBuyerId());
        message.setType("shipped");
        message.setContent("您的订单已发货！");
        message.setOrderId(order.getId());
        message.setIsRead(0);
        message.setCreatedAt(LocalDateTime.now());
        messageMapper.insert(message);

        push(order.getBuyerId(), "shipped", "您的订单已发货！", order.getId());
    }

    private String generateOrderNo() {
        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        int rand = ThreadLocalRandom.current().nextInt(1000, 10000);
        return time + rand;
    }

    private void push(Long toUserId, String type, String msg, Long orderId) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("type", type);
        payload.put("msg", msg);
        payload.put("orderId", orderId);
        payload.put("time", System.currentTimeMillis());
        try {
            webSocketManager.sendToUser(toUserId, objectMapper.writeValueAsString(payload));
        } catch (Exception e) {
            log.error("WebSocket 推送序列化失败", e);
        }
    }
}
