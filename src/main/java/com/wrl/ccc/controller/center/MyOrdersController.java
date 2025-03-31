package com.wrl.ccc.controller.center;

import com.wrl.ccc.api.PageDto;
import com.wrl.ccc.api.Result;
import com.wrl.ccc.api.vo.OrderStatusCountsVO;
import com.wrl.ccc.controller.BaseController;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户中心/订单管理
 */
@RestController
@RequestMapping("myorders")
public class MyOrdersController extends BaseController {

    /**
     * 查询订单列表
     *
     * @param userId      用户id
     * @param orderStatus 订单状态
     * @param keywords    搜索关键字
     * @param page        当前页数
     * @param pageSize    每页条数
     */
    @PostMapping("query")
    public Result query(@RequestParam("userId") String userId,
                        @RequestParam(value = "orderStatus", defaultValue = "") Integer orderStatus,
                        @RequestParam(value = "keywords", defaultValue = "") String keywords,
                        @RequestParam("page") Integer page,
                        @RequestParam("pageSize") Integer pageSize) {
        if (StringUtils.isBlank(userId)) {
            return Result.errorMsg(null);
        }
        PageDto pagedGridResult = myOrdersService.queryMyOrders(userId, orderStatus, keywords, page, pageSize);
        return Result.ok(pagedGridResult);
    }

    /**
     * 商家发货接口
     *
     * @param orderId 订单id
     */
    @GetMapping("deliver")
    public Result deliver(@RequestParam String orderId) {
        myOrdersService.updateDeliverOrderStatus(orderId);
        return Result.ok();
    }

    /**
     * 用户确认收货
     *
     * @param userId  用户id
     * @param orderId 订单id
     * @return
     */
    @PostMapping("confirmReceive")
    public Result confirmReceive(@RequestParam String userId,
                                 @RequestParam String orderId) {

        Result checkOrder = checkUserOrder(userId, orderId);
        if (checkOrder.getStatus() != HttpStatus.OK.value()) {
            return checkOrder;
        }
        Boolean result = myOrdersService.updateReceiveOrderStatus(orderId);
        if (!result) {
            return Result.errorMsg("订单确认失败");
        }
        return Result.ok();
    }

    /**
     * 用户删除订单
     *
     * @param userId  用户id
     * @param orderId 订单id
     * @return
     */
    @PostMapping("delete")
    public Result delete(@RequestParam String userId,
                         @RequestParam String orderId) {
        Result checkOrder = checkUserOrder(userId, orderId);
        if (checkOrder.getStatus() != HttpStatus.OK.value()) {
            return checkOrder;
        }
        Boolean result = myOrdersService.deleteOrderStatus(userId, orderId);
        if (!result) {
            return Result.errorMsg("订单删除失败");
        }
        return Result.ok();
    }

    /**
     * 查询用户订单个数
     *
     * @param userId 用户id
     */
    @PostMapping("statusCounts")
    public Result statusCounts(@RequestParam String userId) {
        OrderStatusCountsVO orderStatusCounts = myOrdersService.getOrderStatusCounts(userId);
        return Result.ok(orderStatusCounts);
    }

    /**
     * 查询用户中心订单动向
     *
     * @param userId   用户id
     * @param page     当前页数
     * @param pageSize 每页条数
     */
    @PostMapping("trend")
    public Result trend(@RequestParam String userId,
                        @RequestParam Integer page,
                        @RequestParam Integer pageSize) {
        if (StringUtils.isBlank(userId)) {
            return Result.errorMsg(null);
        }
        PageDto orderTrend = myOrdersService.getOrderTrend(userId, page, pageSize);
        return Result.ok(orderTrend);
    }
}
