package com.wrl.ccc.repo;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wrl.ccc.repo.mapper.ItemsParamMapper;
import com.wrl.ccc.repo.pojo.ItemsParam;
import org.springframework.stereotype.Repository;

@Repository
public class ItemsParamRepository extends ServiceImpl<ItemsParamMapper, ItemsParam> {
}
