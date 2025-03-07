package com.imooc.repo;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.imooc.repo.mapper.ItemsMapper;
import com.imooc.repo.pojo.Items;
import org.springframework.stereotype.Repository;

@Repository
public class ItemsRepository extends ServiceImpl<ItemsMapper, Items> {
}
