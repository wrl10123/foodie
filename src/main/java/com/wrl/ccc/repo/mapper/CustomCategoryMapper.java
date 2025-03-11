package com.wrl.ccc.repo.mapper;

import com.wrl.ccc.api.vo.CategoryVO;
import com.wrl.ccc.api.vo.SimpleItemVO;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface CustomCategoryMapper {

    @Select("<script>" +
            "SELECT " +
            "    f.id, " +
            "    f.NAME, " +
            "    f.type, " +
            "    f.father_id as fatherId, " +
            "    c.id as subId, " +
            "    c.name as subName, " +
            "    c.type as subType, " +
            "    c.father_id as subFatherId " +
            "FROM " +
            "    category f " +
            "    LEFT JOIN category c ON f.id = c.father_id " +
            "WHERE " +
            "    f.father_id = #{rootCatId} " +
            "</script>")
    List<CategoryVO> getSubCatList(Integer rootCatId);

    @Select("<script>" +
            "SELECT" +
            "    f.id as rootCatId," +
            "    f.`name` as rootCatName," +
            "    f.slogan," +
            "    f.cat_image as catImage," +
            "    f.bg_color as bgColor," +
            "    item.id as itemId," +
            "    item.item_name as itemName," +
            "    ii.url as itemUrl," +
            "    item.created_time as createdTime" +
            "  FROM" +
            "    category f" +
            "  LEFT JOIN items item ON f.id = item.root_cat_id" +
            "  LEFT JOIN items_img ii ON item.id = ii.item_id" +
            "  WHERE" +
            "    f.type = 1" +
            "    AND item.root_cat_id = #{rootCatId}" +
            "    AND ii.is_main = 1" +
            "  order by item.created_time desc" +
            "  limit 0,6" +
            "</script>")
    List<SimpleItemVO> getSixNewItemsLazy(@Param("rootCatId") Integer rootCatId);

}