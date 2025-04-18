package com.wrl.ccc.service;

import com.wrl.ccc.api.PageDto;
import com.wrl.ccc.api.PageReq;
import com.wrl.ccc.api.Result;
import com.wrl.ccc.api.req.QueryShopcartReq;
import com.wrl.ccc.api.req.ShopcartReq;
import com.wrl.ccc.repo.pojo.Shopcart;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.util.List;

public interface ShopcartService {

    /**
     * 查询购物车总数
     */
    Result<Integer> getShopcartCount(String userId);

    /**
     * 查询购物车列表
     */
    PageDto<Shopcart> listShopcart(PageReq<QueryShopcartReq> req);

    /**
     * 查询购物车所有商品
     * 注意！！！一般不对外提供
     */
    List<Shopcart> queryShopcartAll(String userId);

    /**
     * 添加商品到购物车
     */
    Result<String> addShopcart(String userId, ShopcartReq shopcartBO);

    /**
     * 移除购物车中的商品
     */
    Result<String> delShopcart(String userId, String specId);

    /**
     * 登录或注册成功，需要
     * 同步cookie和db中的购物车数据
     */
    void syncShopcart(String userId,
                      HttpServletRequest request,
                      HttpServletResponse response);


//    Result<String> submitOrderItem(String userId, List<String> specId,
//                                   HttpServletRequest request,
//                                   HttpServletResponse response);
}
