package com.lightbc.templatej.util;

import com.alibaba.fastjson.JSONObject;
import com.lightbc.templatej.entity.Language;
import lombok.Getter;
import lombok.Setter;

import java.util.Objects;

/**
 * 语言处理工具类
 */
public class LanguageUtil {
    // 配置信息
    @Getter
    private JSONObject config;
    // 资源路径
    private static final String FILE_NAME = "language.json";
    private static LanguageUtil INSTANCE = new LanguageUtil();
    // 仅加载一次语言文本
    @Getter
    @Setter
    private boolean hasShow;

    private LanguageUtil() {

    }

    public static LanguageUtil getInstance() {
        return INSTANCE;
    }

    /**
     * 加载语言配置信息
     *
     * @return 配置信息
     */
    public LanguageUtil loadLanguage() {
        // 加载解析语言配置文件
        String path = PluginUtil.cache(FILE_NAME);
        String txt = FileUtil.read(path);
        this.config = JSONObject.parseObject(txt);
        return this;
    }

    /**
     * 显示语言
     */
    public void showLanguage() {
        if (this.hasShow) {
            return;
        }
        Language.getInstance().init();
        this.hasShow = true;
    }

    /**
     * 刷新显示语言信息
     *
     * @param displayName 显示语言
     */
    public void refreshDisplay(String displayName) {
        if (Objects.nonNull(this.config) && this.config.containsKey("display")) {
            this.config.put("display", displayName);
            // 获取语言配置文件路径
            String path = PluginUtil.cache(FILE_NAME);
            // 保存显示语言信息
            FileUtil.write(path, StringUtil.toJsonStr(this.config));
        }
    }

    /**
     * 获取语言映射表
     *
     * @return 语言映射表
     */
    public JSONObject getLanguage() {
        // 加载支持语言列表
        if (Objects.isNull(this.config) || !this.config.containsKey("language")) {
            return null;
        }
        return this.config.getJSONObject("language");
    }

    /**
     * 获取当前显示的语言
     *
     * @return 显示语言
     */
    public String getDisplayLanguage() {
        // 加载默认显示语言
        if (Objects.isNull(this.config) || !this.config.containsKey("display")) {
            return null;
        }
        return this.config.getString("display");
    }

}
