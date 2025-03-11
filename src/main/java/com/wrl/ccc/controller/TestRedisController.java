package com.wrl.ccc.controller;

import com.wrl.ccc.api.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("redis")
public class TestRedisController {

    @Autowired
    private StringRedisTemplate redisTemplate;

    @GetMapping("set")
    public Result set(String key, String value) {
        redisTemplate.opsForValue().set(key, value);
        return Result.ok();
    }

    @GetMapping("get")
    public Result get(String key) {
        Object result = redisTemplate.opsForValue().get(key);
        return Result.ok(result);
    }

    @GetMapping("del")
    public Result del(String key) {
        Boolean result = redisTemplate.delete(key);
        return Result.ok(result);
    }

}
