package com.wrl.ccc.repo;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wrl.ccc.repo.mapper.CategoryMapper;
import com.wrl.ccc.repo.pojo.Category;
import org.springframework.stereotype.Repository;

@Repository
public class CategoryRepository extends ServiceImpl<CategoryMapper, Category> {
}
