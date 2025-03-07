package com.imooc.repo;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.imooc.repo.mapper.UsersMapper;
import com.imooc.repo.pojo.Users;
import org.springframework.stereotype.Repository;

@Repository
public class UsersRepository extends ServiceImpl<UsersMapper, Users> {
}
