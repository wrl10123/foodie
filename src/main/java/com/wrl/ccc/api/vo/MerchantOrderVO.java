package com.wrl.ccc.api.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class MerchantOrderVO {

    /**
     * 商户订单号
     */
    private String merchantOrderId;
    /**
     * 商户方的发起用户的的主键id
     */
    private String merchantUserId;

    /**
     * 实际支付总金额
     */
    private BigDecimal amount;

    /**
     * 支付方式
     */
    private Integer payMethod;

    /**
     * 支付成功后的回调地址
     */
    private String returnUrl;

}
