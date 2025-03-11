package com.wrl.ccc.controller;

import cn.hutool.json.JSONUtil;
import com.wrl.ccc.api.Result;
import com.wrl.ccc.api.vo.CategoryVO;
import com.wrl.ccc.api.vo.SimpleItemVO;
import com.wrl.ccc.core.Const;
import com.wrl.ccc.core.enums.StatusEnum;
import com.wrl.ccc.core.utils.RedisOperator;
import com.wrl.ccc.repo.pojo.Carousel;
import com.wrl.ccc.repo.pojo.Category;
import com.wrl.ccc.service.CarouselService;
import com.wrl.ccc.service.CategoryService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 首页
 */
@RestController
@RequestMapping("index")
public class IndexController {

    @Autowired
    private CarouselService carouselService;
    @Autowired
    private CategoryService categoryService;

    @Autowired
    private RedisOperator redisOperator;

    /**
     * 获取首页轮播图列表
     */
    @GetMapping("carousel")
    public Result carousel() {
        List<Carousel> carousels = null;
        String carouselCache = redisOperator.get(Const.redis_index_carousel);
        if (StringUtils.isBlank(carouselCache)) {
            carousels = carouselService.queryAll(StatusEnum.YES.type);
            redisOperator.set(Const.redis_index_carousel, JSONUtil.toJsonStr(carousels));
        } else {
            carousels = JSONUtil.toList(carouselCache, Carousel.class);
        }
        return Result.ok(carousels);

    }

    /**
     * 获取商品分类(一级分类)
     */
    @GetMapping("cats")
    public Result cats() {
        List<Category> categories = null;
        String catsCache = redisOperator.get(Const.redis_index_cat);
        if (StringUtils.isBlank(catsCache)) {
            categories = categoryService.queryAllRootLevelCat();
            redisOperator.set(Const.redis_index_cat, JSONUtil.toJsonStr(categories));
        } else {
            categories = JSONUtil.toList(catsCache, Category.class);
        }
        return Result.ok(categories);
    }

    /**
     * 获取商品分类
     *
     * @param rootCatId 一级分类id
     */
    @GetMapping("subCat/{rootCatId}")
    public Result subCat(@PathVariable Integer rootCatId) {
        if (rootCatId == null) {
            return Result.errorMsg("");
        }
        List<CategoryVO> subCatList = categoryService.getSubCatList(rootCatId);
        return Result.ok(subCatList);
    }

    /**
     * 查询每个一级分类下面的最6条商品
     *
     * @param rootCatId 一级分类id
     */
    @GetMapping("sixNewItems/{rootCatId}")
    public Result sixNewItems(@PathVariable Integer rootCatId) {
        if (rootCatId == null) {
            return Result.errorMsg("");
        }

        List<SimpleItemVO> sixNewItemsLazy = null;
        String catsCache = redisOperator.get(Const.redis_index_items_8 + ":" + rootCatId);
        if (StringUtils.isBlank(catsCache)) {
            sixNewItemsLazy = categoryService.getSixNewItemsLazy(rootCatId);
            redisOperator.set(Const.redis_index_items_8 + ":" + rootCatId, JSONUtil.toJsonStr(sixNewItemsLazy));
        } else {
            sixNewItemsLazy = JSONUtil.toList(catsCache, SimpleItemVO.class);
        }
        return Result.ok(sixNewItemsLazy);
    }

}
