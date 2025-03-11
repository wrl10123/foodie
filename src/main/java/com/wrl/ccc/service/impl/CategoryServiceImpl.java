package com.wrl.ccc.service.impl;

import com.wrl.ccc.api.vo.CategoryVO;
import com.wrl.ccc.api.vo.SimpleItemVO;
import com.wrl.ccc.repo.CategoryRepository;
import com.wrl.ccc.repo.mapper.CustomCategoryMapper;
import com.wrl.ccc.repo.pojo.Category;
import com.wrl.ccc.service.CategoryService;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@AllArgsConstructor
@Service
public class CategoryServiceImpl implements CategoryService {

    @Autowired
    private final CategoryRepository categoryRepository;

    //todo 待改造
    @Autowired
    private CustomCategoryMapper categoryMapperCustom;

    @Transactional(propagation = Propagation.SUPPORTS)
    @Override
    public List<Category> queryAllRootLevelCat() {
        return categoryRepository.lambdaQuery()
                .eq(Category::getType, 1)
                .list();
    }

    @Transactional(propagation = Propagation.SUPPORTS)
    @Override
    public List<CategoryVO> getSubCatList(Integer rootCatId) {
        return categoryMapperCustom.getSubCatList(rootCatId);
    }

    @Transactional(propagation = Propagation.SUPPORTS)
    @Override
    public List<SimpleItemVO> getSixNewItemsLazy(Integer rootCatId) {
        return categoryMapperCustom.getSixNewItemsLazy(rootCatId);
    }
}
