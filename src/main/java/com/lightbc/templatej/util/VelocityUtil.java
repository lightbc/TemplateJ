package com.lightbc.templatej.util;

import lombok.extern.slf4j.Slf4j;
import org.apache.velocity.VelocityContext;
import org.apache.velocity.app.VelocityEngine;

import java.io.IOException;
import java.io.StringWriter;
import java.util.Map;

/**
 * velocity 工具类
 */
@Slf4j
public class VelocityUtil {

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
            sw = new StringWriter();
            VelocityEngine engine = new VelocityEngine();
            engine.init();
            VelocityContext context = new VelocityContext((Map) data);
            engine.evaluate(context, sw, StringUtil.getEmpty(), code);
            sw.flush();
        } catch (Exception e) {
            log.error("Class:{},[Velocity]-Create template StringWriter error:{}", VelocityUtil.class.getName(), e.getMessage());
        } finally {
            try {
                if (sw != null) {
                    sw.close();
                }
            } catch (IOException e) {
                log.error("Class:{},I/0 close error:{}", VelocityUtil.class.getName(), e.getMessage());
            }
            return sw;
        }
    }

}
