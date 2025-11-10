package com.lightbc.templatej.entity;

import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 驱动加载实体类
 */
@Data
public class Driver {
    // 数据库类型列表
    private List<String> typeList;
    // 默认驱动表列表
    private List<Map<String, Object>> defaultPackages;
    // 默认驱动列表
    private List<DriverType> defaultDriver;
    // 外部驱动列表
    private List<DriverType> externalDriver;
}
