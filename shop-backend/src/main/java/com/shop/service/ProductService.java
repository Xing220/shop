package com.shop.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shop.entity.Product;

public interface ProductService {

    IPage<Product> page(int current, int size, Long categoryId, String keyword);

    IPage<Product> pageAdmin(int current, int size, Long categoryId, String keyword, Integer status);

    IPage<Product> pageSorted(int current, int size, Long categoryId, String keyword, String sort);

    void updateStatusBatch(Integer fromStatus, Integer toStatus);

    Product getById(Long id);

    void save(Product product);

    void update(Product product);

    void delete(Long id);

    void updateStatus(Long id, Integer status);
}
