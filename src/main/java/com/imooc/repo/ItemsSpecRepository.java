package com.imooc.repo;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.imooc.repo.mapper.ItemsSpecMapper;
import com.imooc.repo.pojo.ItemsSpec;
import org.springframework.stereotype.Repository;

@Repository
public class ItemsSpecRepository extends ServiceImpl<ItemsSpecMapper, ItemsSpec> {
}
