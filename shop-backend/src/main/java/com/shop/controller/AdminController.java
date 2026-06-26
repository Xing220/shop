package com.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shop.common.Result;
import com.shop.entity.Category;
import com.shop.entity.Product;
import com.shop.entity.User;
import com.shop.mapper.CategoryMapper;
import com.shop.mapper.UserMapper;
import com.shop.service.OrderService;
import com.shop.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final ProductService productService;
    private final OrderService orderService;
    private final UserMapper userMapper;
    private final CategoryMapper categoryMapper;

    // ===== 商品管理 =====

    @GetMapping("/product/list")
    public Result<?> productList(
        @RequestParam(defaultValue = "1") int current,
        @RequestParam(defaultValue = "10") int size,
        @RequestParam(required = false) Long categoryId,
        @RequestParam(required = false) String keyword,
        @RequestParam(required = false) Integer status) {
        return Result.success(productService.pageAdmin(current, size, categoryId, keyword, status));
    }

    /** 批量上架：将所有下架商品(status=0)改为上架(status=1) */
    @PutMapping("/product/batch-on-sale")
    public Result<?> batchOnSale() {
        productService.updateStatusBatch(0, 1);
        return Result.success("批量上架成功");
    }

    @PostMapping("/product")
    public Result<?> addProduct(@RequestBody Product product) {
        productService.save(product);
        return Result.success("添加成功");
    }

    @PutMapping("/product")
    public Result<?> updateProduct(@RequestBody Product product) {
        productService.update(product);
        return Result.success("更新成功");
    }

    @DeleteMapping("/product/{id}")
    public Result<?> deleteProduct(@PathVariable Long id) {
        productService.delete(id);
        return Result.success("删除成功");
    }

    @PutMapping("/product/{id}/status")
    public Result<?> updateProductStatus(@PathVariable Long id, @RequestParam Integer status) {
        productService.updateStatus(id, status);
        return Result.success("状态更新成功");
    }

    // ===== 分类管理 =====

    @GetMapping("/category/list")
    public Result<?> categoryList() {
        return Result.success(categoryMapper.selectList(new LambdaQueryWrapper<Category>()
            .orderByAsc(Category::getSort)));
    }

    @PostMapping("/category")
    public Result<?> addCategory(@RequestBody Category category) {
        categoryMapper.insert(category);
        return Result.success("添加成功");
    }

    @PutMapping("/category")
    public Result<?> updateCategory(@RequestBody Category category) {
        categoryMapper.updateById(category);
        return Result.success("更新成功");
    }

    @DeleteMapping("/category/{id}")
    public Result<?> deleteCategory(@PathVariable Long id) {
        categoryMapper.deleteById(id);
        return Result.success("删除成功");
    }

    // ===== 用户管理 =====

    @GetMapping("/user/list")
    public Result<?> userList(
        @RequestParam(defaultValue = "1") int current,
        @RequestParam(defaultValue = "10") int size,
        @RequestParam(required = false) String keyword) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<User>()
            .orderByDesc(User::getCreatedTime);
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(User::getUsername, keyword).or().like(User::getEmail, keyword);
        }
        return Result.success(userMapper.selectPage(new Page<>(current, size), wrapper));
    }

    @PutMapping("/user/{id}/status")
    public Result<?> updateUserStatus(@PathVariable Long id, @RequestParam Integer status) {
        User user = new User();
        user.setId(id);
        user.setStatus(status);
        userMapper.updateById(user);
        return Result.success("状态更新成功");
    }

    // ===== 订单管理 =====

    @GetMapping("/order/list")
    public Result<?> orderList(
        @RequestParam(defaultValue = "1") int current,
        @RequestParam(defaultValue = "10") int size,
        @RequestParam(required = false) Integer status) {
        return Result.success(orderService.getAllOrders(current, size, status));
    }

    @PutMapping("/order/{orderId}/ship")
    public Result<?> shipOrder(@PathVariable Long orderId) {
        orderService.shipOrder(orderId);
        return Result.success("发货成功");
    }
}
