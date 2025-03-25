package com.wrl.ccc.core.utils;

import cn.hutool.core.util.IdUtil;

public class IdGenUtil {

    /**
     * 生成购物车商品id
     */
    public static String getShopcartId() {
        return "SC" + IdUtil.getSnowflakeNextIdStr();
    }

}
