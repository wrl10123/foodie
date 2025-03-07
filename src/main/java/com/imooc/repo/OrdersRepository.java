package com.imooc.repo;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.imooc.repo.mapper.OrderItemsMapper;
import com.imooc.repo.mapper.OrdersMapper;
import com.imooc.repo.pojo.OrderItems;
import com.imooc.repo.pojo.Orders;
import org.springframework.stereotype.Repository;

@Repository
public class OrdersRepository extends ServiceImpl<OrdersMapper, Orders> {
}
