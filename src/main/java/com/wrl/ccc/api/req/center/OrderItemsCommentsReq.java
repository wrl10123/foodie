package com.wrl.ccc.api.req.center;

import lombok.Data;

@Data
public class OrderItemsCommentsReq {

    private String commentId;
    private String itemId;
    private String itemName;
    private String itemSpecId;
    private String itemSpecName;
    private Integer commentLevel;
    private String content;

}
