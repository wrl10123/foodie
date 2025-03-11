package com.wrl.ccc.service;

import com.wrl.ccc.api.bo.UserBO;
import com.wrl.ccc.repo.pojo.Users;

public interface UsersService {

    /**
     * 判断用户名是否存在
     *
     * @param username
     * @return
     */
    boolean queryUsernameIsExist(String username);

    /**
     * 创建用户
     *
     * @param userBO
     * @return
     */
    Users createUser(UserBO userBO);

    /**
     * 检索用户名是否和密码匹配
     *
     * @param username
     * @param password
     * @return
     */
    Users queryUserForLogin(String username, String password);

}
