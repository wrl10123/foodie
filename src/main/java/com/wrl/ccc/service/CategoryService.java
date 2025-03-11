package com.wrl.ccc.service;

import com.wrl.ccc.api.vo.CategoryVO;
import com.wrl.ccc.api.vo.SimpleItemVO;
import com.wrl.ccc.repo.pojo.Category;

import java.util.List;

public interface CategoryService {

    /**
     * 查询所有一级分类
     *
     * @return
     */
    List<Category> queryAllRootLevelCat();

    /**
     * 根据一级分类id，查询子分类
     *
     * @param rootCatId
     * @return
     */
    List<CategoryVO> getSubCatList(Integer rootCatId);

    /**
     * 查询首页每个一级分类下的6条
     */
    List<SimpleItemVO> getSixNewItemsLazy(Integer rootCatId);
}
