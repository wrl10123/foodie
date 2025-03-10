package com.imooc.controller;

import com.imooc.repo.pojo.Items;
import com.imooc.repo.pojo.ItemsImg;
import com.imooc.repo.pojo.ItemsParam;
import com.imooc.repo.pojo.ItemsSpec;
import com.imooc.repo.pojo.vo.CommentLevelCountsVO;
import com.imooc.repo.pojo.vo.ItemInfoVO;
import com.imooc.repo.pojo.vo.ShopcartVO;
import com.imooc.service.ItemService;
import com.imooc.utils.IMOOCJSONResult;
import com.imooc.utils.PageDto;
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

    @GetMapping("info/{itemId}")
    public IMOOCJSONResult carousel(
            @PathVariable String itemId) {
        if (StringUtils.isBlank(itemId)) {
            return IMOOCJSONResult.errorMsg("");
        }
        Items item = itemService.queryItemById(itemId);
        List<ItemsImg> itemsImgs = itemService.queryItemImgList(itemId);
        List<ItemsSpec> itemsSpecs = itemService.queryItemSpecList(itemId);
        ItemsParam itemsParam = itemService.queryItemParam(itemId);

        ItemInfoVO itemInfoVO = new ItemInfoVO();
        itemInfoVO.setItem(item);
        itemInfoVO.setItemImgList(itemsImgs);
        itemInfoVO.setItemSpecList(itemsSpecs);
        itemInfoVO.setItemParams(itemsParam);

        return IMOOCJSONResult.ok(itemInfoVO);
    }

    @GetMapping("commentLevel")
    public IMOOCJSONResult commentLevel(
            @RequestParam String itemId) {
        if (StringUtils.isBlank(itemId)) {
            return IMOOCJSONResult.errorMsg("");
        }
        CommentLevelCountsVO vo = itemService.queryCommentCounts(itemId);
        return IMOOCJSONResult.ok(vo);
    }

    @GetMapping("comments")
    public IMOOCJSONResult commentLevel(
            @RequestParam String itemId,
            @RequestParam Integer level,
            @RequestParam Integer page,
            @RequestParam Integer pageSize) {
        if (StringUtils.isBlank(itemId)) {
            return IMOOCJSONResult.errorMsg("");
        }
        PageDto result = itemService.queryPagedComments(itemId, level, page, pageSize);
        return IMOOCJSONResult.ok(result);
    }

    /**
     * 搜索商品列表
     */
    @GetMapping("search")
    public IMOOCJSONResult search(
            @RequestParam String keywords,
            @RequestParam String sort,
            @RequestParam Integer page,
            @RequestParam Integer pageSize) {
        if (StringUtils.isBlank(keywords)) {
            return IMOOCJSONResult.errorMsg("");
        }
        PageDto result = itemService.searchItems(keywords, sort, page, pageSize);
        return IMOOCJSONResult.ok(result);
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
    public IMOOCJSONResult catItems(
            @RequestParam Integer catId,
            @RequestParam String sort,
            @RequestParam Integer page,
            @RequestParam Integer pageSize) {
        if (catId == null) {
            return IMOOCJSONResult.errorMsg("");
        }
        PageDto result = itemService.searchItemsByCat(catId, sort, page, pageSize);
        return IMOOCJSONResult.ok(result);
    }

    /**
     * 根据商品规格ids查找最新的商品数据
     *
     * @param itemSpecIds 拼接的规格ids
     * @return
     */
    @GetMapping("refresh")
    public IMOOCJSONResult refresh(@RequestParam String itemSpecIds) {
        if (StringUtils.isBlank(itemSpecIds)) {
            return IMOOCJSONResult.ok();
        }
        List<ShopcartVO> shopcartVOS = itemService.queryItemsBySpecIds(itemSpecIds);
        return IMOOCJSONResult.ok(shopcartVOS);
    }
}
