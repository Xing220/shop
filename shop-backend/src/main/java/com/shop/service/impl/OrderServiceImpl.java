package com.shop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shop.dto.CreateOrderDTO;
import com.shop.entity.*;
import com.shop.mapper.*;
import com.shop.service.OrderService;
import com.shop.vo.OrderVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final CartMapper cartMapper;
    private final ProductMapper productMapper;
    private final AddressMapper addressMapper;

    private static final Map<Integer, String> STATUS_MAP = Map.of(
        0, "待付款", 1, "待发货", 2, "待收货", 3, "已完成", 4, "已取消"
    );

    @Override
    public IPage<OrderVO> getUserOrders(Long userId, int current, int size) {
        IPage<Order> page = orderMapper.selectPage(
            new Page<>(current, size),
            new LambdaQueryWrapper<Order>()
                .eq(Order::getUserId, userId)
                .orderByDesc(Order::getCreatedTime));
        return page.convert(this::toVO);
    }

    @Override
    public OrderVO getOrderDetail(Long userId, Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new RuntimeException("订单不存在");
        }
        return toVO(order);
    }

    @Override
    @Transactional
    public String createOrder(Long userId, CreateOrderDTO dto) {
        Address address = addressMapper.selectById(dto.getAddressId());
        if (address == null || !address.getUserId().equals(userId)) {
            throw new RuntimeException("地址不存在");
        }

        List<Cart> carts;
        if (dto.getCartIds() != null && !dto.getCartIds().isEmpty()) {
            carts = cartMapper.selectBatchIds(dto.getCartIds());
        } else {
            carts = cartMapper.selectList(
                new LambdaQueryWrapper<Cart>().eq(Cart::getUserId, userId));
        }
        if (carts.isEmpty()) throw new RuntimeException("购物车为空");

        BigDecimal total = BigDecimal.ZERO;
        List<OrderItem> items = new ArrayList<>();

        for (Cart cart : carts) {
            Product product = productMapper.selectById(cart.getProductId());
            if (product == null || product.getStatus() == 0) {
                throw new RuntimeException("商品【" + (product == null ? cart.getProductId() : product.getName()) + "】已下架");
            }
            if (product.getStock() < cart.getQuantity()) {
                throw new RuntimeException("商品【" + product.getName() + "】库存不足");
            }
            // 扣减库存
            product.setStock(product.getStock() - cart.getQuantity());
            product.setSales(product.getSales() + cart.getQuantity());
            productMapper.updateById(product);

            BigDecimal subtotal = product.getPrice().multiply(BigDecimal.valueOf(cart.getQuantity()));
            total = total.add(subtotal);

            OrderItem item = new OrderItem();
            item.setProductId(product.getId());
            item.setProductName(product.getName());
            item.setProductImage(product.getImage());
            item.setPrice(product.getPrice());
            item.setQuantity(cart.getQuantity());
            items.add(item);
        }

        String orderNo = "ORD" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
            + String.format("%04d", new Random().nextInt(10000));

        Order order = new Order();
        order.setOrderNo(orderNo);
        order.setUserId(userId);
        order.setTotalAmount(total);
        // 模拟支付：下单即自动支付，状态设为"待发货"
        order.setStatus(1);
        order.setReceiver(address.getReceiver());
        order.setPhone(address.getPhone());
        order.setAddress(address.getProvince() + address.getCity() + address.getDistrict() + address.getDetail());
        order.setRemark(dto.getRemark());
        order.setPayTime(LocalDateTime.now());
        orderMapper.insert(order);

        for (OrderItem item : items) {
            item.setOrderId(order.getId());
            orderItemMapper.insert(item);
        }

        // 清除已下单的购物车项
        List<Long> cartIds = carts.stream().map(Cart::getId).collect(Collectors.toList());
        cartMapper.deleteBatchIds(cartIds);

        return orderNo;
    }

    @Override
    public void cancelOrder(Long userId, Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null || !order.getUserId().equals(userId)) throw new RuntimeException("订单不存在");
        if (order.getStatus() != 0) throw new RuntimeException("只有待付款订单可以取消");
        order.setStatus(4);
        orderMapper.updateById(order);
    }

    @Override
    public void confirmReceive(Long userId, Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null || !order.getUserId().equals(userId)) throw new RuntimeException("订单不存在");
        if (order.getStatus() != 2) throw new RuntimeException("订单状态不允许确认收货");
        order.setStatus(3);
        orderMapper.updateById(order);
    }

    @Override
    public IPage<OrderVO> getAllOrders(int current, int size, Integer status) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<Order>()
            .orderByDesc(Order::getCreatedTime);
        if (status != null) wrapper.eq(Order::getStatus, status);
        return orderMapper.selectPage(new Page<>(current, size), wrapper).convert(this::toVO);
    }

    @Override
    public void shipOrder(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) throw new RuntimeException("订单不存在");
        if (order.getStatus() != 1) throw new RuntimeException("订单状态不允许发货");
        order.setStatus(2);
        orderMapper.updateById(order);
    }

    private OrderVO toVO(Order order) {
        OrderVO vo = new OrderVO();
        BeanUtils.copyProperties(order, vo);
        vo.setStatusText(STATUS_MAP.getOrDefault(order.getStatus(), "未知"));
        List<OrderItem> items = orderItemMapper.selectList(
            new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, order.getId()));
        vo.setItems(items);
        return vo;
    }
}
