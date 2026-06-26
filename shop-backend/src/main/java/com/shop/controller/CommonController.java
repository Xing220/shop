package com.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.shop.common.Result;
import com.shop.entity.Address;
import com.shop.entity.Category;
import com.shop.mapper.AddressMapper;
import com.shop.mapper.CategoryMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequiredArgsConstructor
public class CommonController {

    private final CategoryMapper categoryMapper;
    private final AddressMapper addressMapper;

    /** 分类列表（公开） */
    @GetMapping("/category/list")
    public Result<?> categoryList() {
        List<Category> list = categoryMapper.selectList(
            new LambdaQueryWrapper<Category>().orderByAsc(Category::getSort));
        return Result.success(list);
    }

    /** 获取地址列表 */
    @GetMapping("/address/list")
    public Result<?> addressList(@AuthenticationPrincipal Long userId) {
        return Result.success(addressMapper.selectList(
            new LambdaQueryWrapper<Address>().eq(Address::getUserId, userId)));
    }

    /** 新增地址 */
    @PostMapping("/address")
    public Result<?> addAddress(@AuthenticationPrincipal Long userId, @RequestBody Address address) {
        address.setUserId(userId);
        addressMapper.insert(address);
        return Result.success("添加成功");
    }

    /** 删除地址 */
    @DeleteMapping("/address/{id}")
    public Result<?> deleteAddress(@AuthenticationPrincipal Long userId, @PathVariable Long id) {
        Address addr = addressMapper.selectById(id);
        if (addr == null || !addr.getUserId().equals(userId)) throw new RuntimeException("地址不存在");
        addressMapper.deleteById(id);
        return Result.success("删除成功");
    }

    /** 设置默认地址 */
    @PutMapping("/address/{id}/default")
    public Result<?> setDefault(@AuthenticationPrincipal Long userId, @PathVariable Long id) {
        // 取消原默认
        addressMapper.selectList(new LambdaQueryWrapper<Address>().eq(Address::getUserId, userId))
            .forEach(a -> { a.setIsDefault(0); addressMapper.updateById(a); });
        Address addr = addressMapper.selectById(id);
        if (addr == null || !addr.getUserId().equals(userId)) throw new RuntimeException("地址不存在");
        addr.setIsDefault(1);
        addressMapper.updateById(addr);
        return Result.success("设置成功");
    }
}
