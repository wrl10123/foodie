package com.wrl.ccc.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.wrl.ccc.api.PageDto;
import com.wrl.ccc.api.PageReq;
import com.wrl.ccc.api.Result;
import com.wrl.ccc.api.req.QueryShopcartReq;
import com.wrl.ccc.api.req.ShopcartReq;
import com.wrl.ccc.core.Const;
import com.wrl.ccc.core.utils.BigDecimalUtil;
import com.wrl.ccc.core.utils.CookieUtils;
import com.wrl.ccc.core.utils.IdGenUtil;
import com.wrl.ccc.repo.ShopcartRepository;
import com.wrl.ccc.repo.pojo.Shopcart;
import com.wrl.ccc.service.ShopcartService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@AllArgsConstructor
public class ShopcartServiceImpl implements ShopcartService {

    private final ShopcartRepository shopcartRepository;

    @Override
    public Result<Integer> getShopcartCount(String userId) {
        Long count = shopcartRepository.lambdaQuery().eq(Shopcart::getUserId, userId).count();
        return Result.ok(Math.toIntExact(count));
    }

    @Override
    public PageDto<Shopcart> listShopcart(PageReq<QueryShopcartReq> req) {
        IPage<Shopcart> pageData = shopcartRepository.pageShopcart(req.getPageNo(), req.getPageSize(), req.getParams());
        return PageDto.of(pageData.getTotal(), pageData.getRecords());
    }

    @Override
    public List<Shopcart> queryShopcartAll(String userId) {
        return shopcartRepository.lambdaQuery().eq(Shopcart::getUserId, userId).list();
    }

    @Override
    public Result<String> addShopcart(String userId, ShopcartReq req) {
        Shopcart dbShopcart = shopcartRepository.getBySpaceId(userId, req.getSpecId());
        if (dbShopcart != null) {
            //改数量和价格
            shopcartRepository.lambdaUpdate()
                    .eq(Shopcart::getShopcartId, dbShopcart.getShopcartId())
                    .set(Shopcart::getBuyCounts, dbShopcart.getBuyCounts() + req.getBuyCounts())
                    .set(Shopcart::getPriceDiscount, BigDecimalUtil.add(dbShopcart.getPriceDiscount(), req.getPriceDiscount()))
                    .set(Shopcart::getPriceNormal, BigDecimalUtil.add(dbShopcart.getPriceNormal(), req.getPriceNormal()))
                    .update();
        } else {
            Shopcart shopcart = new Shopcart();
            BeanUtils.copyProperties(req, shopcart);
            //前端入参是的金额单位是：分
            shopcart.setUserId(userId);
            shopcart.setShopcartId(IdGenUtil.getShopcartId());
            shopcartRepository.save(shopcart);
        }

        return Result.ok();
    }

    @Override
    public Result<String> delShopcart(String userId, String itemSpecId) {
        Shopcart dbShopcart = shopcartRepository.getBySpaceId(userId, itemSpecId);
        if (dbShopcart != null) {
            shopcartRepository.removeById(dbShopcart);
        }
        return Result.ok();
    }

    @Override
    public void syncShopcart(String userId, HttpServletRequest request, HttpServletResponse response) {
        //从cookie里面拿购物车数据
        String shopCartCookie = CookieUtils.getCookieValue(request, Const.cookie_shopcart, true);
        List<Shopcart> cookieshopCartList = JSONUtil.toList(shopCartCookie, Shopcart.class);

        //从db里面拿购物车数据
        List<Shopcart> dbShopcartList = queryShopcartAll(userId);

        if (CollectionUtil.isEmpty(cookieshopCartList)) {
            // 1.cookie为空，db不为空。将db中的数据同步到cookie
            if (CollectionUtil.isNotEmpty(dbShopcartList)) {
                String newShopCartData = JSONUtil.toJsonStr(dbShopcartList);
                CookieUtils.setCookie(request, response, Const.cookie_shopcart, newShopCartData, true);
            }
        } else {
            Map<String, Shopcart> dbMap = dbShopcartList.stream().collect(Collectors.toMap(Shopcart::getSpecId, Function.identity()));
            for (Shopcart cookieShopcart : cookieshopCartList) {
                Shopcart dbShopcart = dbMap.get(cookieShopcart.getSpecId());
                // 2.cookie不为空，db也不为空：同一个商品，改数量，以cookie中的数量为准
                if (dbShopcart != null) {
                    if (!Objects.equals(cookieShopcart.getBuyCounts(), dbShopcart.getBuyCounts())) {
                        shopcartRepository.lambdaUpdate()
                                .eq(Shopcart::getShopcartId, cookieShopcart.getShopcartId())
                                .set(Shopcart::getBuyCounts, cookieShopcart.getBuyCounts())
                                .set(Shopcart::getPriceDiscount, cookieShopcart.getPriceDiscount())
                                .set(Shopcart::getPriceNormal, cookieShopcart.getPriceNormal())
                                .update();
                    }
                } else {
                    // 3.cookie不为空，db为空：新增到db中
                    Shopcart shopcart = new Shopcart();
                    BeanUtils.copyProperties(cookieShopcart, shopcart);
                    shopcart.setUserId(userId);
                    shopcart.setShopcartId(IdGenUtil.getShopcartId());
                    shopcartRepository.save(shopcart);
                    dbShopcartList.add(shopcart);
                }
            }
            String newShopCartData = JSONUtil.toJsonStr(dbShopcartList);
            CookieUtils.setCookie(request, response, Const.cookie_shopcart, newShopCartData, true);
        }

    }
}
