package com.lightbc.templatej.action;

import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.ui.DialogBuilder;
import com.lightbc.templatej.entity.Language;
import com.lightbc.templatej.ui.TemplateUI;
import com.lightbc.templatej.util.OsUtil;

import java.awt.*;

/**
 * 模板编辑功能菜单
 */
public class TemplateAction extends AnAction {

    @Override
    public void actionPerformed(AnActionEvent e) {
        // TODO: insert action logic here
        open();
    }

    /**
     * 打开模板编辑面板
     */
    private void open() {
        DialogBuilder builder = new DialogBuilder();
        builder.setTitle(Language.getInstance().getTemplate());
        // 不显示默认按钮
        builder.removeAllActions();
        TemplateUI ui = new TemplateUI(builder);
        builder.setCenterPanel(ui.getMainPanel());
        builder.getCenterPanel().setPreferredSize(new Dimension(OsUtil.getWidth() * 2 / 3, OsUtil.getHeight() * 2 / 3));
        // 显示对话框
        builder.show();
    }
}
