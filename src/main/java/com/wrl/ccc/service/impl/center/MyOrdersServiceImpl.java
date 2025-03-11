package com.wrl.ccc.service.impl.center;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wrl.ccc.api.PageDto;
import com.wrl.ccc.api.vo.MyOrdersVO;
import com.wrl.ccc.api.vo.MySubOrderItemVO;
import com.wrl.ccc.api.vo.OrderStatusCountsVO;
import com.wrl.ccc.core.enums.OrderStatusEnum;
import com.wrl.ccc.core.enums.StatusEnum;
import com.wrl.ccc.repo.OrderItemsRepository;
import com.wrl.ccc.repo.OrderStatusRepository;
import com.wrl.ccc.repo.OrdersRepository;
import com.wrl.ccc.repo.mapper.OrdersMapper;
import com.wrl.ccc.repo.pojo.OrderItems;
import com.wrl.ccc.repo.pojo.OrderStatus;
import com.wrl.ccc.repo.pojo.Orders;
import com.wrl.ccc.service.center.MyOrdersService;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@AllArgsConstructor
@Service
public class MyOrdersServiceImpl implements MyOrdersService {

    private final OrdersMapper ordersMapper;

    private final OrdersRepository ordersRepository;
    private final OrderItemsRepository orderItemsRepository;
    private final OrderStatusRepository orderStatusRepository;

    @Transactional(propagation = Propagation.SUPPORTS)
    @Override
    public PageDto<MyOrdersVO>  queryMyOrders(String userId, Integer orderStatus, String keywords, Integer pageNo, Integer pageSize) {
        Page<Orders> page = Page.of(pageNo, pageSize);
        //扩展。根据关键字查询
        if (StringUtils.isNotBlank(keywords)) {
            return queryMyOrders2(userId, orderStatus, keywords, page);
        }
        IPage<MyOrdersVO> pageData = ordersMapper.queryMyOrders(userId, orderStatus, page);
        return PageDto.of(pageData.getTotal(), pageData.getRecords());

    }

    /**
     * todo 未完成
     * 来个扩展，添加订单模糊搜索功能，如果是在业务逻辑中完成查询
     * 1. 查询拿到orderList
     * 2. 根据orderIdList查询订单item
     * 3. 组装MyOrdersVO的list
     *
     * @param userId
     * @param orderStatus
     * @param keywords
     */
    private PageDto<MyOrdersVO>  queryMyOrders2(String userId, Integer orderStatus, String keywords, Page<Orders> page) {
        //根据用户id查询订单
        List<Orders> orderList = ordersRepository.lambdaQuery()
                .eq(Orders::getUserId, userId)
                .eq(Orders::getIsDelete, StatusEnum.NO.type)
//                .eq(orderStatus != null, Orders::get, orderStatus)
                .orderByDesc(Orders::getUpdatedTime)
                .list();

        List<String> orderIdList = orderList.stream()
                .map(Orders::getId)
                .collect(Collectors.toList());

        //查询订单状态
        List<OrderStatus> orderStatusList = orderStatusRepository.lambdaQuery()
                .in(OrderStatus::getOrderId, orderIdList)
                .list();
        Map<String, Integer> orderStatusMap = orderStatusList
                .stream().collect(Collectors.toMap(OrderStatus::getOrderId, OrderStatus::getOrderStatus));

        //查询订单item
        List<OrderItems> orderItemList = orderItemsRepository.lambdaQuery()
                .in(OrderItems::getOrderId, orderIdList)
                .like(OrderItems::getItemName, keywords)
                .list();

        //组装vo
        List<MyOrdersVO> myOrdersVOS = transferOrdersVO(orderList, orderItemList, orderStatusMap);
        return PageDto.of(page.getTotal(), myOrdersVOS);
    }

    //花里胡哨的order转orderVO
    private List<MyOrdersVO> transferOrdersVO(List<Orders> orderList,
                                              List<OrderItems> orderItemList,
                                              Map<String, Integer> orderStatusMap) {
        Set<String> orderIdSet = orderItemList.stream()
                .map(OrderItems::getOrderId).
                collect(Collectors.toSet());
        //过滤 -> 这个order有item才组装vo
        return orderList.stream()
                .filter(e -> orderIdSet.contains(e.getId()))
                .map(e -> {
                    MyOrdersVO ordersVO = new MyOrdersVO();
                    BeanUtils.copyProperties(e, ordersVO);
                    ordersVO.setOrderId(e.getId());
                    ordersVO.setOrderStatus(orderStatusMap.get(e.getId()));
                    ordersVO.setSubOrderItemList(orderItemInfo(e.getId(), orderItemList));
                    return ordersVO;
                }).collect(Collectors.toList());
    }

