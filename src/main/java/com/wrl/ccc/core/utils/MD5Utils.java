package com.wrl.ccc.core.utils;

import cn.hutool.core.codec.Base64;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

@Slf4j
public class MD5Utils {

    public static String getMD5Str(String strValue) {
        try {
            MessageDigest md5 = MessageDigest.getInstance("MD5");
            return Base64.encode(md5.digest(strValue.getBytes()));
        } catch (NoSuchAlgorithmException e) {
            log.error("字符串转MD5出错：{}", strValue);
        }
        return StringUtils.EMPTY;
    }
}
