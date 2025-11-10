package com.lightbc.templatej.action;

import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.lightbc.templatej.entity.Language;
import com.lightbc.templatej.ui.HelpUI;
import com.lightbc.templatej.util.DialogUtil;
import com.lightbc.templatej.util.OsUtil;
import com.lightbc.templatej.util.PluginUtil;
import lombok.extern.slf4j.Slf4j;

/**
 * 帮助功能菜单
 */
@Slf4j
public class HelpAction extends AnAction {

    @Override
    public void actionPerformed(AnActionEvent e) {
        // TODO: insert action logic here
        show();
    }

    /**
     * 显示帮助文档
     */
    private void show() {
        HelpUI help = new HelpUI();
        DialogUtil dialog = new DialogUtil();
        String title = Language.getInstance().getHelp() + "(" + PluginUtil.PLUGIN_VERSION + ")";
        dialog.showCloseDialog(title, help.getMainPanel(), OsUtil.getWidth() * 7 / 10, OsUtil.getHeight() * 2 / 3);
    }

}
