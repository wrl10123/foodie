package com.wrl.ccc.api.req;

import lombok.Data;

import java.util.List;

@Data
public class QueryShopcartReq {

    /**
     * 用户id
     */
    private String userId;

    /**
     * 购物车中勾选的商品规格id
     */
    private List<String> itemSpecIdList;

}
