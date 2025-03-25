package com.wrl.ccc.repo.pojo;

import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * <p>
 *
 * </p>
 *
 * @author WRL
 * @since 2025/03/25
 */
@Data
public class Shopcart {

    /**
     * 购物车商品id
     */
    @TableId(value = "shopcart_id")
    private String shopcartId;

    /**
     * 用户id
     */
    private String userId;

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
     * 商品规格状态 1=正常
     */
    private Integer itemStatus;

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

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;
}
