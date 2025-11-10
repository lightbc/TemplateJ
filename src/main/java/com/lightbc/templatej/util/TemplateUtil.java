package com.lightbc.templatej.util;

import com.alibaba.fastjson.JSON;
import com.lightbc.templatej.constant.CacheFileTypeConstant;
import com.lightbc.templatej.constant.DefaultParamsConstant;
import com.lightbc.templatej.constant.TemplateEngineConstant;
import com.lightbc.templatej.entity.Config;
import com.lightbc.templatej.entity.Language;
import com.lightbc.templatej.entity.Template;
import com.lightbc.templatej.entity.TemplateGroup;
import com.lightbc.templatej.enums.EDefaultFreemarkerTemplate;
import com.lightbc.templatej.enums.EDefaultVelocityTemplate;
import com.lightbc.templatej.enums.EExtension;
import lombok.Data;

import java.util.*;

/**
 * 模板信息处理工具类
 */
@Data
public class TemplateUtil implements TemplateEngineConstant, CacheFileTypeConstant {
    // 配置信息
    private Config config;

    private static final TemplateUtil INSTANCE = new TemplateUtil();

    private TemplateUtil() {

    }

    public static TemplateUtil getInstance() {
        return INSTANCE;
    }

    /**
     * 加载配置
     *
     * @return 工具类
     */
    public TemplateUtil loadConfig() {
        this.config = loadTemplateConfig();
        return this;
    }

    /**
     * 刷新
     */
    public void refreshConfig() {
        refreshConfig(StringUtil.toJsonStr(this.config));
    }

    /**
     * 刷新
     *
     * @param content 文本内容
     */
    public void refreshConfig(String content) {
        String filePath = PluginUtil.getConfigPath(DefaultParamsConstant.DEFAULT_PLUGIN_NAME);
        FileUtil.write(filePath, content);
    }

    /**
     * 获取模板组名称列表
     *
     * @return 名称列表
     */
    public List<String> getGroupList() {
        List<String> list = new ArrayList<>();
        List<TemplateGroup> groups = this.config.getGroups();
        for (TemplateGroup group : groups) {
            list.add(group.getGroupName());
        }
        return list;
    }

    /**
     * 获取模板组对象
     *
     * @param groupName 模板组名称
     * @return 模板组对象
     */
    public TemplateGroup getGroup(String groupName) {
        if (StringUtil.isNotEmpty(groupName)) {
            List<TemplateGroup> groups = this.config.getGroups();
            if (groups != null) {
                for (TemplateGroup group : groups) {
                    if (groupName.equals(group.getGroupName())) {
                        return group;
                    }
                }
            }
        }
        return null;
    }

    /**
     * 获取模板引擎类型
     *
     * @param groupName 模板组名称
     * @return 引擎类型
     */
    public String getTemplateType(String groupName) {
        TemplateGroup group = getGroup(groupName);
        return Objects.nonNull(group) ? group.getTemplateType() : null;
    }

    /**
     * 获取API模板代码
     *
     * @param groupName 模板组名称
     * @return 模板代码
     */
    public String getApiDoc(String groupName) {
        return getDoc(groupName, 0);
    }

    /**
     * 获取全局配置模板代码
     *
     * @param groupName 模板组名称
     * @return 全局配置模板代码
     */
    public String getGlobalDoc(String groupName) {
        return getDoc(groupName, 1);
    }

    /**
     * 获取模板代码
     *
     * @param groupName 模板组名称
     * @param type      类型，0-API,1-GLOBAL
     * @return 模板代码
     */
    private String getDoc(String groupName, int type) {
        TemplateGroup group = getGroup(groupName);
        return Objects.nonNull(group) ? (type == 0 ? group.getApi() : group.getGlobalConfig()) : null;
    }

    /**
     * 获取模板名称列表
     *
     * @param groupName 模板组名称
     * @return 模板名称列表
     */
    public List<String> getGroupFileList(String groupName) {
        List<String> list = new ArrayList<>();
        list.add(Language.getInstance().getDefaultGroupFile());
        TemplateGroup group = getGroup(groupName);
        if (group != null) {
            List<Template> templates = group.getTemplates();
            if (templates != null) {
                for (Template template : templates) {
                    list.add(template.getName());
                }
            }
        }
        return list;
    }

    /**
     * 获取默认Java type 键值映射表
     *
     * @param groupName 模板组名称
     * @return JavaType
     */
    public Map<String, String> getDefaultJavaType(String groupName) {
        TemplateGroup group = getGroup(groupName);
        return group != null ? group.getJavaType() : null;
    }

    /**
     * 获取J默认DBC type 键值映射表
     *
     * @param groupName 模板组名称
     * @return JdbcType
     */
    public Map<String, String> getDefaultJdbcType(String groupName) {
        TemplateGroup group = getGroup(groupName);
        return group != null ? group.getJdbcType() : null;
    }

    /**
     * 获取Java type 键值映射表
     *
     * @return JavaType
     */
    public Object[][] getJavaType(String groupName) {
        TemplateGroup group = getGroup(groupName);
        if (group != null) {
            Map<String, String> map = group.getJavaType();
            return getType(map);
        }
        return null;
    }

