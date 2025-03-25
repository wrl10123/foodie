package com.wrl.ccc.controller.center;

import com.wrl.ccc.api.Result;
import com.wrl.ccc.repo.pojo.Users;
import com.wrl.ccc.service.UsersService;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户中心
 */
@AllArgsConstructor
@RestController
@RequestMapping("center")
public class CenterController {

    private final UsersService usersService;

    /**
     * 获取用户信息
     */
    @GetMapping("userInfo")
    public Result<Users> userInfo(@RequestParam String userId) {
        return usersService.queryUserInfo(userId);
    }
}
