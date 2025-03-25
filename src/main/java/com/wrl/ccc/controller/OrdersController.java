package com.wrl.ccc.controller;

import com.wrl.ccc.api.Result;
import com.wrl.ccc.api.req.SubmitOrderReq;
import com.wrl.ccc.core.Const;
import com.wrl.ccc.core.enums.PayMethodEnum;
import com.wrl.ccc.core.utils.RedisOperator;
import com.wrl.ccc.repo.pojo.OrderStatus;
import com.wrl.ccc.service.OrderService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * 订单管理
 */
@Slf4j
@AllArgsConstructor
@RestController
@RequestMapping("orders")
public class OrdersController {

    private final OrderService orderService;

    private final RedisOperator redisOperator;

    /**
     * 获取订单token
     */
    @PostMapping("getOrderToken")
    public Result<String> getOrderToken(HttpSession session) {
        String token = UUID.randomUUID().toString();
        //创建一个订单token
        redisOperator.set(Const.redis_order_token + session.getId(), token, 60 * 10);
        return Result.ok(token);
    }

    /**
     * 创建订单
     */
    @PostMapping("create")
    public Result<String> create(@RequestBody SubmitOrderReq req,
                                 HttpServletRequest request,
                                 HttpServletResponse response) {
        log.info("【创建订单】开始. req={}", req);

        // 校验参数
        if (!req.getPayMethod().equals(PayMethodEnum.WEIXIN.type)
                && !req.getPayMethod().equals(PayMethodEnum.ALIPAY.type)) {
            return Result.errorMsg("支付方式不支持");
        }
        return orderService.createOrder(request, response, req);
    }

    /**
     * 查询订单状态
     *
     * @param orderId 订单id
     */
    @PostMapping("getPaidOrderInfo")
    public Result<OrderStatus> getPaidOrderInfo(String orderId) {
        return Result.ok(orderService.queryOrderStatusInfo(orderId));
    }
}
