package com.wrl.ccc.api.vo;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class OrderPayReq {

    private String userId;

    /**
     * 订单id
     */
    @NotBlank(message = "订单id！")
    private String orderId;

}
