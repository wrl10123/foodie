package com.imooc.repo;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.imooc.repo.mapper.ItemsParamMapper;
import com.imooc.repo.pojo.ItemsParam;
import org.springframework.stereotype.Repository;

@Repository
public class ItemsParamRepository extends ServiceImpl<ItemsParamMapper, ItemsParam> {
}
