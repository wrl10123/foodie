package com.wrl.ccc.api.req;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ShopcartReq {

    /**
     * 规格id
     */
    private String specId;

    /**
     * 规格名
     */
    private String specName;

    /**
     * 商品id
     */
    private String itemId;

    /**
     * 商品图片url
     */
    private String itemImgUrl;

    /**
     * 商品名
     */
    private String itemName;

    /**
     * 购买数量
     */
    private Integer buyCounts;

    /**
     * 折扣价格
     */
    private BigDecimal priceDiscount;

    /**
     * 正常价格
     */
    private BigDecimal priceNormal;

}
