package com.imooc.service;

import com.imooc.repo.pojo.Category;
import com.imooc.repo.pojo.vo.CategoryVO;
import com.imooc.repo.pojo.vo.SimpleItemVO;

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
