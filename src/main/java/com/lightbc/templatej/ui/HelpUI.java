package com.lightbc.templatej.ui;

import com.lightbc.templatej.constant.CacheFileTypeConstant;
import com.lightbc.templatej.util.FileUtil;
import com.lightbc.templatej.util.HtmlUtil;
import com.lightbc.templatej.util.LanguageUtil;
import com.lightbc.templatej.util.PluginUtil;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import javax.swing.*;
import java.io.File;
import java.io.IOException;
import java.net.URL;

@Data
@Slf4j
public class HelpUI {
    // 帮助文档名称
    private String fileName = "%s.html";
    private JEditorPane editorPane;
    private JPanel mainPanel;

    public HelpUI() {
        init();
    }

    private void init() {
        this.fileName = String.format(this.fileName, loadDisplayLanguage());
        PluginUtil.cache(this.fileName, CacheFileTypeConstant.TYPE_PAGE);
        show();
        listener();
    }

    /**
     * 加载显示语言
     *
     * @return 显示语言
     */
    private String loadDisplayLanguage() {
        LanguageUtil util = LanguageUtil.getInstance().loadLanguage();
        return util.getDisplayLanguage();
    }

    private void listener() {
        HtmlUtil.getInstance().addHyperlinkListener(this.editorPane);
    }

    /**
     * 显示文档
     */
    private void show() {
        String cachePath = PluginUtil.getPluginPath() + FileUtil.getTypeDir(CacheFileTypeConstant.TYPE_PAGE) + this.fileName;
        try {
            HtmlUtil.getInstance().cacheExtractImages(cachePath);
            URL url = new File(cachePath).toURI().toURL();
            this.editorPane.setPage(url);
        } catch (IOException e) {
            log.error("Class:{},Read page error:{}", HelpUI.class.getName(), e.getMessage());
        }
    }


}
