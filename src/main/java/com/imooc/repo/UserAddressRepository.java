package com.imooc.repo;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.imooc.repo.mapper.OrderStatusMapper;
import com.imooc.repo.mapper.UserAddressMapper;
import com.imooc.repo.pojo.OrderStatus;
import com.imooc.repo.pojo.UserAddress;
import org.springframework.stereotype.Repository;

@Repository
public class UserAddressRepository extends ServiceImpl<UserAddressMapper, UserAddress> {
}
