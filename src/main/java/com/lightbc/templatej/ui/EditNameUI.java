package com.lightbc.templatej.ui;

import com.lightbc.templatej.annotation.Text;
import com.lightbc.templatej.component.TextField;
import com.lightbc.templatej.entity.Language;
import com.lightbc.templatej.reflection.LoadLanguage;
import lombok.Data;

import javax.swing.*;
import java.awt.*;

/**
 * 模板/模板组重命名面板
 */
@Data
public class EditNameUI {
    private JPanel mainPanel;
    private JPanel fieldPanel;
    @Text
    private JLabel editNameTitle;
    // 新名称
    private TextField name;
    // 模板文件选择列表选择项下标
    private int groupFileIndex;

    public EditNameUI() {
    }

    public EditNameUI(int groupFileIndex) {
        this.groupFileIndex = groupFileIndex;
        init();
    }

    private void init() {
        LoadLanguage.getInstance().load(this);
        initComponents();
    }

    /**
     * 初始化组件
     */
    private void initComponents() {
        String placeholder = Language.getInstance().getInputGroupName();
        if (this.groupFileIndex > 0) {
            placeholder = Language.getInstance().getInputTemplateName();
        }
        // 占位文本
        this.name = new TextField(placeholder);
        this.fieldPanel.setLayout(new BorderLayout());
        this.fieldPanel.add(this.name, BorderLayout.CENTER);
    }

}
