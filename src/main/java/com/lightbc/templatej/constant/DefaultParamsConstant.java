package com.lightbc.templatej.constant;

/**
 * 插件默认参数常量
 */
public interface DefaultParamsConstant {
    // 作者
    String DEFAULT_AUTHOR = "lightbc";
    // 版本
    String DEFAULT_VERSION = "1.0.0";
    // 插件名称
    String DEFAULT_PLUGIN_NAME = "TemplateJ";
    // 连接配置文件名称
    String DEFAULT_CONNECTION_NAME = "Conn";
    // 默认模板名称
    String DEFAULT_GROUP_NAME = "Default";
    // 默认模板组文件列表
    String[] DEFAULT_GROUP_FILES = {"Controller.java", "Service.java", "ServiceImpl.java", "MapperDao.java", "MapperXml.xml", "Entity.java", "BaseException.java", "BaseExceptionAspect.java", "Result.java"};
    // 默认模板引擎
    String[] DEFAULT_ENGINES = {"FreeMarker", "Velocity"};
    // Java type
    Object[][] DEFAULT_JAVA_TYPE = new Object[][]{
            new Object[]{"varchar", "java.lang.String"},
            new Object[]{"char", "java.lang.String"},
            new Object[]{"text", "java.lang.String"},
            new Object[]{"decimal", "java.lang.Double"},
            new Object[]{"integer", "java.lang.Integer"},
            new Object[]{"int", "java.lang.Integer"},
            new Object[]{"datetime", "java.util.Date"},
            new Object[]{"timestamp", "java.util.Date"},
            new Object[]{"boolean", "java.lang.Boolean"},
            new Object[]{"date", "java.util.Date"},
            new Object[]{"longtext", "java.lang.String"},
            new Object[]{"double", "java.lang.Double"},
            new Object[]{"float", "java.lang.Float"},
            new Object[]{"bigint", "java.lang.Long"}
    };
    // JDBC type
    Object[][] DEFAULT_JDBC_TYPE = new Object[][]{
            new Object[]{"tinyint", "tinyint"},
            new Object[]{"smallint", "smallint"},
            new Object[]{"int", "integer"},
            new Object[]{"integer", "integer"},
            new Object[]{"bigint", "bigint"},
            new Object[]{"bit", "bit"},
            new Object[]{"real", "real"},
            new Object[]{"double", "double"},
            new Object[]{"float", "float"},
            new Object[]{"decimal", "decimal"},
            new Object[]{"numeric", "numeric"},
            new Object[]{"char", "char"},
            new Object[]{"varchar", "varchar"},
            new Object[]{"date", "date"},
            new Object[]{"time", "time"},
            new Object[]{"timestamp", "timestamp"},
            new Object[]{"datetime", "timestamp"},
            new Object[]{"blob", "blob"},
            new Object[]{"tinytext", "longvarchar"},
            new Object[]{"text", "longvarchar"},
            new Object[]{"longtext", "longvarchar"},
            new Object[]{"binary", "binary"},
            new Object[]{"varbinary", "varbinary"}
    };
}
