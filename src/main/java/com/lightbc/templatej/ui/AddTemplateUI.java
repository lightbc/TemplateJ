package com.lightbc.templatej.ui;

import com.lightbc.templatej.annotation.Text;
import com.lightbc.templatej.enums.EEngine;
import com.lightbc.templatej.reflection.LoadLanguage;
import com.lightbc.templatej.util.StringUtil;
import lombok.Data;

import javax.swing.*;

/**
 * 新增模板面板
 */
@Data
public class AddTemplateUI {
    private JPanel mainPanel;
    // 模板/模板组名称
    private JTextField name;
    private JPanel addPanel;
    // 驱动类型列表
    private JComboBox engineType;
    // 模板组（单选）
    @Text(alias = "groupTip")
    private JRadioButton groupRadio;
    // 模板文件（单选）
    @Text(alias = "groupFileTip")
    private JRadioButton groupFileRadio;
    @Text
    private JLabel addTitle;
    @Text
    private JLabel nameTitle;
    @Text
    private JLabel engineTypeTitle;

    private String templateType;

    public AddTemplateUI(String templateType) {
        this.templateType = templateType;
        init();
    }

    private void init() {
        LoadLanguage.getInstance().load(this);
        load();
        listener();
    }

    private void listener() {
        addRadioSelectListener();
    }

    private void load() {
        loadDefaultEngineType();
        loadButtonGroup();
    }

    /**
     * 设置默认选择驱动
     */
    private void loadDefaultEngineType() {
        if (StringUtil.isNotEmpty(this.templateType)) {
            this.engineType.setSelectedItem(EEngine.getEngine(this.templateType));
        }
    }

    /**
     * 加载单选组
     */
    private void loadButtonGroup() {
        ButtonGroup group = new ButtonGroup();
        group.add(this.groupRadio);
        group.add(this.groupFileRadio);
    }

    /**
     * 模板引擎与单选按钮联动监听
     */
    private void addRadioSelectListener() {
        this.groupFileRadio.addItemListener(e -> {
            // 单选模板文件，模板驱动列表禁止选择
            this.engineType.setEnabled(!this.groupFileRadio.isSelected());
            loadDefaultEngineType();
        });
    }
}
