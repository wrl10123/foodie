package com.imooc.repo.pojo.vo;

import com.imooc.repo.pojo.es.Items;
import com.imooc.repo.pojo.ItemsImg;
import com.imooc.repo.pojo.ItemsParam;
import com.imooc.repo.pojo.ItemsSpec;
import lombok.Data;

import java.util.List;

@Data
public class ItemInfoVO {

    private Items item;
    private List<ItemsImg> itemImgList;
    private List<ItemsSpec> itemSpecList;
    private ItemsParam itemParams;
}
