package com.lightbc.templatej.util;

import com.lightbc.templatej.entity.DatabaseConnect;
import com.lightbc.templatej.renderer.DatabaseTreeRenderer;
import lombok.Data;

import javax.swing.*;
import javax.swing.tree.*;
import java.util.Enumeration;
import java.util.List;

/**
 * 数据库属性结构处理工具类
 */
@Data
public class DatabaseTreeUtil {
    // 属性结构对象
    private JTree databaseTree;

    private static final DatabaseTreeUtil INSTANCE = new DatabaseTreeUtil();

    private DatabaseTreeUtil() {

    }

    public static DatabaseTreeUtil getInstance() {
        return INSTANCE;
    }

    /**
     * 加载结构树
     */
    public void loadDatabaseTree() {
        DefaultMutableTreeNode rootNode = new DefaultMutableTreeNode();
        this.databaseTree = new JTree(rootNode);
        // 设置可多选
        this.databaseTree.getSelectionModel().setSelectionMode(TreeSelectionModel.DISCONTIGUOUS_TREE_SELECTION);
        // 设置自定义渲染器
        DatabaseTreeRenderer renderer = new DatabaseTreeRenderer();
        this.databaseTree.setCellRenderer(renderer);
        this.databaseTree.setRootVisible(false);
        this.databaseTree.setShowsRootHandles(true);
    }

    /**
     * 获取根节点
     *
     * @param tree 树形结构对象
     * @return 根节点
     */
    public DefaultMutableTreeNode getTreeRootNode(JTree tree) {
        DefaultTreeModel model = (DefaultTreeModel) tree.getModel();
        return (DefaultMutableTreeNode) model.getRoot();
    }

    /**
     * 获取树形结构（含完整节点信息）
     *
     * @return 树形结构对象
     */
    public JTree getTreeWithTreeNode() {
        loadDatabaseTree();
        reload(this.databaseTree);
        return this.databaseTree;
    }

    /**
     * 加载树形结构
     *
     * @param tree 树形结构对象
     */
    public void reload(JTree tree) {
        // 加载节点信息
        DatabaseUtil util = DatabaseUtil.getInstance().loadConfig();
        List<String> connNames = util.getConnectionNames();
        DefaultMutableTreeNode rootNode = getTreeRootNode(tree);
        // 删除子节点
        rootNode.removeAllChildren();
        if (connNames != null && connNames.size() > 0) {
            //更新连接列表节点
            for (String connName : connNames) {
                DefaultMutableTreeNode node = new DefaultMutableTreeNode(connName);
                DatabaseConnect connect = util.getDatabaseConnect(connName);
                rootNode.add(getSchemaTreeNode(node, connect.getSelectSchemaList(), util));
            }
        }
        // 设置树形结构数据模型
        DefaultTreeModel model = new DefaultTreeModel(rootNode);
        tree.setModel(model);
    }

    /**
     * 获取连接节点
     *
     * @param connName 连接名称
     * @return 连接节点（一级）
     */
    public DefaultMutableTreeNode getConnectionTreeNode(String connName) {
        JdbcUtil util = JdbcUtil.getInstance();
        if (StringUtil.isNotEmpty(connName) && util != null) {
            DefaultMutableTreeNode node = new DefaultMutableTreeNode(connName);
            return getSchemaTreeNode(node, util);

        }
        return null;
    }


    /**
     * 获取库节点
     *
     * @param parentNode 父级节点（连接节点）
     * @param util       数据库信息处理工具类对象
     * @return 库节点（二级）
     */
    public DefaultMutableTreeNode getSchemaTreeNode(DefaultMutableTreeNode parentNode, JdbcUtil util) {
        if (parentNode != null && util != null) {
            // 获取库信息列表
            List<String> schemaNames = util.getSchemas();
            if (schemaNames != null && schemaNames.size() > 0) {
                // 更新库列表节点
                for (String schemaName : schemaNames) {
                    DefaultMutableTreeNode node = new DefaultMutableTreeNode(schemaName);
                    parentNode.add(getTableTreeNode(node, util.getTables(schemaName)));
                }
            }
        }
        return parentNode;
    }

    /**
     * 获取表节点
     *
     * @param parentNode 父级节点（库节点）
     * @param tableNames 数据表列表
     * @return 表节点（三级）
     */
    public DefaultMutableTreeNode getTableTreeNode(DefaultMutableTreeNode parentNode, List<String> tableNames) {
        if (parentNode != null && tableNames != null && tableNames.size() > 0) {
            for (String tableName : tableNames) {
                DefaultMutableTreeNode node = new DefaultMutableTreeNode(tableName);
                parentNode.add(node);
            }
        }
        return parentNode;
    }

