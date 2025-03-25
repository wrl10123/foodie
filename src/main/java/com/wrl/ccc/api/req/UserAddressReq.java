package com.wrl.ccc.api.req;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UserAddressReq {

    private String addressId;

    @NotBlank(message = "用户id不能为空")
    private String userId;

    @NotBlank(message = "收货人不能为空")
    @Size(max = 16)
    private String receiver;

    @NotBlank(message = "收货人手机号不能为空")
    private String mobile;

    @NotBlank(message = "省份不能为空")
    private String province;

    @NotBlank(message = "城市不能为空")
    private String city;

    @NotBlank(message = "地区不能为空")
    private String district;

    @NotBlank(message = "详细地址不能为空")
    private String detail;
}
