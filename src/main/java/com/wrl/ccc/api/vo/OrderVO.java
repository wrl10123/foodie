package com.wrl.ccc.api.vo;

import com.wrl.ccc.api.req.ShopcartReq;
import lombok.Data;

import java.util.List;

@Data
public class OrderVO {
    private String orderId;
    private MerchantOrderVO merchantOrderVO;
    private List<ShopcartReq> toBeRemoveShopcartList;
}
