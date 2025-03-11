package com.wrl.ccc.repo.mapper;

import com.wrl.ccc.api.vo.ItemCommentVO;
import com.wrl.ccc.api.vo.SearchItemsVO;
import com.wrl.ccc.api.vo.ShopcartVO;
import org.apache.ibatis.annotations.Param;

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


    List<ShopcartVO> queryItemsBySpecIds(@Param("list") List<String> list);

    int decreaseItemSpecStock(@Param("pendingCounts") Integer pendingCounts,
                              @Param("specId") String specId);
}