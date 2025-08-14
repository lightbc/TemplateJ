package com.lightbc.templatej.enums;

import com.lightbc.templatej.utils.FileUtil;

/**
 * Description:默认模板枚举类型
 * Package:com.lightbc.templatej.enums
 *
 * @author lightbc
 * @version 1.0
 */
public enum DefaultTemplate {
    CONTROLLER("Controller.ftl", "Controller.java"),
    ENTITY("Entity.ftl", "Entity.java"),
    MAPPER("Mapper.ftl", "Mapper.java"),
    MAPPERXML("MapperXML.ftl", "MapperXML.xml"),
    SERVICE("Service.ftl", "Service.java"),
    SERVICEIMPL("ServiceImpl.ftl", "ServiceImpl.java"),
    API("Api.ftl"),
    CONFIG("Config.ftl");

    // 插件显示文件名称
    private String pluginFileName;
    // 默认模板文件名
    private String fileName;

    DefaultTemplate(String fileName, String pluginFileName) {
        this.fileName = fileName;
        this.pluginFileName = pluginFileName;
    }

    DefaultTemplate(String fileName) {
        this.fileName = fileName;
    }


    public String getFileName() {
        return this.fileName;
    }

    public String getPluginFileName() {
        return this.pluginFileName;
    }

    public static synchronized String getTxt(String fileName) {
        return new FileUtil().getDefaultTemplateTxt(fileName);
    }
}
