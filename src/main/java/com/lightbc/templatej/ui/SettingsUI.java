package com.lightbc.templatej.ui;

import com.lightbc.templatej.entity.Template;
import com.lightbc.templatej.enums.Message;
import com.lightbc.templatej.interfaces.ConfigInterface;
import com.lightbc.templatej.utils.DialogUtil;
import com.lightbc.templatej.utils.FileUtil;
import com.lightbc.templatej.utils.RightKeyUtil;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import javax.swing.*;

/**
 * Description:设置UI界面
 * Package:com.lightbc.templatej.ui
 *
 * @author lightbc
 * @version 1.0
 */
@Data
@Slf4j
public class SettingsUI {
    private JTextField author;
    private JTextField version;
    private JButton apiSettings;
    private JButton globalSettings;
    private JPanel mainPanel;
    private JButton clearApiCache;

    private TemplateJUI templateJUI;
    private Template template;

    public SettingsUI(TemplateJUI templateJUI, Template template) {
        this.templateJUI = templateJUI;
        this.template = template;
        init();
    }

    /**
     * 初始化加载
     */
    private void init() {
        reverse();
        this.apiSettings.addActionListener(e -> apiDoc());
        this.globalSettings.addActionListener(e -> editConfig());
        this.clearApiCache.addActionListener(e -> clearApiCache());
    }

    /**
     * 反显信息
     */
    private void reverse() {
        if (this.template != null) {
            String author = this.template.getAuthor();
            String version = this.template.getVersion();
            if (StringUtils.isNotBlank(author)) {
                this.author.setText(author);
            }
            if (StringUtils.isNotBlank(version)) {
                this.version.setText(version);
            }
        }
    }

    /**
     * 编辑接口文档内容
     */
    private void apiDoc() {
        String groupName = this.templateJUI.getCommonUI().getGroupName();
        if (StringUtils.isNotBlank(groupName)) {
            Template template = this.templateJUI.getTemplateUtil().getTemplate(groupName);
            String content = template.getApiDoc();
            DialogUtil util = new DialogUtil();
            String title = Message.API_DCO.getTitle().concat(groupName);
            // API文档文件名（含默认拓展名）
            String fileName = groupName.concat(ConfigInterface.API_DOC_EXT);
            // 显示API文档配置对话框
            int c = util.showApiDialog(title, fileName, content);
            //ok按钮按下后进行的后续操作
            if (c == 0) {
                String editedContent = util.getEditor().getDocument().getText();
                if (StringUtils.isNotBlank(editedContent)) {
                    // 保存编辑后的内容
                    template.setApiDoc(editedContent);
                } else {
                    util.showTipsDialog(null, Message.API_DOC_EMPTY.getMsg(), Message.API_DOC_EMPTY.getTitle());
                }
            }
        }
        // 刷新UI显示
        this.templateJUI.refresh();
    }

    /**
     * 编辑全局配置文件配置信息
     */
    private void editConfig() {
        RightKeyUtil.disableEditorPopupMenu();
        String groupName = this.templateJUI.getCommonUI().getGroupName();
        if (StringUtils.isNotBlank(groupName)) {
            String title = Message.GLOBAL_CONFIG.getTitle().concat(groupName);

            // 全局配置文件名（含默认拓展名）
            String fileName = groupName.concat(ConfigInterface.SETTING_TYPE);
            Template template = this.templateJUI.getTemplateUtil().getTemplate(groupName);
            String content = template.getGlobalConfig();
            DialogUtil util = new DialogUtil();

            // 显示全局配置对话框
            int c = util.showConfigDialog(title, fileName, content);
            //ok按钮按下后进行的后续操作
            if (c == 0) {
                String editedContent = util.getEditor().getDocument().getText();
                if (StringUtils.isNotBlank(editedContent)) {
                    // 保存编辑后的内容
                    template.setGlobalConfig(editedContent);
                } else {
                    util.showTipsDialog(util.getEditor().getComponent(), Message.GLOBAL_CONFIG_EMPTY.getMsg(), Message.GLOBAL_CONFIG_EMPTY.getTitle());
                }
            }
        }
        // 刷新UI显示
        this.templateJUI.refresh();
    }

    /**
     * 清除Api接口文档预览时生成的缓存文件
     */
    private void clearApiCache() {
        String dirPath = FileUtil.getPdfCachePath();
        boolean b = FileUtil.deleteDirFile(dirPath);
        DialogUtil dialog = new DialogUtil();
        if (b) {
            dialog.showTipsDialog(null, Message.CLEAR_PDF_CACHE_FILES_SUCCESS.getMsg(), Message.CLEAR_PDF_CACHE_FILES_SUCCESS.getTitle());
        } else {
            dialog.showTipsDialog(null, Message.CLEAR_PDF_CACHE_FILES_FAIL.getMsg(), Message.CLEAR_PDF_CACHE_FILES_FAIL.getTitle());
        }
    }
}
