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

    @Autowired
    private ElasticsearchTemplate template;

    @Test
    public void createIndex() {
        Stu stu = new Stu();
        stu.setId(1001L);
        stu.setName("bat man");
        stu.setAge(18);

        IndexQuery query = new IndexQueryBuilder()
                .withObject(stu)
                .build();
        template.index(query);
    }

}
