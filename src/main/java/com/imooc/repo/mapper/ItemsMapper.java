package com.imooc.repo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.imooc.repo.pojo.Items;
import com.imooc.repo.pojo.vo.ItemCommentVO;
import com.imooc.repo.pojo.vo.SearchItemsVO;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface ItemsMapper extends BaseMapper<Items> {

    @Select("<script>" +
            "  SELECT " +
            "     ic.comment_level as commentLevel, " +
            "     ic.content, " +
            "     ic.sepc_name as specName, " +
            "     ic.created_time as createdTime, " +
            "     u.face as userFace, " +
            "     u.nickname " +
            "  FROM items_comments ic " +
            "  left join users u on ic.user_id = u.id " +
            "  where ic.item_id = #{itemId} " +
            "  <if test=\" level != null and level != ''\"> " +
            "     and ic.comment_level = #{level} " +
            "  </if>" +
            "  limit #{page.offset}, #{page.size}" +
            "</script>")
    Page<ItemCommentVO> queryItemComments(@Param("itemId") String itemId,
                                          @Param("level") Integer level,
                                          @Param("page") Page<Items> page);

    @Select("<script>" +
            "  SELECT    " +
            "    i.id as itemId,    " +
            "    i.item_name as itemName,    " +
            "    i.sell_counts as sellCounts,    " +
            "    ii.url as imgUrl,    " +
            "    tempSpec.price_discount as price    " +
            "  FROM items i    " +
            "  left join items_img ii on i.id = ii.item_id    " +
            "  left join (    " +
            "    select item_id, min(price_discount) as price_discount    " +
            "    from items_spec    " +
            "    GROUP BY item_id    " +
            "  ) as tempSpec on i.id = tempSpec.item_id    " +
            "  where ii.is_main = 1    " +
            "  <if test=\"keywords != null and keywords != ''\">    " +
            "    and i.item_name like '%${keywords}%'    " +
            "  </if>    " +
            "  order by    " +
            "  <choose>    " +
            "    <when test=\"sort == &quot;c&quot;\">    " +
            "      i.sell_counts desc    " +
            "    </when>    " +
            "    <when test=\"sort == &quot;p&quot;\">    " +
            "      tempSpec.price_discount asc    " +
            "    </when>    " +
            "    <otherwise>    " +
            "      i.item_name asc    " +
            "    </otherwise>    " +
            "  </choose>" +
            "  limit #{page.offset}, #{page.size}" +
            "</script>")
    Page<SearchItemsVO> searchItems(@Param("page") Page<Items> page,
                                    @Param("keywords") String keywords,
                                    @Param("sort") String sort);

    @Select("<script>" +
            "  SELECT    " +
            "    i.id as itemId,    " +
            "    i.item_name as itemName,    " +
            "    i.sell_counts as sellCounts,    " +
            "    ii.url as imgUrl,    " +
            "    tempSpec.price_discount as price    " +
            "  FROM items i    " +
            "  left join items_img ii on i.id = ii.item_id    " +
            "  left join (    " +
            "    select item_id, min(price_discount) as price_discount    " +
            "    from items_spec    " +
            "    GROUP BY item_id    " +
            "  ) as tempSpec on i.id = tempSpec.item_id    " +
            "  where ii.is_main = 1    " +
            "  and i.cat_id = #{catId}" +
            "  order by    " +
            "  <choose>    " +
            "    <when test=\"sort == &quot;c&quot;\">    " +
            "      i.sell_counts desc    " +
            "    </when>    " +
            "    <when test=\"sort == &quot;p&quot;\">    " +
            "      tempSpec.price_discount asc    " +
            "    </when>    " +
            "    <otherwise>    " +
            "      i.item_name asc    " +
            "    </otherwise>    " +
            "  </choose>" +
            "  limit #{page.offset}, #{page.size}" +
            "</script>")
    Page<SearchItemsVO> searchItems(@Param("page") Page<Items> page,
                                    @Param("catId") Integer catId,
                                    @Param("sort") String sort);
}