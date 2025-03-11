package com.wrl.ccc.service.impl;

import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import com.wrl.ccc.api.bo.ShopcartBO;
import com.wrl.ccc.api.bo.SubmitOrderBO;
import com.wrl.ccc.api.vo.MerchantOrderVO;
import com.wrl.ccc.api.vo.OrderVO;
import com.wrl.ccc.core.enums.OrderStatusEnum;
import com.wrl.ccc.core.enums.StatusEnum;
import com.wrl.ccc.repo.OrderItemsRepository;
import com.wrl.ccc.repo.OrderStatusRepository;
import com.wrl.ccc.repo.OrdersRepository;
import com.wrl.ccc.repo.pojo.Items;
import com.wrl.ccc.repo.pojo.ItemsSpec;
import com.wrl.ccc.repo.pojo.OrderItems;
import com.wrl.ccc.repo.pojo.OrderStatus;
import com.wrl.ccc.repo.pojo.Orders;
import com.wrl.ccc.repo.pojo.UserAddress;
import com.wrl.ccc.service.AddressService;
import com.wrl.ccc.service.ItemService;
import com.wrl.ccc.service.OrderService;
import lombok.AllArgsConstructor;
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

    private final OrdersRepository ordersRepository;
    private final OrderItemsRepository orderItemsRepository;
    private final OrderStatusRepository orderStatusRepository;

    private final AddressService addressService;
    private final ItemService itemService;

    @Transactional(propagation = Propagation.REQUIRED)
    @Override
    public OrderVO createOrder(SubmitOrderBO submitOrderBO, List<ShopcartBO> shopcartList) {
        String userId = submitOrderBO.getUserId();
        //获取用户地址详细信息
        UserAddress address = addressService.queryUserAddress(
                userId, submitOrderBO.getAddressId());
        //创建一个订单id
        String orderId = IdUtil.getSnowflakeNextIdStr();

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
            orderItem.setId(IdUtil.getSnowflakeNextIdStr());
            orderItem.setOrderId(orderId);
            orderItem.setItemId(itemId);
            orderItem.setItemName(item.getItemName());
            orderItem.setItemImg(imgUrl);
            orderItem.setBuyCounts(Integer.valueOf(buyCounts));
            orderItem.setItemSpecId(itemSplitId);
            orderItem.setItemSpecName(itemsSpec.getName());
            orderItem.setPrice(itemsSpec.getPriceDiscount());
            orderItemsRepository.save(orderItem);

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
        ordersRepository.save(newOrder);

        //3.保存订单状态
        OrderStatus orderStatus = new OrderStatus();
        orderStatus.setOrderId(orderId);
        orderStatus.setOrderStatus(OrderStatusEnum.WAIT_PAY.type);
        orderStatus.setCreatedTime(new Date());
        orderStatusRepository.save(orderStatus);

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
        orderStatusRepository.lambdaUpdate()
                .eq(OrderStatus::getOrderId, orderId)
                .set(OrderStatus::getOrderStatus, orderStatus)
                .set(OrderStatus::getPayTime, new Date())
                .update();
    }

    @Transactional(propagation = Propagation.SUPPORTS)
    @Override
    public OrderStatus queryOrderStatusInfo(String orderId) {
        return orderStatusRepository.getById(orderId);
    }

    @Transactional(propagation = Propagation.REQUIRED)
    @Override
    public void closeOrder() {
        //查询所有未付款订单，判断超时（1天）
        List<OrderStatus> orderStatusList = orderStatusRepository.lambdaQuery()
                .eq(OrderStatus::getOrderStatus, OrderStatusEnum.WAIT_PAY.type)
                .list();

        for (OrderStatus orderStatus : orderStatusList) {
            Date createdTime = orderStatus.getCreatedTime();
            long days = DateUtil.between(createdTime, new Date(), DateUnit.DAY);
            if (days >= 1) {
                closeOrderInfo(orderStatus.getOrderId());
            }
        }
    }


    private void closeOrderInfo(String orderId) {
        orderStatusRepository.lambdaUpdate()
                .eq(OrderStatus::getOrderId, orderId)
                .set(OrderStatus::getOrderStatus, OrderStatusEnum.CLOSE.type)
                .set(OrderStatus::getCloseTime, new Date())
                .update();
    }


}
