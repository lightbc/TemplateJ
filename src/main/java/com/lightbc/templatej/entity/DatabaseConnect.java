package com.lightbc.templatej.entity;

import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 数据库连接信息实体类
 */
@Data
public class DatabaseConnect {
    // 连接名称
    private String name;
    // 数据库类型
    private String dbType;
    // 驱动加载地址
    private String driver;
    // 驱动包
    private String driverPackage;
    // 主机
    private String host;
    // 端口
    private String port;
    // 用户
    private String user;
    // 密码
    private String password;
    // 数据库
    private String dbName;
    // 连接完整地址
    private String url;
    // 是否全选数据库
    private boolean allSelected;
    // 选择的数据库名称
    private List<String> selectSchemaList;
    // 数据库数据表名称映射
    private Map<String, List<String>> schemaMap;
}