    /**
     * 获取库节点
     *
     * @param connNode      父级节点（连接节点）
     * @param selectSchemas 库列表
     * @param util          数据库信息处理工具类
     * @return 库节点（二级）
     */
    private DefaultMutableTreeNode getSchemaTreeNode(DefaultMutableTreeNode connNode, List<String> selectSchemas, DatabaseUtil util) {
        if (connNode != null && util != null) {
            // 获取库信息列表
            List<String> schemaNames = selectSchemas != null && selectSchemas.size() > 0 ? selectSchemas : util.getSchemaNames(connNode.toString());
            if (schemaNames != null && schemaNames.size() > 0) {
                // 更新库节点
                for (String schemaName : schemaNames) {
                    DefaultMutableTreeNode node = new DefaultMutableTreeNode(schemaName);
                    connNode.add(getTableTreeNode(connNode, node, util));
                }
            }
        }
        return connNode;
    }

    /**
     * 获取表节点
     *
     * @param connNode   父级节点（库节点）
     * @param schemaNode 库节点
     * @param util       数据库信息处理工具类
     * @return 表节点（三级）
     */
    private DefaultMutableTreeNode getTableTreeNode(DefaultMutableTreeNode connNode, DefaultMutableTreeNode schemaNode, DatabaseUtil util) {
        if (connNode != null && schemaNode != null && util != null) {
            // 获取表信息列表
            List<String> tableNames = util.getTableNames(connNode.toString(), schemaNode.toString());
            if (tableNames != null && tableNames.size() > 0) {
                // 更新表节点
                for (String tableName : tableNames) {
                    DefaultMutableTreeNode node = new DefaultMutableTreeNode(tableName);
                    schemaNode.add(node);
                }
            }
        }
        return schemaNode;
    }

    /**
     * 获取表节点
     *
     * @param parentNode 父级节点（库节点）
     * @param list       表信息列表
     * @return 表节点（三级）
     */
    public DefaultMutableTreeNode getTableNodes(DefaultMutableTreeNode parentNode, List<String> list) {
        if (list != null && list.size() > 0) {
            for (String item : list) {
                DefaultMutableTreeNode node = new DefaultMutableTreeNode(item);
                parentNode.add(node);
            }
        }
        return parentNode;
    }

    /**
     * 向树形结构对象根节点添加连接节点
     *
     * @param tree     树形结构对象
     * @param connNode 连接节点
     */
    public void addConnectionNode(JTree tree, DefaultMutableTreeNode connNode) {
        DefaultMutableTreeNode rootNode = getTreeRootNode(tree);
        rootNode.add(connNode);
        DefaultTreeModel model = new DefaultTreeModel(rootNode);
        tree.setModel(model);
    }

    /**
     * 查询树形结构节点
     *
     * @param tree 树形结构对象
     * @param wd   查询关键词
     */
    public void searchTreeNode(JTree tree, String wd) {
        if (tree != null) {
            TreeNode root = (TreeNode) tree.getModel().getRoot();
            findChild(tree, root, wd);
        }
    }

    /**
     * 查询节点
     *
     * @param tree 树形结构对象
     * @param node 查询开始节点
     * @param wd   查询关键词
     */
    private void findChild(JTree tree, TreeNode node, String wd) {
        // 一级节点查询
        Enumeration connEn = node.children();
        while (connEn.hasMoreElements()) {
            // 二级节点查询
            TreeNode conn = (TreeNode) connEn.nextElement();
            Enumeration schemaEn = conn.children();
            while (schemaEn.hasMoreElements()) {
                // 三级节点查询
                TreeNode schema = (TreeNode) schemaEn.nextElement();
                Enumeration tableEn = schema.children();
                while (tableEn.hasMoreElements()) {
                    TreeNode table = (TreeNode) tableEn.nextElement();
                    // 忽略大小写返回首次匹配到的结果
                    String lowerWd = wd.toLowerCase();
                    String lowerTableName = table.toString().toLowerCase();
                    if (StringUtil.isNotEmpty(wd) && lowerTableName.equals(lowerWd)) {
                        TreePath path = new TreePath(((DefaultMutableTreeNode) table).getPath());
                        // 选择查询到的节点
                        tree.setSelectionPath(path);
                        // 展开查询到的节点
                        tree.expandPath(path);
                        return;
                    }
                }
            }
        }
    }

}
