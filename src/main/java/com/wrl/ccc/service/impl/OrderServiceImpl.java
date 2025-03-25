package com.wrl.ccc.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.json.JSONUtil;
import com.wrl.ccc.api.PageDto;
import com.wrl.ccc.api.PageReq;
import com.wrl.ccc.api.Result;
import com.wrl.ccc.api.req.QueryShopcartReq;
import com.wrl.ccc.api.req.SubmitOrderReq;
import com.wrl.ccc.api.vo.MerchantOrderVO;
import com.wrl.ccc.api.vo.OrderVO;
import com.wrl.ccc.core.Const;
import com.wrl.ccc.core.enums.OrderStatusEnum;
import com.wrl.ccc.core.enums.StatusEnum;
import com.wrl.ccc.core.exception.BizException;
import com.wrl.ccc.core.utils.BigDecimalUtil;
import com.wrl.ccc.core.utils.CookieUtils;
import com.wrl.ccc.core.utils.RedisOperator;
import com.wrl.ccc.repo.OrderItemsRepository;
import com.wrl.ccc.repo.OrderStatusRepository;
import com.wrl.ccc.repo.OrdersRepository;
import com.wrl.ccc.repo.pojo.Items;
import com.wrl.ccc.repo.pojo.ItemsSpec;
import com.wrl.ccc.repo.pojo.OrderItems;
import com.wrl.ccc.repo.pojo.OrderStatus;
import com.wrl.ccc.repo.pojo.Orders;
import com.wrl.ccc.repo.pojo.Shopcart;
import com.wrl.ccc.repo.pojo.UserAddress;
import com.wrl.ccc.service.AddressService;
import com.wrl.ccc.service.ItemService;
import com.wrl.ccc.service.OrderService;
import com.wrl.ccc.service.ShopcartService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@AllArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrdersRepository ordersRepository;
    private final OrderItemsRepository orderItemsRepository;
    private final OrderStatusRepository orderStatusRepository;

    private final ShopcartService shopcartService;
    private final AddressService addressService;
    private final ItemService itemService;

    private final RedisOperator redisOperator;

    @Transactional(propagation = Propagation.REQUIRED)
    @Override
    public Result<String> createOrder(HttpServletRequest request, HttpServletResponse response, SubmitOrderReq req) {
        // 1. 校验订单token
        checkOrderToken(req.getToken(), request.getSession());

        //勾选的商品id
        List<String> submitSpecId = Arrays.stream(req.getItemSpecIds().split(",")).toList();

        // 2. 校验勾选购物车商品
        String userId = req.getUserId();
        QueryShopcartReq shopcartReq = new QueryShopcartReq();
        shopcartReq.setUserId(userId);
        shopcartReq.setItemSpecIdList(submitSpecId);
        PageDto<Shopcart> shopcartPageDto = shopcartService.listShopcart(PageReq.of(shopcartReq, 100));

        //订单中提交的商品列表
        List<Shopcart> submitShopcart = shopcartPageDto.getRows();
        if (CollectionUtil.isEmpty(submitShopcart) || submitSpecId.size() != submitShopcart.size()) {
            return Result.errorMsg("购物车数据异常");
        }

        // 4. 创建订单
        String orderId = createOrder(req, submitShopcart);
        log.info("【创建订单】成功。orderId={}", orderId);

        // 5. 移除购物车中已结算的商品
        for (Shopcart shopcart : submitShopcart) {
            shopcartService.delShopcart(req.getUserId(), shopcart.getSpecId());
        }
        List<Shopcart> shopcartAll = shopcartService.queryShopcartAll(userId);
        CookieUtils.setCookie(request, response, Const.cookie_shopcart, JSONUtil.toJsonStr(shopcartAll), true);

        //todo 方便测试，直接调用支付接口
//        OrderPayReq payReq = new OrderPayReq();
//        payReq.setUserId(userId);
//        payReq.setOrderId(orderId);
//        payController.payOrder(payReq);

        //返回
        return Result.ok(orderId);
    }

    private void checkOrderToken(String paramToken, HttpSession session) {
        //订单幂等性校验

        //加锁
//        String lockKey = "LOCK_KEY_" + request.getSession().getId();
//        RLock lock = redissonClient.getLock(lockKey);
//        lock.lock(5, TimeUnit.SECONDS);
//        try {
        String orderToken = redisOperator.get(Const.redis_order_token + session.getId());
        if (StringUtils.isEmpty(orderToken)) {
            throw new BizException("orderToken不存在");
        }
        if (!orderToken.equals(paramToken)) {
            throw new BizException("orderToken不正确");
        }
        redisOperator.del(Const.redis_order_token + session.getId());
//        } finally {
//            //释放锁
//            try {
//                lock.unlock();
//            } catch (Exception e) {
//                log.warn("订单锁释放异常. msg={}", e.getMessage());
//            }
//        }
    }

    public String createOrder(SubmitOrderReq req, List<Shopcart> shopcartList) {
        //创建一个订单id
        String orderId = IdUtil.getSnowflakeNextIdStr();
        //购物车商品
        Map<String, Shopcart> shopcartMap = shopcartList.stream().collect(Collectors.toMap(Shopcart::getSpecId, Function.identity()));

        //1.保存订单中的商品信息
        BigDecimal totalAmount = BigDecimal.valueOf(0);    //原价
        BigDecimal realPayAmount = BigDecimal.valueOf(0);  //优惠后的实际支付累计
        BigDecimal postAmount = BigDecimal.valueOf(0);     //邮费
        for (Shopcart itemSpec : shopcartList) {
            String itemSplitId = itemSpec.getSpecId();
            //1.1 查询规格的价格详情，获取价格
            ItemsSpec itemsSpec = itemService.queryItemsBySpecId(itemSplitId);

            //从购物车中获取商品
            Shopcart shopcart = shopcartMap.get(itemSplitId);
            int buyCounts = shopcart.getBuyCounts();

            //总价
            totalAmount = BigDecimalUtil.add(totalAmount, BigDecimalUtil.multiply(itemsSpec.getPriceNormal() , BigDecimal.valueOf(buyCounts)));
            //实际支付价格
            realPayAmount = BigDecimalUtil.add(realPayAmount, BigDecimalUtil.multiply(itemsSpec.getPriceDiscount() , BigDecimal.valueOf(buyCounts)));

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
            orderItem.setBuyCounts(buyCounts);
            orderItem.setItemSpecId(itemSplitId);
            orderItem.setItemSpecName(itemsSpec.getName());
            orderItem.setPrice(itemsSpec.getPriceDiscount());
            orderItemsRepository.save(orderItem);

            //1.4 在用户提交订单以后，要扣除相应库存
            itemService.decreaseItemSpecStock(itemSplitId, buyCounts);
        }

        String userId = req.getUserId();
        UserAddress address = addressService.queryUserAddress(userId, req.getAddressId());

        //2.保存订单
        Orders newOrder = new Orders();
        newOrder.setId(orderId);
        newOrder.setUserId(userId);
        newOrder.setReceiverName(address.getReceiver());
        newOrder.setReceiverMobile(address.getMobile());
        newOrder.setReceiverAddress(address.getProvince() + address.getCity() + address.getDistrict() + address.getDetail());
        newOrder.setTotalAmount(totalAmount);
        newOrder.setRealPayAmount(realPayAmount);
        newOrder.setPostAmount(postAmount);
        newOrder.setPayMethod(req.getPayMethod());
        newOrder.setLeftMsg(req.getLeftMsg());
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


        //5.构建自定义订单vo
//        OrderVO orderVO = new OrderVO();
//        orderVO.setOrderId(orderId);
//        orderVO.setMerchantOrderVO(merchantOrderVO);
//        orderVO.setToBeRemoveShopcartList(        //已勾选的购物车商品
//                shopcartList.stream()
//                        .filter(e -> itemSplitIds.contains(req.getItemSpecIds()))
//                        .toList());
        return orderId;
    }

    @Override
    public OrderVO getOrderInfo(String orderId) {
        Orders orders = ordersRepository.getById(orderId);

        MerchantOrderVO merchantOrderVO = new MerchantOrderVO();
        merchantOrderVO.setMerchantOrderId(orderId);
        merchantOrderVO.setMerchantUserId(orders.getUserId());
        //实际支付金额+邮费
        merchantOrderVO.setAmount(BigDecimalUtil.add(orders.getRealPayAmount() , orders.getPostAmount()));
        merchantOrderVO.setPayMethod(orders.getPayMethod());

        OrderVO orderVO = new OrderVO();
        orderVO.setMerchantOrderVO(merchantOrderVO);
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
