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

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 购物车
 */
@Slf4j
@RestController
@RequestMapping("shopcart")
public class ShopCartController extends BaseController {

    @Autowired
    private RedisOperator redisOperator;

    /**
     * 添加商品到购物车
     *
     * @param userId
     * @param shopcartBO
     * @return
     */
    @PostMapping("add")
    public Result carousel(@RequestParam String userId,
                           @RequestBody ShopcartBO shopcartBO) {
        if (StringUtils.isBlank(userId)) {
            return Result.errorMsg("");
        }

        String shopcartListCache = redisOperator.get(Const.redis_shopcart + ":" + userId);
        List<ShopcartBO> shopcartBOList = null;
        if (StringUtils.isNoneBlank(shopcartListCache)) {
            shopcartBOList = JSONUtil.toList(shopcartListCache, ShopcartBO.class);
            //判断新加的商品是否在购物车中。默认false
            boolean isInShopcartBOList = false;
            for (ShopcartBO sc : shopcartBOList) {
                if (sc.getSpecId().equals(shopcartBO.getSpecId())) {
                    sc.setBuyCounts(sc.getBuyCounts() + shopcartBO.getBuyCounts());
                    isInShopcartBOList = true;
                    break;
                }
            }
            if (!isInShopcartBOList) {
                shopcartBOList.add(shopcartBO);
            }
        } else {
            shopcartBOList = new ArrayList<>();
            shopcartBOList.add(shopcartBO);
        }
        redisOperator.set(Const.redis_shopcart + ":" + userId, JSONUtil.toJsonStr(shopcartBOList));
        return Result.ok();
    }

    /**
     * 删除购物车商品
     *
     * @param userId
     * @param itemSpecId
     * @return
     */
    @PostMapping("del")
    public Result del(@RequestParam String userId,
                      @RequestParam String itemSpecId) {
        if (StringUtils.isBlank(userId) || StringUtils.isBlank(itemSpecId)) {
            return Result.errorMsg("");
        }

        String shopcartListCache = redisOperator.get(Const.redis_shopcart + ":" + userId);
        List<ShopcartBO> shopcartBOList = null;
        if (StringUtils.isNoneBlank(shopcartListCache)) {
            shopcartBOList = JSONUtil.toList(shopcartListCache, ShopcartBO.class);
            shopcartBOList = shopcartBOList.stream()
                    .filter(e -> !e.getSpecId().equals(itemSpecId))
                    .collect(Collectors.toList());
            redisOperator.set(Const.redis_shopcart + ":" + userId, JSONUtil.toJsonStr(shopcartBOList));
        }

        return Result.ok();
    }


}
