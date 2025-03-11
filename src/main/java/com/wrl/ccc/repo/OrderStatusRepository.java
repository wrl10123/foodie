package com.wrl.ccc.repo;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wrl.ccc.repo.mapper.OrderStatusMapper;
import com.wrl.ccc.repo.pojo.OrderStatus;
import org.springframework.stereotype.Repository;

@Repository
public class OrderStatusRepository extends ServiceImpl<OrderStatusMapper, OrderStatus> {
}
