package com.wrl.ccc.repo;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wrl.ccc.repo.mapper.OrderItemsMapper;
import com.wrl.ccc.repo.pojo.OrderItems;
import org.springframework.stereotype.Repository;

@Repository
public class OrderItemsRepository extends ServiceImpl<OrderItemsMapper, OrderItems> {
}
