package com.lightbc.templatej.ui;

import com.intellij.ui.JBColor;
import com.lightbc.templatej.annotation.TipText;
import com.lightbc.templatej.entity.DatabaseConnect;
import com.lightbc.templatej.entity.Jdbc;
import com.lightbc.templatej.entity.Language;
import com.lightbc.templatej.reflection.LoadLanguage;
import com.lightbc.templatej.util.*;
import lombok.Data;

import javax.swing.*;
import javax.swing.tree.DefaultMutableTreeNode;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.Objects;

/**
 * 侧边栏工具栏面板
 */
@Data
public class TemplateJDataBaseToolsToolBarUI {
    private JPanel mainPanel;
    // 重新加载
    @TipText(alias = "refreshTip")
    private JLabel reload;
    // 添加连接
    @TipText(alias = "addSourceTip")
    private JLabel addConnect;
    // 数据库信息处理工具类
    private DatabaseUtil databaseUtil;
    // 数据库树形结构处理工具类
    private DatabaseTreeUtil treeUtil;
    // 树形结构对象
    private JTree dataBaseTree;
    // 对话框工具类
    private DialogUtil dialogUtil;

    public void load(DatabaseUtil databaseUtil, DatabaseTreeUtil treeUtil, JTree dataBaseTree) {
        this.databaseUtil = databaseUtil;
        this.treeUtil = treeUtil;
        this.dialogUtil = new DialogUtil();
        this.dataBaseTree = dataBaseTree;
        init();
    }

    public void init() {
        loadLanguage();
        loadToolBar();
    }

    private void loadLanguage() {
        LoadLanguage.getInstance().load(this);
    }

    /**
     * 加载侧边栏工具栏
     */
    private void loadToolBar() {
        // 显示JLabel背景
        this.addConnect.setOpaque(true);
        this.reload.setOpaque(true);
        // 默认背景颜色
        this.addConnect.setBackground(JBColor.LIGHT_GRAY);
        this.reload.setBackground(JBColor.LIGHT_GRAY);

        // 新增
        this.addConnect.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                addConnectListener();
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                addConnect.setBackground(JBColor.GRAY);
                loadLanguage();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                addConnect.setBackground(JBColor.LIGHT_GRAY);
            }
        });
        // 刷新
        this.reload.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                reloadClick();
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                reload.setBackground(JBColor.GRAY);
                loadLanguage();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                reload.setBackground(JBColor.LIGHT_GRAY);
            }
        });
    }

    /**
     * 新增连接监听
     */
    private void addConnectListener() {
        DatabaseConnectUI dcu = new DatabaseConnectUI(this.databaseUtil);
        int re = this.dialogUtil.showDialog(Language.getInstance().getDatabaseConnect(), dcu.getMainPanel(), OsUtil.getWidth() / 2, -1);
        // 新增连接
        if (re == 0) {
            // 数据库连接
            if (Objects.isNull(dcu.getDc())) {
                dcu.connect();
            }
            // 刷新配置信息，刷新树形组件
            if (Objects.nonNull(dcu.getDc()) && StringUtil.isNotEmpty(dcu.getDc().getName())) {
                this.databaseUtil.refreshConfig(dcu.getDc());
                DefaultMutableTreeNode connNode = this.treeUtil.getConnectionTreeNode(dcu.getDc().getName());
                this.treeUtil.addConnectionNode(this.dataBaseTree, connNode);
            }
        }
    }

    /**
     * 刷新连接
     */
    private void reloadClick() {
        List<DatabaseConnect> connectList = this.databaseUtil.getConfig();
        if (connectList != null && connectList.size() > 0) {
            for (DatabaseConnect connect : connectList) {
                Jdbc jdbc = new Jdbc(connect.getUser(), connect.getPassword(), connect.getUrl(), connect.getDriverPackage(), connect.getDbType());
                this.databaseUtil.reloadConnection(connect, jdbc);
            }
            // 保存连接信息
            this.databaseUtil.refreshConfig();
        }
        // 刷新树形组件
        this.treeUtil.reload(this.dataBaseTree);
    }

}
