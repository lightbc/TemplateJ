package com.lightbc.templatej.util;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.lightbc.templatej.constant.DefaultParamsConstant;
import com.lightbc.templatej.entity.*;
import lombok.Data;

import javax.swing.tree.DefaultMutableTreeNode;
import java.io.File;
import java.util.*;

/**
 * 数据库信息处理工具类
 */
@Data
public class DatabaseUtil {
    // 配置信息
    private List<DatabaseConnect> config;

    private static final DatabaseUtil INSTANCE = new DatabaseUtil();

    private DatabaseUtil() {
    }

    public static DatabaseUtil getInstance() {
        return INSTANCE;
    }


    /**
     * 加载配置
     *
     * @return 工具类
     */
    public DatabaseUtil loadConfig() {
        this.config = getConnectionConfig();
        return this;
    }

    /**
     * 刷新配置
     */
    public void refreshConfig() {
        refreshConfig(StringUtil.toJsonStr(this.config));
    }

    /**
     * 刷新配置
     *
     * @param connect 连接对象
     */
    public void refreshConfig(DatabaseConnect connect) {
        if (Objects.isNull(this.config)) {
            this.config = new ArrayList<>();
        }
        this.config.removeIf(item -> connect.getName().equals(item.getName()));
        this.config.add(connect);
        refreshConfig();
    }

    /**
     * 刷新配置
     *
     * @param content 连接对象
     */
    public void refreshConfig(String content) {
        // 配置文件地址
        String filePath = PluginUtil.getConfigPath(DefaultParamsConstant.DEFAULT_CONNECTION_NAME);
        FileUtil.write(filePath, content);
        loadConfig();
    }

    /**
     * 获取连接对象
     *
     * @param connName 连接名称
     * @return 连接对象
     */
    public DatabaseConnect getDatabaseConnect(String connName) {
        if (this.config != null && this.config.size() > 0) {
            for (DatabaseConnect connect : this.config) {
                if (connName.equals(connect.getName())) {
                    return connect;
                }
            }
        }
        return null;
    }

