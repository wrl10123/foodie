package com.wrl.ccc.service.center;

import com.wrl.ccc.api.PageDto;
import com.wrl.ccc.api.vo.MyOrdersVO;
import com.wrl.ccc.api.vo.OrderStatusCountsVO;
import com.wrl.ccc.repo.pojo.Orders;

public interface MyOrdersService {

    /**
     * 查询用户所有订单
     *
     * @param userId
     * @return
     */
    PageDto<MyOrdersVO> queryMyOrders(String userId, Integer orderStatus,
                                      String keywords, Integer page, Integer pageSize);

    /**
     * 更新订单状态： 已付款 --> 已发货
     *
     * @param orderId
     */
    void updateDeliverOrderStatus(String orderId);


    /**
     * 查询用户单个订单
     *
     * @param userId
     * @param orderId
     * @return
     */
    Orders queryMyOrder(String userId, String orderId);

    /**
     * 更新订单状态： 确认收货
     *
     * @param orderId
     * @return
     */
    Boolean updateReceiveOrderStatus(String orderId);

    /**
     * 删除订单（逻辑删除）
     *
     * @param userId
     * @param orderId
     * @return
     */
    Boolean deleteOrderStatus(String userId, String orderId);

    /**
     * 查询用户订单数
     *
     * @param userId
     * @return
     */
    OrderStatusCountsVO getOrderStatusCounts(String userId);

    /**
     * 获取订单的动向
     *
     * @param userId
     * @param page
     * @param pageSize
     * @return
     */
    PageDto getOrderTrend(String userId, Integer page, Integer pageSize);
}
