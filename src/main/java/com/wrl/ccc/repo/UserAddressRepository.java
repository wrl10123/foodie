package com.wrl.ccc.repo;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wrl.ccc.repo.mapper.UserAddressMapper;
import com.wrl.ccc.repo.pojo.UserAddress;
import org.springframework.stereotype.Repository;

@Repository
public class UserAddressRepository extends ServiceImpl<UserAddressMapper, UserAddress> {
}
