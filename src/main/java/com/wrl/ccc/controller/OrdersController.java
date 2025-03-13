package com.wrl.ccc.controller;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.json.JSONUtil;
import com.wrl.ccc.api.Result;
import com.wrl.ccc.api.bo.ShopcartBO;
import com.wrl.ccc.api.bo.SubmitOrderBO;
import com.wrl.ccc.api.vo.OrderPayReq;
import com.wrl.ccc.core.Const;
import com.wrl.ccc.core.enums.PayMethodEnum;
import com.wrl.ccc.core.utils.CookieUtils;
import com.wrl.ccc.core.utils.RedisOperator;
import com.wrl.ccc.repo.pojo.OrderStatus;
import com.wrl.ccc.service.OrderService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/**
 * 订单管理
 */
@Slf4j
@RestController
@RequestMapping("orders")
public class OrdersController extends BaseController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private RedisOperator redisOperator;

//    @Autowired
//    private RedissonClient redissonClient;

    @Autowired
    private PayController payController;

    /**
     * 获取订单token
     */
    @PostMapping("getOrderToken")
    public Result getOrderToken(HttpSession session) {
        String token = UUID.randomUUID().toString();
        //创建一个订单token
        redisOperator.set(Const.redis_order_token + session.getId(), token, 60 * 10);
        return Result.ok(token);
    }

    /**
     * 创建订单
     */
    @PostMapping("create")
    public Result create(@RequestBody SubmitOrderBO req,
                         HttpServletRequest request,
                         HttpServletResponse response) {
        log.info("【创建订单】开始. req={}", req);

        // 1. 校验参数
        if (!req.getPayMethod().equals(PayMethodEnum.WEIXIN.type)
                && !req.getPayMethod().equals(PayMethodEnum.ALIPAY.type)) {
            return Result.errorMsg("支付方式不支持");
        }

        // 2. 校验订单token
        Result checkOrderTokenResult = checkOrderToken(req.getToken(), request.getSession());
        if (!checkOrderTokenResult.isOK()) {
            return checkOrderTokenResult;
        }

        // 3. 校验购物车数据
        String userId = req.getUserId();
        List<ShopcartBO> shopcartList = redisOperator.getList(Const.redis_shopcart + ":" + userId, ShopcartBO.class);
        if (CollectionUtil.isEmpty(shopcartList)) {
            return Result.errorMsg("购物车数据异常");
        }

        // 4. 创建订单
        String orderId = orderService.createOrder(req, shopcartList);
        log.info("【创建订单】成功。orderId={}", orderId);

        // 5. 移除购物车中已结算的商品
        List<String> itemSplitIds = Arrays.stream(req.getItemSpecIds().split(",")).toList();

        List<ShopcartBO> removeShopcartList = shopcartList.stream()
                .filter(e -> itemSplitIds.contains(req.getItemSpecIds()))
                .toList();
        shopcartList.removeAll(removeShopcartList);
        redisOperator.set(Const.redis_shopcart + ":" + userId, JSONUtil.toJsonStr(shopcartList));
        CookieUtils.setCookie(request, response, Const.redis_shopcart, JSONUtil.toJsonStr(shopcartList), true);

        //todo 方便测试，直接调用支付接口
        OrderPayReq payReq = new OrderPayReq();
        payReq.setUserId(userId);
        payReq.setOrderId(orderId);
        payController.payOrder(payReq);

        //返回
        return Result.ok(orderId);
    }

    private Result checkOrderToken(String paramToken, HttpSession session) {
        //订单幂等性校验

        //加锁
//        String lockKey = "LOCK_KEY_" + request.getSession().getId();
//        RLock lock = redissonClient.getLock(lockKey);
//        lock.lock(5, TimeUnit.SECONDS);
//        try {
        String orderToken = redisOperator.get(Const.redis_order_token + session.getId());
        if (StringUtils.isEmpty(orderToken)) {
            return Result.errorMsg("orderToken不存在");
        }
        if (!orderToken.equals(paramToken)) {
            return Result.errorMsg("orderToken不正确");
        }
        redisOperator.del(Const.redis_order_token + session.getId());
//        } finally {
//            //释放锁
//            try {
//                lock.unlock();
//            } catch (Exception e) {
//                log.warn("订单锁释放异常. msg={}", e.getMessage());
//            }
//        }
        return Result.ok();
    }


    /**
     * 查询订单状态
     *
     * @param orderId 订单id
     */
    @PostMapping("getPaidOrderInfo")
    public Result getPaidOrderInfo(String orderId) {
        OrderStatus orderStatus = orderService.queryOrderStatusInfo(orderId);
        return Result.ok(orderStatus);
    }
}
