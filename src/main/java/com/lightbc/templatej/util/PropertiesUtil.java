package com.lightbc.templatej.util;

import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;

/**
 * 属性文件处理工具类
 */
@Slf4j
public class PropertiesUtil {
    private static final PropertiesUtil INSTANCE = new PropertiesUtil();

    private PropertiesUtil() {
    }

    public static PropertiesUtil getInstance() {
        return INSTANCE;
    }

    /**
     * 加载属性文件内容
     *
     * @param properties 属性文件资源路径
     * @return 属性文件键值
     */
    public Map<String, String> loadPropMap(String properties) {
        Map<String, String> map = new HashMap<>();
        // 读取资源文件内容
        String path = getCachePath(properties);
        String content = FileUtil.read(path);
        // 逐行处理
        String[] lines = content.split(StringUtil.lineSeparator());
        if (lines.length > 0) {
            for (String line : lines) {
                String nLine = line.trim();
                int index = nLine.indexOf(StringUtil.propSeparator());
                if (index > 0) {
                    String key = nLine.substring(0, index).trim();
                    String value = nLine.substring(index + 1).trim();
                    // 处理属性文件键信息（可配合注解，对数据进行绑定操作）
                    String nKey = "${" + key + "}";
                    map.put(nKey, value);
                }
            }
        }
        return map;
    }

    /**
     * 处理属性文件名称
     *
     * @param baseFileName 主属性文件名称
     * @param profile      文件名称后缀
     * @return 完整属性文件名称
     */
    public String getProfileName(String baseFileName, String profile) {
        // 将后缀名称添加到属性文件拓展名前
        profile = StringUtil.isNotEmpty(profile) ? "-" + profile : StringUtil.getEmpty();
        int extDotIndex = baseFileName.lastIndexOf(StringUtil.getDot());
        return baseFileName.substring(0, extDotIndex) + profile + baseFileName.substring(extDotIndex);
    }

    /**
     * 获取属性文件缓存路径
     *
     * @param name 文件名称
     * @return 文件缓存路径
     */
    private String getCachePath(String name) {
        return PluginUtil.cachePropFile(name);
    }

}
