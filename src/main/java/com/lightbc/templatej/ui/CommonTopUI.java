package com.lightbc.templatej.ui;

import com.lightbc.templatej.annotation.Text;
import com.lightbc.templatej.reflection.LoadLanguage;
import lombok.Data;

import javax.swing.*;

/**
 * 模板联动选择面板
 */
@Data
public class CommonTopUI {
    private JPanel mainPanel;
    // 模板文件选择列表
    private JComboBox groupFile;
    // 模板组选择列表
    private JComboBox group;
    @Text
    private JLabel groupTitle;
    @Text
    private JLabel groupFileTitle;

    public CommonTopUI() {
        init();
    }

    private void init() {
        LoadLanguage.getInstance().load(this);
    }
}
