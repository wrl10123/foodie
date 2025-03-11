package com.wrl.ccc.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wrl.ccc.api.PageDto;
import com.wrl.ccc.api.vo.CommentLevelCountsVO;
import com.wrl.ccc.api.vo.ItemCommentVO;
import com.wrl.ccc.api.vo.SearchItemsVO;
import com.wrl.ccc.api.vo.ShopcartVO;
import com.wrl.ccc.core.enums.CommentLevelEnum;
import com.wrl.ccc.core.enums.StatusEnum;
import com.wrl.ccc.core.utils.DesensitizationUtil;
import com.wrl.ccc.repo.ItemsCommentsRepository;
import com.wrl.ccc.repo.ItemsImgRepository;
import com.wrl.ccc.repo.ItemsParamRepository;
import com.wrl.ccc.repo.ItemsRepository;
import com.wrl.ccc.repo.ItemsSpecRepository;
import com.wrl.ccc.repo.mapper.CustomItemsMapper;
import com.wrl.ccc.repo.mapper.ItemsMapper;
import com.wrl.ccc.repo.pojo.Items;
import com.wrl.ccc.repo.pojo.ItemsComments;
import com.wrl.ccc.repo.pojo.ItemsImg;
import com.wrl.ccc.repo.pojo.ItemsParam;
import com.wrl.ccc.repo.pojo.ItemsSpec;
import com.wrl.ccc.service.ItemService;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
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
    public PageDto<SearchItemsVO> searchItemsByCat(Integer catId, String sort, int pageNo, int pageSize) {
        Page<Items> page = Page.of(pageNo, pageSize);
        Page<SearchItemsVO> pageData = itemsMapper.searchItemsByCatId(page, catId, sort);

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
