package com.wrl.ccc.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import com.wrl.ccc.api.bo.UserBO;
import com.wrl.ccc.core.enums.SexEnum;
import com.wrl.ccc.core.utils.MD5Utils;
import com.wrl.ccc.repo.UsersRepository;
import com.wrl.ccc.repo.pojo.Users;
import com.wrl.ccc.service.UsersService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

@Service
@AllArgsConstructor
public class UsersServiceImpl implements UsersService {

    private final UsersRepository usersRepository;

    private static final String USER_FACE = "";

    @Transactional(propagation = Propagation.SUPPORTS)
    @Override
    public boolean queryUsernameIsExist(String username) {
        return usersRepository.lambdaQuery()
                .eq(Users::getUsername, username)
                .exists();
    }

    @Transactional(propagation = Propagation.REQUIRED)
    @Override
    public Users createUser(UserBO userBO) {
        //短id
        String userId = IdUtil.simpleUUID();

        Users user = new Users();
        user.setId(userId);
        user.setUsername(userBO.getUsername());
//        user.setPassword(userBO.getPassword());
        user.setPassword(MD5Utils.getMD5Str(userBO.getPassword()));
        //默认用户昵称，同用户名
        user.setNickname(userBO.getUsername());
        //设置默认用户头像
        user.setFace(USER_FACE);
        //默认生日
        user.setBirthday(DateUtil.parseDate("1900-01-01"));
        //默认性别 保密
        user.setSex(SexEnum.secret.type);
        user.setCreatedTime(new Date());
        user.setUpdatedTime(new Date());
        usersRepository.save(user);
        return user;
    }

    @Transactional(propagation = Propagation.SUPPORTS)
    @Override
    public Users queryUserForLogin(String username, String password) {

        return usersRepository.lambdaQuery()
                .eq(Users::getUsername, username)
                .eq(Users::getPassword, password)
                .one();
    }

}
