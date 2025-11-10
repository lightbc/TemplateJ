package com.lightbc.templatej.util;

import com.intellij.openapi.vfs.VirtualFileManager;
import com.lightbc.templatej.constant.TemplateEngineConstant;
import com.lightbc.templatej.constant.TemplatePropConstant;
import com.lightbc.templatej.entity.Config;
import com.lightbc.templatej.entity.Generator;
import com.lightbc.templatej.entity.TemplateGroup;
import com.lightbc.templatej.enums.EExtension;
import lombok.extern.slf4j.Slf4j;

import java.io.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * 生成器工具类
 */
@Slf4j
public class GeneratorUtil implements TemplateEngineConstant {
    // 模板引擎类型
    private String templateType;

    public GeneratorUtil(String templateType) {
        this.templateType = templateType;
    }

    /**
     * 生成
     *
     * @param fileName 文件名称
     * @param code     模板代码
     * @param global   全局模板代码
     * @param data     数据模型
     */
    public void generate(String fileName, String code, String global, Object data) {
        if (Objects.isNull(data)) {
            return;
        }
        // 生成模板内容
        String content = generator(fileName, code, global, data);
        if (StringUtil.isEmpty(content)) {
            return;
        }
        if (!(data instanceof Map)) {
            return;
        }
        // 获取数据模型参数
        Map map = (Map) data;
        if (!map.containsKey("generator")) {
            return;
        }
        // 获取保存生成文件信息的生成器信息对象
        Generator generator = (Generator) map.get("generator");
        if (StringUtil.isEmpty(generator.getFileName())) {
            return;
        }
        // 模板名称
        int index = fileName.lastIndexOf(StringUtil.getDot());
        String ext = index != -1 ? fileName.substring(index) : EExtension.JAVA.getExt();
        // 设置文件名称
        String gFileName = generator.getFileName();
        // 生成文件名称
        String name = gFileName.lastIndexOf(StringUtil.getDot()) != -1 ? gFileName : gFileName + ext;

        if (StringUtil.isNotEmpty(generator.getSavePath())) { // 默认保存
            // 获取保存路径，处理路径及文件名称
            String sp = generator.getSavePath();
            String fPath = (sp.startsWith(File.separator) ? sp : File.separator + sp) + (sp.endsWith(File.separator) ? name : File.separator + name);
            String filePath = generator.getGeneratorPath() + fPath;
            // 生成文件
            FileUtil.generator(filePath, content);
        } else if (StringUtil.isNotEmpty(generator.getSaveAsPath())) {// 另存为保存
            // 生成文件
            FileUtil.generator(generator.getSaveAsPath() + name, content);
        }

        // 刷新工程目录结构
        VirtualFileManager.getInstance().syncRefresh();
    }

    /**
     * 预览生成
     *
     * @param fileName 文件名称
     * @param code     模板代码
     * @param global   全局模板代码
     * @param data     数据模型
     * @return 生成内容
     */
    public String generateForPreview(String fileName, String code, String global, Object data) {
        return generator(fileName, code, global, data);
    }

    /**
     * 生成
     *
     * @param fileName 文件名称
     * @param code     模板代码
     * @return 生成内容
     */
    public String generate(String fileName, String code) {
        return generate(fileName, code, null);
    }

    /**
     * 生成
     *
     * @param fileName 文件名称
     * @param code     模板代码
     * @param data     数据模型
     * @return 生成内容
     */
    public String generate(String fileName, String code, Object data) {
        return generator(fileName, code, null, data);
    }

