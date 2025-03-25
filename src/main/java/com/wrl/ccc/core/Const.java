package com.wrl.ccc.core;

public class Const {

    /**
     * 时间
     */
    public static String DATETIME_PATTERN = "yyyy-MM-dd HH:mm:ss";
    public static String DATE_PATTERN = "yyyyMMddHHmmss";

    /**
     * 文件存储路径
     */
    public static String imageUserFaceLocation = "D:\\images\\foodie\\faces";
    public static String imageServerUrl = "http://localhost:8088/foodie/faces";

    /**
     * redis
     */
    public static String project_name = "foodie";
    //用户
    public static final String REDIS_USER_TOKEN = project_name + ":REDIS_USER_TOKEN";

    //轮播图
    public static String redis_index_carousel = project_name + ":index:carousel";
    //一级分类
    public static String redis_index_cat = project_name + ":index:cat";
    //二级分类
    public static String redis_index_sub_cat = project_name + ":index:subCat";
    //一级分类下的8个商品
    public static String redis_index_items_8 = project_name + ":index:Items8";

    //购物车
    public static final String cookie_shopcart = "shopcart";
    //订单
    public static String redis_order_token = project_name + ":order_token:";
}
