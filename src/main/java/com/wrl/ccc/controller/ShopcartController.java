package com.wrl.ccc.controller;

import com.wrl.ccc.api.Result;
import com.wrl.ccc.api.req.ShopcartReq;
import com.wrl.ccc.service.ShopcartService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 购物车模块
 * <p>
 * 特别说明：
 * 1. 未登录，前端自行通过cookie完成，不会请求后端接口
 * 2. 已登录，调用后端接口完成，后端数据存储在redis
 * 3. 在未登录且购物车有商品时，用户登录成功，会将cookie中的商品和redis中的商品进行汇总，相同商品以cookie中的为准
 */
@Slf4j
@RestController
@RequestMapping("shopcart")
@AllArgsConstructor
public class ShopcartController {

    private final ShopcartService shopcartService;

    /**
     * 获取购物车数量
     */
    @PostMapping("count")
    public Result<Integer> count(@RequestParam String userId) {
        if (StringUtils.isBlank(userId)) {
            return Result.errorMsg("未登录");
        }
        return shopcartService.getShopcartCount(userId);
    }

    /**
     * 添加商品到购物车
     */
    @PostMapping("add")
    public Result<String> carousel(@RequestParam String userId,
                                   @RequestBody ShopcartReq shopcartBO) {
        if (StringUtils.isBlank(userId)) {
            log.warn("参数校验异常");
            return Result.errorMsg("");
        }
        return shopcartService.addShopcart(userId, shopcartBO);
    }

    /**
     * 删除购物车商品
     */
    @PostMapping("del")
    public Result<String> del(@RequestParam String userId,
                              @RequestParam String itemSpecId) {
        if (StringUtils.isBlank(userId) || StringUtils.isBlank(itemSpecId)) {
            log.warn("参数校验异常");
            return Result.errorMsg("");
        }
        return shopcartService.delShopcart(userId, itemSpecId);
    }
}


