package com.lightbc.templatej.enums;

/**
 * 拓展名称枚举类型
 */
public enum EExtension {
    JAVA(0, ".java"),
    CFG(1, ".cfg"),
    HTML(2, ".html"),
    PDF(3, ".pdf"),
    FT(4, ".ft"),
    JSON(5, ".json");

    // 代码
    private int code;
    // 拓展名称
    private String ext;

    EExtension(int code, String ext) {
        this.code = code;
        this.ext = ext;
    }

    public int getCode() {
        return this.code;
    }

    public String getExt() {
        return this.ext;
    }

    /**
     * 获取没有"."的拓展类型名称
     *
     * @return 拓展类型名称
     */
    public String getNoDotExt() {
        return this.ext.substring(1);
    }
}
