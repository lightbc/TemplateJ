package com.lightbc.templatej.entity;

import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 模板组实体类
 */
@Data
public class TemplateGroup {
    // 模板组名称
    private String groupName;
    // 模板组全局配置代码
    private String globalConfig;
    // API文档生成代码
    private String api;
    // 模板引擎类型
    private String templateType;
    // Java type
    private Map<String, String> javaType;
    // JDBC type
    private Map<String, String> jdbcType;
    // 模板文件列表
    private List<Template> templates;
}
