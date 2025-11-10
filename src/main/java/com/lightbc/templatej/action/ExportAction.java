package com.lightbc.templatej.action;

import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.lightbc.templatej.entity.Language;
import com.lightbc.templatej.util.DialogUtil;
import com.lightbc.templatej.util.FileUtil;
import com.lightbc.templatej.util.StringUtil;

/**
 * 模板导出菜单功能
 */
public class ExportAction extends AnAction {

    @Override
    public void actionPerformed(AnActionEvent e) {
        // TODO: insert action logic here
        exportTemplate();
    }

    /**
     * 导出模板
     */
    private void exportTemplate() {
        // 选择导出位置
        String dir = FileUtil.getSingleDir();
        if (StringUtil.isNotEmpty(dir)) {
            // 导出模板
            boolean bool = FileUtil.exportTo(dir);
            DialogUtil util = new DialogUtil();
            String msg = Language.getInstance().getFail();
            if (bool) {
                msg = Language.getInstance().getSuccess();
            }
            util.showTimedOffDialog(Language.getInstance().getInfo(), msg);
        }
    }
}
