package com.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shop.entity.Product;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ProductMapper extends BaseMapper<Product> {
    /**
     * 物理删除商品（真正从数据库删除）
     */
    @org.apache.ibatis.annotations.Delete("DELETE FROM product WHERE id = #{id}")
    int physicalDelete(Long id);
}
