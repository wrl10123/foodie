package com.wrl.ccc.repo;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wrl.ccc.repo.mapper.UsersMapper;
import com.wrl.ccc.repo.pojo.Users;
import org.springframework.stereotype.Repository;

@Repository
public class UsersRepository extends ServiceImpl<UsersMapper, Users> {
}
