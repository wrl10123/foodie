package com.wrl.ccc.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.json.JSONUtil;
import com.wrl.ccc.api.vo.CategoryVO;
import com.wrl.ccc.api.vo.SimpleItemVO;
import com.wrl.ccc.api.vo.SubCategoryVO;
import com.wrl.ccc.core.Const;
import com.wrl.ccc.core.utils.RedisOperator;
import com.wrl.ccc.repo.CategoryRepository;
import com.wrl.ccc.repo.mapper.CustomCategoryMapper;
import com.wrl.ccc.repo.pojo.Category;
import com.wrl.ccc.service.CategoryService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@AllArgsConstructor
@Service
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final CustomCategoryMapper categoryMapperCustom;

    private final RedisOperator redisOperator;

    private static final String REDIS_PRE = "index:";

    @Transactional(propagation = Propagation.SUPPORTS)
    @Override
    public List<Category> queryAllRootLevelCat() {
        List<Category> categories = redisOperator.getList(Const.redis_index_cat, Category.class);

        if (CollectionUtil.isEmpty(categories)) {
            categories = categoryRepository.lambdaQuery()
                    .eq(Category::getType, 1)
                    .list();
            redisOperator.set(Const.redis_index_cat, JSONUtil.toJsonStr(categories));
        }

        return categories;
    }

    @Transactional(propagation = Propagation.SUPPORTS)
    @Override
    public List<CategoryVO> getSubCatList(Integer rootCatId) {
        List<CategoryVO> subCatList = redisOperator.getList(Const.redis_index_sub_cat + ":" + rootCatId, CategoryVO.class);

        if (CollectionUtil.isEmpty(subCatList)) {
            subCatList = queryDbCategory(rootCatId);
            redisOperator.set(Const.redis_index_sub_cat + ":" + rootCatId, JSONUtil.toJsonStr(subCatList));
        }
        return subCatList;
    }

    private List<CategoryVO> queryDbCategory(Integer rootCatId) {
        List<CategoryVO> subCatList;
        List<Category> c2List = categoryRepository.lambdaQuery()
                .eq(Category::getFatherId, rootCatId)
                .list();

        List<Integer> c2IdList = c2List.stream().map(Category::getId).toList();
        List<Category> c3List = categoryRepository.lambdaQuery()
                .in(Category::getFatherId, c2IdList)
                .list();
        Map<Integer, List<Category>> c2IdMap = c3List.stream().collect(Collectors.groupingBy(Category::getFatherId));
        subCatList = c2List.stream()
                .map(e -> {
                    CategoryVO vo = new CategoryVO();
                    vo.setId(e.getId());
                    vo.setName(e.getName());
                    vo.setType(e.getType());
                    vo.setFatherId(e.getFatherId());
                    List<SubCategoryVO> subVoList = new ArrayList<>();
                    vo.setSubCatList(subVoList);

                    List<Category> subList = c2IdMap.get(e.getId());
                    if (CollectionUtil.isNotEmpty(subList)) {
                        for (Category sub : subList) {
                            SubCategoryVO subVO = new SubCategoryVO();
                            subVO.setSubId(sub.getId());
                            subVO.setSubName(sub.getName());
                            subVO.setSubType(sub.getType());
                            subVO.setSubFatherId(sub.getFatherId());
                            subVoList.add(subVO);
                        }
                    }
                    return vo;
                }).toList();
        return subCatList;
    }

    @Transactional(propagation = Propagation.SUPPORTS)
    @Override
    public List<SimpleItemVO> getSixNewItemsLazy(Integer rootCatId) {
        List<SimpleItemVO> catsCache = redisOperator.getList(Const.redis_index_items_8 + ":" + rootCatId, SimpleItemVO.class);

        if (CollectionUtil.isEmpty(catsCache)) {
            catsCache = categoryMapperCustom.getSixNewItemsLazy(rootCatId);
            redisOperator.set(Const.redis_index_items_8 + ":" + rootCatId, JSONUtil.toJsonStr(catsCache));
        }

        return catsCache;
    }
}
