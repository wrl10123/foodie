package com.wrl.ccc.repo.pojo;

import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

@Data
public class Items {

    @TableId
    private String itemId;

    private String itemName;

    private String imgUrl;

    private Integer price;

    private Integer sellCounts;

}
