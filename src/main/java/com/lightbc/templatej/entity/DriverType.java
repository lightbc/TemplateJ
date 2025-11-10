package com.lightbc.templatej.entity;

import lombok.Data;

/**
 * 对于驱动类型信息实体类
 */
@Data
public class DriverType {
    // 数据库类型名称
    private String type;
    // 驱动名称
    private String name;
    // 端口
    private int port;
    // 驱动URL前缀信息
    private String prefix;
    // 默认驱动类
    private String defaultPackage;
    // 导入路径
    private String importPath;
}
