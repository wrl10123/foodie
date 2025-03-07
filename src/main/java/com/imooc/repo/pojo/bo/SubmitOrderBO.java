package com.imooc.repo.pojo.bo;

import lombok.Data;
import lombok.ToString;

@Data
@ToString
public class SubmitOrderBO {

    private String userId;
    private String itemSpecIds;
    private String addressId;
    private Integer payMethod;
    private String leftMsg;

    private String token;

}
