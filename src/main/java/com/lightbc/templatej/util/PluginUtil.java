package com.lightbc.templatej.util;

import com.intellij.openapi.application.PathManager;
import com.lightbc.templatej.constant.CacheFileTypeConstant;
import com.lightbc.templatej.constant.DefaultParamsConstant;
import com.lightbc.templatej.constant.ResourcesConstant;
import com.lightbc.templatej.enums.EExtension;
import lombok.extern.slf4j.Slf4j;

/**
 * 插件工具类
 */
@Slf4j
public class PluginUtil implements CacheFileTypeConstant {
    // 插件当前版本
    public static final String PLUGIN_VERSION = "2.0.0-release";

    /**
     * 获取插件路径
     *
     * @return 插件路径
     */
    public static String getPluginPath() {
        return PathManager.getPluginTempPath();
    }

    /**
     * 获取插件临时缓存目录路径（可清理）
     *
     * @return 临时缓存路径
     */
    public static String getCacheDir() {
        return getPluginPath() + FileUtil.getTypeDir(TYPE_CACHE);
    }

    /**
     * 获取文件缓存路径
     *
     * @param cacheFilePath 文件路径
     * @return 文件缓存路径
     */
    public static String getPluginCacheDir(String cacheFilePath) {
        return getPluginPath() + cacheFilePath;
    }

    /**
     * 缓存资源
     *
     * @param fileName 文件名称
     * @return 缓存路径
     */
    public static String cache(String fileName) {
        return cache(fileName, CacheFileTypeConstant.TYPE_CACHE);
    }

    /**
     * 缓存属性资源文件
     *
     * @param fileName 文件名称
     * @return 缓存路径
     */
    public static String cachePropFile(String fileName) {
        String sourcePath = ResourcesConstant.CACHE_I18N_DIR + fileName;
        String cachePath = getPluginCacheDir(sourcePath);
        if (FileUtil.exist(cachePath)) {
            return cachePath;
        }
        boolean bool = FileUtil.cache(sourcePath, cachePath);
        return bool ? cachePath : null;
    }

    /**
     * 缓存资源
     *
     * @param fileName 文件名称
     * @param type     文件类型
     * @return 缓存路径
     */
    public static String cache(String fileName, int type) {
        String path = FileUtil.getTypeDir(type) + fileName;
        String cachePath = getPluginCacheDir(path);
        if (FileUtil.exist(cachePath)) {
            return cachePath;
        }
        boolean bool = FileUtil.cache(path, cachePath);
        return bool ? cachePath : null;
    }

    /**
     * 获取缓存默认模板内容
     *
     * @param fileName 模板名称
     * @return 模板内容
     */
    public static String getCacheDefaultTemplate(String fileName) {
        String dir = getPluginPath() + FileUtil.getTypeDir(TYPE_DEFAULT_TEMPLATE);
        String filePath = dir + fileName;
        return FileUtil.read(filePath);
    }

    /**
     * 获取模板配置文件路径
     *
     * @return 模板配置文件路径
     */
    public static String getTemplateConfigPath() {
        return getConfigPath(DefaultParamsConstant.DEFAULT_PLUGIN_NAME);
    }

    /**
     * 获取表数据保存路径
     *
     * @return 表数据保存路径
     */
    public static String getTableSaveDefaultPath() {
        return PluginUtil.getPluginPath() + ResourcesConstant.CACHE_DEFAULT_CONNECTION_DIR;
    }

    /**
     * 获取配置文件路径
     *
     * @param noExtFileName 文件名称（无拓展名）
     * @return 配置文件路径
     */
    public static String getConfigPath(String noExtFileName) {
        String dir = FileUtil.getTypeDir(TYPE_ROOT);
        String filePath = dir + noExtFileName + EExtension.CFG.getExt();
        return getPluginPath() + filePath;
    }

}
