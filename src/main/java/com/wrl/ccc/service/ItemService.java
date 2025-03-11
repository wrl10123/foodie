package com.wrl.ccc.service;

import com.wrl.ccc.api.PageDto;
import com.wrl.ccc.api.vo.CommentLevelCountsVO;
import com.wrl.ccc.api.vo.ItemCommentVO;
import com.wrl.ccc.api.vo.ShopcartVO;
import com.wrl.ccc.repo.pojo.Items;
import com.wrl.ccc.repo.pojo.ItemsImg;
import com.wrl.ccc.repo.pojo.ItemsParam;
import com.wrl.ccc.repo.pojo.ItemsSpec;

import java.util.List;

public interface ItemService {

    /**
     * 根据商品id查询详情
     *
     * @param itemId
     * @return
     */
    Items queryItemById(String itemId);

    /**
     * 根据商品id查询图片列表
     *
     * @param itemId
     * @return
     */
    List<ItemsImg> queryItemImgList(String itemId);

    /**
     * 根据商品id 查询商品规格
     *
     * @param itemId
     * @return
     */
    List<ItemsSpec> queryItemSpecList(String itemId);

    /**
     * 根据商品id 查询商品属性
     *
     * @param itemId
     * @return
     */
    ItemsParam queryItemParam(String itemId);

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
     * @param page     第几页
     * @param pageSize 每页显示的条数
     * @return
     */
    PageDto<ItemCommentVO> queryPagedComments(String itemId, String level, int page, int pageSize);

    /**
     * @param keywords 搜索的关键字
     * @param sort     排序条件
     * @param page
     * @param pageSize
     * @return
     */
    PageDto searchItems(String keywords, String sort, int page, int pageSize);

    /**
     * @param catId    分类id
     * @param sort     排序条件
     * @param page
     * @param pageSize
     * @return
     */
    PageDto searchItemsByCat(Integer catId, String sort, int page, int pageSize);

    /**
     * 根据规格ids查询最新购物车中的商品数据。用于刷新渲染购物车中的商品数数据
     *
     * @param specIds
     * @return
     */
    List<ShopcartVO> queryItemsBySpecIds(String specIds);


    /**
     * 根据商品规格id，获取规格的具体对象
     *
     * @param specId
     * @return
     */
    ItemsSpec queryItemsBySpecId(String specId);

    /**
     * 根据商品id获取商品图片主图
     *
     * @param itemId
     * @return
     */
    String queryItemMainImgById(String itemId);

    /**
     * 减少库存
     *
     * @param specId
     * @param buyCount
     */
    void decreaseItemSpecStock(String specId, int buyCount);
}
