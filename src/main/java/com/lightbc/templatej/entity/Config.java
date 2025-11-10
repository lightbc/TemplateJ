package com.lightbc.templatej.entity;

import lombok.Data;

import java.util.List;

/**
 * 模板配置实体类
 */
@Data
public class Config {
    // 作者
    private String author;
    // 版本
    private String version;
    // 默认选择的模板组
    private String selectGroup;
    // 默认选择的模板文件
    private String selectTemplate;
    // 模板引擎
    private List<String> engines;
    // 模板组
    List<TemplateGroup> groups;
}
