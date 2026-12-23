package com.campus.secondhand.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 单 Jar 部署时的页面入口转发。
 *
 * 两个前端打包后的文件会放到 classpath:/static/buyer/ 和 classpath:/static/seller/，
 * 前端使用 history 路由，刷新 /buyer/orders、/seller/products 这类地址时，
 * 需要由后端把请求转发回对应的 index.html，再由 Vue Router 接管页面渲染。
 */
@Controller
public class PageController {

    @GetMapping("/")
    public String root() {
        return "redirect:/buyer/";
    }

    @GetMapping({"/buyer", "/buyer/"})
    public String buyerEntry(HttpServletRequest request) {
        if ("/buyer".equals(request.getRequestURI())) {
            return "redirect:/buyer/";
        }
        return "forward:/buyer/index.html";
    }

    @GetMapping({"/buyer/login", "/buyer/orders"})
    public String buyerRoutes() {
        return "forward:/buyer/index.html";
    }

    @GetMapping("/buyer/product/{id}")
    public String buyerProductDetail() {
        return "forward:/buyer/index.html";
    }

    @GetMapping({"/seller", "/seller/"})
    public String sellerEntry(HttpServletRequest request) {
        if ("/seller".equals(request.getRequestURI())) {
            return "redirect:/seller/";
        }
        return "forward:/seller/index.html";
    }

    @GetMapping({"/seller/login", "/seller/products", "/seller/orders"})
    public String sellerRoutes() {
        return "forward:/seller/index.html";
    }
}