package com.imooc.controller;

import com.imooc.enums.StatusEnum;
import com.imooc.repo.pojo.Carousel;
import com.imooc.repo.pojo.Category;
import com.imooc.repo.pojo.vo.CategoryVO;
import com.imooc.repo.pojo.vo.NewItemsVO;
import com.imooc.repo.pojo.vo.SimpleItemVO;
import com.imooc.service.CarouselService;
import com.imooc.service.CategoryService;
import com.imooc.utils.IMOOCJSONResult;
import com.imooc.utils.JsonUtils;
import com.imooc.utils.JsonUtils2;
import com.imooc.utils.RedisOperator;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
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
@Api(value = "首页", tags = {"首页展示的相关接口"})
@RestController
@RequestMapping("index")
public class IndexController {

    @Autowired
    private CarouselService carouselService;
    @Autowired
    private CategoryService categoryService;

    @Autowired
    private RedisOperator redisOperator;

    private static final String REDIS_PRE = "index:";

    @ApiOperation(value = "获取首页轮播图列表", httpMethod = "GET")
    @GetMapping("carousel")
    public IMOOCJSONResult carousel() {
        List<Carousel> carousels = null;
        String carouselCache = redisOperator.get(REDIS_PRE + "carousel");
        if (StringUtils.isBlank(carouselCache)) {
            carousels = carouselService.queryAll(StatusEnum.YES.type);
            redisOperator.set(REDIS_PRE + "carousel", JsonUtils.objectToJson(carousels));
        } else {
            carousels = JsonUtils.jsonToList(carouselCache, Carousel.class);
        }
        return IMOOCJSONResult.ok(carousels);

    }

    @ApiOperation(value = "获取商品分类(一级分类)", httpMethod = "GET")
    @GetMapping("cats")
    public IMOOCJSONResult cats() {
        List<Category> categories = null;
        String catsCache = redisOperator.get(REDIS_PRE + "cats");
        if (StringUtils.isBlank(catsCache)) {
            categories = categoryService.queryAllRootLevelCat();
            redisOperator.set(REDIS_PRE + "cats", JsonUtils.objectToJson(categories));
        } else {
            categories = JsonUtils.jsonToList(catsCache, Category.class);
        }
        return IMOOCJSONResult.ok(categories);
    }

    @ApiOperation(value = "获取商品分类", httpMethod = "GET")
    @GetMapping("subCat/{rootCatId}")
    public IMOOCJSONResult subCat(
            @ApiParam(name = "rootCatId", value = "一级分类id", required = true)
            @PathVariable Integer rootCatId) {
        if (rootCatId == null) {
            return IMOOCJSONResult.errorMsg("");
        }
        List<CategoryVO> subCatList = null;
        String catsCache = redisOperator.get(REDIS_PRE + "subCat:" + rootCatId);
        if (StringUtils.isBlank(catsCache)) {
            subCatList = categoryService.getSubCatList(rootCatId);
            redisOperator.set(REDIS_PRE + "subCat:" + rootCatId, JsonUtils.objectToJson(subCatList));
        } else {
            subCatList = JsonUtils.jsonToList(catsCache, CategoryVO.class);
        }
        return IMOOCJSONResult.ok(subCatList);
    }

    @ApiOperation(value = "查询每个一级分类下面的最6条商品", httpMethod = "GET")
    @GetMapping("sixNewItems/{rootCatId}")
    public IMOOCJSONResult sixNewItems(
            @ApiParam(name = "rootCatId", value = "一级分类id", required = true)
            @PathVariable Integer rootCatId) {
        if (rootCatId == null) {
            return IMOOCJSONResult.errorMsg("");
        }

        List<SimpleItemVO> sixNewItemsLazy = null;
        String catsCache = redisOperator.get(REDIS_PRE + "sixNewItems:" + rootCatId);
        if (StringUtils.isBlank(catsCache)) {
            sixNewItemsLazy = categoryService.getSixNewItemsLazy(rootCatId);
            redisOperator.set(REDIS_PRE + "sixNewItems:" + rootCatId, JsonUtils.objectToJson(sixNewItemsLazy));
        } else {
            sixNewItemsLazy = JsonUtils2.stringToObj(catsCache, List.class, NewItemsVO.class);
        }
        return IMOOCJSONResult.ok(sixNewItemsLazy);
    }

}
