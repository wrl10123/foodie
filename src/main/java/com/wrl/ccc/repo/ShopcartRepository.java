package com.wrl.ccc.repo;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wrl.ccc.api.req.QueryShopcartReq;
import com.wrl.ccc.api.req.ShopcartReq;
import com.wrl.ccc.repo.mapper.ShopcartMapper;
import com.wrl.ccc.repo.pojo.Shopcart;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author WRL
 * @since 2025/03/25
 */
@Repository
public class ShopcartRepository extends ServiceImpl<ShopcartMapper, Shopcart> {

    public Shopcart getBySpaceId(String userId, String specId) {
        return lambdaQuery()
                .eq(Shopcart::getUserId, userId)
                .eq(Shopcart::getSpecId, specId)
                .one();
    }

    public List<Shopcart> pageShopcart(String userId, ShopcartReq req) {
        req = req == null ? new ShopcartReq() : req;
        return lambdaQuery()
                .eq(Shopcart::getUserId, userId)
                .eq(StringUtils.isEmpty(req.getSpecId()), Shopcart::getSpecId, req.getSpecId())
                .orderByDesc(Shopcart::getUpdateTime)
                .list();
    }

    public IPage<Shopcart> pageShopcart(Integer pageNo, Integer pageSize, QueryShopcartReq req) {
        Page<Shopcart> page = Page.of(pageNo, pageSize);
        return lambdaQuery()
                .eq(Shopcart::getUserId, req.getUserId())
                .in(Shopcart::getSpecId, req.getItemSpecIdList())
                .orderByDesc(Shopcart::getUpdateTime)
                .page(page);
    }


}
