package com.wrl.ccc.service.impl.center;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wrl.ccc.api.PageDto;
import com.wrl.ccc.api.req.center.OrderItemsCommentsReq;
import com.wrl.ccc.api.vo.MyCommentVO;
import com.wrl.ccc.core.enums.StatusEnum;
import com.wrl.ccc.repo.ItemsCommentsRepository;
import com.wrl.ccc.repo.ItemsImgRepository;
import com.wrl.ccc.repo.OrderItemsRepository;
import com.wrl.ccc.repo.OrderStatusRepository;
import com.wrl.ccc.repo.OrdersRepository;
import com.wrl.ccc.repo.pojo.ItemsComments;
import com.wrl.ccc.repo.pojo.ItemsImg;
import com.wrl.ccc.repo.pojo.OrderItems;
import com.wrl.ccc.repo.pojo.OrderStatus;
import com.wrl.ccc.repo.pojo.Orders;
import com.wrl.ccc.service.center.MyCommentsService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@AllArgsConstructor
@Service
public class MyCommentsServiceImpl implements MyCommentsService {

    private final OrdersRepository ordersRepository;
    private final OrderItemsRepository orderItemsRepository;
    private final OrderStatusRepository orderStatusRepository;
    private final ItemsCommentsRepository itemsCommentsRepository;
    private final ItemsImgRepository itemsImgRepository;

    @Transactional(propagation = Propagation.SUPPORTS)
    @Override
    public List<OrderItems> queryPendingComment(String orderId) {
        return orderItemsRepository.lambdaQuery()
                .eq(OrderItems::getOrderId, orderId)
                .list();
    }

    @Transactional(propagation = Propagation.REQUIRED)
    @Override
    public void saveComments(String userId, String orderId, List<OrderItemsCommentsReq> commentList) {
        //1. 保存评价
        for (OrderItemsCommentsReq commentsBO : commentList) {
            ItemsComments insertItemComments = new ItemsComments();
            insertItemComments.setId(IdUtil.getSnowflakeNextIdStr());
            insertItemComments.setUserId(userId);
            insertItemComments.setCommentLevel(commentsBO.getCommentLevel());
            insertItemComments.setContent(commentsBO.getContent());
            insertItemComments.setItemId(commentsBO.getItemId());
            insertItemComments.setItemName(commentsBO.getItemName());
            insertItemComments.setItemSpecId(commentsBO.getItemSpecId());
            insertItemComments.setSepcName(commentsBO.getItemSpecName());
            insertItemComments.setUpdatedTime(new Date());
            insertItemComments.setCreatedTime(new Date());
            itemsCommentsRepository.save(insertItemComments);
        }
        //2. 修改订单的评价状态
        Orders orders = new Orders();
        orders.setId(orderId);
        orders.setIsComment(StatusEnum.YES.type);
        ordersRepository.lambdaUpdate()
                .eq(Orders::getId, orderId)
                .set(Orders::getIsComment, StatusEnum.YES.type)
                .update();
        //3. 更新订单状态的留言时间
        orderStatusRepository.lambdaUpdate()
                .eq(OrderStatus::getOrderId, orderId)
                .set(OrderStatus::getCommentTime, new Date())
                .update();
    }

    @Override
    public PageDto queryMyComments(String userId, Integer pageNo, Integer pageSize) {
        Page<ItemsComments> page = Page.of(pageNo, pageSize);

        Page<ItemsComments> pageData = itemsCommentsRepository.lambdaQuery()
                .eq(ItemsComments::getUserId, userId)
                .orderByDesc(ItemsComments::getUpdatedTime)
                .page(page);

        if (pageData.getTotal() == 0) {
            return PageDto.of();
        }

        List<String> itemIds = pageData.getRecords().stream().map(ItemsComments::getItemId).toList();

        List<ItemsImg> imgList = itemsImgRepository.lambdaQuery()
                .in(ItemsImg::getItemId, itemIds)
                .eq(ItemsImg::getIsMain, StatusEnum.YES.type)
                .list();

        Map<String, String> imgMap = imgList.stream()
                .collect(Collectors.toMap(ItemsImg::getItemId, ItemsImg::getUrl));

        List<MyCommentVO> list = pageData.getRecords().stream()
                .map(e -> getMyCommentVO(e, imgMap))
                .toList();

        return PageDto.of(page.getTotal(), list);
    }

    private static MyCommentVO getMyCommentVO(ItemsComments e, Map<String, String> imgMap) {
        MyCommentVO vo = new MyCommentVO();
        vo.setCommentId(e.getId());
        vo.setContent(e.getContent());
        vo.setItemId(e.getItemId());
        vo.setItemName(e.getItemName());
        vo.setItemImg(imgMap.get(e.getItemId()));
        vo.setSpecName(e.getSepcName());
        vo.setCreatedTime(e.getCreatedTime());
        return vo;
    }
}
