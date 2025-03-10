package com.imooc.repo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.imooc.repo.pojo.OrderStatus;
import com.imooc.repo.pojo.Orders;
import com.imooc.repo.pojo.vo.MyOrdersVO;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface OrdersMapper extends BaseMapper<Orders> {

    @Select("<script>" +
            " select" +
            "    od.id as orderId," +
            "    od.created_time as createdTime," +
            "    od.pay_method as payMethod," +
            "    od.real_pay_amount as realPayAmount," +
            "    od.post_amount as postAmount," +
            "    od.is_comment as isComment," +
            "    os.order_status as orderStatus" +
            " from orders od" +
            " left join order_status os on od.id = os.order_id" +
            " where od.user_id = userId" +
            " and od.is_delete = 0" +
            " <if test='orderStatus != null'>" +
            "    and os.order_status = #{orderStatus}" +
            " </if>" +
            " order by updated_time asc" +
            " limit #{page.offset}, #{page.size}" +
            "</script>")
    IPage<MyOrdersVO> queryMyOrders(@Param("userId") String userId,
                                    @Param("orderStatus") Integer orderStatus,
                                    @Param("page") Page<Orders> page);


    @Select("<script>" +
            "  SELECT " +
            "    os.order_id as orderId, " +
            "    os.order_status as orderStatus, " +
            "    os.created_time as createdTime, " +
            "    os.pay_time as payTime, " +
            "    os.deliver_time as deliverTime, " +
            "    os.success_time as successTime, " +
            "    os.close_time as closeTime, " +
            "    os.comment_time as commentTime " +
            " FROM " +
            "    orders o " +
            "    LEFT JOIN order_status os ON o.id = os.order_id " +
            "    WHERE o.is_delete = 0 " +
            "    AND os.order_status in (20,30,40) " +
            "    AND o.user_id = #{userId} " +
            "    order by os.order_id desc" +
            "    limit #{page.offset}, #{page.size}" +
            "</script>")
    IPage<OrderStatus> getMyOrderTrend(@Param("userId") String userId,
                                       @Param("page") Page<Orders> page);

}