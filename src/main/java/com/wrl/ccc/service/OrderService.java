package com.wrl.ccc.service;

import com.wrl.ccc.api.Result;
import com.wrl.ccc.api.req.SubmitOrderReq;
import com.wrl.ccc.api.vo.OrderVO;
import com.wrl.ccc.repo.pojo.OrderStatus;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public interface OrderService {


    /**
     * 用于创建订单相关信息
     */
    Result<String> createOrder(HttpServletRequest request, HttpServletResponse response, SubmitOrderReq req);

    /**
     * 查看订单详情
     */
    OrderVO getOrderInfo(String orderId);

    /**
     * 修改订单状态
     *
     * @param orderId
     * @param orderStatus
     */
    void updateOrderStatus(String orderId, Integer orderStatus);

    /**
     * 查询订单状态
     *
     * @param orderId
     * @return
     */
    OrderStatus queryOrderStatusInfo(String orderId);

    /**
     * 关闭超时未支付订单
     */
    void closeOrder();

}
