package com.shop.controller;

import com.shop.common.Result;
import com.shop.dto.CartDTO;
import com.shop.service.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @GetMapping("/list")
    public Result<?> list(@AuthenticationPrincipal Long userId) {
        return Result.success(cartService.getCartList(userId));
    }

    @PostMapping("/add")
    public Result<?> add(@AuthenticationPrincipal Long userId,
                         @Valid @RequestBody CartDTO dto) {
        cartService.addToCart(userId, dto);
        return Result.success("添加成功");
    }

    @PutMapping("/{cartId}")
    public Result<?> updateQuantity(@AuthenticationPrincipal Long userId,
                                    @PathVariable Long cartId,
                                    @RequestParam Integer quantity) {
        cartService.updateQuantity(userId, cartId, quantity);
        return Result.success("更新成功");
    }

    @DeleteMapping("/{cartId}")
    public Result<?> remove(@AuthenticationPrincipal Long userId,
                            @PathVariable Long cartId) {
        cartService.removeFromCart(userId, cartId);
        return Result.success("移除成功");
    }

    @DeleteMapping("/clear")
    public Result<?> clear(@AuthenticationPrincipal Long userId) {
        cartService.clearCart(userId);
        return Result.success("清空成功");
    }
}
