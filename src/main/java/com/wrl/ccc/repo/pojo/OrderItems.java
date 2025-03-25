package com.wrl.ccc.repo.pojo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class OrderItems {
    /**
     * 主键id
     */
    private String id;

    /**
     * 归属订单id
     */
    private String orderId;

    /**
     * 商品id
     */
    private String itemId;

    /**
     * 商品图片
     */
    private String itemImg;

    /**
     * 商品名称
     */
    private String itemName;

    /**
     * 规格id
     */
    private String itemSpecId;

    /**
     * 规格名称
     */
    private String itemSpecName;

    /**
     * 成交价格
     */
    private BigDecimal price;

    /**
     * 购买数量
     */
    private Integer buyCounts;

}