package com.lightbc.templatej.constant;

/**
 * 插件模板属性常量
 */
public interface TemplatePropConstant {
    // 自定义模板预览
    int CUSTOM_PREVIEW_TYPE = 0;
    // 排除全局代码
    int EXCLUDE_GLOBAL_TYPE = 1;
    // 外部数源
    int SOURCE_TYPE = 2;
    // 导出
    int EXPORT_TYPE = 3;
    // 属性解析前缀
    String DEFAULT_PROP_PREFIX = "### ";
    String DEFAULT_SPLIT_VALUE = ":";
    String EXCLUDE_GLOBAL_KEY = "TemplateJ-Exclude-Global";
    String CUSTOM_PREVIEW_KEY = "TemplateJ-Custom-Preview";
    String SOURCE_KEY = "TemplateJ-Source";
    Boolean DEFAULT_BOOLEAN_VALUE = true;
}
