package com.lightbc.templatej.action;

import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.lightbc.templatej.entity.Language;
import com.lightbc.templatej.enums.EExtension;
import com.lightbc.templatej.util.DialogUtil;
import com.lightbc.templatej.util.FileUtil;
import com.lightbc.templatej.util.StringUtil;

/**
 * 模板导入功能菜单
 */
public class ImportAction extends AnAction {

    @Override
    public void actionPerformed(AnActionEvent e) {
        // TODO: insert action logic here
        importTemplate();
    }

    /**
     * 导入模板
     */
    private void importTemplate() {
        // 选择导入文件
        String filePath = FileUtil.getSingleFile(EExtension.CFG.getNoDotExt());
        if (StringUtil.isNotEmpty(filePath)) {
            // 导入模板
            boolean bool = FileUtil.importFor(filePath);
            DialogUtil util = new DialogUtil();
            String msg = Language.getInstance().getFail();
            if (bool) {
                msg = Language.getInstance().getSuccess();
            }
            util.showTimedOffDialog(Language.getInstance().getInfo(), msg);
        }
    }
}
