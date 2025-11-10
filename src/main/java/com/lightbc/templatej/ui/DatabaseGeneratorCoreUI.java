package com.lightbc.templatej.ui;

import com.alibaba.fastjson.JSON;
import com.intellij.openapi.module.Module;
import com.intellij.openapi.roots.ModuleRootManager;
import com.intellij.openapi.ui.TextFieldWithBrowseButton;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.psi.PsiPackage;
import com.lightbc.templatej.annotation.Text;
import com.lightbc.templatej.entity.Language;
import com.lightbc.templatej.reflection.LoadLanguage;
import com.lightbc.templatej.util.*;
import lombok.Data;

import javax.swing.*;
import java.awt.*;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * 生成器核心面板
 */
@Data
public class DatabaseGeneratorCoreUI {
    private JPanel mainPanel;
    // 模板组列表
    private JComboBox group;
    // 全选复选框
    @Text(alias = "generatorAllTip")
    private JCheckBox allCheck;
    // API复选框
    private JCheckBox apiCheck;
    private JPanel packagePanel;
    private JPanel savePanel;
    private JPanel templatesContainerPanel;
    @Text
    private JLabel groupTitle;
    @Text
    private JLabel generatorPackageTitle;
    @Text
    private JLabel generatorSavePathTitle;
    @Text
    private JLabel generatorTemplateTitle;
    private JPanel templatesPanel;
    // 选择模块名称
    private String moduleName;
    // 包选择
    private TextFieldWithBrowseButton packageBtn;
    // 保存路径选择
    private TextFieldWithBrowseButton saveBtn;
    // 模板处理工具类
    private TemplateUtil templateUtil;
    // 模块路径
    private String modulePath;

    public DatabaseGeneratorCoreUI() {

    }

    public DatabaseGeneratorCoreUI(String moduleName) {
        this.moduleName = moduleName;
        this.templateUtil = TemplateUtil.getInstance().loadConfig();
        init();
    }

    private void init() {
        LoadLanguage.getInstance().load(this);
        load();
        listener();
    }

    private void load() {
        loadParams();
        loadComponents();
        loadModulePath();
    }

    /**
     * 加载组件
     */
    private void loadComponents() {
        this.packageBtn = getBrowseButton(this.packagePanel);
        this.saveBtn = getBrowseButton(this.savePanel);
        // 反显默认保存路径
        this.saveBtn.setText(FileUtil.getProjectPath());
        loadCheckboxPanel();
    }

    /**
     * 加载模板文件复选列表
     */
    private void loadCheckboxPanel() {
        String groupName = (String) this.group.getSelectedItem();
        List groupFileList = this.templateUtil.getGroupFileList(groupName);
        // 删除子组件
        this.templatesContainerPanel.removeAll();
        List list = groupFileList.subList(1, groupFileList.size());
        this.templatesPanel = ComponentUtil.getCheckBoxListPanel(list);
        JScrollPane pane = new JScrollPane(this.templatesPanel);
        // 重绘
        this.templatesContainerPanel.revalidate();
        this.templatesContainerPanel.repaint();
        // 添加新组件
        this.templatesContainerPanel.setLayout(new BorderLayout());
        this.templatesContainerPanel.add(pane, BorderLayout.CENTER);
    }

    /**
     * 加载参数
     */
    private void loadParams() {
        List<String> groupList = this.templateUtil.getGroupList();
        ComponentUtil.addComboBoxItems(this.group, groupList);
    }

    /**
     * 加载浏览选择文本组件
     *
     * @param panel 面板
     * @return 浏览组件
     */
    private TextFieldWithBrowseButton getBrowseButton(JPanel panel) {
        panel.setLayout(new BorderLayout());
        TextFieldWithBrowseButton button = new TextFieldWithBrowseButton();
        // 不可编辑
        button.setEditable(false);
        panel.add(button, BorderLayout.CENTER);
        return button;
    }

    private void listener() {
        addGroupListener();
        addPackageListener();
        addSaveListener();
        allCheckListener();
    }

    /**
     * 模板组选择监听
     */
    private void addGroupListener() {
        this.group.addItemListener(e -> {
            String groupName = (String) this.group.getSelectedItem();
            if (StringUtil.isNotEmpty(groupName)) {
                loadCheckboxPanel();
            }
        });
    }

    /**
     * 包选择监听
     */
    private void addPackageListener() {
        this.packageBtn.addActionListener(e -> {
            PackageChooseUI ui = new PackageChooseUI(this.moduleName);
            DialogUtil dialog = new DialogUtil();
            int re = dialog.showDialog(Language.getInstance().getSelectPackage(), ui.getMainPanel(), OsUtil.getWidth() * 3 / 10, OsUtil.getHeight() * 4 / 10);
            if (re == 0) {
                this.packageBtn.setText(ui.getPackage());
                String savePath = ui.getPackageDirPath();
                if (StringUtil.isNotEmpty(savePath)) {
                    this.saveBtn.setText(savePath);
                }
            }
        });
    }

    /**
     * 保存浏览按钮选择监听
     */
    private void addSaveListener() {
        this.saveBtn.addActionListener(e -> {
            // 选择保存路径
            String path = FileUtil.getSingleDir();
            if (StringUtil.isNotEmpty(path)) {
                this.saveBtn.setText(path);
            }
        });
    }

    /**
     * 全选复选框选择监听
     */
    private void allCheckListener() {
        this.allCheck.addActionListener(e -> ComponentUtil.allCheck(this.templatesPanel, this.allCheck));
    }

    /**
     * 加载选择模块路径
     */
    private void loadModulePath() {
        String modulePath = ProjectUtil.getModulePath(this.moduleName);
        if (StringUtil.isNotEmpty(modulePath)) {
            this.saveBtn.setText(modulePath);
            this.modulePath = modulePath;
        }
    }

}
