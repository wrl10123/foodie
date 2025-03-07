package com.imooc.repo;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.imooc.repo.mapper.ItemsCommentsMapper;
import com.imooc.repo.pojo.ItemsComments;
import org.springframework.stereotype.Repository;

@Repository
public class ItemsCommentsRepository extends ServiceImpl<ItemsCommentsMapper, ItemsComments> {
}
