package com.wrl.ccc.service.center;

import com.wrl.ccc.api.PageDto;
import com.wrl.ccc.api.req.center.OrderItemsCommentsReq;
import com.wrl.ccc.repo.pojo.OrderItems;

import java.util.List;

public interface MyCommentsService {

    /**
     * 根据订单id查询关联的商品
     *
     * @param orderId
     * @return
     */
    List<OrderItems> queryPendingComment(String orderId);

    /**
     * 保存用户评论
     *
     * @param userId
     * @param orderId
     * @param commentList
     */
    void saveComments(String userId, String orderId, List<OrderItemsCommentsReq> commentList);

    /**
     * 查询我的评价列表
     *
     * @param userId
     * @param page
     * @param pageSize
     * @return
     */
    PageDto queryMyComments(String userId, Integer page, Integer pageSize);


}
