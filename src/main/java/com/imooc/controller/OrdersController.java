package com.imooc.controller;

import com.imooc.enums.OrderStatusEnum;
import com.imooc.enums.PayMethodEnum;
import com.imooc.repo.pojo.OrderStatus;
import com.imooc.repo.pojo.bo.ShopcartBO;
import com.imooc.repo.pojo.bo.SubmitOrderBO;
import com.imooc.repo.pojo.vo.MerchantOrderVO;
import com.imooc.repo.pojo.vo.OrderVO;
import com.imooc.service.OrderService;
import com.imooc.utils.CookieUtils;
import com.imooc.utils.IMOOCJSONResult;
import com.imooc.utils.JsonUtils;
import com.imooc.utils.RedisOperator;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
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

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Slf4j
@Api(value = "订单相关接口", tags = {"订单相关api"})
@RestController
@RequestMapping("orders")
public class OrdersController extends BaseController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private RedisOperator redisOperator;

    @Autowired
    private RedissonClient redissonClient;

    private static final String ORDER_TOKEN = "ORDER_TOKEN:";

    @ApiOperation(value = "获取订单token", notes = "获取订单token", httpMethod = "POST")
    @PostMapping("getOrderToken")
    public IMOOCJSONResult getOrderToken(HttpSession session) {
        String token = UUID.randomUUID().toString();
        redisOperator.set(ORDER_TOKEN + session.getId(), token, 60 * 10);
        return IMOOCJSONResult.ok(token);
    }

    @ApiOperation(value = "创建订单", notes = "创建订单", httpMethod = "POST")
    @PostMapping("create")
    public IMOOCJSONResult create(@RequestBody SubmitOrderBO submitOrderBO,
                                  HttpServletRequest request,
                                  HttpServletResponse response) {
        log.info("创建订单. req={}", submitOrderBO);

        //校验token
        IMOOCJSONResult checkOrderTokenResult = checkOrderToken(submitOrderBO, request);
        if (!checkOrderTokenResult.isOK()) {
            return checkOrderTokenResult;
        }

        if (!submitOrderBO.getPayMethod().equals(PayMethodEnum.WEIXIN.type)
                && !submitOrderBO.getPayMethod().equals(PayMethodEnum.ALIPAY.type)) {
            return IMOOCJSONResult.errorMsg("支付方式不支持");
        }
        String userId = submitOrderBO.getUserId();
        String shopcartListCache = redisOperator.get(FOODIE_SHOPCART + ":" + userId);
        if (StringUtils.isBlank(shopcartListCache)) {
            return IMOOCJSONResult.errorMsg("购物车数据异常");
        }
        List<ShopcartBO> shopcartList = JsonUtils.jsonToList(shopcartListCache, ShopcartBO.class);

        //1. 创建订单
        OrderVO order = orderService.createOrder(submitOrderBO, shopcartList);
        String orderId = order.getOrderId();

        log.info("【创建订单】");
        //2. 移除购物车中已结算的商品
        shopcartList.removeAll(order.getToBeRemoveShopcartList());
        redisOperator.set(FOODIE_SHOPCART + ":" + userId, JsonUtils.objectToJson(shopcartList));
        CookieUtils.setCookie(request, response, FOODIE_SHOPCART, JsonUtils.objectToJson(shopcartList), true);

        //3. 向支付中心发送当前订单，用于保存支付中心订单数据
        MerchantOrderVO merchantOrderVO = order.getMerchantOrderVO();
        merchantOrderVO.setReturnUrl(payReturnUrl);

        //1分钱，方便测试
        merchantOrderVO.setAmount(1);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.add("imoocUserId", "com/imooc");
        headers.add("password", "com/imooc");
        HttpEntity<MerchantOrderVO> httpEntity = new HttpEntity<>(merchantOrderVO, headers);
        ResponseEntity<IMOOCJSONResult> responseEntity =
                restTemplate.postForEntity(paymentUrl, httpEntity, IMOOCJSONResult.class);
        IMOOCJSONResult paymentResult = responseEntity.getBody();
        if (paymentResult.getStatus() != 200) {
            return IMOOCJSONResult.errorMsg("支付中心订单创建失败，联系管理员");
        }
        return IMOOCJSONResult.ok(orderId);
    }

    private IMOOCJSONResult checkOrderToken(SubmitOrderBO submitOrderBO, HttpServletRequest request) {
        //订单幂等性校验

        //加锁
        String lockKey = "LOCK_KEY_" + request.getSession().getId();
        RLock lock = redissonClient.getLock(lockKey);
        lock.lock(5, TimeUnit.SECONDS);
        try {
            String orderTokenKey = ORDER_TOKEN + request.getSession().getId();
            String orderToken = redisOperator.get(orderTokenKey);
            if (StringUtils.isEmpty(orderToken)) {
                return IMOOCJSONResult.errorMsg("orderToken不存在");
            }
            if (!orderToken.equals(submitOrderBO.getToken())) {
                return IMOOCJSONResult.errorMsg("orderToken不正确");
            }
            redisOperator.del(orderTokenKey);
        } finally {
            //释放锁
            try {
                lock.unlock();
            } catch (Exception e) {
                log.warn("订单锁释放异常. msg={}", e.getMessage());
            }
        }
        return IMOOCJSONResult.ok();
    }

    @PostMapping("notifyMerchantOrderPaid")
    public Integer notifyMerchantOrderPaid(String merchantOrderId) {
        orderService.updateOrderStatus(merchantOrderId, OrderStatusEnum.WAIT_DELIVER.type);
        return HttpStatus.OK.value();
    }

    @ApiOperation(value = "查询订单详情", httpMethod = "POST")
    @PostMapping("getPaidOrderInfo")
    public IMOOCJSONResult getPaidOrderInfo(String orderId) {
        OrderStatus orderStatus = orderService.queryOrderStatusInfo(orderId);
        return IMOOCJSONResult.ok(orderStatus);
    }
}