    //花里胡哨的orderItems转orderItemsVO
    private List<MySubOrderItemVO> orderItemInfo(String orderId, List<OrderItems> orderItemList) {
        return orderItemList.stream()
                .filter(e -> orderId.equals(e.getOrderId()))
                .map(e -> {
                    MySubOrderItemVO orderItemVO = new MySubOrderItemVO();
                    BeanUtils.copyProperties(e, orderItemVO);
                    return orderItemVO;
                }).collect(Collectors.toList());
    }

    @Transactional(propagation = Propagation.REQUIRED)
    @Override
    public void updateDeliverOrderStatus(String orderId) {
        orderStatusRepository.lambdaUpdate()
                .eq(OrderStatus::getOrderId, orderId)
                .eq(OrderStatus::getOrderStatus, OrderStatusEnum.WAIT_DELIVER.type)
                .set(OrderStatus::getOrderStatus, OrderStatusEnum.WAIT_RECEIVE.type)
                .set(OrderStatus::getDeliverTime, new Date())
                .update();
    }

    @Transactional(propagation = Propagation.SUPPORTS)
    @Override
    public Orders queryMyOrder(String userId, String orderId) {
        return ordersRepository.lambdaQuery()
                .eq(Orders::getId, orderId)
                .eq(Orders::getUserId, userId)
                .eq(Orders::getIsDelete, StatusEnum.NO.type)
                .one();
    }

    @Transactional(propagation = Propagation.REQUIRED)
    @Override
    public Boolean updateReceiveOrderStatus(String orderId) {
        orderStatusRepository.lambdaUpdate()
                .eq(OrderStatus::getOrderId, orderId)
                .eq(OrderStatus::getOrderStatus, OrderStatusEnum.WAIT_RECEIVE.type)
                .set(OrderStatus::getOrderStatus, OrderStatusEnum.SUCCESS.type)
                .set(OrderStatus::getSuccessTime, new Date())
                .update();

        return true;
    }

    @Transactional(propagation = Propagation.SUPPORTS)
    @Override
    public Boolean deleteOrderStatus(String userId, String orderId) {
        ordersRepository.lambdaUpdate()
                .eq(Orders::getId, orderId)
                .eq(Orders::getUserId, userId)
                .set(Orders::getIsDelete, StatusEnum.YES.type)
                .set(Orders::getUpdatedTime, new Date())
                .update();

        return true;
    }

    @Transactional(propagation = Propagation.SUPPORTS)
    @Override
    public OrderStatusCountsVO getOrderStatusCounts(String userId) {
        Map<String, Object> map = new HashMap<>();
        map.put("userId", userId);
        map.put("orderStatus", OrderStatusEnum.WAIT_PAY.type);
//        int waitPay = customOrdersMapper.getMyOrderStatusCounts(map);
//        map.put("orderStatus", OrderStatusEnum.WAIT_DELIVER.type);
//        int waitDeliver = customOrdersMapper.getMyOrderStatusCounts(map);
//        map.put("orderStatus", OrderStatusEnum.WAIT_RECEIVE.type);
//        int waitReceive = customOrdersMapper.getMyOrderStatusCounts(map);
//        map.put("orderStatus", OrderStatusEnum.SUCCESS.type);
//        map.put("isComment", StatusEnum.YES.type);
//        int success = customOrdersMapper.getMyOrderStatusCounts(map);
//        return new OrderStatusCountsVO(waitPay, waitDeliver, waitReceive, success);
        return new OrderStatusCountsVO(0, 0, 0, 0);
    }

    @Transactional(propagation = Propagation.SUPPORTS)
    @Override
    public PageDto getOrderTrend(String userId, Integer pageNo, Integer pageSize) {
        IPage<Orders> page = Page.of(pageNo, pageSize);
        IPage<OrderStatus> pageData = ordersMapper.getMyOrderTrend(userId, page);
        return PageDto.of(pageData.getTotal(), pageData.getRecords());
    }


}
