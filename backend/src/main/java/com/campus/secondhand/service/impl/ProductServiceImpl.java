package com.campus.secondhand.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.secondhand.dto.ProductRequest;
import com.campus.secondhand.entity.Product;
import com.campus.secondhand.exception.BusinessException;
import com.campus.secondhand.mapper.ProductMapper;
import com.campus.secondhand.service.ProductService;
import com.campus.secondhand.util.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {
    private final ProductMapper productMapper;

    @Override
    public Product add(ProductRequest request) {
        Product product = new Product();
        product.setSellerId(UserContext.getUserId());
        product.setTitle(request.getTitle());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setStock(request.getStock());
        product.setCover(request.getCover());
        product.setStatus(request.getStatus() == null ? 1 : request.getStatus());
        product.setCreatedAt(LocalDateTime.now());
        product.setUpdatedAt(LocalDateTime.now());
        productMapper.insert(product);
        return product;
    }

    @Override
    public Product update(ProductRequest request) {
        if (request.getId() == null) {
            throw new BusinessException("商品ID不能为空");
        }
        Product product = productMapper.selectById(request.getId());
        if (product == null || !product.getSellerId().equals(UserContext.getUserId())) {
            throw new BusinessException(403, "只能修改自己的商品");
        }
        product.setTitle(request.getTitle());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setStock(request.getStock());
        if (StringUtils.hasText(request.getCover())) {
            product.setCover(request.getCover());
        }
        if (request.getStatus() != null) {
            product.setStatus(request.getStatus());
        }
        product.setUpdatedAt(LocalDateTime.now());
        productMapper.updateById(product);
        return product;
    }

    @Override
    public void delete(Long id) {
        Product product = productMapper.selectById(id);
        if (product == null || !product.getSellerId().equals(UserContext.getUserId())) {
            throw new BusinessException(403, "只能删除自己的商品");
        }
        productMapper.deleteById(id);
    }

    @Override
    public List<Product> list(String keyword, Integer status) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(Product::getStatus, status);
        } else {
            wrapper.eq(Product::getStatus, 1);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Product::getTitle, keyword);
        }
        wrapper.orderByDesc(Product::getCreatedAt);
        return productMapper.selectList(wrapper);
    }

    @Override
    public Product detail(Long id) {
        Product product = productMapper.selectById(id);
        if (product == null) {
            throw new BusinessException("商品不存在");
        }
        return product;
    }

    @Override
    public List<Product> mine() {
        return productMapper.selectList(new LambdaQueryWrapper<Product>()
                .eq(Product::getSellerId, UserContext.getUserId())
                .orderByDesc(Product::getCreatedAt));
    }
}
