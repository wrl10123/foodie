package com.wrl.ccc.repo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wrl.ccc.api.vo.ShopcartVO;
import com.wrl.ccc.repo.pojo.ItemsSpec;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

public interface ItemsSpecMapper extends BaseMapper<ItemsSpec> {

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