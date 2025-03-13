package com.wrl.ccc.core.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 *
 */
@Data
@Component
@ConfigurationProperties(prefix = "pay")
public class PayConfig {

    private String domain;

    private Wechat wechat;
    private Ali ali;
    private Ios ios;
    private Integer timeout;

    @Data
    public static class Ali {
        private String appId;
        private String privateKey;
        private String publicKey;
        private String serverUrl;

        private String appCertPath;
        private String aliPayCertPath;
        private String aliPayRootCertPath;
    }

    @Data
    public static class Wechat {
        private String appId;
        private String appSecret;
        private String mchId;
        private String partnerKey;
        private String certPath;
        private String timeout;
    }

    @Data
    public static class Ios {
        private String sandboxUrl;
        private String verifyUrl;
        private String autoKey;
    }

}
