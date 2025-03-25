package com.wrl.ccc.service;

import com.wrl.ccc.api.Result;
import com.wrl.ccc.api.req.UserReq;
import com.wrl.ccc.api.req.center.CenterUserReq;
import com.wrl.ccc.api.vo.UsersVO;
import com.wrl.ccc.repo.pojo.Users;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public interface UsersService {

    /**
     * 查询用户名
     */
    Result<String> queryUsername(String username);

    /**
     * 创建用户
     */
    Result<String> createUser(HttpServletRequest request, HttpServletResponse response, UserReq userBO);

    /**
     * 登录
     */
    Result<UsersVO> login(HttpServletRequest request, HttpServletResponse response, UserReq req);


    UsersVO syncUser(HttpServletRequest request, HttpServletResponse response, Users user);


    //---- 用户中心

    /**
     * 查询用户信息
     */
    Result<Users> queryUserInfo(String userId);

    /**
     * 修改用户信息
     */
    Result<Users> updateUserInfo(String userId, CenterUserReq centerUserBO);

    /**
     * 用户头像更新
     */
    Result<Users> updateUserFace(String userId, String faceUrl);

    /**
     * 修改用户密码
     */
    Boolean updateUserPassword(String userId, String oldPassword, String newPassword);
}
