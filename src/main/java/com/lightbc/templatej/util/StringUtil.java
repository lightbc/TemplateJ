package com.lightbc.templatej.util;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.lightbc.templatej.constant.DefaultParamsConstant;

import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.UUID;

/**
 * 字符串信息处理工具类
 */
public class StringUtil {

    /**
     * 拼接多个字符串
     *
     * @param ss 多个字符串
     * @return 拼接结果
     */
    public static String append(String... ss) {
        StringBuilder builder = new StringBuilder();
        if (Objects.nonNull(ss) && ss.length > 0) {
            for (String s : ss) {
                builder.append(s);
            }
        }
        return builder.toString();
    }

    /**
     * 处理不同模板引擎下，默认模板组名称占位信息
     *
     * @param templateType 模板引擎类型
     * @return 模板组名称
     */
    public static String getTemplateGroupWithSuffix(String templateType) {
        return DefaultParamsConstant.DEFAULT_GROUP_NAME + String.format("[%s]", templateType);
    }

    /**
     * 获取UUID
     *
     * @return UUID
     */
    public static String getUUID() {
        return UUID.randomUUID().toString().replaceAll("-", getEmpty());
    }

    /**
     * 获取默认字符编码
     *
     * @return 默认字符编码
     */
    public static String getDefaultCharset() {
        return StandardCharsets.UTF_8.name();
    }

    /**
     * 获取"."
     *
     * @return "."
     */
    public static String getDot() {
        return ".";
    }

    /**
     * 获取空字符
     *
     * @return 空字符
     */
    public static String getEmpty() {
        return "";
    }

    /**
     * 回车符
     *
     * @return 回车符
     */
    public static String enterSeparator() {
        return "\r";
    }


    /**
     * 文件分隔符
     *
     * @return 分隔符
     */
    public static String fileSeparator() {
        return "/";
    }

    /**
     * 换行符
     *
     * @return 换行符
     */
    public static String lineSeparator() {
        return "\n";
    }

    /**
     * 属性文件分割符
     *
     * @return 属性分割符
     */
    public static String propSeparator() {
        return "=";
    }

    /**
     * 对象转换成字符串
     *
     * @param obj 对象
     * @return 字符串
     */
    public static String toJsonStr(Object obj) {
        return JSON.toJSONString(obj, SerializerFeature.DisableCircularReferenceDetect, SerializerFeature.WriteMapNullValue);
    }

    /**
     * 空判断（null 或 空串）
     *
     * @param s 字符串
     * @return 判断结果，true-空，false-非空
     */
    public static boolean isEmpty(String s) {
        return s == null || s.isEmpty() || s.trim().isEmpty();
    }

    /**
     * 空判断（null 或 空串）
     *
     * @param s 字符串
     * @return 判断结果，true-非空，false-空
     */
    public static boolean isNotEmpty(String s) {
        return !isEmpty(s);
    }

}