    /**
     * 获取JDBC type 键值映射表
     *
     * @return JdbcType
     */
    public Object[][] getJdbcType(String groupName) {
        TemplateGroup group = getGroup(groupName);
        if (group != null) {
            Map<String, String> map = group.getJdbcType();
            return getType(map);
        }
        return null;
    }

    /**
     * 处理映射信息
     *
     * @param map 映射键值表
     * @return 处理结果
     */
    public Object[][] getType(Map<String, String> map) {
        Object[][] data = new Object[map.size()][2];
        int index = 0;
        for (String key : map.keySet()) {
            data[index][0] = key;
            data[index][1] = map.get(key);
            index++;
        }
        return data;
    }

    /**
     * 获取模板内容
     *
     * @param groupName     模板组名称
     * @param groupFileName 模板名称
     * @return 模板内容
     */
    public String getTemplateTxt(String groupName, String groupFileName) {
        TemplateGroup group = getGroup(groupName);
        Template template = (group != null ? getTemplate(groupFileName, group) : null);
        return template != null ? template.getContent() : null;
    }

    /**
     * 获取模板对象
     *
     * @param groupName     模板组名称
     * @param groupFileName 模板名称
     * @return 模板对象
     */
    public Template getTemplate(String groupName, String groupFileName) {
        TemplateGroup group = getGroup(groupName);
        return getTemplate(groupFileName, group);
    }

    /**
     * 获取模板对象
     *
     * @param groupFileName 模板名称
     * @param group         模板组对象
     * @return 模板对象
     */
    public Template getTemplate(String groupFileName, TemplateGroup group) {
        if (Objects.nonNull(group)) {
            List<Template> templateList = group.getTemplates();
            if (templateList != null) {
                for (Template template : templateList) {
                    if (template != null) {
                        String name = template.getName();
                        if (groupFileName.equals(name)) {
                            return template;
                        }
                    }
                }
            }
        }
        return null;
    }

    /**
     * 模板组是否存在
     *
     * @param name 模板组名称
     * @return Boolean true-存在，false-不存在
     */
    public boolean existGroup(String name) {
        TemplateGroup group = getGroup(name);
        return !Objects.isNull(group);
    }

    /**
     * 模板文件是否存在
     *
     * @param groupName 模板组名称
     * @param name      模板文件名称
     * @return Boolean true-存在，false-不存在
     */
    public boolean existGroupFile(String groupName, String name) {
        TemplateGroup group = getGroup(groupName);
        Template template = getTemplate(name, group);
        return !Objects.isNull(template);
    }

    /**
     * 更新选择的模板组名称
     *
     * @param groupName 选择的模板组名称
     */
    public void updateSelectGroup(String groupName) {
        updateSelectGroupFile(groupName, null);
    }

    /**
     * 更新选择的模板文件名称
     *
     * @param groupName     选择的模板组名称
     * @param groupFileName 选择的模板文件名称
     */
    public void updateSelectGroupFile(String groupName, String groupFileName) {
        if (Objects.nonNull(this.config)) {
            this.config.setSelectGroup(groupName);
            this.config.setSelectTemplate(groupFileName);
        }
        refreshConfig();
    }

    /**
     * 更新模板
     *
     * @param groupName     模板组名称
     * @param groupFileName 模板文件名称
     * @param content       模板内容
     */
    public void updateTemplate(String groupName, String groupFileName, String content) {
        TemplateGroup group = getGroup(groupName);
        if (Objects.isNull(group)) {
            return;
        }
        List<Template> templateList = group.getTemplates();
        for (Template template : templateList) {
            if (groupFileName.equals(template.getName())) {
                template.setContent(content);
            }
        }
        refreshConfig();
    }

    /**
     * 获取模板文件名称（附带是由引擎后缀）
     *
     * @param groupName     模板组名称
     * @param groupFileName 模板文件名称
     * @return 模板文件名称
     */
    public String getTemplateFileNameWithExt(String groupName, String groupFileName) {
        TemplateGroup group = getGroup(groupName);
        if (Objects.nonNull(group) && StringUtil.isNotEmpty(group.getTemplateType())) {
            return groupFileName + StringUtil.getDot() + group.getTemplateType();
        }
        return groupFileName + EExtension.FT.getExt();
    }

    /**
     * 加载默认配置信息
     *
     * @param filePath 文件路径
     * @return 配置信息
     */
    public static Config loadDefaultConfig(String filePath) {
        Config config = new Config();

        // 加载默认模板组信息
        List<TemplateGroup> groupList = new ArrayList<>();
        TemplateGroup ftGroup = getFreemarkerTemplateGroup();
        TemplateGroup vmGroup = getVelocityTemplateGroup();
        groupList.add(ftGroup);
        groupList.add(vmGroup);

        // 加载配置信息
        config.setAuthor(DefaultParamsConstant.DEFAULT_AUTHOR);
        config.setVersion(DefaultParamsConstant.DEFAULT_VERSION);
        config.setEngines(Arrays.asList(DefaultParamsConstant.DEFAULT_ENGINES));
        config.setGroups(groupList);

        // 保存
        String content = StringUtil.toJsonStr(config);
        FileUtil.write(filePath, content);

        return config;
    }

