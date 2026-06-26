package com.shop.service;

import com.shop.dto.CartDTO;
import com.shop.vo.CartVO;
import java.util.List;

public interface CartService {
    List<CartVO> getCartList(Long userId);
    void addToCart(Long userId, CartDTO dto);
    void updateQuantity(Long userId, Long cartId, Integer quantity);
    void removeFromCart(Long userId, Long cartId);
    void clearCart(Long userId);
}
