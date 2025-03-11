package com.wrl.ccc.service.center;

import com.wrl.ccc.api.Result;
import com.wrl.ccc.api.bo.center.CenterUserBO;
import com.wrl.ccc.repo.pojo.Users;

public interface CenterUserService {

    /**
     * 查询用户信息
     *
     * @param userId
     * @return
     */
    Result queryUserInfo(String userId);

    /**
     * 修改用户信息
     *
     * @param userId
     * @param centerUserBO
     */
    Result updateUserInfo(String userId, CenterUserBO centerUserBO);


    /**
     * 用户头像更新
     *
     * @param userId
     * @param faceUrl
     * @return
     */
    Result updateUserFace(String userId, String faceUrl);

    /**
     * 修改用户密码
     *
     * @param userId
     * @param oldPassword
     * @param newPassword
     */
    Boolean updateUserPassword(String userId, String oldPassword, String newPassword);
}
