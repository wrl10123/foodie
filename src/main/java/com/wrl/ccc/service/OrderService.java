package com.wrl.ccc.service;

import com.wrl.ccc.api.bo.ShopcartBO;
import com.wrl.ccc.api.bo.SubmitOrderBO;
import com.wrl.ccc.api.vo.OrderVO;
import com.wrl.ccc.repo.pojo.OrderStatus;

import java.util.List;

public interface OrderService {

    /**
     * 用于创建订单相关信息
     *
     * @param submitOrderBO
     * @param shopcartList
     * @return
     */
    String createOrder(SubmitOrderBO submitOrderBO, List<ShopcartBO> shopcartList);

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
