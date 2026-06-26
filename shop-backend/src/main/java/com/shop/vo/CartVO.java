package com.shop.vo;

import lombok.Data;
import java.math.BigDecimal;

/** 购物车视图对象（含商品信息） */
@Data
public class CartVO {
    private Long id;
    private Long productId;
    private String productName;
    private String productImage;
    private BigDecimal productPrice;
    private Integer stock;
    private Integer quantity;
    private BigDecimal subtotal;
}