    /**
     * 获取freemarker模板组信息
     *
     * @return 模板组对象
     */
    private static TemplateGroup getFreemarkerTemplateGroup() {
        // 加载默认模板信息
        List<Template> templates = new ArrayList<>();
        String[] files = DefaultParamsConstant.DEFAULT_GROUP_FILES;
        for (String file : files) {
            Template template = new Template();
            String templateFile = EDefaultFreemarkerTemplate.getTemplateFile(file);
            PluginUtil.cache(templateFile, TYPE_DEFAULT_TEMPLATE);
            String content = PluginUtil.getCacheDefaultTemplate(templateFile);
            template.setName(file);
            template.setContent(content);
            templates.add(template);
        }

        // 加载api信息
        String apiFile = EDefaultFreemarkerTemplate.API.getTemplateFile();
        PluginUtil.cache(apiFile, TYPE_DEFAULT_TEMPLATE);
        String apiFileContent = PluginUtil.getCacheDefaultTemplate(apiFile);
        // 加载global config信息
        String globalConfigFile = EDefaultFreemarkerTemplate.CONFIG.getTemplateFile();
        PluginUtil.cache(globalConfigFile, TYPE_DEFAULT_TEMPLATE);
        String globalConfigContent = PluginUtil.getCacheDefaultTemplate(globalConfigFile);

        // 加载模板组信息
        return getTemplateGroup(templates, apiFileContent, globalConfigContent, FREEMARKER_ENGINE);
    }

    /**
     * 获取velocity模板组信息
     *
     * @return 模板组信息
     */
    private static TemplateGroup getVelocityTemplateGroup() {
        // 加载默认模板信息
        List<Template> templates = new ArrayList<>();
        String[] files = DefaultParamsConstant.DEFAULT_GROUP_FILES;
        for (String file : files) {
            Template template = new Template();
            String templateFile = EDefaultVelocityTemplate.getTemplateFile(file);
            PluginUtil.cache(templateFile, TYPE_DEFAULT_TEMPLATE);
            String content = PluginUtil.getCacheDefaultTemplate(templateFile);
            template.setName(file);
            template.setContent(content);
            templates.add(template);
        }

        // 加载api信息
        String apiFile = EDefaultVelocityTemplate.API.getTemplateFile();
        PluginUtil.cache(apiFile, TYPE_DEFAULT_TEMPLATE);
        String apiFileContent = PluginUtil.getCacheDefaultTemplate(apiFile);
        // 加载global config信息
        String globalConfigFile = EDefaultVelocityTemplate.CONFIG.getTemplateFile();
        PluginUtil.cache(globalConfigFile, TYPE_DEFAULT_TEMPLATE);
        String globalConfigContent = PluginUtil.getCacheDefaultTemplate(globalConfigFile);

        // 加载模板组信息
        return getTemplateGroup(templates, apiFileContent, globalConfigContent, VELOCITY_ENGINE);
    }

    /**
     * 获取通用模板组信息
     *
     * @param templates           模板列表
     * @param apiFileContent      api模板代码
     * @param globalConfigContent 全局配置模板代码
     * @param templateType        模板引擎类型
     * @return 模板组信息
     */
    private static TemplateGroup getTemplateGroup(List<Template> templates, String apiFileContent, String globalConfigContent, String templateType) {
        TemplateGroup group = new TemplateGroup();
        group.setGroupName(StringUtil.getTemplateGroupWithSuffix(templateType));
        group.setTemplates(templates);
        group.setApi(apiFileContent);
        group.setGlobalConfig(globalConfigContent);
        group.setTemplateType(templateType);
        LinkedHashMap<String, String> javaType = getTypeMap(DefaultParamsConstant.DEFAULT_JAVA_TYPE);
        group.setJavaType(javaType);
        LinkedHashMap<String, String> jdbcType = getTypeMap(DefaultParamsConstant.DEFAULT_JDBC_TYPE);
        group.setJdbcType(jdbcType);
        return group;
    }

    /**
     * 获取类型键值映射表
     *
     * @param objects 数据
     * @return 处理结果
     */
    private static LinkedHashMap<String, String> getTypeMap(Object[][] objects) {
        LinkedHashMap<String, String> map = new LinkedHashMap<>();
        for (int i = 0; i < objects.length; i++) {
            Object[] obj = objects[i];
            String key = String.valueOf(obj[0]);
            String value = String.valueOf(obj[1]);
            map.put(key, value);
        }
        return map;
    }

    /**
     * 加载模板配置信息
     *
     * @return 配置信息
     */
    public static Config loadTemplateConfig() {
        String filePath = PluginUtil.getTemplateConfigPath();
        String content = FileUtil.read(filePath);
        return StringUtil.isNotEmpty(content) ? JSON.parseObject(content, Config.class) : loadDefaultConfig(filePath);
    }

}
