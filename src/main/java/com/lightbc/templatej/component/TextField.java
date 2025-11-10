package com.lightbc.templatej.component;

import lombok.Getter;
import lombok.Setter;

import javax.swing.*;
import java.awt.*;

/**
 * 可带占位文本信息文本输入框组件
 */
public class TextField extends JTextField {
    // 占位文本
    @Getter
    @Setter
    private String placeholder;

    public TextField() {
    }

    public TextField(String placeholder) {
        this.placeholder = placeholder;
    }

    @Override
    protected void paintComponent(final Graphics pG) {
        super.paintComponent(pG);

        // 不显示占位文本
        if (this.placeholder == null || this.placeholder.length() == 0 || getText().length() > 0) {
            return;
        }

        // 绘制占位文本
        final Graphics2D g = (Graphics2D) pG;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(getDisabledTextColor());
        g.drawString(this.placeholder, getInsets().left, (int) (getHeight() * .6));
    }

}
