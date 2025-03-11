//package com.wrl.ccc.repo.pojo.es;
//
//import lombok.Data;
//import lombok.ToString;
//import org.springframework.data.annotation.Id;
//import org.springframework.data.elasticsearch.annotations.Document;
//import org.springframework.data.elasticsearch.annotations.Field;
//import org.springframework.data.elasticsearch.annotations.FieldType;
//
///**
// * es文档映射类
// * 新版本可以忽略type=_doc
// * 这里使用旧版本，所以会写上
// */
//@Data
//@Document(indexName = "stu")
//@ToString
//public class Stu {
//
//    /**
//     * 加上id注解以后，es系统生成的id和数据id可以保持一致
//     * 否则系统会随机生成自己的id
//     */
//    @Id
//    private Long id;
//
//    @Field(store = true)
//    private String name;
//
//    @Field
//    private Integer age;
//
//    @Field(store = true, type = FieldType.Keyword)
//    private float money;
//
//    @Field(store = true)
//    private String sign;
//
//    @Field(store = true)
//    private String description;
//
//
//}
