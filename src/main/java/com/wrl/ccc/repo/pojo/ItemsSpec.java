package com.wrl.ccc.repo.pojo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 商品规格
 * <p>
 * 每一件商品都有不同的规格，不同的规格又有不同的价格和优惠力度
 */
@Data
public class ItemsSpec {

    /**
     * 商品规格id
     */
    private String id;

    /**
     * 商品外键id
     */
    private String itemId;

    /**
     * 规格名称
     */
    private String name;

    /**
     * 库存
     */
    private Integer stock;

    /**
     * 折扣力度
     */
    private BigDecimal discounts;

    /**
     * 优惠价
     */
    private BigDecimal priceDiscount;

    /**
     * 原价
     */
    private BigDecimal priceNormal;

    /**
     * 创建时间
     */
    private Date createdTime;

    /**
     * 更新时间
     */
    private Date updatedTime;


}