package com.wrl.ccc.controller;

import com.wrl.ccc.api.Result;
import com.wrl.ccc.api.req.UserReq;
import com.wrl.ccc.api.vo.UsersVO;
import com.wrl.ccc.core.Const;
import com.wrl.ccc.core.utils.CookieUtils;
import com.wrl.ccc.core.utils.RedisOperator;
import com.wrl.ccc.service.UsersService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户管理
 */
@AllArgsConstructor
@RestController
@RequestMapping("passport")
public class PassportController extends BaseController {

    @Autowired
    private UsersService usersService;
    @Autowired
    private RedisOperator redisOperator;

    /**
     * 用户名是否存在
     */
    @GetMapping("usernameIsExist")
    public Result<String> usernameIsExist(@RequestParam String username) {
        if (StringUtils.isBlank(username)) {
            return Result.errorMsg("用户名不能为空");
        }
        return usersService.queryUsername(username);
    }

    /**
     * 用户注册
     */
    @PostMapping("regist")
    public Result<String> regist(@RequestBody UserReq userBO,
                                 HttpServletRequest request,
                                 HttpServletResponse response) {
        String username = userBO.getUsername();
        String password = userBO.getPassword();
        String confirmPassword = userBO.getConfirmPassword();
        //1.判断用户名或密码不能为空
        if (StringUtils.isBlank(username) ||
                StringUtils.isBlank(password) ||
                StringUtils.isBlank(confirmPassword)) {
            return Result.errorMsg("用户名或密码不能为空");
        }
        //2.判断密码长度不少于6
        if (password.length() < 6) {
            return Result.errorMsg("密码长度不能少于6");
        }
        //3.判断两次密码是否一致
        if (!StringUtils.equals(password, confirmPassword)) {
            return Result.errorMsg("两次密码不一致");
        }
        return usersService.createUser(request, response, userBO);
    }

    /**
     * 用户登录
     */
    @PostMapping("login")
    public Result<UsersVO> login(@RequestBody UserReq req,
                                 HttpServletRequest request,
                                 HttpServletResponse response) {
        //判断用户名或密码不能为空
        if (StringUtils.isBlank(req.getUsername()) ||
                StringUtils.isBlank(req.getPassword())) {
            return Result.errorMsg("用户名或密码不能为空");
        }

        return usersService.login(request, response, req);
    }


    /**
     * 用户退出登录
     *
     * @param userId
     */
    @PostMapping("logout")
    public Result<String> logout(@RequestParam String userId,
                                 HttpServletRequest request,
                                 HttpServletResponse response) {
        //删除cookie
        CookieUtils.deleteCookie(request, response, "user");
        //清除购物车
        CookieUtils.deleteCookie(request, response, Const.cookie_shopcart);
        redisOperator.del(Const.REDIS_USER_TOKEN + userId);

        return Result.ok();
    }

}
