package com.wrl.ccc.api.vo;

import com.wrl.ccc.api.bo.ShopcartBO;
import lombok.Data;

import java.util.List;

@Data
public class OrderVO {
    private String orderId;
    private MerchantOrderVO merchantOrderVO;
    private List<ShopcartBO> toBeRemoveShopcartList;
}
