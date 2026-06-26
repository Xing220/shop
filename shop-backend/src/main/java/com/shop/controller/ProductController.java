package com.shop.controller;

import com.shop.common.Result;
import com.shop.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/product")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    /** 分页查询商品列表 */
    @GetMapping("/list")
    public Result<?> list(
        @RequestParam(defaultValue = "1") int current,
        @RequestParam(defaultValue = "12") int size,
        @RequestParam(required = false) Long categoryId,
        @RequestParam(required = false) String keyword,
        @RequestParam(required = false) String sort) {
        return Result.success(productService.pageSorted(current, size, categoryId, keyword, sort));
    }

    /** 商品详情 */
    @GetMapping("/{id}")
    public Result<?> detail(@PathVariable Long id) {
        return Result.success(productService.getById(id));
    }
}
