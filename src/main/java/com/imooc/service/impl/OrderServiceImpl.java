package com.imooc.service.impl;

import com.imooc.enums.OrderStatusEnum;
import com.imooc.enums.StatusEnum;
import com.imooc.repo.mapper.OrderItemsMapper;
import com.imooc.repo.mapper.OrderStatusMapper;
import com.imooc.repo.mapper.OrdersMapper;
import com.imooc.repo.pojo.es.Items;
import com.imooc.repo.pojo.ItemsSpec;
import com.imooc.repo.pojo.OrderItems;
import com.imooc.repo.pojo.OrderStatus;
import com.imooc.repo.pojo.Orders;
import com.imooc.repo.pojo.UserAddress;
import com.imooc.repo.pojo.bo.ShopcartBO;
import com.imooc.repo.pojo.bo.SubmitOrderBO;
import com.imooc.repo.pojo.vo.MerchantOrderVO;
import com.imooc.repo.pojo.vo.OrderVO;
import com.imooc.service.AddressService;
import com.imooc.service.ItemService;
import com.imooc.service.OrderService;
import com.imooc.utils.DateUtils;
import lombok.AllArgsConstructor;
import org.n3r.idworker.Sid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrdersMapper ordersMapper;
    private final OrderItemsMapper orderItemsMapper;
    private final OrderStatusMapper orderStatusMapper;
    @Autowired
    private Sid sid;
    @Autowired
    private AddressService addressService;
    @Autowired
    private ItemService itemService;

    @Transactional(propagation = Propagation.REQUIRED)
    @Override
    public OrderVO createOrder(SubmitOrderBO submitOrderBO, List<ShopcartBO> shopcartList) {
        String userId = submitOrderBO.getUserId();
        //获取用户地址详细信息
        UserAddress address = addressService.queryUserAddress(
                userId, submitOrderBO.getAddressId());
        //创建一个订单id
        String orderId = sid.nextShort();

        //1.循环根据itemSpecIds保存订单中的商品信息
        String[] itemSplitIdArr = submitOrderBO.getItemSpecIds().split(",");
        Integer totalAmount = 0;    //原价
        Integer realPayAmount = 0;  //优惠后的实际支付累计
        Integer postAmount = 0;     //邮费
        List<ShopcartBO> toBeRemoveShopcartList = new ArrayList<>();
        for (String itemSplitId : itemSplitIdArr) {
            //1.1 根据规格id，查询规格的价格详情，获取价格
            ItemsSpec itemsSpec = itemService.queryItemsBySpecId(itemSplitId);

            //从缓存中拿到的购物车列表
            ShopcartBO shopcartBO = shopcartList.stream()
                    .filter(e -> e.getSpecId().equals(itemSplitId))
                    .collect(Collectors.toList())
                    .get(0);
            int buyCounts = shopcartBO.getBuyCounts();
            toBeRemoveShopcartList.add(shopcartBO);

            totalAmount += itemsSpec.getPriceNormal() * buyCounts;
            realPayAmount += itemsSpec.getPriceDiscount() * buyCounts;

            //1.2 获取商品信息、商品图片
            String itemId = itemsSpec.getItemId();
            Items item = itemService.queryItemById(itemId);
            String imgUrl = itemService.queryItemMainImgById(itemId);

            //1.3 保存子订单数据到数据库
            OrderItems orderItem = new OrderItems();
            orderItem.setId(sid.nextShort());
            orderItem.setOrderId(orderId);
            orderItem.setItemId(itemId);
            orderItem.setItemName(item.getItemName());
            orderItem.setItemImg(imgUrl);
            orderItem.setBuyCounts(buyCounts);
            orderItem.setItemSpecId(itemSplitId);
            orderItem.setItemSpecName(itemsSpec.getName());
            orderItem.setPrice(itemsSpec.getPriceDiscount());
            orderItemsMapper.insert(orderItem);

            //1.4 在用户提交订单以后，要扣除相应库存
            itemService.decreaseItemSpecStock(itemSplitId, buyCounts);

        }
        //2.保存订单
        Orders newOrder = new Orders();
        newOrder.setId(orderId);
        newOrder.setUserId(userId);
        newOrder.setReceiverName(address.getReceiver());
        newOrder.setReceiverMobile(address.getMobile());
        newOrder.setReceiverAddress(address.getProvince()
                + address.getCity() + address.getDistrict() + address.getDetail());
        newOrder.setTotalAmount(totalAmount);
        newOrder.setRealPayAmount(realPayAmount);
        newOrder.setPostAmount(postAmount);
        newOrder.setPayMethod(submitOrderBO.getPayMethod());
        newOrder.setLeftMsg(submitOrderBO.getLeftMsg());
        newOrder.setIsComment(StatusEnum.NO.type);
        newOrder.setIsDelete(StatusEnum.NO.type);
        newOrder.setCreatedTime(new Date());
        newOrder.setUpdatedTime(new Date());
        ordersMapper.insert(newOrder);

        //3.保存订单状态
        OrderStatus orderStatus = new OrderStatus();
        orderStatus.setOrderId(orderId);
        orderStatus.setOrderStatus(OrderStatusEnum.WAIT_PAY.type);
        orderStatus.setCreatedTime(new Date());
        orderStatusMapper.insert(orderStatus);

        //4.构建商户订单，用于传给支付中心
        MerchantOrderVO merchantOrderVO = new MerchantOrderVO();
        merchantOrderVO.setMerchantOrderId(orderId);
        merchantOrderVO.setMerchantUserId(userId);
        merchantOrderVO.setAmount(realPayAmount + postAmount);
        merchantOrderVO.setPayMethod(submitOrderBO.getPayMethod());

        //5.构建自定义订单vo
        OrderVO orderVO = new OrderVO();
        orderVO.setOrderId(orderId);
        orderVO.setMerchantOrderVO(merchantOrderVO);
        orderVO.setToBeRemoveShopcartList(toBeRemoveShopcartList);
        return orderVO;
    }

    @Transactional(propagation = Propagation.REQUIRED)
    @Override
    public void updateOrderStatus(String orderId, Integer orderStatus) {
        OrderStatus paidStatus = new OrderStatus();
        paidStatus.setOrderId(orderId);
        paidStatus.setOrderStatus(orderStatus);
        paidStatus.setPayTime(new Date());
        orderStatusMapper.updateByPrimaryKeySelective(paidStatus);
    }

    @Transactional(propagation = Propagation.SUPPORTS)
    @Override
    public OrderStatus queryOrderStatusInfo(String orderId) {
        return orderStatusMapper.selectByPrimaryKey(orderId);
    }

    @Transactional(propagation = Propagation.REQUIRED)
    @Override
    public void closeOrder() {
        //查询所有未付款订单，判断超时（1天）
        OrderStatus queryOrder = new OrderStatus();
        queryOrder.setOrderStatus(OrderStatusEnum.WAIT_PAY.type);
        List<OrderStatus> orderStatusList = orderStatusMapper.select(queryOrder);
        for (OrderStatus orderStatus : orderStatusList) {
            Date createdTime = orderStatus.getCreatedTime();
            int days = DateUtils.daysBetween(createdTime, new Date());
            if (days >= 1) {
                closeOrderInfo(orderStatus.getOrderId());
            }
        }
    }

    private void closeOrderInfo(String orderId) {
        OrderStatus close = new OrderStatus();
        close.setOrderId(orderId);
        close.setOrderStatus(OrderStatusEnum.CLOSE.type);
        close.setCloseTime(new Date());
        orderStatusMapper.updateByPrimaryKeySelective(close);
    }


}
