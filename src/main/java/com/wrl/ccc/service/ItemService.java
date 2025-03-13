package com.wrl.ccc.service;

import com.wrl.ccc.api.PageDto;
import com.wrl.ccc.api.vo.CommentLevelCountsVO;
import com.wrl.ccc.api.vo.ItemCommentVO;
import com.wrl.ccc.api.vo.ItemInfoVO;
import com.wrl.ccc.api.vo.SearchItemsVO;
import com.wrl.ccc.api.vo.ShopcartVO;
import com.wrl.ccc.repo.pojo.Items;
import com.wrl.ccc.repo.pojo.ItemsImg;
import com.wrl.ccc.repo.pojo.ItemsParam;
import com.wrl.ccc.repo.pojo.ItemsSpec;

import java.util.List;

public interface ItemService {

    /**
     * 查询商品详情
     * @param itemId
     * @return
     */
    ItemInfoVO queryItemInfo(String itemId);

    /**
     * 根据商品id查询详情
     *
     * @param itemId
     * @return
     */
    Items queryItemById(String itemId);

    /**
     * 根据商品id查询商品的评价等级
     *
     * @param itemId
     */
    CommentLevelCountsVO queryCommentCounts(String itemId);

    /**
     * 根据商品id查询商品的评价（分页）
     *
     * @param itemId
     * @param level
     */
    PageDto<ItemCommentVO> queryPagedComments(String itemId, String level, int page, int pageSize);

    /**
     * @param keywords 搜索的关键字
     * @param sort     排序条件
     */
    PageDto<SearchItemsVO> searchItems(String keywords, String sort, int page, int pageSize);

    /**
     * @param catId    分类id
     * @param sort     排序条件
     */
    PageDto<SearchItemsVO> searchItemsByCat(Integer catId, String sort, int page, int pageSize);

    /**
     * 根据规格ids查询最新购物车中的商品数据。用于刷新渲染购物车中的商品数数据
     *
     * @param specIds
     */
    List<ShopcartVO> queryItemsBySpecIds(String specIds);

    /**
     * 根据商品规格id，获取规格的具体对象
     */
    ItemsSpec queryItemsBySpecId(String specId);

    /**
     * 根据商品id获取商品图片主图
     */
    String queryItemMainImgById(String itemId);

    /**
     * 减少库存
     */
    void decreaseItemSpecStock(String specId, int buyCount);
}
