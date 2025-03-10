package com.imooc.controller;

import com.imooc.service.EsService;
import com.imooc.utils.IMOOCJSONResult;
import com.imooc.utils.PageDto;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("items")
public class ItemsController {

    @Autowired
    private EsService esService;

    /**
     * 搜索商品列表
     *
     * @param keywords 关键字
     * @param sort     派排序
     * @param page
     * @param pageSize
     * @return
     */
    @GetMapping("es/search")
    public IMOOCJSONResult search(String keywords,
                                  String sort,
                                  Integer page,
                                  Integer pageSize) {
        if (StringUtils.isBlank(keywords)) {
            return IMOOCJSONResult.errorMsg("搜索关键词不能为空");
        }
        PageDto result = esService.searchItems(keywords, sort, page, pageSize);
        return IMOOCJSONResult.ok(result);
    }

}
