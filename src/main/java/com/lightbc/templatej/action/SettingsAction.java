package com.lightbc.templatej.action;

import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.lightbc.templatej.entity.Config;
import com.lightbc.templatej.entity.Language;
import com.lightbc.templatej.ui.SettingsUI;
import com.lightbc.templatej.util.DialogUtil;
import com.lightbc.templatej.util.OsUtil;
import com.lightbc.templatej.util.TemplateUtil;

/**
 * 设置功能菜单
 */
public class SettingsAction extends AnAction {

    @Override
    public void actionPerformed(AnActionEvent e) {
        // TODO: insert action logic here
        open();
    }

    /**
     * 打开设置面板
     */
    private void open() {
        DialogUtil util = new DialogUtil();
        // 加载配置信息
        TemplateUtil templateUtil = TemplateUtil.getInstance().loadConfig();
        Config config = templateUtil.getConfig();
        // 作者
        String author = config.getAuthor();
        // 版本
        String version = config.getVersion();
        // 显示设置面板
        SettingsUI ui = new SettingsUI(author, version);
        int re = util.showDialog(Language.getInstance().getSettings(), ui.getMainPanel(), OsUtil.getWidth() / 2, -1);
        // 保存配置信息
        if (re == 0) {
            ui.refreshConfig(config);
            templateUtil.refreshConfig();
        }
    }
}
