package com.lightbc.templatej.ui;

import com.intellij.openapi.ui.DialogBuilder;
import lombok.Data;

import javax.swing.*;

/**
 * 对话框Action面板
 */
@Data
public class DialogActionUI {
    private JPanel mainPanel;
    // 确认按钮
    private JButton ok;
    // 取消按钮
    private JButton cancel;

    /**
     * Action动作监听
     *
     * @param builder 对话框
     */
    public void addListener(DialogBuilder builder) {
        // 点击确认按钮，返回0
        this.ok.addActionListener(e -> {
            builder.getDialogWrapper().close(0);
            builder.getWindow().dispose();
        });
        // 点击取消按钮，返回1
        this.cancel.addActionListener(e -> {
            builder.getDialogWrapper().close(1);
            builder.getWindow().dispose();
        });
    }

}
