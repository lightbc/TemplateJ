package com.lightbc.templatej.ui;

import com.intellij.openapi.module.Module;
import com.intellij.openapi.vfs.VirtualFile;
import com.lightbc.templatej.renderer.DefaultTreeRenderer;
import com.lightbc.templatej.util.IconUtil;
import com.lightbc.templatej.util.PackageUtil;
import com.lightbc.templatej.util.StringUtil;
import lombok.Data;

import javax.swing.*;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreePath;
import javax.swing.tree.TreeSelectionModel;
import java.util.Objects;

/**
 * 包选择器
 */
@Data
public class PackageChooseUI {
    private JPanel mainPanel;
    private JTree packageTree;
    private JTextField selectPackage;
    private Module module;
    private String rootPath;

    public PackageChooseUI(Module module) {
        this.module = module;
        init();
    }

    private void init() {
        loadTree();
        listener();
    }

    private void listener() {
        addTreeSelectedListener();
    }

    /**
     * 加载包文件树
     */
    private void loadTree() {
        VirtualFile vf = PackageUtil.getRootPackageVirtualFile(this.module);
        this.rootPath = Objects.nonNull(vf) ? vf.getParent().getPath() : null;
        DefaultTreeModel model = PackageUtil.getPackageTreeModel(vf);
        // 设置渲染器节点默认图标
        DefaultTreeRenderer renderer = new DefaultTreeRenderer(IconUtil.ICON_DEFAULT_PACKAGE);
        // 单选模式
        this.packageTree.getSelectionModel().setSelectionMode(TreeSelectionModel.SINGLE_TREE_SELECTION);
        this.packageTree.setCellRenderer(renderer);
        this.packageTree.setModel(model);
    }

    /**
     * 添加树形结构选择监听
     */
    private void addTreeSelectedListener() {
        this.packageTree.addTreeSelectionListener(e -> {
            TreePath treePath = e.getPath();
            // 反显选择包路径
            String pkPath = PackageUtil.getPackagePath(treePath);
            this.selectPackage.setText(pkPath);
        });
    }

    /**
     * 获取选择的包路径
     *
     * @return 包路径
     */
    public String getPackage() {
        return this.selectPackage.getText();
    }

    /**
     * 获取包文件路径
     *
     * @return 文件路径
     */
    public String getPackageDirPath() {
        String pk = getPackage();
        if (StringUtil.isEmpty(pk)) {
            return null;
        }
        String pkPath = pk.replace(StringUtil.getDot(), StringUtil.fileSeparator());
        return StringUtil.isNotEmpty(this.rootPath) ? this.rootPath + StringUtil.fileSeparator() + pkPath : null;
    }

}
