package com.wrl.ccc.repo.mapper;

import com.wrl.ccc.api.vo.ItemCommentVO;
import com.wrl.ccc.api.vo.SearchItemsVO;
import com.wrl.ccc.api.vo.ShopcartVO;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;
import java.util.Map;

public interface CustomItemsMapper {

    List<ItemCommentVO> queryItemComments(@Param("paramMap") Map<String, Object> map);

    /**
     * 根据关键字搜索
     *
     * @param map
     * @return
     */
    List<SearchItemsVO> searchItems(@Param("paramMap") Map<String, Object> map);

    /**
     * 根据分类id
     *
     * @param map
     * @return
     */
    List<SearchItemsVO> searchItemsByCat(@Param("paramMap") Map<String, Object> map);

    @Select("<script>" +
            "SELECT" +
            "    i.id as itemId," +
            "    i.item_name as itemName," +
            "    img.url as itemImgUrl," +
            "    spec.id as specId," +
            "    spec.name as specName," +
            "    spec.price_discount as priceDiscount," +
            "    spec.price_normal as priceNormal" +
            "  FROM items_spec spec" +
            "  LEFT JOIN items i ON spec.item_id = i.id" +
            "  LEFT JOIN items_img img ON spec.item_id = img.item_id" +
            "  where img.is_main = 1" +
            "  and spec.id in" +
            "  <foreach collection=\"list\" index=\"index\" item=\"specId\" open=\"(\" close=\")\" separator=\",\">" +
            "    #{specId}" +
            "  </foreach>" +
            "</script>")
    List<ShopcartVO> queryItemsBySpecIds(@Param("list") List<String> list);

    @Update("<script>" +
            " update items_spec" +
            " set stock = stock - #{pendingCounts}" +
            " where id = #{specId}" +
            " and stock >= #{pendingCounts}" +
            "</script>")
    int decreaseItemSpecStock(@Param("pendingCounts") Integer pendingCounts,
                              @Param("specId") String specId);
}