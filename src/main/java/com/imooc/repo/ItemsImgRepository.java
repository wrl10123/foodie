package com.imooc.repo;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.imooc.repo.mapper.ItemsImgMapper;
import com.imooc.repo.pojo.ItemsImg;
import org.springframework.stereotype.Repository;

@Repository
public class ItemsImgRepository extends ServiceImpl<ItemsImgMapper, ItemsImg> {
}
