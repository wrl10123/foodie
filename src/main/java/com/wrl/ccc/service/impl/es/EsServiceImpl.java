//package com.wrl.ccc.service.impl.es;
//
//import com.wrl.ccc.repo.pojo.es.Items;
//import com.wrl.ccc.service.EsService;
//import com.wrl.ccc.utils.PageDto;
//import lombok.AllArgsConstructor;
//import org.springframework.data.domain.PageRequest;
//import org.springframework.data.domain.Pageable;
//import org.springframework.data.elasticsearch.client.elc.ElasticsearchTemplate;
//import org.springframework.data.elasticsearch.client.elc.QueryBuilders;
//import org.springframework.data.elasticsearch.client.erhlc.NativeSearchQueryBuilder;
//import org.springframework.data.elasticsearch.core.query.BaseQueryBuilder;
//import org.springframework.stereotype.Service;
//
//@Service
//@AllArgsConstructor
//public class EsServiceImpl implements EsService {
//
//    private final ElasticsearchTemplate elasticsearchTemplate;
//
//    @Override
//    public PageDto searchItems(String keywords, String sort, Integer page, Integer pageSize) {
//        //定义高亮
//        String preTag = "<font color='red'>";
//        String postTag = "</font>";
//        //分页
//        Pageable pageable = PageRequest.of(page, pageSize);
//        //检索字段
//        String fileName = "itemName";
//        BaseQueryBuilder query = new NativeSearchQueryBuilder()
//                .withQuery(QueryBuilders.matchQuery(fileName, keywords))
//                .withHighlightFields(new HighlightBuilder.Field(fileName)
//                        .preTags(preTag)
//                        .postTags(postTag))
//                .withPageable(pageable)
//                .build();
//
//        AggregatedPage<Items> pageItems = elasticsearchTemplate.queryForPage(query, Items.class, new MySearchResult());
//
//        PageDto gridResult = new PageDto();
//        gridResult.setRows(pageItems.getContent());
//        gridResult.setPage(page + 1);
//        gridResult.setTotal(pageItems.getTotalPages());
//        gridResult.setRecords(pageItems.getTotalElements());
//        return gridResult;
//    }
//
//
//}
