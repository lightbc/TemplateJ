package com.lightbc.templatej.util;

import freemarker.cache.StringTemplateLoader;
import freemarker.template.Configuration;
import freemarker.template.Template;
import freemarker.template.TemplateException;
import lombok.extern.slf4j.Slf4j;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.io.StringWriter;

/**
 * freemarker 工具类
 */
@Slf4j
public class FreemarkerUtil {

    /**
     * 获取模板字符流
     *
     * @param fileName 文件名称
     * @param code     模板代码
     * @param data     数据模型
     * @return 字符流
     */
    public static StringWriter getTemplateStringWriter(String fileName, String code, Object data) {
        StringWriter sw = null;
        try {
            Template template = getTemplate(fileName, code);
            sw = new StringWriter();
            template.process(data, sw);
            sw.flush();
        } catch (TemplateException | IOException e) {
            log.error("Class:{},[Velocity]-Create template StringWriter error:{}", FreemarkerUtil.class.getName(), e.getMessage());
        } finally {
            try {
                if (sw != null) {
                    sw.close();
                }
            } catch (IOException e) {
                log.error("Class:{},I/0 close error:{}", FreemarkerUtil.class.getName(), e.getMessage());
            }
            return sw;
        }
    }

    /**
     * 获取freemarker模板引擎
     *
     * @param fileName 文件名称
     * @param code     模板代码
     * @return 模板引擎
     */
    public static Template getTemplate(String fileName, String code) {
        StringReader sr = new StringReader(code);
        BufferedReader br = new BufferedReader(sr);
        Template template = null;
        try {
            template = new Template(fileName, br, getConfiguration());
        } catch (IOException e) {
            log.error("Class:{},[Freemarker]-Create template object error:{}", FreemarkerUtil.class.getName(), e.getMessage());
        }
        return template;
    }


    /**
     * 获取配置信息对象
     *
     * @return 配置信息对象
     */
    private static Configuration getConfiguration() {
        Configuration cfg = new Configuration(Configuration.VERSION_2_3_22);
        StringTemplateLoader loader = new StringTemplateLoader();
        cfg.setTemplateLoader(loader);
        // 默认编码
        cfg.setDefaultEncoding(StringUtil.getDefaultCharset());
        return cfg;
    }

}
