package com.wrl.ccc.api.req;

import lombok.Data;

@Data
public class UserReq {

    /**
     * 用户名
     */
    private String username;

    /**
     * 密码
     */
    private String password;

    /**
     * 确认密码
     */
    private String confirmPassword;
}
