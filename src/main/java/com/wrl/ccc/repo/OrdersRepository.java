package com.wrl.ccc.repo;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wrl.ccc.repo.mapper.OrdersMapper;
import com.wrl.ccc.repo.pojo.Orders;
import org.springframework.stereotype.Repository;

@Repository
public class OrdersRepository extends ServiceImpl<OrdersMapper, Orders> {

}
