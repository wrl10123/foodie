package com.wrl.ccc.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.json.JSONUtil;
import com.wrl.ccc.core.Const;
import com.wrl.ccc.core.utils.RedisOperator;
import com.wrl.ccc.repo.CarouselRepository;
import com.wrl.ccc.repo.pojo.Carousel;
import com.wrl.ccc.service.CarouselService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@AllArgsConstructor
@Service
public class CarouselServiceImpl implements CarouselService {

    private final RedisOperator redisOperator;

    private final CarouselRepository carouselRepository;

    @Transactional(propagation = Propagation.SUPPORTS)
    @Override
    public List<Carousel> queryAll(Integer isShow) {
        List<Carousel> carousels = redisOperator.getList(Const.redis_index_carousel, Carousel.class);
        if (CollectionUtil.isEmpty(carousels)) {

            carousels = carouselRepository.lambdaQuery()
                    .eq(Carousel::getIsShow, isShow)
                    .orderByDesc(Carousel::getSort)
                    .list();

            redisOperator.set(Const.redis_index_carousel, JSONUtil.toJsonStr(carousels));
        }
        return carousels;
    }
}
