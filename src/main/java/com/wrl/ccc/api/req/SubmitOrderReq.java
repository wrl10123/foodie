package com.wrl.ccc.api.req;

import lombok.Data;
import lombok.ToString;

@Data
@ToString
public class SubmitOrderReq {

    /**
     * 用户id
     */
    private String userId;

    /**
     * 购物车中勾选的商品规格id
     */
    private String itemSpecIds;

    /**
     * 收货地址
     */
    private String addressId;

    /**
     * 支付方式 1=微信，2=支付宝
     */
    private Integer payMethod;

    /**
     * 买家留言
     */
    private String leftMsg;

    /**
     * 商品token
     */
    private String token;

}
