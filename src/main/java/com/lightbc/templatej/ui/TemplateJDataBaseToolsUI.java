package com.lightbc.templatej.ui;

import com.intellij.ui.PopupMenuListenerAdapter;
import com.lightbc.templatej.entity.DatabaseConnect;
import com.lightbc.templatej.entity.Language;
import com.lightbc.templatej.util.*;
import lombok.Data;

import javax.swing.*;
import javax.swing.event.PopupMenuEvent;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreePath;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.Objects;

/**
 * 侧边栏面板
 */
@Data
public class TemplateJDataBaseToolsUI {
    private JPanel mainPanel;
    private JPanel treeListPanel;
    // 工具栏面板
    private TemplateJDataBaseToolsToolBarUI toolBar;
    private JPanel corePanel;
    // 树形组件
    private JTree dataBaseTree;
    // 数据库信息处理工具类
    private DatabaseUtil databaseUtil;
    // 树形结构处理工具类
    private DatabaseTreeUtil treeUtil;

    public TemplateJDataBaseToolsUI() {
        init();
    }

    private void init() {
        LanguageUtil.getInstance().loadLanguage().showLanguage();
        this.databaseUtil = DatabaseUtil.getInstance().loadConfig();
        this.treeUtil = DatabaseTreeUtil.getInstance();
        this.dataBaseTree = this.treeUtil.getTreeWithTreeNode();
        this.toolBar.load(this.databaseUtil, this.treeUtil, this.dataBaseTree);
        addListener();
    }

    private void addListener() {
        loadDatabaseList();
        addTreeListener();
    }

    /**
     * 加载数据库连接查询列表
     */
    public void loadDatabaseList() {
        // 删除子组件
        this.treeListPanel.removeAll();
        JScrollPane pane = new JScrollPane(this.dataBaseTree);
        // 移除边框
        pane.setBorder(null);
        this.treeListPanel.setLayout(new BorderLayout());
        this.treeListPanel.add(pane, BorderLayout.CENTER);
        // 重绘UI
        this.treeListPanel.revalidate();
        this.treeListPanel.repaint();
    }