    /**
     * 生成器
     *
     * @param fileName 文件名称
     * @param code     模板代码
     * @param global   全局模板代码
     * @param data     数据模型
     * @return 生成内容
     */
    public String generator(String fileName, String code, String global, Object data) {
        // 移除配置代码
        String nCode = TemplateCodeUtil.getInstance().processProp(code, false);
        TemplateCodeUtil tcu = TemplateCodeUtil.getInstance();

        // 判断是否拼接全局配置内容
        String completeCode = StringUtil.isNotEmpty(global) ? global + StringUtil.lineSeparator() + nCode : nCode;
        String excludeGlobal = TemplatePropConstant.EXCLUDE_GLOBAL_KEY;
        if (tcu.hasKey(excludeGlobal) && Boolean.parseBoolean(tcu.getValue(excludeGlobal))) {
            completeCode = nCode;
        }

        // 判断是否自定义模板预览内容生成
        String customKey = TemplatePropConstant.CUSTOM_PREVIEW_KEY;
        String sourceKey = TemplatePropConstant.SOURCE_KEY;
        if (tcu.hasKey(customKey) && Boolean.parseBoolean(tcu.getValue(customKey))) {
            // 加载自定义数源数据
            String sourcePath = tcu.getValue(sourceKey);
            if (tcu.hasKey(sourceKey) && StringUtil.isNotEmpty(sourcePath)) {
                Object sourceData = FileUtil.getDataSource(sourcePath);
                data = getCustomDataModel(data, sourceData);
            }
        }

        StringWriter sw = getGeneratorStringWriter(fileName, completeCode, data);
        return Objects.nonNull(sw) ? sw.toString().trim() : null;
    }

    /**
     * 获取模板生成字符流
     *
     * @param fileName 文件名称
     * @param code     模板代码
     * @param data     数据模型
     * @return 字符流
     */
    private StringWriter getGeneratorStringWriter(String fileName, String code, Object data) {
        switch (this.templateType) {
            case FREEMARKER_ENGINE:
                return FreemarkerUtil.getTemplateStringWriter(fileName, code, data);
            case VELOCITY_ENGINE:
                return VelocityUtil.getTemplateStringWriter(fileName, code, data);
        }
        return null;
    }

    /**
     * 获取预览数据模型
     *
     * @param group 模板组
     * @return 数据模型
     */
    public Object getPreviewDataModel(TemplateGroup group) {
        return getDefaultDataModel(null, "com.lightbc.templatej", group, null);
    }

    /**
     * 获取预览数据模型
     *
     * @param group 模板组
     * @param table 表数据
     * @return 数据模型
     */
    public Object getPreviewDataModel(TemplateGroup group, Object table) {
        return getDefaultDataModel(null, "com.lightbc.templatej", group, table);
    }

    /**
     * 获取默认数据模型
     *
     * @param rootPath    项目根目录
     * @param packagePath 包路径
     * @param group       模板组
     * @param table       表数据
     * @return 数据模型
     */
    public Object getDefaultDataModel(String rootPath, String packagePath, TemplateGroup group, Object table) {
        Map<String, Object> map = getDefaultModel();
        map.put("javaType", group.getJavaType());
        map.put("jdbcType", group.getJdbcType());
        map.put("rootPath", StringUtil.isNotEmpty(rootPath) ? rootPath : StringUtil.getEmpty());
        map.put("packagePath", packagePath);
        map.put("table", table);
        map.put("generator", new Generator());
        map.put("tools", new ToolsUtil());
        return map;
    }

    /**
     * 获取外部文件数源数据
     *
     * @param data       数据
     * @param sourceData 外部导入数据
     * @return 数据模型
     */
    public Object getCustomDataModel(Object data, Object sourceData) {
        if (Objects.isNull(sourceData)) {
            return data;
        }
        Map map = (Map) data;
        map.put("data", sourceData);
        System.out.println(StringUtil.toJsonStr(map));
        return map;
    }

    /**
     * 获取默认模型内容
     *
     * @return 模型默认内容
     */
    private Map<String, Object> getDefaultModel() {
        Map<String, Object> map = new HashMap<>();
        TemplateUtil util = TemplateUtil.getInstance().loadConfig();
        Config config = util.getConfig();
        map.put("author", config.getAuthor());
        map.put("version", config.getVersion());
        return map;
    }

}
