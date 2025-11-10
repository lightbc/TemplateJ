package com.lightbc.templatej.util;

import com.alibaba.druid.pool.DruidDataSource;
import com.lightbc.templatej.annotation.Configuration;
import com.lightbc.templatej.annotation.Value;
import com.lightbc.templatej.entity.Jdbc;
import com.lightbc.templatej.entity.Result;
import com.lightbc.templatej.entity.Table;
import com.lightbc.templatej.reflection.Setter;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;

import java.sql.*;
import java.util.*;

/**
 * JDBC连接工具类
 */
@Data
@Slf4j
@EqualsAndHashCode(callSuper = true)
@Configuration("application-db.properties")
public class JdbcUtil extends Setter {
    // 查询库信息SQL
    @Value("${database.sql.schema}")
    private String schemaSql;
    // 查询表信息SQL
    @Value("${database.sql.table}")
    private String tableSql;
    // 查询表数据SQL
    @Value("${database.sql.table.columns}")
    private String tableColumnSql;
    // 数源对象
    private DruidDataSource dSource;
    // 连接对象
    private Connection connection;

    private static final JdbcUtil INSTANCE = new JdbcUtil();

    private JdbcUtil() {

    }

    public static JdbcUtil getInstance() {
        return INSTANCE;
    }

    /**
     * 获取数源对象
     *
     * @param jdbc JDBC连接信息
     * @return 数源对象
     */
    public DruidDataSource getDataSource(Jdbc jdbc) {
        String dbType = jdbc.getDbType().toLowerCase();
        init(this, dbType);

        DruidDataSource dataSource = new DruidDataSource();
        dataSource.setUsername(jdbc.getUserName());
        dataSource.setPassword(jdbc.getPassword());
        dataSource.setUrl(jdbc.getUrl());
        dataSource.setDriverClassName(jdbc.getDriver());

        dataSource.setValidationQuery("SELECT 1");
        if ("oracle".equals(jdbc.getDbType().toLowerCase())) {
            dataSource.setValidationQuery("SELECT 1 FROM DUAL");
        }
        dataSource.setMaxWait(5000);
        dataSource.setBreakAfterAcquireFailure(true);
        dataSource.setConnectionErrorRetryAttempts(0);
        return dataSource;
    }

    /**
     * 获取连接结果
     *
     * @param jdbc JDBC连接信息
     * @return 连接结果
     */
    public Result getConnection(Jdbc jdbc) {
        Result result = new Result();
        result.setBool(false);
        String failure = String.format("Connection [%s] failure.", jdbc.getDbType());
        result.setMsg(failure);
        try {
            if (this.dSource == null) {
                this.dSource = getDataSource(jdbc);
            } else {
                if (!this.dSource.getDbType().equals(jdbc.getDbType())) {
                    this.dSource.close();
                    this.dSource = getDataSource(jdbc);
                }
            }
            this.connection = this.dSource.getConnection();
            if (this.connection != null && !this.connection.isClosed()) {
                result.setBool(true);
                String success = String.format("Connection [%s] success.", jdbc.getDbType());
                result.setMsg(success);
                if (this.connection != null) {
                    this.connection.close();
                }
            }
        } catch (SQLException e) {
            String msg = failure + StringUtil.lineSeparator() + e.getMessage();
            result.setBool(false);
            result.setMsg(msg);
            log.error("Class:{},Error:{}", JdbcUtil.class.getName(), e.getMessage());
        } finally {
            return result;
        }
    }

