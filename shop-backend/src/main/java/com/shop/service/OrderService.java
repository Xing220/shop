package com.shop.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shop.dto.CreateOrderDTO;
import com.shop.vo.OrderVO;

public interface OrderService {
    IPage<OrderVO> getUserOrders(Long userId, int current, int size);
    OrderVO getOrderDetail(Long userId, Long orderId);
    String createOrder(Long userId, CreateOrderDTO dto);
    void cancelOrder(Long userId, Long orderId);
    void confirmReceive(Long userId, Long orderId);
    // 管理员操作
    IPage<OrderVO> getAllOrders(int current, int size, Integer status);
    void shipOrder(Long orderId);
}
