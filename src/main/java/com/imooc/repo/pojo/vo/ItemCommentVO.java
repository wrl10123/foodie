package com.imooc.repo.pojo.vo;

import lombok.Data;

import java.util.Date;

/**
 * 展示商品评价
 */
@Data
public class ItemCommentVO {

    private Integer commentLevel;
    private String content;
    private String specName;
    private Date createdTime;
    private String userFace;
    private String nickname;

}
