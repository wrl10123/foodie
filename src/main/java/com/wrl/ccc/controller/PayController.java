package com.wrl.ccc.controller;

import com.wrl.ccc.api.Result;
import com.wrl.ccc.api.vo.MerchantOrderVO;
import com.wrl.ccc.api.vo.OrderPayReq;
import com.wrl.ccc.api.vo.OrderVO;
import com.wrl.ccc.core.config.PayConfig;
import com.wrl.ccc.core.enums.OrderStatusEnum;
import com.wrl.ccc.service.OrderService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

/**
 * 支付模块
 */
@RestController
@RequestMapping("pay")
@AllArgsConstructor
public class PayController {

    private final OrderService orderService;

    private final PayConfig payConfig;

    //支付中心的调用地址
    public static final String paymentUrl = "http://payment.t.mukewang.com/foodie-payment/payment/createMerchantOrder";

    //微信支付成功 -> 支付中心 -> 天天吃货
    //回调通知的url（需要外网能够访问得到..............）
    public static final String payReturnUrl = "http://api.ateddy.com:8088/foodie-dev-api/pay/notifyMerchantOrderPaid";

    @PostMapping("payOrder")
    public Result payOrder(@Valid @RequestBody OrderPayReq req) {

        // 1. 获取订单信息，
        OrderVO orderVO = orderService.getOrderInfo(req.getOrderId());
        MerchantOrderVO merchantOrderVO = orderVO.getMerchantOrderVO();
        merchantOrderVO.setReturnUrl(payReturnUrl);

        //1分钱，方便测试
        merchantOrderVO.setAmount(BigDecimal.valueOf(1));

        // 2.发送给对应的第三方，返回相应的数据流给前端。
        // 数据流有多种，例如网页一般返回二维码的数据流，移动端返回调起客户端（支付宝、微信、银行app等等）的数据流
        //todo 省略一大堆
        Result paymentResult = Result.ok();
        if (paymentResult.getStatus() != 200) {
            return Result.errorMsg("支付中心失败，联系管理员");
        }
        return paymentResult;
    }

    /**
     * 支付回调
     */
    @PostMapping("notifyMerchantOrderPaid")
    public Integer notifyMerchantOrderPaid(String merchantOrderId) {
        orderService.updateOrderStatus(merchantOrderId, OrderStatusEnum.WAIT_DELIVER.type);
        return HttpStatus.OK.value();
    }
}
