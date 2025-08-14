package com.lightbc.templatej;

import com.lightbc.templatej.entity.Template;
import com.lightbc.templatej.enums.DefaultTemplate;
import com.lightbc.templatej.interfaces.ConfigInterface;

import java.util.*;

public class DefaultTemplateParams {
    public static final String DEFAULT_NAME = ConfigInterface.GROUP_NAME_VALUE;
    private static final String GLOBAL_CONFIG = getDefaultGlobalConfig();

    /**
     * 获取默认模板数据
     *
     * @return map
     */
    private static Map<String, String> getDefaultTemplateData() {
        Map<String, String> map = new HashMap<>();
        DefaultTemplate controller = DefaultTemplate.CONTROLLER;
        DefaultTemplate entity = DefaultTemplate.ENTITY;
        DefaultTemplate mapper = DefaultTemplate.MAPPER;
        DefaultTemplate mapperXml = DefaultTemplate.MAPPERXML;
        DefaultTemplate service = DefaultTemplate.SERVICE;
        DefaultTemplate serviceImpl = DefaultTemplate.SERVICEIMPL;

        map.put(controller.getPluginFileName(), DefaultTemplate.getTxt(controller.getFileName()));
        map.put(entity.getPluginFileName(), DefaultTemplate.getTxt(entity.getFileName()));
        map.put(mapper.getPluginFileName(), DefaultTemplate.getTxt(mapper.getFileName()));
        map.put(mapperXml.getPluginFileName(), DefaultTemplate.getTxt(mapperXml.getFileName()));
        map.put(service.getPluginFileName(), DefaultTemplate.getTxt(service.getFileName()));
        map.put(serviceImpl.getPluginFileName(), DefaultTemplate.getTxt(serviceImpl.getFileName()));
        return map;
    }

    /**
     * 默认API接口文档内容
     *
     * @return string API接口文档内容
     */
    private static String getDefaultApiDoc() {
        return DefaultTemplate.getTxt(DefaultTemplate.API.getFileName());
    }

    /**
     * 默认全局配置文件内容
     *
     * @return string 全局配置容
     */
    private static String getDefaultGlobalConfig() {
        return DefaultTemplate.getTxt(DefaultTemplate.CONFIG.getFileName());
    }


    /**
     * 获取默认模板
     *
     * @return 模板数组
     */
    public static List<Template> getDefaultTemplates() {
        List<Template> templates = new ArrayList<>();
        // 默认模板对象
        Template template = new Template();
        // 默认模板组名称
        template.setGroupName(DEFAULT_NAME);
        // 默认模板文件
        String[] groupFiles = ConfigInterface.GROUP_FILE_VALUE;
        // 数据类型转换
        List<String> templateFiles = new ArrayList<>(Arrays.asList(groupFiles));
        template.setGroupFiles(templateFiles);
        // 默认文件映射的默认内容
        template.setFileContentMap(getDefaultTemplateData());
        // 默认API文档模板内容
        template.setApiDoc(getDefaultApiDoc());
        // 默认模板组的全局配置
        template.setGlobalConfig(GLOBAL_CONFIG);
        // 默认模板组数据类型映射集
        template.setTypeMapper(getDefaultTableData());
        // 默认JdbcType类型映射集
        template.setJdbcTypeMapper(getDefaultJdbcTypeTableData());
        // 作者
        template.setAuthor(ConfigInterface.AUTHOR);
        // 版本
        template.setVersion(ConfigInterface.VERSION);
        templates.add(template);
        return templates;
    }

    public static Object[] getDefaultJavaTypeTableHeader() {
        return new Object[]{"ColumnType", "JavaType"};
    }

    public static Object[] getDefaultJdbcTypeTableHeader() {
        return new Object[]{"ColumnType", "JdbcType"};
    }

    /**
     * 获取默认映射表JavaType数据
     *
     * @return object[][]
     */
    public static Object[][] getDefaultTableData() {
        return new Object[][]{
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
    }

    /**
     * 获取默认映射表JdbcType数据
     *
     * @return object[][]
     */
    public static Object[][] getDefaultJdbcTypeTableData() {
        return new Object[][]{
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
}