    /**
     * 获取执行结果
     *
     * @param sql 执行SQL
     * @return 执行结果
     */
    public List<List<Map<String, Object>>> getResult(String sql) {
        List<List<Map<String, Object>>> resultList = new ArrayList<>();
        Statement stmt = null;
        ResultSet rs = null;
        try {
            if (this.connection == null || this.connection.isClosed()) {
                this.connection = this.getDSource().getConnection();
            }
            stmt = this.connection.createStatement();
            rs = stmt.executeQuery(sql);
            ResultSetMetaData metaData = rs.getMetaData();
            int cols = metaData.getColumnCount();
            while (rs.next()) {
                List<Map<String, Object>> list = new ArrayList<>();
                for (int i = 1; i <= cols; i++) {
                    // 获取默认列名称
                    String colName = metaData.getColumnName(i);
                    // 获取列别名
                    String aliasName = metaData.getColumnLabel(i);
                    String name = StringUtil.isNotEmpty(aliasName) ? aliasName : colName;
                    // 获取列数据
                    String column = rs.getString(name);
                    Map<String, Object> colMap = new HashMap<>();
                    colMap.put(name, column);
                    list.add(colMap);
                }
                resultList.add(list);
            }
        } catch (SQLException e) {
            log.error("Class:{},Error:{}", JdbcUtil.class.getName(), e.getMessage());
        } finally {
            try {
                if (rs != null) {
                    rs.close();
                }
                if (stmt != null) {
                    stmt.close();
                }
                if (this.connection != null) {
                    this.connection.close();
                }
            } catch (SQLException e) {
                log.error("Class:{},Error:{}", JdbcUtil.class.getName(), e.getMessage());
            }
            return resultList;
        }
    }


    /**
     * 获取单列数据
     *
     * @param sql 执行SQL
     * @return 数据列表
     */
    public List<String> getSingleDataList(String sql) {
        List<String> list = new ArrayList<>();
        List<List<Map<String, Object>>> result = getResult(sql);
        result.forEach(item -> item.forEach(e -> e.forEach((k, v) -> {
            list.add((String) v);
        })));
        return list;
    }

    /**
     * 获取表数据
     *
     * @param schemaName 数据库名称
     * @return 表数据列表
     */
    public List<Table> getTableList(String schemaName) {
        List<Table> tableList = new ArrayList<>();
        List<Map<String, Object>> maps = getDataList(getTableSql(schemaName));
        maps.forEach(item -> {
            EntityUtil<Table> util = new EntityUtil<>(item, Table.class);
            Table table = util.getObj();
            tableList.add(table);
        });
        return tableList;
    }

    /**
     * 查询数据（多列）
     *
     * @param sql 执行SQL
     * @return 数据列表
     */
    public List<Map<String, Object>> getDataList(String sql) {
        List<Map<String, Object>> list = new ArrayList<>();
        ToolsUtil tools = new ToolsUtil();
        List<List<Map<String, Object>>> result = getResult(sql);
        result.forEach(item -> {
            Map<String, Object> map = new HashMap<>();
            item.forEach(e -> e.forEach((k, v) -> {
                // 处理查询结果键，自动转换成小驼峰格式
                String nk = tools.toLowerCamelCase(k, "_");
                map.put(nk, v);
            }));
            list.add(map);
        });
        return list;
    }

    /**
     * 获取库名称
     *
     * @return 库名称列表
     */
    public List<String> getSchemas() {
        return getSingleDataList(this.schemaSql);
    }

    /**
     * 获取表名称
     *
     * @param schemaName 数据库名称
     * @return 表名称列表
     */
    public List<String> getTables(String schemaName) {
        List<Table> tableList = getTableList(schemaName);
        List<String> list = new ArrayList<>();
        tableList.forEach(item -> list.add(item.getName()));
        return list;
    }

    /**
     * 获取表数据
     *
     * @param schemaName 数据库名称
     * @param tableName  数据表名称
     * @return 表数据列表
     */
    public List<Map<String, Object>> getTableData(String schemaName, String tableName) {
        // 处理SQL中的占位信息
        String sql = this.tableColumnSql.replace("${schema}", schemaName).replace("${table}", tableName);
        return getDataList(sql);
    }

    /**
     * 获取处理后的表信息执行SQL
     *
     * @param schemaName 数据库名称
     * @return 处理后的执行QL
     */
    public String getTableSql(String schemaName) {
        return this.tableSql.replace("${schema}", schemaName);
    }
}
