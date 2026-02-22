package top.rainio;

import com.baomidou.mybatisplus.generator.FastAutoGenerator;
import com.baomidou.mybatisplus.generator.config.rules.DateType;
import com.baomidou.mybatisplus.generator.config.rules.NamingStrategy;
import com.baomidou.mybatisplus.generator.engine.FreemarkerTemplateEngine;

import java.io.File;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

/**
 * MyBatis-Plus 代码生成器
 */
public class MpCodeGenerator {

    // 数据库配置
    private static final String DB_URL = "jdbc:mysql://192.168.234.128:3306/rainio_mall_ad_db?useUnicode=true&characterEncoding=utf-8&useSSL=true&serverTimezone=UTC&remarks=true&useInformationSchema=true";
    private static final String DB_USERNAME = "root";
    private static final String DB_PASSWORD = "root";
    // 基础包配置（替换为你的项目包名）
    private static final String BASE_PACKAGE = "top.rainio";
    private static final String MODULE_NAME = "rainio-mall-generator"; // 业务模块名
    private static final String PROJECT_NAME = "Rainio Mall Advertisement"; // 业务模块名
    private static final String AUTHOR = "Rainio"; // 开发团队 / 作者
    // 输出路径
    private static final String PROJECT_PATH = System.getProperty("user.dir") + "/" + MODULE_NAME;
    private static final String JAVA_FILE_DIR = PROJECT_PATH + "/src/main/java";
    private static final String RESOURCE_FILE_DIR = PROJECT_PATH + "/src/main/resources";
    private static final List<String> OTHER_DIR = Stream.of("dto", "config")
            .map(suffix -> JAVA_FILE_DIR + "/" + BASE_PACKAGE.replace('.', '/') + "/" + suffix)
            .toList();
    // 过滤规则
    private static final List<String> TABLE_PREFIX_FILTER_RULES = List.of("t_", "sys_"); // 表前缀过滤规则
    private static final List<String> COLUMN_PREFIX_FILTERS_RULES = List.of("f_"); // 字段前缀过滤规则
    // 需要生成的表
    private static final List<String> TABLES = List.of("bmg_carousel");

    public static void generator() {
        FastAutoGenerator.create(DB_URL, DB_USERNAME, DB_PASSWORD)
                .globalConfig(builder -> builder
                        .author(AUTHOR)
                        .outputDir(JAVA_FILE_DIR)
                        .commentDate("yyyy-MM-dd")
                        .dateType(DateType.TIME_PACK) // 日期类型使用java.time包; SQL_PACK -> java.sql.*; ONLY_DATE -> java.util.Date
                        .disableOpenDir() // 生成后不自动打开文件夹
                        .enableSpringdoc() // 开启 SpringDoc 注解自动生成
                )
                .injectionConfig(builder -> builder
                        .customMap(Collections.singletonMap("projectName", PROJECT_NAME))
                        .beforeOutputFile((tableInfo, objectMap) -> {
                            OTHER_DIR.forEach(dir -> {
                                File fileDir = new File(dir);
                                if (!fileDir.exists()) fileDir.mkdirs();
                            });
                            objectMap.put("skipOutput", true); // 标记临时文件为「跳过输出」
                        })
                )
                .packageConfig(builder -> builder
                        .parent(BASE_PACKAGE)
                        .entity("entity") // 设置实体类包名
                        .mapper("mapper") // 设置 Mapper 接口包名
                        .xml("mapper.xml") // 设置 Mapper XML 文件包名
                        // .pathInfo(Collections.singletonMap(OutputFile.xml, RESOURCE_FILE_DIR + "/mappers")) // 设置Mapper XML位置到Resources
                        .controller("controller")
                        .service("service") // 设置 Service 接口包名
                        .serviceImpl("service.impl") // 设置 Service 实现类包名
                )
                .strategyConfig(builder -> builder
                        .addInclude(TABLES) // 设置需要生成的表名
                        .addTablePrefix(TABLE_PREFIX_FILTER_RULES) // 过滤表前缀（如t_user → UserEntity）
                        .addFieldPrefix(COLUMN_PREFIX_FILTERS_RULES) // 过滤字段前缀（如f_name → name）

                        // 实体类策略
                        .entityBuilder()
                        .enableLombok() // 启用 Lombok 注解
                        .enableChainModel() // 启用链式调用
                        .enableTableFieldAnnotation() // 启用字段注解
                        // .versionColumnName("version") // 乐观锁字段名
                        // .versionPropertyName("version") // 乐观锁属性名
                        // .logicDeleteColumnName("deleted") // 逻辑删除字段名
                        // .logicDeletePropertyName("deleted") // 逻辑删除属性名
                        .naming(NamingStrategy.underline_to_camel) // 表名转驼峰
                        .columnNaming(NamingStrategy.underline_to_camel) // 字段名转驼峰
                        // .formatFileName("%sEntity") // 实体类名格式（如UserEntity）

                        // Mapper 策略
                        .mapperBuilder()
                        .enableBaseResultMap() // 生成 BaseResultMap
                        .enableBaseColumnList() // 生成 BaseColumnList
                        // .enableMapperAnnotation() // 启用@Mapper注解（弃用，推荐使用 @MapperScan 方式替代 @Mapper）
                        .formatMapperFileName("%sMapper") // Mapper接口名（如UserMapper）
                        .formatXmlFileName("%sMapper") // Mapper XML文件名（如UserMapper.xml）

                        // Service 策略
                        .serviceBuilder()
                        .formatServiceFileName("%sService") // Service接口名（如UserService）
                        .formatServiceImplFileName("%sServiceImpl") // Service实现类名（如UserServiceImpl）

                        // Controller 策略
                        .controllerBuilder()
                        .enableRestStyle() // 启用 REST 风格
                        .enableHyphenStyle() // URL驼峰转连字符（userInfo → user-info）
                        .formatFileName("%sController") // 控制器名（如UserController）
                )
                .templateEngine(new FreemarkerTemplateEngine())
                .execute();
    }

    public static void main(String[] args) {
        generator();
    }
}