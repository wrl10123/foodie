package com.wrl.ccc.service;

import com.wrl.ccc.api.PageDto;

public interface EsService {

    PageDto searchItems(String keywords, String sort, Integer page, Integer pageSize);
}
