package com.lightbc.templatej.ui;

import com.lightbc.templatej.annotation.Text;
import com.lightbc.templatej.entity.DriverType;
import com.lightbc.templatej.entity.Language;
import com.lightbc.templatej.reflection.LoadLanguage;
import com.lightbc.templatej.util.*;
import lombok.Data;

import javax.swing.*;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 添加外部驱动面板
 */
@Data
public class AddDriverUI {
    private JPanel mainPanel;
    // 驱动名称
    private JTextField driverName;
    // 驱动路径列表
    private JList driverList;
    // 添加外部驱动
    private JButton add;
    // 删除外部驱动
    private JButton remove;
    private JTabbedPane generalTip;
    // 驱动类列表
    private JComboBox clazz;
    @Text
    private JLabel driverNameTitle;
    @Text
    private JLabel clazzTitle;
    @Text
    private JLabel driverPathsTip;
    // 数据库类型
    private String dbType;
    // 端口
    private int port;
    // 驱动路径前缀
    private String prefix;
    // 驱动信息处理工具类
    private DriverUtil driverUtil;

    public AddDriverUI(String dbType, String prefix, int port) {
        this.dbType = dbType;
        this.prefix = prefix;
        this.port = port;
        this.driverUtil = DriverUtil.getInstance().loadConfig();
        init();
    }

    private void init() {
        LoadLanguage.getInstance().load(this);
        listener();
        loadDriverPackage();
        // 加载外部驱动路径列表
        this.driverUtil.loadExternalDriverPathList(this.dbType, this.driverList);
    }

    private void listener() {
        addDriverPackageListener();
        addRemoveDriverPackageListener();
    }

    /**
     * 添加外部驱动
     */
    private void addDriverPackageListener() {
        this.add.addActionListener(e -> {
            // 选择外部驱动JAR包
            String selectPath = FileUtil.getSingleJarFile();
            if (StringUtil.isNotEmpty(selectPath)) {
                File selectFile = new File(selectPath);
                if (!selectFile.exists() || !selectFile.isFile()) {
                    return;
                }
                // 不重复添加
                List<String> driverList = ComponentUtil.getJListItems(this.driverList);
                if (Objects.nonNull(driverList) && driverList.size() > 0) {
                    for (String driverPath : driverList) {
                        File existFile = new File(driverPath);
                        if (selectFile.getName().equals(existFile.getName())) {
                            return;
                        }
                    }
                }
                // 探测工具类探测导入驱动包类型
                String type = JdbcJarDetectorUtil.getJarType(selectPath);
                if (Objects.nonNull(this.dbType) && this.dbType.equals(type)) {
                    ComponentUtil.addListItem(this.driverList, selectPath);
                } else {
                    DialogUtil dialog = new DialogUtil();
                    dialog.showTimedOffDialog(Language.getInstance().getInfo(), Language.getInstance().getDriverMisMatch());
                }
            }
        });
    }

    /**
     * 删除内存缓存中的外部驱动包
     */
    private void addRemoveDriverPackageListener() {
        this.remove.addActionListener(e -> {
            int row = this.driverList.getSelectedIndex();
            if (row != -1) {
                if (this.driverList.getModel() instanceof DefaultListModel) {
                    DefaultListModel model = (DefaultListModel) this.driverList.getModel();
                    // 选中行数据
                    String el = (String) model.getElementAt(row);
                    // 删除列表数据，并更新列表
                    this.driverUtil.removeExternalDriver(this.dbType, el);
                    model.remove(row);
                    this.driverList.setModel(model);
                }
            }
        });
    }


    /**
     * 加载驱动类
     */
    private void loadDriverPackage() {
        if (StringUtil.isEmpty(this.dbType)) {
            return;
        }
        List<String> itemList = this.driverUtil.getDriverPackageList(this.dbType);
        ComponentUtil.addComboBoxItems(clazz, itemList);
    }

    /**
     * 刷新导入外部驱动配置信息
     */
    public void refreshExternalDriverConfig() {
        if (StringUtil.isEmpty(this.dbType)) {
            return;
        }
        List<DriverType> typeList = new ArrayList<>();
        if (this.driverList.getModel().getSize() > 0) {
            // 默认应用驱动（驱动列表首行）
            String defaultDriverPath = (String) this.driverList.getModel().getElementAt(0);
            // 使用选择的驱动
            String select = (String) this.driverList.getSelectedValue();
            if (StringUtil.isNotEmpty(select)) {
                defaultDriverPath = select;
            }
            String name = this.driverName.getText();
            if (StringUtil.isNotEmpty(name)) {
                boolean bool = this.driverUtil.containsExternalDriver(this.dbType, name);
                if (!bool) {
                    List<DriverType> externalList = this.driverUtil.getConfig().getExternalDriver();
                    if (Objects.nonNull(externalList)) {
                        typeList = externalList;
                    }
                    // 判断导入的外部驱动是否已存在，不存在则添加并更新配置信息
                    DriverType existType = this.driverUtil.getDriverType(this.dbType, name);
                    if (Objects.isNull(existType)) {
                        DriverType type = new DriverType();
                        type.setName(name);
                        type.setDefaultPackage((String) this.clazz.getSelectedItem());
                        type.setImportPath(defaultDriverPath);
                        type.setPort(this.port);
                        type.setPrefix(this.prefix);
                        type.setType(this.dbType);
                        typeList.add(type);
                    }
                }
            }
        }
        // 保存
        this.driverUtil.getConfig().setExternalDriver(typeList);
        this.driverUtil.refreshConfig();
        // 重新加载
        this.driverUtil.loadConfig();
    }

}
