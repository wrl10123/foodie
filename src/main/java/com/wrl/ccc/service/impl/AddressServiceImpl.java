package com.wrl.ccc.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wrl.ccc.api.req.UserAddressReq;
import com.wrl.ccc.core.enums.StatusEnum;
import com.wrl.ccc.repo.UserAddressRepository;
import com.wrl.ccc.repo.pojo.UserAddress;
import com.wrl.ccc.service.AddressService;
import lombok.AllArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.Date;
import java.util.List;

@AllArgsConstructor
@Service
public class AddressServiceImpl implements AddressService {

    private final UserAddressRepository userAddressRepository;

    @Transactional(propagation = Propagation.SUPPORTS)
    @Override
    public List<UserAddress> queryAll(String userId) {
        return userAddressRepository.lambdaQuery()
                .eq(UserAddress::getUserId, userId)
                .list();
    }

    @Transactional(propagation = Propagation.REQUIRED)
    @Override
    public void addUserAddress(UserAddressReq userAddressBO) {
        //1.判断当前用户是否存在地址，如果没有，怎新增‘默认地址’
        Integer isDefault = 0;
        List<UserAddress> userAddresses = queryAll(userAddressBO.getUserId());
        if (CollectionUtils.isEmpty(userAddresses)) {
            isDefault = 1;
        }
        //2.保存地址到数据库
        UserAddress userAddress = new UserAddress();
        BeanUtils.copyProperties(userAddressBO, userAddress);
        userAddress.setId(IdUtil.fastSimpleUUID());
        userAddress.setIsDefault(isDefault);
        userAddress.setCreatedTime(new Date());
        userAddress.setUpdatedTime(new Date());
        userAddressRepository.save(userAddress);
    }

    @Transactional(propagation = Propagation.REQUIRED)
    @Override
    public void updateUserAddress(UserAddressReq userAddressBO) {
        UserAddress userAddress = new UserAddress();
        BeanUtils.copyProperties(userAddressBO, userAddress);
        userAddress.setId(userAddressBO.getAddressId());
        userAddress.setUpdatedTime(new Date());
        userAddressRepository.updateById(userAddress);
    }

    @Transactional(propagation = Propagation.REQUIRED)
    @Override
    public void delete(String userId, String addressId) {
        userAddressRepository.remove(new LambdaQueryWrapper<UserAddress>()
                .eq(UserAddress::getId, addressId)
                .eq(UserAddress::getUserId, userId));
    }

    @Transactional(propagation = Propagation.REQUIRED)
    @Override
    public void setDefault(String userId, String addressId) {
        //1.地址全部改非默认（一般也只有一个）
        userAddressRepository.lambdaUpdate()
                .eq(UserAddress::getUserId, userId)
                .eq(UserAddress::getIsDefault, StatusEnum.YES.type)
                .set(UserAddress::getIsDefault, StatusEnum.NO.type)
                .update();

        //2.设置默认地址
        userAddressRepository.lambdaUpdate()
                .eq(UserAddress::getId, addressId)
                .eq(UserAddress::getUserId, userId)
                .eq(UserAddress::getIsDefault, StatusEnum.NO.type)
                .set(UserAddress::getIsDefault, StatusEnum.YES.type)
                .update();
    }

    @Transactional(propagation = Propagation.SUPPORTS)
    @Override
    public UserAddress queryUserAddress(String userId, String addressId) {
        return userAddressRepository.lambdaQuery()
                .eq(UserAddress::getId, addressId)
                .eq(UserAddress::getUserId, userId)
                .one();
    }
}
