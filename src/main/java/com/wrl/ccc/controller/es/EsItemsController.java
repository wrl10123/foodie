package com.wrl.ccc.controller.es;

import com.wrl.ccc.api.Result;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * ES商品搜索
 */
@Slf4j
@RestController
@RequestMapping("items")
public class EsItemsController {

//    @Autowired
//    private EsService esService;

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
    public Result search(String keywords,
                         String sort,
                         Integer page,
                         Integer pageSize) {
        if (StringUtils.isBlank(keywords)) {
            return Result.errorMsg("搜索关键词不能为空");
        }
//        PageDto result = esService.searchItems(keywords, sort, page, pageSize);
        return Result.ok();
    }

}
