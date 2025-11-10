package com.lightbc.templatej.entity;

import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 数据信息实体类
 */
@Data
public class Table {
    // 表名
    private String name;
    // 库名
    private String schemaName;
    // 表备注
    private String comment;
    // 表查询信息
    private List<Map<String, Object>> dataMap;
}
