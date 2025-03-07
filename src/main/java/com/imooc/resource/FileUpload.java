package com.imooc.resource;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.PropertySource;
import org.springframework.stereotype.Component;

@Data
@Component
public class FileUpload {

    private String imageUserFaceLocation ="D:\\v_irlwang\\images\\foodie\\faces";
    private String imageServerUrl = "http://localhost:8088/foodie/faces";


}
