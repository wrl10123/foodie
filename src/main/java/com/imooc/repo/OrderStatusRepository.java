package com.imooc.repo;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.imooc.repo.mapper.OrderStatusMapper;
import com.imooc.repo.pojo.OrderStatus;
import org.springframework.stereotype.Repository;

@Repository
public class OrderStatusRepository extends ServiceImpl<OrderStatusMapper, OrderStatus> {
}
