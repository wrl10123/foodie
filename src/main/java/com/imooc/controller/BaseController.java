package com.imooc.controller;

import com.imooc.repo.pojo.Orders;
import com.imooc.repo.pojo.Users;
import com.imooc.repo.pojo.vo.UsersVO;
import com.imooc.service.center.MyOrdersService;
import com.imooc.utils.IMOOCJSONResult;
import com.imooc.utils.RedisOperator;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class BaseController {

    public static final String FOODIE_SHOPCART = "shopcart";
    public static final String ERROR_IMG_FILE = "图片格式不正确";

    public static final Integer COMMENT_PAGE_SIZE = 10;
    public static final Integer SEARCH_PAGE_SIZE = 20;

    public static final String REDIS_USER_TOKEN = "REDIS_USER_TOKEN";

    //支付中心的调用地址
    public static final String paymentUrl = "http://payment.t.mukewang.com/foodie-payment/payment/createMerchantOrder";

    //微信支付成功 -> 支付中心 -> 天天吃货
    //回调通知的url（需要外网能够访问得到..............）
    public static final String payReturnUrl = "http://api.z.alone-annie.com:8088/foodie-dev-api/orders/notifyMerchantOrderPaid";

    @Autowired
    public MyOrdersService myOrdersService;
    @Autowired
    private RedisOperator redisOperator;

    /**
     * 校验订单是否存在
     *
     * @param userId
     * @param orderId
     * @return
     */
    public IMOOCJSONResult checkUserOrder(String userId, String orderId) {
        Orders orders = myOrdersService.queryMyOrder(userId, orderId);
        if (orders == null) {
            return IMOOCJSONResult.errorMsg("订单不存在");
        }
        return IMOOCJSONResult.ok(orders);
    }

    /**
     * @param result
     * @return
     */
    public Map<String, String> getErrors(BindingResult result) {
        Map<String, String> errorMap = new HashMap<>();
        List<FieldError> errorList = result.getFieldErrors();
        for (FieldError error : errorList) {
            //发送验证错误对应的某一个属性
            String errorField = error.getField();
            //验证错误的信息
            String defaultMessage = error.getDefaultMessage();
            errorMap.put(errorField, defaultMessage);
        }
        return errorMap;
    }

    /**
     * @param userResult
     * @return
     */
    public UsersVO setTokenUser(Users userResult) {
        //存入redis
        String uuid = UUID.randomUUID().toString().trim();
        redisOperator.set(REDIS_USER_TOKEN + ":" + userResult.getId(), uuid);

        UsersVO usersVO = new UsersVO();
        BeanUtils.copyProperties(userResult, usersVO);
        usersVO.setUserUniqueToken(uuid);
        return usersVO;
    }
}
