package com.wrl.ccc.api.vo;

import lombok.Data;

import java.util.Date;

/**
 * 展示商品评价
 */
@Data
public class ItemCommentVO {

    /**
     * 评价等级 1：好评 2：中评 3：差评
     */
    private Integer commentLevel;
    private String content;
    private String specName;
    private Date createdTime;
    private String userFace;
    private String nickname;

}
