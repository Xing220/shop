package com.shop.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.util.List;

/** 创建订单请求 */
@Data
public class CreateOrderDTO {

    @NotNull(message = "地址ID不能为空")
    private Long addressId;

    private String remark;

    /** 购物车ID列表，为空则下所有购物车商品 */
    private List<Long> cartIds;
}
