package com.wrl.ccc.service.impl;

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

    private final CarouselRepository carouselRepository;

    @Transactional(propagation = Propagation.SUPPORTS)
    @Override
    public List<Carousel> queryAll(Integer isShow) {

        return carouselRepository.lambdaQuery()
                .eq(Carousel::getIsShow, isShow)
                .orderByDesc(Carousel::getSort)
                .list();
    }
}
