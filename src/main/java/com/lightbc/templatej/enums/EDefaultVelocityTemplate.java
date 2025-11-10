package com.lightbc.templatej.enums;

/**
 * velocity 模板枚举类型
 */
public enum EDefaultVelocityTemplate {
    CONTROLLER("Controller.java", "vm/Controller.vm"),
    ENTITY("Entity.java", "vm/Entity.vm"),
    MAPPER("MapperDao.java", "vm/MapperDao.vm"),
    MAPPERXML("MapperXml.xml", "vm/MapperXml.vm"),
    SERVICE("Service.java", "vm/Service.vm"),
    SERVICEIMPL("ServiceImpl.java", "vm/ServiceImpl.vm"),
    BASE_EXCEPTION("BaseException.java", "vm/BaseException.vm"),
    BASE_EXCEPTION_ASPECT("BaseExceptionAspect.java", "vm/BaseExceptionAspect.vm"),
    RESULT("Result.java", "vm/Result.vm"),
    API("vm/Api.vm"),
    CONFIG("vm/GlobalConfig.vm");

    // 插件显示文件名称
    private String templateFile;
    // 默认模板文件名
    private String fileName;

    EDefaultVelocityTemplate(String templateFile) {
        this.templateFile = templateFile;
    }

    EDefaultVelocityTemplate(String fileName, String templateFile) {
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
        for (EDefaultVelocityTemplate template : EDefaultVelocityTemplate.values()) {
            if (key.equals(template.getFileName())) {
                return template.getTemplateFile();
            }
        }
        return null;
    }


}