    /**
     * 树形组件事件监听
     */
    private void addTreeListener() {
        this.dataBaseTree.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseReleased(MouseEvent e) {
                TreePath treePath = dataBaseTree.getPathForLocation(e.getX(), e.getY());
                if (treePath != null) {
                    DefaultMutableTreeNode treeNode = (DefaultMutableTreeNode) treePath.getLastPathComponent();
                    int level = treeNode.getLevel();
                    if (SwingUtilities.isRightMouseButton(e) && level == 1) {// 根节点右键节点
                        openRootRightMenu(treeNode, dataBaseTree, e);
                    } else if (SwingUtilities.isLeftMouseButton(e) && level == 1) {// 根节点左键菜单
                        openRootLeftMenu(treeNode, dataBaseTree, e);
                    } else if (SwingUtilities.isRightMouseButton(e) && level == 3) {// 数据表节点右键菜单
                        tableNodeMenu(dataBaseTree, e);
                    }
                }
            }
        });
    }

    /**
     * 数据表节点右键菜单
     *
     * @param tree 树形组件
     * @param e    鼠标事件
     */
    private void tableNodeMenu(JTree tree, MouseEvent e) {
        // 获取选择的节点
        TreePath[] paths = tree.getSelectionPaths();
        if (Objects.nonNull(paths) && paths.length > 0) {
            for (TreePath path : paths) {
                DefaultMutableTreeNode node = (DefaultMutableTreeNode) path.getLastPathComponent();
                if (node.getLevel() != 3) {
                    return;
                }
            }
        }
        // 右键菜单
        JPopupMenu menu = new JPopupMenu();
        JMenuItem item = new JMenuItem(Language.getInstance().getGenerator());
        addDatabaseGeneratorListener(item, paths);
        menu.add(item);
        menu.show(tree, e.getX(), e.getY());
    }

    /**
     * 生成器生成监听
     *
     * @param item  菜单项
     * @param paths 选择项
     */
    private void addDatabaseGeneratorListener(JMenuItem item, TreePath[] paths) {
        item.addActionListener(e -> {
            DatabaseGeneratorUI ui = new DatabaseGeneratorUI(paths);
            DialogUtil util = new DialogUtil();
            int re = util.showDialog(item.getText(), ui.getMainPanel(), OsUtil.getWidth() / 2, OsUtil.getHeight() * 4 / 10);
            // 生成
            if (re == 0) {
                ui.generate();
                util.showTimedOffDialog(Language.getInstance().getInfo(), Language.getInstance().getSuccess());
            }
        });
    }

    /**
     * 连接节左键菜单
     *
     * @param node  节点
     * @param tree  树形结构
     * @param event 鼠标事件
     */
    private void openRootLeftMenu(DefaultMutableTreeNode node, JTree tree, MouseEvent event) {
        JPopupMenu menu = new JPopupMenu();
        String nodeName = node.toString();
        // 库列表
        List<String> schemaList = this.databaseUtil.getSchemaNames(nodeName);
        // 连接信息对象
        DatabaseConnect connect = this.databaseUtil.getDatabaseConnect(nodeName);
        // 库复选框列表
        CheckboxListUI ui = new CheckboxListUI(schemaList, connect.getSelectSchemaList(), connect.isAllSelected());
        menu.add(ui.getMainPanel());
        menu.show(tree, event.getX(), event.getY());

        menu.addPopupMenuListener(new PopupMenuListenerAdapter() {
            @Override
            public void popupMenuWillBecomeInvisible(PopupMenuEvent e) {
                // 选择的库复选框列表
                List<String> selectSchemas = ui.getSelectData();
                if (Objects.nonNull(selectSchemas) && selectSchemas.size() > 0) {
                    // 全选
                    boolean allSelected = ui.getAllCheck().isSelected();
                    List<String> selected = allSelected ? schemaList : selectSchemas;
                    // 更新树形结构
                    updateTree(node, tree, selected);
                    // 刷新配置信息
                    connect.setAllSelected(allSelected);
                    connect.setSelectSchemaList(selectSchemas);
                    databaseUtil.refreshConfig(connect);
                }
            }
        });
    }

    /**
     * 连接节点右键菜单
     *
     * @param node  节点
     * @param tree  树形结构
     * @param event 鼠标事件
     */
    private void openRootRightMenu(DefaultMutableTreeNode node, JTree tree, MouseEvent event) {
        // 右键菜单
        JPopupMenu menu = new JPopupMenu();
        JMenuItem remove = new JMenuItem(Language.getInstance().getRemove());
        menu.add(remove);
        menu.show(tree, event.getX(), event.getY());

        remove.addActionListener(e -> {
            this.databaseUtil.removeConnection(node);
            this.treeUtil.reload(this.dataBaseTree);
        });
    }

    /**
     * 更新树形结构
     *
     * @param node 节点
     * @param tree 树形结构
     * @param data 选择的库列表
     */
    private void updateTree(DefaultMutableTreeNode node, JTree tree, List data) {
        // 删除库节点
        node.removeAllChildren();
        DefaultMutableTreeNode dmtn = (DefaultMutableTreeNode) node.getParent();
        if (data != null && data.size() > 0) {
            // 更新选择显示的库节点列表
            for (Object item : data) {
                DefaultMutableTreeNode schema = new DefaultMutableTreeNode(item);
                // 数据表节点
                List<String> tableNames = this.databaseUtil.getTableNames(node.toString(), schema.toString());
                schema = this.treeUtil.getTableNodes(schema, tableNames);
                node.add(schema);
            }
            dmtn = (DefaultMutableTreeNode) node.getParent();
        }
        // 更新数据树形结构数据模型
        DefaultTreeModel model = new DefaultTreeModel(dmtn);
        tree.setModel(model);
    }

}
