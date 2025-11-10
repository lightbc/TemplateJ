package com.lightbc.templatej.entity;

import lombok.Data;

/**
 * 生成器实体类
 */
@Data
public class Generator {
    // 另存为路径
    private String saveAsPath;
    // 保存路径
    private String savePath;
    // 生成位置路径
    private String generatorPath;
    // 保存文件名称
    private String fileName;
}
