package com.lightbc.templatej.constant;

/**
 * 资源目录常量
 */
public interface ResourcesConstant {
    // 资源根目录
    String CACHE_PREFIX = "/TemplateJ/";
    // 缓存目录
    String CACHE_DEFAULT_DIR = CACHE_PREFIX + "cache/";
    // 图片缓存目录
    String CACHE_IMAGE_DIR = CACHE_DEFAULT_DIR + "images/";
    // 页面缓存目录
    String CACHE_PAGES_DIR = CACHE_DEFAULT_DIR + "pages/";
    // 模板存放目录
    String CACHE_DEFAULT_TEMPLATES_DIR = CACHE_PREFIX + "templates/";
    // 默认模板存放目录
    String CACHE_DEFAULT_TEMPLATE_DIR = CACHE_DEFAULT_TEMPLATES_DIR + "Default/";
    // 数据库连接信息保存目录
    String CACHE_DEFAULT_CONNECTION_DIR = CACHE_PREFIX + "connections/";
    // 属性文件目录
    String CACHE_I18N_DIR = CACHE_DEFAULT_DIR + "i18n/";
}
