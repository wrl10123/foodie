package com.imooc.repo.pojo.vo;

import lombok.Data;


/**
 * 用于展示商品评价数量的VO
 */
@Data
public class CommentLevelCountsVO {

    private int totalCounts;
    private int goodCounts;
    private int normalCounts;
    private int badCounts;

}
