package com.imooc.controller.center;

import com.imooc.controller.BaseController;
import com.imooc.repo.pojo.vo.OrderStatusCountsVO;
import com.imooc.utils.IMOOCJSONResult;
import com.imooc.utils.PageDto;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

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
    public IMOOCJSONResult query(@RequestParam String userId,
                                 @RequestParam Integer orderStatus,
                                 @RequestParam String keywords,
                                 @RequestParam Integer page,
                                 @RequestParam Integer pageSize) {
        if (StringUtils.isBlank(userId)) {
            return IMOOCJSONResult.errorMsg(null);
        }
        PageDto pagedGridResult = myOrdersService.queryMyOrders(userId, orderStatus, keywords, page, pageSize);
        return IMOOCJSONResult.ok(pagedGridResult);
    }

    /**
     * 商家发货接口
     *
     * @param orderId 订单id
     */
    @GetMapping("deliver")
    public IMOOCJSONResult deliver(@RequestParam String orderId) {
        myOrdersService.updateDeliverOrderStatus(orderId);
        return IMOOCJSONResult.ok();
    }

    /**
     * 用户确认收货
     *
     * @param userId  用户id
     * @param orderId 订单id
     * @return
     */
    @PostMapping("confirmReceive")
    public IMOOCJSONResult confirmReceive(@RequestParam String userId,
                                          @RequestParam String orderId) {

        IMOOCJSONResult checkOrder = checkUserOrder(userId, orderId);
        if (checkOrder.getStatus() != HttpStatus.OK.value()) {
            return checkOrder;
        }
        Boolean result = myOrdersService.updateReceiveOrderStatus(orderId);
        if (!result) {
            return IMOOCJSONResult.errorMsg("订单确认失败");
        }
        return IMOOCJSONResult.ok();
    }

    /**
     * 用户删除订单
     *
     * @param userId  用户id
     * @param orderId 订单id
     * @return
     */
    @PostMapping("delete")
    public IMOOCJSONResult delete(@RequestParam String userId,
                                  @RequestParam String orderId) {
        IMOOCJSONResult checkOrder = checkUserOrder(userId, orderId);
        if (checkOrder.getStatus() != HttpStatus.OK.value()) {
            return checkOrder;
        }
        Boolean result = myOrdersService.deleteOrderStatus(userId, orderId);
        if (!result) {
            return IMOOCJSONResult.errorMsg("订单删除失败");
        }
        return IMOOCJSONResult.ok();
    }

    /**
     * 查询用户订单个数
     *
     * @param userId 用户id
     */
    @PostMapping("statusCounts")
    public IMOOCJSONResult statusCounts(@RequestParam String userId) {
        OrderStatusCountsVO orderStatusCounts = myOrdersService.getOrderStatusCounts(userId);
        return IMOOCJSONResult.ok(orderStatusCounts);
    }

    /**
     * 查询用户中心订单动向
     *
     * @param userId   用户id
     * @param page     当前页数
     * @param pageSize 每页条数
     */
    @PostMapping("trend")
    public IMOOCJSONResult trend(@RequestParam String userId,
                                 @RequestParam Integer page,
                                 @RequestParam Integer pageSize) {
        if (StringUtils.isBlank(userId)) {
            return IMOOCJSONResult.errorMsg(null);
        }
        PageDto orderTrend = myOrdersService.getOrderTrend(userId, page, pageSize);
        return IMOOCJSONResult.ok(orderTrend);
    }
}
