package com.lightbc.templatej.util;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.lightbc.templatej.entity.Driver;
import com.lightbc.templatej.entity.DriverType;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import javax.swing.*;
import java.io.File;
import java.util.*;

/**
 * 驱动信息处理工具类
 */
@Data
@Slf4j
public class DriverUtil {
    // 配置信息
    private Driver config;
    // 驱动配置信息资源路径
    private static final String FILE_NAME = "Driver.json";
    private static final DriverUtil INSTANCE = new DriverUtil();

    private DriverUtil() {

    }

    public static DriverUtil getInstance() {
        return INSTANCE;
    }

    /**
     * 加载配置信息
     *
     * @return 工具类
     */
    public DriverUtil loadConfig() {
        String path = PluginUtil.cache(FILE_NAME);
        String content = FileUtil.read(path);
        this.config = JSONObject.parseObject(content, Driver.class);
        return this;
    }

    /**
     * 刷新配置
     *
     * @param driver 驱动信息
     */
    public void refreshConfig(Driver driver) {
        refreshConfig(StringUtil.toJsonStr(driver));
    }

    /**
     * 刷新配置
     *
     * @param content 驱动信息
     */
    public void refreshConfig(String content) {
        String path = PluginUtil.cache(FILE_NAME);
        FileUtil.write(path, content);
    }

    /**
     * 刷新配置
     */
    public void refreshConfig() {
        refreshConfig(StringUtil.toJsonStr(this.config));
    }

    /**
     * 删除内存中的数据，变更不进行持久化更新
     *
     * @param dbType     数据库类型
     * @param driverPath 外部驱动加载路径
     */
    public void removeExternalDriver(String dbType, String driverPath) {
        if (StringUtil.isEmpty(dbType) || StringUtil.isEmpty(driverPath)) {
            return;
        }
        if (Objects.nonNull(this.config)) {
            // 获取外部驱动列表
            List<DriverType> typeList = this.config.getExternalDriver();
            if (Objects.nonNull(typeList) && typeList.size() > 0) {
                // 删除内存中的数据
                typeList.removeIf(item -> dbType.equals(item.getType()) && new File(driverPath).getName().equals(new File(item.getImportPath()).getName()));
            }
        }
    }

    /**
     * 是否包含驱动
     *
     * @param dbType     数据库类型
     * @param driverName 驱动名称
     * @return 是否包含，true-包含，false-不包含
     */
    public boolean containsDriver(String dbType, String driverName) {
        return containsDefaultDriver(dbType, driverName) && containsExternalDriver(dbType, driverName);
    }

