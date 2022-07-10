package com.imooc;

import com.imooc.entity.Stu;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.elasticsearch.core.ElasticsearchTemplate;
import org.springframework.data.elasticsearch.core.query.IndexQuery;
import org.springframework.data.elasticsearch.core.query.IndexQueryBuilder;
import org.springframework.test.context.junit.jupiter.SpringExtension;

@ExtendWith(SpringExtension.class)
@SpringBootTest(classes = Application.class)
public class EsTest {

    /*
    不建议使用 ElasticsearchTemplate 对索引进行创建、更新、删除
    索引就像数据库中的表，一般不会通过代码来完成这部分
    ElasticsearchTemplate 更适用于文档数据的CRUD
     */
    @Autowired
    private ElasticsearchTemplate template;

    /**
     * 创建索引/更新索引
     */
    @Test
    public void createIndex() {
        Stu stu = new Stu();
        stu.setId(1002L);
        stu.setName("bat man");
        stu.setAge(18);
        stu.setMoney(399.9f);
        stu.setSign("I am spider man");
        stu.setDescription("I wish i am spider man");

        IndexQuery query = new IndexQueryBuilder()
                .withObject(stu)
                .build();
        template.index(query);
    }


    /**
     * 删除索引
     */
    @Test
    public void deleteIndex() {
        template.deleteIndex(Stu.class);
    }

}
