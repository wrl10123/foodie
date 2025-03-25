package com.wrl.ccc;


import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.generator.FastAutoGenerator;
import com.baomidou.mybatisplus.generator.config.DataSourceConfig;
import com.baomidou.mybatisplus.generator.config.rules.NamingStrategy;
import lombok.Data;
import org.apache.ibatis.annotations.Mapper;

/**
 * 代码生成器
 * <p>
 * 2024/6/11
 */
public class GeneratorV2 {

    private static final String USERNAME = System.getenv().get("USER");

    /**
     * 项目信息
     */
    private static final String PROJECT_PATH = System.getProperty("user.dir");
    private static final String JAVA_PATH = "/src/main/java";
    private static final String MODULE_NAME = "";
    private static final String BASE_PACKAGE = "com.wrl.ccc";

    /**
     * 数据库信息
     */
    private static final String DATABASE_IP = "39.108.154.18";
    private static final String DATABASE_PORT = "3306";
    private static final String DATABASE_NAME = "foodie-shop";
    private static final String DATABASE_USERNAME = "root";
    private static final String DATABASE_PASSWORD = "WRLwrl123.";

    private static final String DATABASE_URL =
            String.format("jdbc:mysql://%s:%s/%s?useUnicode=true&characterEncoding=utf-8&useSSL=false&serverTimezone=Asia/Shanghai",
                    DATABASE_IP, DATABASE_PORT, DATABASE_NAME);

    public static void main(String[] args) {
        // 传入需要生成的表名，多个用英文逗号分隔，所有用 all 表示
        genCode("shopcart");
    }

    private static void genCode(String tables) {
        DataSourceConfig.Builder dataSourceConfig = new DataSourceConfig.Builder(DATABASE_URL, DATABASE_USERNAME, DATABASE_PASSWORD);

        //1. 配置数据源
//        FastAutoGenerator.create(DATABASE_URL, DATABASE_USERNAME, DATABASE_PASSWORD)
        FastAutoGenerator.create(dataSourceConfig)
                // 2. 全局配置
                .globalConfig(builder -> builder.author("WRL") // 设置作者
//                        .enableSwagger() // 开启 swagger 模式
                        .disableOpenDir()
                        .commentDate("yyyy/MM/dd")
//                        .dateType(DateType.TIME_PACK)
                        .outputDir(PROJECT_PATH + MODULE_NAME + JAVA_PATH))// 指定输出目录
                //3. 包配置
                .packageConfig(builder -> builder.parent(BASE_PACKAGE)
                        .entity("repo.pojo")
                        .mapper("repo.mapper")
                        .service("repo")
                        .serviceImpl("repo")
                        .controller("controller"))
                //4. 模板配置。

                //配置策略
                .strategyConfig(builder -> builder.addInclude(tables) // 设置需要生成的表名
                        .addTablePrefix("t_", "c_")   // 设置过滤表前缀
                        .serviceBuilder())

                //配置 controller
                .strategyConfig(builder -> builder.controllerBuilder()
                        .disable()  //不生成
                        .enableRestStyle()) //开启生成@RestController 控制器

                //配置 service
                .strategyConfig(builder -> builder.serviceBuilder()
                        //service
                        .formatServiceFileName("%sService")
                        .disableService()   //不生成接口

                        //serviceImpl
                        .formatServiceImplFileName("%sRepository")  //改类名
                )

                //配置 mapper
                .strategyConfig(builder -> builder.mapperBuilder()
                        .disableMapperXml() //不生成xml
                        .mapperAnnotation(Mapper.class))

                //配置 pojo
                .strategyConfig(builder -> builder.entityBuilder()
                        .enableFileOverride()   //开启覆盖
//                        .idType(IdType.AUTO)    //id自增
                        .enableLombok()
                        .disableSerialVersionUID()
                        .columnNaming(NamingStrategy.underline_to_camel)    //转驼峰
                )

                //执行
                .execute();
    }
}
