package com.wrl.ccc.repo;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wrl.ccc.repo.mapper.ItemsCommentsMapper;
import com.wrl.ccc.repo.pojo.ItemsComments;
import org.springframework.stereotype.Repository;

@Repository
public class ItemsCommentsRepository extends ServiceImpl<ItemsCommentsMapper, ItemsComments> {
}
