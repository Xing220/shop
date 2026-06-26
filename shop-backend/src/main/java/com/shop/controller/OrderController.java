package com.shop.controller;

import com.shop.common.Result;
import com.shop.dto.CreateOrderDTO;
import com.shop.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @GetMapping("/list")
    public Result<?> list(@AuthenticationPrincipal Long userId,
                          @RequestParam(defaultValue = "1") int current,
                          @RequestParam(defaultValue = "10") int size) {
        return Result.success(orderService.getUserOrders(userId, current, size));
    }

    @GetMapping("/{orderId}")
    public Result<?> detail(@AuthenticationPrincipal Long userId,
                            @PathVariable Long orderId) {
        return Result.success(orderService.getOrderDetail(userId, orderId));
    }

    @PostMapping("/create")
    public Result<?> create(@AuthenticationPrincipal Long userId,
                            @Valid @RequestBody CreateOrderDTO dto) {
        String orderNo = orderService.createOrder(userId, dto);
        return Result.success("下单成功", orderNo);
    }

    @PutMapping("/{orderId}/cancel")
    public Result<?> cancel(@AuthenticationPrincipal Long userId,
                            @PathVariable Long orderId) {
        orderService.cancelOrder(userId, orderId);
        return Result.success("取消成功");
    }

    @PutMapping("/{orderId}/confirm")
    public Result<?> confirm(@AuthenticationPrincipal Long userId,
                             @PathVariable Long orderId) {
        orderService.confirmReceive(userId, orderId);
        return Result.success("确认收货成功");
    }
}
