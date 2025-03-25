package com.wrl.ccc.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.json.JSONUtil;
import com.wrl.ccc.api.Result;
import com.wrl.ccc.api.req.UserReq;
import com.wrl.ccc.api.req.center.CenterUserReq;
import com.wrl.ccc.api.vo.UsersVO;
import com.wrl.ccc.core.Const;
import com.wrl.ccc.core.enums.SexEnum;
import com.wrl.ccc.core.utils.CookieUtils;
import com.wrl.ccc.core.utils.MD5Utils;
import com.wrl.ccc.core.utils.RedisOperator;
import com.wrl.ccc.repo.UsersRepository;
import com.wrl.ccc.repo.pojo.Users;
import com.wrl.ccc.service.ShopcartService;
import com.wrl.ccc.service.UsersService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.UUID;

@Service
@AllArgsConstructor
public class UsersServiceImpl implements UsersService {

    private final UsersRepository usersRepository;

    private final ShopcartService shopcartService;

    private final RedisOperator redisOperator;

    private static final String USER_FACE = "";

    @Transactional(propagation = Propagation.SUPPORTS)
    @Override
    public Result<String> queryUsername(String username) {
        //查找注册的用户名是否存在
        Users user = usersRepository.lambdaQuery()
                .eq(Users::getUsername, username)
                .one();
        if (user != null) {
            return Result.errorMsg("用户名已存在");
        }
        return Result.ok();
    }

    @Transactional(propagation = Propagation.REQUIRED)
    @Override
    public Result<String> createUser(HttpServletRequest request, HttpServletResponse response, UserReq userBO) {
        //查询用户名是否存在
        Result<String> dbUser = queryUsername(userBO.getUsername());
        if (!dbUser.isOK()) {
            return dbUser;
        }

        //创建新用户
        Users user = buildNewUser(userBO);

        UsersVO usersVO = syncUser(request, response, user);

        //同步用户购物车数据
        shopcartService.syncShopcart(usersVO.getId(), request, response);

        return Result.ok();
    }

    private Users buildNewUser(UserReq userBO) {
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

    /**
     * 同步用户的信息
     */
    public UsersVO syncUser(HttpServletRequest request, HttpServletResponse response, Users user) {
        //更新用户缓存
        UsersVO usersVO = setTokenUser(user);

        //设置用户cookie
        CookieUtils.setCookie(request, response, "user", JSONUtil.toJsonStr(usersVO), true);
        return usersVO;
    }

    public UsersVO setTokenUser(Users userResult) {
        //存入redis
        String uuid = UUID.randomUUID().toString().trim();
        redisOperator.set(Const.REDIS_USER_TOKEN + userResult.getId(), uuid);

        UsersVO usersVO = new UsersVO();
        BeanUtils.copyProperties(userResult, usersVO);
        usersVO.setUserUniqueToken(uuid);
        return usersVO;
    }

    @Transactional(propagation = Propagation.SUPPORTS)
    @Override
    public Result<UsersVO> login(HttpServletRequest request, HttpServletResponse response, UserReq req) {
        String md5Password = MD5Utils.getMD5Str(req.getPassword());
        Users userResult = usersRepository.lambdaQuery()
                .eq(Users::getUsername, req.getUsername())
                .eq(Users::getPassword, md5Password)
                .one();
        if (userResult == null) {
            return Result.errorMsg("用户名或密码错误");
        }

        UsersVO usersVO = syncUser(request, response, userResult);

        //同步用户购物车数据
        shopcartService.syncShopcart(usersVO.getId(), request, response);

        return Result.ok(usersVO);
    }


    @Transactional(propagation = Propagation.SUPPORTS)
    @Override
    public Result<Users> queryUserInfo(String userId) {
        Users user = usersRepository.getById(userId);
        if (user == null) {
            return Result.errorMsg("未知用户");
        }
        user.setPassword("");
        return Result.ok(user);
    }

    @Transactional(propagation = Propagation.REQUIRED)
    @Override
    public Result<Users> updateUserInfo(String userId, CenterUserReq centerUserBO) {
        Users updateUser = new Users();
        BeanUtils.copyProperties(centerUserBO, updateUser);
        updateUser.setId(userId);
        updateUser.setUpdatedTime(new Date());
        updateUser.setPassword(null);
        usersRepository.updateById(updateUser);

        return queryUserInfo(userId);
    }

    @Transactional(propagation = Propagation.REQUIRED)
    @Override
    public Result<Users> updateUserFace(String userId, String faceUrl) {
        Users updateUser = new Users();
        updateUser.setId(userId);
        updateUser.setFace(faceUrl);
        updateUser.setUpdatedTime(new Date());
        usersRepository.updateById(updateUser);
        return queryUserInfo(userId);
    }


    @Transactional(propagation = Propagation.REQUIRED)
    @Override
    public Boolean updateUserPassword(String userId, String oldPassword, String newPassword) {
        Users users = usersRepository.lambdaQuery()
                .eq(Users::getId, userId)
                .eq(Users::getPassword, MD5Utils.getMD5Str(oldPassword))
                .one();
        if (users != null) {
            //更新密码
            users.setPassword(MD5Utils.getMD5Str(newPassword));
            users.setUpdatedTime(new Date());
            usersRepository.updateById(users);
            return true;
        }
        return false;
    }
}
