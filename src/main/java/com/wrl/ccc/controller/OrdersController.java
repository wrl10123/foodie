package com.wrl.ccc.controller;

import cn.hutool.json.JSONUtil;
import com.wrl.ccc.api.Result;
import com.wrl.ccc.api.bo.ShopcartBO;
import com.wrl.ccc.api.bo.SubmitOrderBO;
import com.wrl.ccc.api.vo.MerchantOrderVO;
import com.wrl.ccc.api.vo.OrderVO;
import com.wrl.ccc.core.Const;
import com.wrl.ccc.core.enums.OrderStatusEnum;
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
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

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
    private RestTemplate restTemplate;

    @Autowired
    private RedisOperator redisOperator;

//    @Autowired
//    private RedissonClient redissonClient;


    /**
     * 获取订单token
     */
    @PostMapping("getOrderToken")
    public Result getOrderToken(HttpSession session) {
        String token = UUID.randomUUID().toString();
        redisOperator.set(Const.redis_order_token + session.getId(), token, 60 * 10);
        return Result.ok(token);
    }

    /**
     * 创建订单
     */
    @PostMapping("create")
    public Result create(@RequestBody SubmitOrderBO submitOrderBO,
                         HttpServletRequest request,
                         HttpServletResponse response) {
        log.info("创建订单. req={}", submitOrderBO);

        //校验token
//        Result checkOrderTokenResult = checkOrderToken(submitOrderBO, request);
//        if (!checkOrderTokenResult.isOK()) {
//            return checkOrderTokenResult;
//        }

        if (!submitOrderBO.getPayMethod().equals(PayMethodEnum.WEIXIN.type)
                && !submitOrderBO.getPayMethod().equals(PayMethodEnum.ALIPAY.type)) {
            return Result.errorMsg("支付方式不支持");
        }
        String userId = submitOrderBO.getUserId();
        String shopcartListCache = redisOperator.get(Const.redis_shopcart + ":" + userId);
        if (StringUtils.isBlank(shopcartListCache)) {
            return Result.errorMsg("购物车数据异常");
        }
        List<ShopcartBO> shopcartList = JSONUtil.toList(shopcartListCache, ShopcartBO.class);

        //1. 创建订单
        OrderVO order = orderService.createOrder(submitOrderBO, shopcartList);
        String orderId = order.getOrderId();

        log.info("【创建订单】");
        //2. 移除购物车中已结算的商品
        shopcartList.removeAll(order.getToBeRemoveShopcartList());
        redisOperator.set(Const.redis_shopcart + ":" + userId, JSONUtil.toJsonStr(shopcartList));
        CookieUtils.setCookie(request, response, Const.redis_shopcart, JSONUtil.toJsonStr(shopcartList), true);

        //3. 向支付中心发送当前订单，用于保存支付中心订单数据
        MerchantOrderVO merchantOrderVO = order.getMerchantOrderVO();
        merchantOrderVO.setReturnUrl(payReturnUrl);

        //1分钱，方便测试
        merchantOrderVO.setAmount(1);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.add("imoocUserId", "com/wrl/ccc");
        headers.add("password", "com/wrl/ccc");
        HttpEntity<MerchantOrderVO> httpEntity = new HttpEntity<>(merchantOrderVO, headers);
        ResponseEntity<Result> responseEntity = restTemplate.postForEntity(paymentUrl, httpEntity, Result.class);
        Result paymentResult = responseEntity.getBody();
        if (paymentResult.getStatus() != 200) {
            return Result.errorMsg("支付中心订单创建失败，联系管理员");
        }
        return Result.ok(orderId);
    }

    private Result checkOrderToken(SubmitOrderBO submitOrderBO, HttpServletRequest request) {
        //订单幂等性校验

        //加锁
        String lockKey = "LOCK_KEY_" + request.getSession().getId();
//        RLock lock = redissonClient.getLock(lockKey);
//        lock.lock(5, TimeUnit.SECONDS);
//        try {
        String orderTokenKey = Const.redis_order_token + request.getSession().getId();
        String orderToken = redisOperator.get(orderTokenKey);
        if (StringUtils.isEmpty(orderToken)) {
            return Result.errorMsg("orderToken不存在");
        }
        if (!orderToken.equals(submitOrderBO.getToken())) {
            return Result.errorMsg("orderToken不正确");
        }
        redisOperator.del(orderTokenKey);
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

    @PostMapping("notifyMerchantOrderPaid")
    public Integer notifyMerchantOrderPaid(String merchantOrderId) {
        orderService.updateOrderStatus(merchantOrderId, OrderStatusEnum.WAIT_DELIVER.type);
        return HttpStatus.OK.value();
    }

    /**
     * 查询订单详情
     *
     * @param orderId 订单id
     */
    @PostMapping("getPaidOrderInfo")
    public Result getPaidOrderInfo(String orderId) {
        OrderStatus orderStatus = orderService.queryOrderStatusInfo(orderId);
        return Result.ok(orderStatus);
    }
}
