package com.lightbc.templatej.renderer;

import com.intellij.icons.AllIcons;
import com.lightbc.templatej.entity.DatabaseConnect;
import com.lightbc.templatej.util.DatabaseUtil;
import com.lightbc.templatej.util.IconUtil;
import com.lightbc.templatej.util.StringUtil;

import javax.swing.*;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeCellRenderer;
import java.awt.*;
import java.util.Objects;

/**
 * 数据库属性文件渲染器
 */
public class DatabaseTreeRenderer extends DefaultTreeCellRenderer {
    public DatabaseTreeRenderer() {
    }

    public Component getTreeCellRendererComponent(JTree tree, Object value, boolean selected, boolean expanded, boolean leaf, int row, boolean hasFocus) {
        super.getTreeCellRendererComponent(tree, value, selected, expanded, leaf, row, hasFocus);
        DefaultMutableTreeNode treeNode = (DefaultMutableTreeNode) value;
        // 设置节点显示图标
        this.setIcon(getIcon(treeNode.toString(), treeNode.getLevel()));
        return this;
    }

    /**
     * 获取节点图标
     *
     * @param connName 连接名称
     * @param level    节点级别
     * @return 图标对象
     */
    private Icon getIcon(String connName, int level) {
        if (level == 2) {// 二级节点（库节点）
            return IconUtil.ICON_SCHEMA;
        } else if (level == 3) {// 三级节点（表节点）
            return IconUtil.ICON_DATABASE;
        }
        return getProviderIcon(connName);
    }

    /**
     * 获取数据服务提供者
     *
     * @param connName 连接名称
     * @return 数据服务提供者系统图标
     */
    private Icon getProviderIcon(String connName) {
        // 加载数据库连接信息
        DatabaseUtil util = DatabaseUtil.getInstance().loadConfig();
        if (Objects.nonNull(util)) {
            DatabaseConnect dc = util.getDatabaseConnect(connName);
            if (Objects.nonNull(dc)) {
                String dbType = dc.getDbType();
                if (StringUtil.isNotEmpty(dbType)) {
                    String type = dbType.toLowerCase();
                    // MySQL
                    if ("mysql".equals(type)) {
                        return IconUtil.ICON_MYSQL;
                    }
                    // Oracle
                    if ("oracle".equals(type)) {
                        return IconUtil.ICON_ORACLE;
                    }
                    // Microsoft SQL Server
                    if ("sql server".equals(type)) {
                        return IconUtil.ICON_SQL_SERVER;
                    }
                }
            }
        }
        return AllIcons.Modules.SourceRoot;
    }

}
