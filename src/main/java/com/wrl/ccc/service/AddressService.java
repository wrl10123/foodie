package com.wrl.ccc.service;

import com.wrl.ccc.api.req.UserAddressReq;
import com.wrl.ccc.repo.pojo.UserAddress;

import java.util.List;

public interface AddressService {

    /**
     * 查询用户地址列表
     *
     * @param userId
     * @return
     */
    List<UserAddress> queryAll(String userId);

    /**
     * 添加地址
     *
     * @param userAddressBO
     */
    void addUserAddress(UserAddressReq userAddressBO);

    /**
     * 修改地址
     *
     * @param userAddressBO
     */
    void updateUserAddress(UserAddressReq userAddressBO);

    /**
     * 删除地址
     *
     * @param userId
     * @param addressId
     */
    void delete(String userId, String addressId);

    /**
     * 修改默认地址
     *
     * @param userId
     * @param addressId
     */
    void setDefault(String userId, String addressId);


    UserAddress queryUserAddress(String userId, String addressId);
}
