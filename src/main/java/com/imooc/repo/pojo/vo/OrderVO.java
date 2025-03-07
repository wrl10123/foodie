package com.imooc.repo.pojo.vo;

import com.imooc.repo.pojo.bo.ShopcartBO;
import lombok.Data;

import java.util.List;

@Data
public class OrderVO {
    private String orderId;
    private MerchantOrderVO merchantOrderVO;
    private List<ShopcartBO> toBeRemoveShopcartList;
}
