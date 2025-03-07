package com.imooc.repo;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.imooc.repo.mapper.CategoryMapper;
import com.imooc.repo.pojo.Category;
import org.springframework.stereotype.Repository;

@Repository
public class CategoryRepository extends ServiceImpl<CategoryMapper, Category> {
}