    /**
     * 是否包含驱动
     *
     * @param dbType         数据库类型
     * @param driverName     驱动名称
     * @param driverTypeList 驱动对象列表
     * @return 是否包含，true-包含，false-不包含
     */
    public boolean containsDriver(String dbType, String driverName, List<DriverType> driverTypeList) {
        if (StringUtil.isEmpty(dbType) || StringUtil.isEmpty(driverName)) {
            return true;
        }
        if (Objects.nonNull(driverTypeList) && driverTypeList.size() > 0) {
            for (DriverType driverType : driverTypeList) {
                if (driverName.equals(driverType.getName())) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * 外部驱动列表中是否包含驱动
     *
     * @param dbType     数据库类型
     * @param driverName 驱动名称
     * @return 是否包含，true-包含，false-不包含
     */
    public boolean containsExternalDriver(String dbType, String driverName) {
        boolean bool = true;
        if (Objects.nonNull(this.config)) {
            List<DriverType> typeList = this.config.getExternalDriver();
            bool = containsDriver(dbType, driverName, typeList);
        }
        return bool;
    }

    /**
     * 默认驱动列表中是否包含驱动
     *
     * @param dbType     数据库类型
     * @param driverName 驱动名称
     * @return 是否包含，true-包含，false-不包含
     */
    public boolean containsDefaultDriver(String dbType, String driverName) {
        boolean bool = true;
        if (Objects.nonNull(this.config)) {
            List<DriverType> typeList = this.config.getDefaultDriver();
            bool = containsDriver(dbType, driverName, typeList);
        }
        return bool;
    }

    /**
     * 获取驱动类型对象
     *
     * @param dbType     驱动类型
     * @param driverName 驱动名称
     * @return 驱动类型对象
     */
    public DriverType getDriverType(String dbType, String driverName) {
        if (Objects.isNull(this.config) || StringUtil.isEmpty(driverName)) {
            return null;
        }
        // 外部驱动
        DriverType externalType = getDriverType(dbType, driverName, this.config.getExternalDriver());
        // 默认驱动
        DriverType defaultType = getDriverType(dbType, driverName, this.config.getDefaultDriver());
        return Objects.nonNull(externalType) ? externalType : defaultType;
    }

    /**
     * 获取驱动类型对象
     *
     * @param dbType     驱动类型
     * @param driverName 驱动名称
     * @param typeList   驱动类型列表
     * @return 驱动类型对象
     */
    public DriverType getDriverType(String dbType, String driverName, List<DriverType> typeList) {
        if (StringUtil.isEmpty(dbType) || StringUtil.isEmpty(driverName) || Objects.isNull(typeList) || typeList.size() == 0) {
            return null;
        }
        for (DriverType driverType : typeList) {
            if (dbType.equals(driverType.getType()) && driverName.equals(driverType.getName())) {
                return driverType;
            }
        }
        return null;
    }

    /**
     * 获取驱动类型对象列表
     *
     * @return 驱动类型对象列表
     */
    public List<DriverType> getDriverTypeList() {
        List<DriverType> typeList = null;
        if (Objects.nonNull(this.config)) {
            // 外部驱动
            List<DriverType> externalList = this.config.getExternalDriver();
            //默认驱动
            List<DriverType> defaultList = this.config.getDefaultDriver();
            // 合并默认和外部驱动列表
            if (Objects.nonNull(defaultList) && Objects.nonNull(externalList)) {
                defaultList.addAll(externalList);
                typeList = defaultList;
            }
            // 返回默认驱动列表
            if (Objects.nonNull(defaultList) && Objects.isNull(externalList)) {
                typeList = defaultList;
            }
            // 返回外部驱动列表
            if (Objects.isNull(defaultList) && Objects.nonNull(externalList)) {
                typeList = externalList;
            }
        }
        return typeList;
    }

    /**
     * 获取数据库连接URL前缀
     *
     * @param dbType     数据库类型
     * @param driverName 驱动名称
     * @return URL前缀
     */
    public String getPrefix(String dbType, String driverName) {
        DriverType type = getDriverType(dbType, driverName);
        return Objects.nonNull(type) ? type.getPrefix() : null;
    }

    /**
     * 获取驱动类
     *
     * @param dbType     数据库类型
     * @param driverName 驱动名称
     * @return 驱动类
     */
    public String getDriverPackage(String dbType, String driverName) {
        DriverType type = getDriverType(dbType, driverName);
        return Objects.nonNull(type) ? type.getDefaultPackage() : null;
    }

    /**
     * 加载驱动类列表
     *
     * @param dbType 数据库类型
     * @return 驱动类列表
     */
    public List<String> getDriverPackageList(String dbType) {
        if (StringUtil.isNotEmpty(dbType) && Objects.nonNull(this.config)) {
            // 默认驱动类列表
            List<Map<String, Object>> packageList = this.config.getDefaultPackages();
            if (Objects.nonNull(packageList) && packageList.size() > 0) {
                for (Map<String, Object> pk : packageList) {
                    // 将驱动类列表转换成Java list 类型
                    if (Objects.nonNull(pk) && pk.containsKey("type") && dbType.equals(pk.get("type"))) {
                        JSONArray pkList = (JSONArray) pk.get("packageList");
                        return pkList.toJavaList(String.class);
                    }
                }
            }
        }
        return null;
    }

    /**
     * 获取数据库类型列表
     *
     * @return 数据库类型列表
     */
    public List<String> getDbTypeList() {
        if (Objects.nonNull(this.config)) {
            return this.config.getTypeList();
        }
        return null;
    }

    /**
     * 获取驱动类型列表
     *
     * @param dbType 数据库类型
     * @return 驱动类型列表
     */
    public List<String> getDriverNameList(String dbType) {
        List<String> driverNames = null;
        if (StringUtil.isNotEmpty(dbType)) {
            // 驱动类型对象列表
            List<DriverType> typeList = getDriverTypeList();
            if (Objects.nonNull(typeList) && typeList.size() > 0) {
                driverNames = new ArrayList<>();
                // 获取驱动名称列表
                for (DriverType driverType : typeList) {
                    if (dbType.equals(driverType.getType())) {
                        driverNames.add(driverType.getName());
                    }
                }
            }
        }
        return driverNames;
    }

    /**
     * 加载外部驱动路径列表
     *
     * @param dbType     数据库类型
     * @param driverList 驱动路径展示组件对象
     */
    public void loadExternalDriverPathList(String dbType, JList driverList) {
        if (Objects.isNull(this.config) || StringUtil.isEmpty(dbType) || Objects.isNull(driverList)) {
            return;
        }
        // 获取外部驱动列表
        List<DriverType> list = this.config.getExternalDriver();
        // 向展示列表组件添加数据模型
        DefaultListModel model = new DefaultListModel();
        list.forEach(item -> {
            if (StringUtil.isNotEmpty(dbType) && dbType.equals(item.getType())) {
                model.addElement(item.getImportPath());
            }
        });
        driverList.setModel(model);
    }

    /**
     * 加载外部驱动包
     *
     * @param dbType     数据库类型
     * @param driverName 驱动名称
     */
    public void loadExternalDriver(String dbType, String driverName) {
        if (StringUtil.isEmpty(dbType) || StringUtil.isEmpty(driverName)) {
            return;
        }
        // 获取驱动类型对象
        DriverType type = getDriverType(dbType, driverName);
        if (Objects.nonNull(type)) {
            try {
                // 导入外部驱动包到classpath中
                ExternalJarLoaderUtil.loadExternalJar(type.getImportPath());
                // 加载完成后可以正常使用JDBC
                Class.forName(type.getDefaultPackage());
                log.info("JDBC driver load successfully.");
            } catch (Exception e) {
                log.error("Class:{},Load external JAR error:{}", DriverUtil.class.getName(), e.getMessage());
            }
        }
    }

}
