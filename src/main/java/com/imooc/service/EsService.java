package com.imooc.service;

import com.imooc.utils.PageDto;

public interface EsService {

    PageDto searchItems(String keywords, String sort, Integer page, Integer pageSize);
}
