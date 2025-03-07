package com.imooc.repo.mapper;

import com.imooc.repo.pojo.vo.CategoryVO;
import com.imooc.repo.pojo.vo.SimpleItemVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

public interface CustomCategoryMapper {

    List<CategoryVO> getSubCatList(Integer rootCatId);

    List<SimpleItemVO> getSixNewItemsLazy(@Param("paramMap") Map<String, Object> map);

}