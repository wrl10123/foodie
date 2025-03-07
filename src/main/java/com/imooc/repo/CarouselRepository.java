package com.imooc.repo;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.imooc.repo.mapper.CarouselMapper;
import com.imooc.repo.pojo.Carousel;
import org.springframework.stereotype.Repository;

@Repository
public class CarouselRepository extends ServiceImpl<CarouselMapper, Carousel> {
}