    /**
     * 判断连接是否存在
     *
     * @param connName 连接名称
     * @return 连接是否存在，true-存在，false-不存在
     */
    public boolean existDatabaseConnect(String connName) {
        if (this.config != null && this.config.size() > 0) {
            for (DatabaseConnect connect : this.config) {
                if (connName.equals(connect.getName())) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * 获取数据库映射表
     *
     * @param connName 连接名称
     * @return 库表映射集
     */
    public Map<String, List<String>> getSchemaMap(String connName) {
        if (Objects.nonNull(this.config) && StringUtil.isNotEmpty(connName)) {
            DatabaseConnect connect = getDatabaseConnect(connName);
            return connect.getSchemaMap();
        }
        return null;
    }

    /**
     * 获取库名列表
     *
     * @param connName 连接名称
     * @return 库名列表
     */
    public List<String> getSchemaNames(String connName) {
        Map<String, List<String>> map = getSchemaMap(connName);
        if (Objects.nonNull(map) && map.size() > 0) {
            return new ArrayList<>(map.keySet());
        }
        return null;
    }

    /**
     * 获取数据表列表
     *
     * @param connName   连接名称
     * @param schemaName 数据库名称
     * @return 数据表列表
     */
    public List<String> getTableNames(String connName, String schemaName) {
        Map<String, List<String>> map = getSchemaMap(connName);
        if (Objects.nonNull(map) && map.size() > 0 && map.containsKey(schemaName)) {
            return map.get(schemaName);
        }
        return null;
    }

    /**
     * 获取数据表保存路径
     *
     * @param node 表节点（三级）
     * @return 保存路径
     */
    public String getTableSavePath(DefaultMutableTreeNode node) {
        if (Objects.nonNull(node) && node.getLevel() == 3) {
            // 获取数据表保存完整路径
            String tablePath = node.getParent().getParent().toString() + File.separator + node.getParent().toString() + File.separator + node.toString();
            return PluginUtil.getTableSaveDefaultPath() + tablePath;
        }
        return null;
    }


    /**
     * 获取连接名称列表
     *
     * @return 连接名称列表
     */
    public List<String> getConnectionNames() {
        List<String> list = null;
        if (this.config != null && this.config.size() > 0) {
            list = new ArrayList<>();
            for (DatabaseConnect connect : this.config) {
                if (connect != null) {
                    list.add(connect.getName());
                }
            }
        }
        return list;
    }

    /**
     * 删除连接节点
     *
     * @param node 连接节点
     */
    public void removeConnection(DefaultMutableTreeNode node) {
        String connectionPath = PluginUtil.getTableSaveDefaultPath() + node.toString();
        FileUtil.delFile(connectionPath);
        removeConnection(node.toString());
    }

    /**
     * 删除连接节点
     *
     * @param connName 连接名称
     */
    public void removeConnection(String connName) {
        if (Objects.nonNull(this.config) && this.config.size() > 0) {
            this.config.removeIf(item -> item.getName().equals(connName));
            refreshConfig();
        }
    }

    /**
     * 获取表数据对象
     *
     * @param node 数据表节点（三级）
     * @return 表数据对象
     */
    public Table getTable(DefaultMutableTreeNode node) {
        if (Objects.nonNull(node)) {
            // 获取表保存路径
            String tableSavePath = getTableSavePath(node);
            // 加载表文件数据内容
            String read = FileUtil.read(tableSavePath);
            if (StringUtil.isNotEmpty(read)) {
                // 解析内容
                Table table = JSONObject.parseObject(read, Table.class);
                if (Objects.nonNull(table) && (Objects.isNull(table.getDataMap()) || table.getDataMap().size() == 0)) {
                    refreshDataMap(table, node);
                }
                return table;
            }
        }
        return null;
    }

    /**
     * 跟新数据键值映射集
     *
     * @param table 数据表对象
     * @param node  表节点
     */
    private void refreshDataMap(Table table, DefaultMutableTreeNode node) {
        // 连接节点名称
        String connName = node.getParent().getParent().toString();
        // 库节点名称
        String schemaName = node.getParent().toString();
        // 数据库连接工具类
        JdbcUtil jdbcUtil = JdbcUtil.getInstance();
        //连接信息对象
        DatabaseConnect connect = getDatabaseConnect(connName);
        // 获取连接，查询数据表基础数据
        Jdbc jdbc = new Jdbc(connect.getUser(), connect.getPassword(), connect.getUrl(), connect.getDriverPackage(), connect.getDbType());
        jdbcUtil.getConnection(jdbc);
        List<Map<String, Object>> tableResult = jdbcUtil.getTableData(schemaName, node.toString());
        table.setDataMap(tableResult);

        // 保存数据表基础数据
        String savePath = PluginUtil.getTableSaveDefaultPath() + connect.getName() + File.separator + schemaName + File.separator + table.getName();
        FileUtil.createFile(savePath);
        FileUtil.write(savePath, StringUtil.toJsonStr(table));
    }

    /**
     * 重载连接信息
     *
     * @param connect 连接信息对象
     * @param jdbc    jdbc创建信息对象
     * @return 连接信息
     */
    public synchronized DatabaseConnect reloadConnection(DatabaseConnect connect, Jdbc jdbc) {
        if (Objects.nonNull(connect) && Objects.nonNull(jdbc)) {
            // 获取连接
            JdbcUtil jdbcUtil = JdbcUtil.getInstance();
            Result result = jdbcUtil.getConnection(jdbc);
            if (!result.isBool()) {
                return null;
            }
            // 获取库信息
            List<String> schemaNames = jdbcUtil.getSchemas();
            Map<String, List<String>> schemaMap = null;
            if (schemaNames != null && schemaNames.size() > 0) {
                schemaMap = new HashMap<>();
                for (String schemaName : schemaNames) {
                    if (StringUtil.isEmpty(schemaName)) {
                        continue;
                    }
                    // 获取表信息
                    List<Table> tableList = jdbcUtil.getTableList(schemaName);
                    List<String> tableNameList = null;
                    if (Objects.nonNull(tableList) && tableList.size() > 0) {
                        tableNameList = new ArrayList<>();
                        for (Table table : tableList) {
                            if (Objects.isNull(table)) {
                                continue;
                            }
                            //更新表基础信息
                            String savePath = PluginUtil.getTableSaveDefaultPath() + connect.getName() + File.separator + schemaName + File.separator + table.getName();
                            FileUtil.createFile(savePath);
                            FileUtil.write(savePath, StringUtil.toJsonStr(table));
                            tableNameList.add(table.getName());
                        }
                    }
                    schemaMap.put(schemaName, tableNameList);
                }
            }
            connect.setSchemaMap(schemaMap);
            return connect;
        }
        return null;
    }

    /**
     * 获取连接信息
     *
     * @return 连接信息列表
     */
    public static List<DatabaseConnect> getConnectionConfig() {
        String filePath = PluginUtil.getConfigPath(DefaultParamsConstant.DEFAULT_CONNECTION_NAME);
        String content = FileUtil.read(filePath);
        return StringUtil.isNotEmpty(content) ? JSON.parseArray(content, DatabaseConnect.class) : null;
    }

}
