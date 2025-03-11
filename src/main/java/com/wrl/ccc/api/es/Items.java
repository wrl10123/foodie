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
//@Document(indexName = "foodie-items-ik")
//@ToString
//public class Items {
//    /**
//     * 加上id注解以后，es系统生成的id和数据id可以保持一致
//     * 否则系统会随机生成自己的id
//     */
//    @Id
//    @Field(store = true, type = FieldType.Text, index = false)
//    private String itemId;
//
//    @Field(store = true, type = FieldType.Text, index = true)
//    private String itemName;
//
//    @Field(store = true, type = FieldType.Text, index = false)
//    private String imgUrl;
//
//    @Field(store = true, type = FieldType.Integer)
//    private Integer price;
//
//    @Field(store = true, type = FieldType.Integer)
//    private Integer sellCounts;
//
//}
