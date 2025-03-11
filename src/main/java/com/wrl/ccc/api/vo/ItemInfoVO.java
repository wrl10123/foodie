package com.wrl.ccc.api.vo;

import com.wrl.ccc.repo.pojo.Items;
import com.wrl.ccc.repo.pojo.ItemsImg;
import com.wrl.ccc.repo.pojo.ItemsParam;
import com.wrl.ccc.repo.pojo.ItemsSpec;
import lombok.Data;

import java.util.List;

@Data
public class ItemInfoVO {

    private Items item;
    private List<ItemsImg> itemImgList;
    private List<ItemsSpec> itemSpecList;
    private ItemsParam itemParams;
}
