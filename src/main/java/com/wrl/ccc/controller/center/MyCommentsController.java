package com.wrl.ccc.controller.center;

import com.wrl.ccc.api.PageDto;
import com.wrl.ccc.api.Result;
import com.wrl.ccc.api.req.center.OrderItemsCommentsReq;
import com.wrl.ccc.controller.BaseController;
import com.wrl.ccc.core.enums.StatusEnum;
import com.wrl.ccc.repo.pojo.OrderItems;
import com.wrl.ccc.repo.pojo.Orders;
import com.wrl.ccc.service.center.MyCommentsService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 用户中心/个人订单
 */
@Slf4j
@RestController
@RequestMapping("mycomments")
public class MyCommentsController extends BaseController {

    @Autowired
    private MyCommentsService myCommentsService;

    /**
     * 查询订单列表
     *
     * @param userId  用户id
     * @param orderId 订单id
     */
    @PostMapping("pending")
    public Result pending(@RequestParam String userId,
                          @RequestParam String orderId) {
        //判断用户和订单是否关联
        Result checkOrder = checkUserOrder(userId, orderId);
        if (checkOrder.getStatus() != HttpStatus.OK.value()) {
            return checkOrder;
        }
        Orders order = (Orders) checkOrder.getData();
        if (StatusEnum.YES.type.equals(order.getIsComment())) {
            return Result.errorMsg("该订单已经评价");
        }

        List<OrderItems> orderItems = myCommentsService.queryPendingComment(orderId);
        return Result.ok(orderItems);
    }

    /**
     * 保存评论列表
     *
     * @param userId      用户id
     * @param orderId     订单id
     * @param commentList
     */
    @PostMapping("saveList")
    public Result saveList(@RequestParam String userId,
                           @RequestParam String orderId,
                           @RequestBody List<OrderItemsCommentsReq> commentList) {
        //判断用户和订单是否关联
        Result checkOrder = checkUserOrder(userId, orderId);
        if (checkOrder.getStatus() != HttpStatus.OK.value()) {
            return checkOrder;
        }
        if (CollectionUtils.isEmpty(commentList)) {
            return Result.errorMsg("评论内容不能为空");
        }
        myCommentsService.saveComments(userId, orderId, commentList);
        return checkOrder;
    }

    /**
     * 查询订单列表
     *
     * @param userId   用户id
     * @param page     当前页数
     * @param pageSize 每页条数
     * @return
     */
    @PostMapping("query")
    public Result query(
            @RequestParam String userId,
            @RequestParam Integer page,
            @RequestParam Integer pageSize) {
        if (StringUtils.isBlank(userId)) {
            return Result.errorMsg(null);
        }
        PageDto result = myCommentsService.queryMyComments(userId, page, pageSize);
        return Result.ok(result);
    }
}
