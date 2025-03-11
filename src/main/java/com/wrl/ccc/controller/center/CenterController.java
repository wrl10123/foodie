package com.wrl.ccc.controller.center;

import com.wrl.ccc.api.Result;
import com.wrl.ccc.repo.pojo.Users;
import com.wrl.ccc.service.center.CenterUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("center")
public class CenterController {

    @Autowired
    private CenterUserService centerUserService;

    /**
     * 获取用户信息
     *
     * @param userId 用户id
     */
    @GetMapping("userInfo")
    public Result userInfo(@RequestParam String userId) {
        Users users = centerUserService.queryUserInfo(userId);
        return Result.ok(users);
    }
}
