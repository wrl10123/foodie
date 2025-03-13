package com.wrl.ccc.controller;

import com.wrl.ccc.api.PageDto;
import com.wrl.ccc.api.Result;
import com.wrl.ccc.api.vo.CommentLevelCountsVO;
import com.wrl.ccc.api.vo.ItemCommentVO;
import com.wrl.ccc.api.vo.ItemInfoVO;
import com.wrl.ccc.api.vo.SearchItemsVO;
import com.wrl.ccc.api.vo.ShopcartVO;
import com.wrl.ccc.service.ItemService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 商品
 */
@RestController
@RequestMapping("items")
public class ItemController extends BaseController {

    @Autowired
    private ItemService itemService;

    /**
     * 查看商品详情
     */
    @GetMapping("info/{itemId}")
    public Result carousel(@PathVariable String itemId) {
        if (StringUtils.isBlank(itemId)) {
            return Result.errorMsg("");
        }
        ItemInfoVO itemInfoVO = itemService.queryItemInfo(itemId);
        return Result.ok(itemInfoVO);
    }

    /**
     * 查询商品评价等级
     */
    @GetMapping("commentLevel")
    public Result commentLevel(@RequestParam String itemId) {
        if (StringUtils.isBlank(itemId)) {
            return Result.errorMsg("");
        }
        CommentLevelCountsVO vo = itemService.queryCommentCounts(itemId);
        return Result.ok(vo);
    }

    /**
     * 查询商品评价
     */
    @GetMapping("comments")
    public Result commentLevel(@RequestParam String itemId,
                               @RequestParam String level,
                               @RequestParam Integer page,
                               @RequestParam Integer pageSize) {
        if (StringUtils.isBlank(itemId)) {
            return Result.errorMsg("");
        }
        PageDto<ItemCommentVO> result = itemService.queryPagedComments(itemId, level, page, pageSize);
        return Result.ok(result);
    }

    /**
     * 搜索商品列表
     */
    @GetMapping("search")
    public Result search(@RequestParam String keywords,
                         @RequestParam String sort,
                         @RequestParam Integer page,
                         @RequestParam Integer pageSize) {
        if (StringUtils.isBlank(keywords)) {
            return Result.errorMsg("搜索内容不能为空");
        }
        PageDto<SearchItemsVO> result = itemService.searchItems(keywords, sort, page, pageSize);
        return Result.ok(result);
    }

    /**
     * 根据分类id搜索商品列表
     *
     * @param catId    三级分类id
     * @param sort     排序
     * @param page     当前页数
     * @param pageSize 每页条数
     */
    @GetMapping("catItems")
    public Result catItems(@RequestParam Integer catId,
                           @RequestParam String sort,
                           @RequestParam Integer page,
                           @RequestParam Integer pageSize) {
        if (catId == null) {
            return Result.errorMsg("");
        }
        PageDto<SearchItemsVO> result = itemService.searchItemsByCat(catId, sort, page, pageSize);
        return Result.ok(result);
    }

    /**
     * 根据商品规格ids查找最新的商品数据
     *
     * @param itemSpecIds 拼接的规格ids
     * @return
     */
    @GetMapping("refresh")
    public Result refresh(@RequestParam String itemSpecIds) {
        if (StringUtils.isBlank(itemSpecIds)) {
            return Result.ok();
        }
        List<ShopcartVO> shopcartVOS = itemService.queryItemsBySpecIds(itemSpecIds);
        return Result.ok(shopcartVOS);
    }
}
