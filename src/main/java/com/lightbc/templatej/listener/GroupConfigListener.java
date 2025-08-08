package com.lightbc.templatej.listener;

import com.lightbc.templatej.entity.Template;
import com.lightbc.templatej.enums.Message;
import com.lightbc.templatej.ui.SettingsUI;
import com.lightbc.templatej.ui.TemplateJUI;
import com.lightbc.templatej.utils.DialogUtil;
import com.lightbc.templatej.utils.TemplateUtil;
import lombok.extern.slf4j.Slf4j;

/**
 * 全局配置项配置事件监听
 */
@Slf4j
public class GroupConfigListener {
    // 配置界面UI
    private TemplateJUI templateJUI;
    private SettingsUI settingsUI;

    public GroupConfigListener(TemplateJUI templateJUI) {
        this.templateJUI = templateJUI;
        init();
    }

    private void init() {
        this.templateJUI.getConfigBtn().addActionListener(e -> openSettingsUI());
    }

    /**
     * 打开设置UI界面
     */
    private void openSettingsUI() {
        String groupName = this.templateJUI.getCommonUI().getGroupName();
        TemplateUtil templateUtil = this.templateJUI.getTemplateUtil();
        Template template = templateUtil.getTemplate(groupName);
        this.settingsUI = new SettingsUI(this.templateJUI, template);
        DialogUtil dialogUtil = new DialogUtil();
        int c = dialogUtil.settingsDialog(Message.SETTINGS.getTitle(), this.settingsUI.getMainPanel());
        // 点击OK按钮，保存信息
        if(c == 0){
            String author = this.settingsUI.getAuthor().getText();
            String version = this.settingsUI.getVersion().getText();
            template.setAuthor(author);
            template.setVersion(version);
            templateUtil.updateTemplate(groupName, template);
        }
    }

}
