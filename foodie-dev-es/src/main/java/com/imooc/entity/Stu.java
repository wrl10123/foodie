package com.imooc.entity;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;

@Data
@Document(indexName = "stu", type = "_doc")
public class Stu {

    @Id
    private Long id;

    @Field(store = true)
    private String name;

    @Field
    private Integer age;

}
