package com.lightbc.templatej.enums;

/**
 * freemarker 模板枚举类型
 */
public enum EDefaultFreemarkerTemplate {
    CONTROLLER("Controller.java", "ft/Controller.ftl"),
    ENTITY("Entity.java", "ft/Entity.ftl"),
    MAPPER("MapperDao.java", "ft/MapperDao.ftl"),
    MAPPERXML("MapperXml.xml", "ft/MapperXml.ftl"),
    SERVICE("Service.java", "ft/Service.ftl"),
    SERVICEIMPL("ServiceImpl.java", "ft/ServiceImpl.ftl"),
    BASE_EXCEPTION("BaseException.java", "ft/BaseException.ftl"),
    BASE_EXCEPTION_ASPECT("BaseExceptionAspect.java", "ft/BaseExceptionAspect.ftl"),
    RESULT("Result.java", "ft/Result.ftl"),
    API("ft/Api.ftl"),
    CONFIG("ft/GlobalConfig.ftl");

    // 插件显示文件名称
    private String templateFile;
    // 默认模板文件名
    private String fileName;

    EDefaultFreemarkerTemplate(String templateFile) {
        this.templateFile = templateFile;
    }

    EDefaultFreemarkerTemplate(String fileName, String templateFile) {
        this.fileName = fileName;
        this.templateFile = templateFile;
    }

    public String getFileName() {
        return this.fileName;
    }

    public String getTemplateFile() {
        return this.templateFile;
    }

    /**
     * 通过模板文件名称，获取显示文件名称
     *
     * @param key 模板文件名称
     * @return 显示文件名称
     */
    public static String getTemplateFile(String key) {
        for (EDefaultFreemarkerTemplate template : EDefaultFreemarkerTemplate.values()) {
            if (key.equals(template.getFileName())) {
                return template.getTemplateFile();
            }
        }
        return null;
    }


}
