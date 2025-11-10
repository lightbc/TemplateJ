package com.lightbc.templatej.util;

import com.lightbc.templatej.constant.CacheFileTypeConstant;

import javax.swing.*;

/**
 * 图标工具类
 */
public class IconUtil {
    private static final String CHECK = "check_dark.png";
    private static final String MYSQL = "mysql_dark.png";
    private static final String ORACLE = "oracle_dark.png";
    private static final String SQL_SERVER = "sqlServer_dark.png";
    private static final String SCHEMA = "schema_dark.png";
    private static final String DATABASE = "database_dark.png";
    private static final String DEFAULT_PACKAGE = "package.png";

    public static final Icon ICON_CHECK = getIcon(CHECK);
    public static final Icon ICON_MYSQL = getIcon(MYSQL);
    public static final Icon ICON_ORACLE = getIcon(ORACLE);
    public static final Icon ICON_SQL_SERVER = getIcon(SQL_SERVER);
    public static final Icon ICON_SCHEMA = getIcon(SCHEMA);
    public static final Icon ICON_DATABASE = getIcon(DATABASE);
    public static final Icon ICON_DEFAULT_PACKAGE = getIcon(DEFAULT_PACKAGE);

    /**
     * 获取图标对象
     *
     * @param iconName 图标名称
     * @return 图标对象
     */
    public static Icon getIcon(String iconName) {
        String path = PluginUtil.cache(iconName, CacheFileTypeConstant.TYPE_IMAGE);
        return new ImageIcon(path);
    }

}
