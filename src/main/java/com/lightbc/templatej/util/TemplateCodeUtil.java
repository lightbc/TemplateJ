package com.lightbc.templatej.util;

import com.lightbc.templatej.constant.TemplatePropConstant;
import lombok.Getter;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * 模板代码处理工具类
 */
public class TemplateCodeUtil {
    private static final TemplateCodeUtil INSTANCE = new TemplateCodeUtil();
    // 键为全小写状态
    @Getter
    private Map<String, String> props;

    private TemplateCodeUtil() {

    }

    public static TemplateCodeUtil getInstance() {
        return INSTANCE;
    }

    /**
     * 判断是否包含指定key的属性
     *
     * @param key 键
     * @return 是否含此键，true-包含，false-不包含
     */
    public boolean hasKey(String key) {
        if (Objects.isNull(this.props) || this.props.size() == 0) {
            return false;
        }
        return this.props.containsKey(key.toLowerCase());
    }

    /**
     * 获取指定键值
     *
     * @param key 键
     * @return 键值
     */
    public String getValue(String key) {
        if (Objects.isNull(this.props)) {
            return null;
        }
        return this.props.get(key.toLowerCase());
    }

    /**
     * 清除插件属性值
     *
     * @param txt  模板代码
     * @param prop 属性值
     * @return 清除结果文本
     */
    public String cleanRepeatProp(String txt, String prop) {
        return processProp(txt, prop, true);
    }

    /**
     * 处理插件属性值信息
     *
     * @param txt 模板代码
     * @param b   是否处理，true-仅清除属性信息，false-清除并获取属性信息
     * @return
     */
    public String processProp(String txt, boolean b) {
        return processProp(txt, null, b);
    }

    /**
     * 处理模板文件中的插件属性值
     *
     * @param txt  模板文件内容
     * @param prop 属性键
     * @param b    true-仅移除属性值，false-移除属性值，并获取属性值信息
     * @return 处理后无属性值的模板内容
     */
    public String processProp(String txt, String prop, boolean b) {
        if (StringUtil.isNotEmpty(txt)) {
            // 按行处理
            String[] lines = txt.split(StringUtil.lineSeparator());
            if (lines.length > 0) {
                StringBuilder builder = new StringBuilder();
                this.props = new HashMap<>();
                for (String line : lines) {
                    String tLine = line.trim();
                    String nLine = tLine.toLowerCase();
                    // 移除模板中属性配置，并获取属性信息
                    if (!b) {
                        // 读取指定前缀的行信息
                        if (tLine.startsWith(TemplatePropConstant.DEFAULT_PROP_PREFIX)) {
                            String propLine = tLine.substring(TemplatePropConstant.DEFAULT_PROP_PREFIX.length()).trim();
                            // 获取属性键值对信息
                            int index = propLine.indexOf(TemplatePropConstant.DEFAULT_SPLIT_VALUE);
                            String key = propLine.substring(0, index).trim();
                            String value = propLine.substring(index + 1).trim();
                            this.props.put(key.toLowerCase(), value);
                        }
                        // 移除属性信息
                        if (Objects.isNull(prop) && nLine.startsWith(TemplatePropConstant.DEFAULT_PROP_PREFIX)) {
                            continue;
                        }
                    } else {
                        // 移除指定键的属性值
                        if (nLine.startsWith(prop.toLowerCase())) {
                            continue;
                        }
                    }
                    builder.append(line)
                            .append(StringUtil.lineSeparator());
                }
                return builder.toString();
            }
        }
        return txt;
    }
}
