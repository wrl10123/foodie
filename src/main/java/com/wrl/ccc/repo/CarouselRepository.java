package com.wrl.ccc.repo;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wrl.ccc.repo.mapper.CarouselMapper;
import com.wrl.ccc.repo.pojo.Carousel;
import org.springframework.stereotype.Repository;

@Repository
public class CarouselRepository extends ServiceImpl<CarouselMapper, Carousel> {
}
