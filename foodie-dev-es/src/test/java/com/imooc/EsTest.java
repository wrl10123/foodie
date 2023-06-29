package com.imooc;

import com.imooc.es.pojo.Items;
import com.imooc.es.pojo.Stu;
import org.elasticsearch.action.index.IndexRequest;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.fetch.subphase.highlight.HighlightBuilder;
import org.elasticsearch.search.sort.FieldSortBuilder;
import org.elasticsearch.search.sort.SortOrder;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.core.ElasticsearchTemplate;
import org.springframework.data.elasticsearch.core.aggregation.AggregatedPage;
import org.springframework.data.elasticsearch.core.query.GetQuery;
import org.springframework.data.elasticsearch.core.query.IndexQuery;
import org.springframework.data.elasticsearch.core.query.IndexQueryBuilder;
import org.springframework.data.elasticsearch.core.query.NativeSearchQueryBuilder;
import org.springframework.data.elasticsearch.core.query.SearchQuery;
import org.springframework.data.elasticsearch.core.query.UpdateQuery;
import org.springframework.data.elasticsearch.core.query.UpdateQueryBuilder;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@ExtendWith(SpringExtension.class)
@SpringBootTest(classes = EsApplication.class)
public class EsTest {

    /*
    不建议使用 ElasticsearchTemplate 对索引进行创建、更新、删除
    索引就像数据库中的表，一般不会通过代码来完成这部分
    ElasticsearchTemplate 更适用于文档数据的CRUD
     */
    @Autowired
    private ElasticsearchTemplate template;

    /**
     * 创建索引/覆盖式更新索引
     */
    @Test
    public void createIndex() {
        Stu stu = new Stu();
        stu.setId(1005L);
        stu.setName("dog");
        stu.setAge(2);
        stu.setMoney(1.0f);
        stu.setSign("it is dog");
        stu.setDescription("wang~ wang~");

        IndexQuery query = new IndexQueryBuilder()
                .withObject(stu)
                .build();
        template.index(query);
    }

    /**
     * 更新文档数据
     */
    @Test
    public void updateStuDoc() {
        Map<String, Object> sourceMap = new HashMap<>();
        sourceMap.put("sign", "I am not super man");
        sourceMap.put("money", 99.1f);
        sourceMap.put("age", 101);

        IndexRequest indexRequest = new IndexRequest();
        indexRequest.source(sourceMap);

        UpdateQuery updateQuery = new UpdateQueryBuilder()
                .withClass(Stu.class)
                .withId("1004")
                .withIndexRequest(indexRequest)
                .build();
        template.update(updateQuery);
    }

    @Test
    public void getIndexStu() {
        GetQuery getQuery = new GetQuery();
        getQuery.setId("cake-1001");
        Items stu = template.queryForObject(getQuery, Items.class);
        System.out.println(stu);
    }

    /**
     * 删除索引
     */
    @Test
    public void deleteIndex() {
//        template.deleteIndex(Stu.class);
        //删除文档
        template.delete(Items.class, "1002");
    }

    /**
     * 全文检索
     */
    @Test
    public void searchStuDoc() {
        Pageable pageable = PageRequest.of(1, 5);

        SearchQuery query = new NativeSearchQueryBuilder()
                .withQuery(QueryBuilders.matchQuery("itemName", "好吃的好货"))
                .withPageable(pageable)
                .build();
        AggregatedPage<Items> pageStu = template.queryForPage(query, Items.class);
        List<Items> list = pageStu.getContent();
        for (Items stu : list) {
            System.out.println(stu);
        }
    }

    /**
     * 高亮检索
     * 未完成，懒得写
     */
    @Test
    public void highLightStuDoc() {
        String preTag = "<font color='red'>";
        String postTag = "</font>";

        SearchQuery query = new NativeSearchQueryBuilder()
                .withQuery(QueryBuilders.matchQuery("description", "man wang"))
                .withHighlightFields(new HighlightBuilder.Field("description")
                        .preTags(preTag)
                        .postTags(postTag))
                .build();
        AggregatedPage<Items> pageStu = template.queryForPage(query, Items.class);
        List<Items> stus = pageStu.getContent();
        for (Items stu : stus) {
            System.out.println(stu);
        }
    }

    /**
     * 排序
     */
    @Test
    public void sortStuDoc() {
        SearchQuery query = new NativeSearchQueryBuilder()
                .withQuery(QueryBuilders.matchQuery("itemName", "好吃的吃货"))
                .build();
        List<Items> items = template.queryForList(query, Items.class);
        for (Items stu : items) {
            System.out.println(stu);
        }
    }
}
