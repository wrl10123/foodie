package com.imooc.repo;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.imooc.repo.mapper.ItemsSpecMapper;
import com.imooc.repo.mapper.OrderItemsMapper;
import com.imooc.repo.pojo.ItemsSpec;
import com.imooc.repo.pojo.OrderItems;
import org.springframework.stereotype.Repository;

@Repository
public class OrderItemsRepository extends ServiceImpl<OrderItemsMapper, OrderItems> {
}
