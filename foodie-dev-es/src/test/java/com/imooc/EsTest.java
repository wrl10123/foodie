package com.imooc;

import com.imooc.entity.Stu;
import org.elasticsearch.action.index.IndexRequest;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.fetch.subphase.highlight.HighlightBuilder;
import org.elasticsearch.search.sort.FieldSortBuilder;
import org.elasticsearch.search.sort.SortBuilder;
import org.elasticsearch.search.sort.SortOrder;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.core.ElasticsearchTemplate;
import org.springframework.data.elasticsearch.core.aggregation.AggregatedPage;
import org.springframework.data.elasticsearch.core.query.*;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
     * 创建索引/覆盖式更新索引
     */
    @Test
    public void createIndex() {
        Stu stu = new Stu();
        stu.setId(1004L);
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
                .withId("1002")
                .withIndexRequest(indexRequest)
                .build();
        template.update(updateQuery);
    }

    @Test
    public void getIndexStu() {
        GetQuery getQuery = new GetQuery();
        getQuery.setId("1002");
        Stu stu = template.queryForObject(getQuery, Stu.class);
        System.out.println(stu);
    }

    /**
     * 删除索引
     */
    @Test
    public void deleteIndex() {
//        template.deleteIndex(Stu.class);
        //删除文档
        template.delete(Stu.class, "1002");
    }

    /**
     * 全文检索
     */
    @Test
    public void searchStuDoc() {
        Pageable pageable = PageRequest.of(0, 5);

        SearchQuery query = new NativeSearchQueryBuilder()
                .withQuery(QueryBuilders.matchQuery("description", "man wang"))
                .withPageable(pageable)
                .build();
        AggregatedPage<Stu> pageStu = template.queryForPage(query, Stu.class);
        List<Stu> stus = pageStu.getContent();
        for (Stu stu : stus) {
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
        AggregatedPage<Stu> pageStu = template.queryForPage(query, Stu.class);
        List<Stu> stus = pageStu.getContent();
        for (Stu stu : stus) {
            System.out.println(stu);
        }
    }

    /**
     * 排序
     */
    @Test
    public void sortStuDoc() {
        Pageable pageable = PageRequest.of(0, 5);

        FieldSortBuilder sortBuilder = new FieldSortBuilder("money")
                .order(SortOrder.DESC);

        SearchQuery query = new NativeSearchQueryBuilder()
                .withQuery(QueryBuilders.matchQuery("description", "man wang"))
                .withPageable(pageable)
                .withSort(sortBuilder)
                .build();
        AggregatedPage<Stu> pageStu = template.queryForPage(query, Stu.class);
        List<Stu> stus = pageStu.getContent();
        for (Stu stu : stus) {
            System.out.println(stu);
        }
    }
}
