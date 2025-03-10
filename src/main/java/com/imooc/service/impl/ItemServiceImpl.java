package com.imooc.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.imooc.enums.CommentLevelEnum;
import com.imooc.enums.StatusEnum;
import com.imooc.repo.ItemsCommentsRepository;
import com.imooc.repo.ItemsImgRepository;
import com.imooc.repo.ItemsParamRepository;
import com.imooc.repo.ItemsRepository;
import com.imooc.repo.ItemsSpecRepository;
import com.imooc.repo.mapper.CustomItemsMapper;
import com.imooc.repo.mapper.ItemsMapper;
import com.imooc.repo.pojo.Items;
import com.imooc.repo.pojo.ItemsComments;
import com.imooc.repo.pojo.ItemsImg;
import com.imooc.repo.pojo.ItemsParam;
import com.imooc.repo.pojo.ItemsSpec;
import com.imooc.repo.pojo.vo.CommentLevelCountsVO;
import com.imooc.repo.pojo.vo.ItemCommentVO;
import com.imooc.repo.pojo.vo.SearchItemsVO;
import com.imooc.repo.pojo.vo.ShopcartVO;
import com.imooc.service.ItemService;
import com.imooc.utils.DesensitizationUtil;
import com.imooc.utils.PageDto;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@AllArgsConstructor
@Service
public class ItemServiceImpl implements ItemService {

    private final ItemsMapper itemsMapper;

    private final ItemsRepository itemsRepository;
    private final ItemsImgRepository itemsImgRepository;
    private final ItemsSpecRepository itemsSpecRepository;
    private final ItemsParamRepository itemsParamRepository;
    private final ItemsCommentsRepository itemsCommentsRepository;

    //todo 待改造
    @Autowired
    private CustomItemsMapper itemsMapperCustom;

    @Transactional(propagation = Propagation.SUPPORTS)
    @Override
    public Items queryItemById(String itemId) {
        return itemsRepository.getById(itemId);
    }

    @Transactional(propagation = Propagation.SUPPORTS)
    @Override
    public List<ItemsImg> queryItemImgList(String itemId) {
        return itemsImgRepository.lambdaQuery()
                .eq(ItemsImg::getItemId, itemId)
                .list();
    }

    @Transactional(propagation = Propagation.SUPPORTS)
    @Override
    public List<ItemsSpec> queryItemSpecList(String itemId) {
        return itemsSpecRepository.lambdaQuery()
                .eq(ItemsSpec::getItemId, itemId)
                .list();
    }

    @Transactional(propagation = Propagation.SUPPORTS)
    @Override
    public ItemsParam queryItemParam(String itemId) {
        return itemsParamRepository.lambdaQuery()
                .eq(ItemsParam::getItemId, itemId)
                .one();
    }

    @Transactional(propagation = Propagation.SUPPORTS)
    @Override
    public CommentLevelCountsVO queryCommentCounts(String itemId) {
        int goodCount = getCommentCounts(itemId, CommentLevelEnum.GOOD.type);
        int normalCount = getCommentCounts(itemId, CommentLevelEnum.NORMAL.type);
        int badCount = getCommentCounts(itemId, CommentLevelEnum.BAD.type);
        int totalCount = goodCount + normalCount + badCount;
        CommentLevelCountsVO vo = new CommentLevelCountsVO();
        vo.setGoodCounts(goodCount);
        vo.setNormalCounts(normalCount);
        vo.setBadCounts(badCount);
        vo.setTotalCounts(totalCount);
        return vo;
    }

    @Transactional(propagation = Propagation.SUPPORTS)
    int getCommentCounts(String itemId, Integer level) {
        Long count = itemsCommentsRepository.lambdaQuery()
                .eq(ItemsComments::getItemId, itemId)
                .eq(level != null, ItemsComments::getCommentLevel, level)
                .count();

        return Math.toIntExact(count);
    }

    @Transactional(propagation = Propagation.SUPPORTS)
    @Override
    public PageDto<ItemCommentVO> queryPagedComments(String itemId, Integer level, int pageNo, int pageSize) {
        Page<Items> page = Page.of(pageNo, pageSize);
        Page<ItemCommentVO> pageData = itemsMapper.queryItemComments(itemId, level, page);

        pageData.getRecords().forEach(vo -> vo.setNickname(DesensitizationUtil.commonDisplay(vo.getNickname())));

        return PageDto.of(pageData.getTotal(), pageData.getRecords());
    }

    @Transactional(propagation = Propagation.SUPPORTS)
    @Override
    public PageDto<SearchItemsVO> searchItems(String keywords, String sort, int pageNo, int pageSize) {
        Page<Items> page = Page.of(pageNo, pageSize);
        Page<SearchItemsVO> pageData = itemsMapper.searchItems(page, keywords, sort);

        return PageDto.of(pageData.getTotal(), pageData.getRecords());
    }

    @Transactional(propagation = Propagation.SUPPORTS)
    @Override
    public PageDto<SearchItemsVO> searchItemsByCat( Integer catId, String sort, int pageNo, int pageSize) {
        Page<Items> page = Page.of(pageNo, pageSize);
        Page<SearchItemsVO> pageData = itemsMapper.searchItems(page, catId, sort);

        return PageDto.of(pageData.getTotal(), pageData.getRecords());
    }

    @Transactional(propagation = Propagation.SUPPORTS)
    @Override
    public List<ShopcartVO> queryItemsBySpecIds(String specIds) {
        List<String> specIdList = Arrays.stream(specIds.split(",")).collect(Collectors.toList());
        return itemsMapperCustom.queryItemsBySpecIds(specIdList);
    }

    @Transactional(propagation = Propagation.SUPPORTS)
    @Override
    public ItemsSpec queryItemsBySpecId(String specIds) {
        return itemsSpecRepository.getById(specIds);
    }

    @Transactional(propagation = Propagation.SUPPORTS)
    @Override
    public String queryItemMainImgById(String itemId) {
        ItemsImg result = itemsImgRepository.lambdaQuery()
                .eq(ItemsImg::getItemId, itemId)
                .eq(ItemsImg::getIsMain, StatusEnum.YES.type)
                .one();
        if (result == null) {
            return null;
        }
        return result.getUrl();
    }

    @Transactional(propagation = Propagation.REQUIRED)
    @Override
    public void decreaseItemSpecStock(String specId, int buyCount) {

        //synchronized：不推荐使用，集群下无用
        //锁数据库：不推荐，性能低下

        int count = itemsMapperCustom.decreaseItemSpecStock(buyCount, specId);
        if (count != 1) {
            throw new RuntimeException("库存不足");
        }
    }
}
