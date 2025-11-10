package com.lightbc.templatej.util;

import com.intellij.openapi.module.Module;
import com.intellij.openapi.roots.ModuleRootManager;
import com.intellij.openapi.vfs.VirtualFile;

import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreePath;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * 包信息处理工具类
 */
public class PackageUtil {

    /**
     * 获取包根目录路径虚拟文件对象
     *
     * @param moduleName 模块名称
     * @return 虚拟文件对象
     */
    public static VirtualFile getRootPackageVirtualFile(String moduleName) {
        if (StringUtil.isNotEmpty(moduleName)) {
            String pkRootName = getPackageRootDirName();
            if (StringUtil.isNotEmpty(pkRootName)) {
                // 获取模块对象
                Module module = ProjectUtil.getModule(moduleName);
                // 获取模块下资源文件对象
                VirtualFile[] vfs = ModuleRootManager.getInstance(module).getSourceRoots();
                if (vfs.length > 0) {
                    for (VirtualFile vf : vfs) {
                        // 查找包
                        VirtualFile rootVf = vf.findChild(pkRootName);
                        if (Objects.nonNull(rootVf)) {
                            return rootVf;
                        }
                    }
                }
            }
        }

        return null;
    }

    /**
     * 获取树形结构数据模型
     *
     * @param vf 虚拟文件对象
     * @return 树形结构数据模型对象
     */
    public static DefaultTreeModel getPackageTreeModel(VirtualFile vf) {
        DefaultMutableTreeNode root = new DefaultMutableTreeNode(StringUtil.getEmpty());
        if (Objects.nonNull(vf)) {
            root = new DefaultMutableTreeNode("<default>");
            getNodes(root, vf.getParent());
        }
        return new DefaultTreeModel(root);
    }

    /**
     * 获取包路径所有节点对象
     *
     * @param parentNode 父级节点
     * @param vf         虚拟文件对象
     * @return 包节点对象
     */
    public static DefaultMutableTreeNode getNodes(DefaultMutableTreeNode parentNode, VirtualFile vf) {
        if (Objects.isNull(vf)) {
            return parentNode;
        }
        VirtualFile[] vfs = vf.getChildren();
        if (Objects.isNull(vfs) || vfs.length == 0) {
            return parentNode;
        }
        for (VirtualFile virtualFile : vfs) {
            String name = virtualFile.getName();
            DefaultMutableTreeNode treeNode = new DefaultMutableTreeNode(name);
            getNodes(treeNode, virtualFile);
            parentNode.add(treeNode);
        }
        return parentNode;
    }

    /**
     * 获取包根目录文件夹名称
     *
     * @return 包根目录文件夹名称
     */
    public static String getPackageRootDirName() {
        Class<?> clazz = PackageUtil.class;
        Package pk = clazz.getPackage();
        if (Objects.isNull(pk)) {
            return null;
        }
        // 获取类所在包完整路径
        String pkName = pk.getName();
        // 获取包根目录文件夹名称
        int dotIndex = pkName.indexOf(StringUtil.getDot());
        return dotIndex != -1 ? pkName.substring(0, dotIndex) : null;
    }

    /**
     * 获取包路径
     *
     * @param path 选择节点
     * @return 包路径
     */
    public static String getPackagePath(TreePath path) {
        List<String> packagePathList = getPackagePathList(path, new ArrayList<>());
        if (Objects.nonNull(packagePathList) && packagePathList.size() > 0) {
            List<String> subList = packagePathList.subList(1, packagePathList.size());
            return String.join(StringUtil.getDot(), subList);
        }
        return null;
    }

    /**
     * 获取包路径列表对象
     *
     * @param path 选择节点
     * @param list 数组列表
     * @return 包路径列表
     */
    public static List<String> getPackagePathList(TreePath path, List<String> list) {
        if (Objects.isNull(path)) {
            return null;
        }
        // 当前选中节点
        DefaultMutableTreeNode node = (DefaultMutableTreeNode) path.getLastPathComponent();
        if (Objects.isNull(list)) {
            list = new ArrayList<>();
        }
        list.add(node.toString());
        // 获取父级节点
        if (path.getParentPath() != null) {
            getPackagePathList(path.getParentPath(), list);
        } else {
            // 反转数组
            Collections.reverse(list);
        }
        return list;
    }
}
