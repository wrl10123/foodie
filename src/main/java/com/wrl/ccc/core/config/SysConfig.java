package com.wrl.ccc.core.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Data
@Configuration
@ConfigurationProperties(prefix = "foodie")
public class SysConfig {

    private Cors cors;

    @Data
    public static class Cors {
        private List<String> allowOrigins;
        private List<String> topAllowOrigins;
    }


}
