package com.switchwon.api.order.controller;

import com.switchwon.api.global.response.ApiResponse;
import com.switchwon.api.order.dto.OrderCreateRequest;
import com.switchwon.api.order.dto.OrderListResponse;
import com.switchwon.api.order.dto.OrderResponse;
import com.switchwon.core.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/order")
public class OrderController {
    private final OrderService orderService;

    @PostMapping
    public ApiResponse<OrderResponse> createOrder(@Valid @RequestBody OrderCreateRequest request) {
        return ApiResponse.ok(OrderResponse.from(orderService.create(request.toCommand())));
    }

    @GetMapping("/list")
    public ApiResponse<OrderListResponse> getOrders() {
        return ApiResponse.ok(new OrderListResponse(
                orderService.getOrders().stream()
                        .map(OrderResponse::from)
                        .toList()
        ));
    }
}
