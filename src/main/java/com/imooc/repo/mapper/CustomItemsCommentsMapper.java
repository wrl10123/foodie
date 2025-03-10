package com.imooc.repo.mapper;

import com.imooc.repo.pojo.vo.MyCommentVO;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface CustomItemsCommentsMapper {

    /**
     * 查询我的评价
     */
    @Select("<script>" +
            "SELECT" +
            "    ic.id as commentId," +
            "    ic.content as content," +
            "    ic.item_id as itemId," +
            "    ic.item_name as itemName," +
            "    ic.sepc_name as specName," +
            "    ic.created_time as createdTime," +
            "    ii.url as itemImg" +
            " FROM" +
            "    items_comments ic" +
            "    LEFT JOIN items_img ii ON ic.item_id = ii.item_id" +
            " WHERE" +
            "    ic.user_id = #{userId}" +
            " and ii.is_main = 1" +
            " order by ic.updated_time desc" +
            "</script>")
    List<MyCommentVO> queryMyComments(@Param("userId") String userId);

}