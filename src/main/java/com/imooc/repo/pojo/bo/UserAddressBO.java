package com.imooc.repo.pojo.bo;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;

@Data
public class UserAddressBO {

    private String addressId;

    @NotBlank(message = "用户id不能为空")
    private String userId;
    @NotBlank(message = "收货人不能为空")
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
