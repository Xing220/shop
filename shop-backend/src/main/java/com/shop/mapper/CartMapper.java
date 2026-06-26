package com.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shop.entity.Cart;
import com.shop.vo.CartVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface CartMapper extends BaseMapper<Cart> {

    @Select("SELECT c.id, c.product_id, p.name as product_name, p.image as product_image, " +
            "p.price as product_price, p.stock, c.quantity, (p.price * c.quantity) as subtotal " +
            "FROM cart c LEFT JOIN product p ON c.product_id = p.id " +
            "WHERE c.user_id = #{userId}")
    List<CartVO> selectCartVOByUserId(Long userId);
}
