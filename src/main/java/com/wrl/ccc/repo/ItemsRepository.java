package com.wrl.ccc.repo;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wrl.ccc.repo.mapper.ItemsMapper;
import com.wrl.ccc.repo.pojo.Items;
import org.springframework.stereotype.Repository;

@Repository
public class ItemsRepository extends ServiceImpl<ItemsMapper, Items> {
}
