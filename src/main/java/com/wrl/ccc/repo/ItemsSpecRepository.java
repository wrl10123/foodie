package com.wrl.ccc.repo;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wrl.ccc.repo.mapper.ItemsSpecMapper;
import com.wrl.ccc.repo.pojo.ItemsSpec;
import org.springframework.stereotype.Repository;

@Repository
public class ItemsSpecRepository extends ServiceImpl<ItemsSpecMapper, ItemsSpec> {
}
