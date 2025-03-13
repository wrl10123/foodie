package com.wrl.ccc.controller;

import cn.hutool.json.JSONUtil;
import com.wrl.ccc.api.Result;
import com.wrl.ccc.api.bo.ShopcartBO;
import com.wrl.ccc.core.Const;
import com.wrl.ccc.core.utils.RedisOperator;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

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
public class ShopCartController {

    @Autowired
    private RedisOperator redisOperator;

    /**
     * 添加商品到购物车
     * <p>
     * 用户未登录，不会请求刀次接口
     */
    @PostMapping("add")
    public Result carousel(@RequestParam String userId,
                           @RequestBody ShopcartBO shopcartBO) {
        if (StringUtils.isBlank(userId)) {
            return Result.errorMsg("");
        }

        List<ShopcartBO> shopcartBOList = redisOperator.getList(Const.redis_shopcart + ":" + userId, ShopcartBO.class);
        ShopcartBO dbSBO = shopcartBOList.stream()
                .filter(e -> e.getSpecId().equals(shopcartBO.getSpecId()))
                .findFirst()
                .orElse(null);
        //不为空，说明已在购物车，改数量就好
        if (dbSBO != null) {
            dbSBO.setBuyCounts(dbSBO.getBuyCounts() + shopcartBO.getBuyCounts());
        } else {
            shopcartBOList.add(shopcartBO);
        }
        redisOperator.set(Const.redis_shopcart + ":" + userId, JSONUtil.toJsonStr(shopcartBOList));

        return Result.ok();
    }

    /**
     * 删除购物车商品
     */
    @PostMapping("del")
    public Result del(@RequestParam String userId,
                      @RequestParam String itemSpecId) {
        if (StringUtils.isBlank(userId) || StringUtils.isBlank(itemSpecId)) {
            return Result.errorMsg("");
        }

        List<ShopcartBO> shopcartBOList = redisOperator.getList(Const.redis_shopcart + ":" + userId, ShopcartBO.class);
        shopcartBOList = shopcartBOList.stream()
                .filter(e -> !e.getSpecId().equals(itemSpecId))
                .collect(Collectors.toList());
        redisOperator.set(Const.redis_shopcart + ":" + userId, JSONUtil.toJsonStr(shopcartBOList));

        return Result.ok();
    }


}
