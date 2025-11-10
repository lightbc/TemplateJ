package com.lightbc.templatej.ui;

import com.lightbc.templatej.annotation.Text;
import com.lightbc.templatej.constant.CacheFileTypeConstant;
import com.lightbc.templatej.entity.Config;
import com.lightbc.templatej.entity.Language;
import com.lightbc.templatej.reflection.LoadLanguage;
import com.lightbc.templatej.util.*;
import lombok.Data;

import javax.swing.*;

/**
 * 设置面板
 */
@Data
public class SettingsUI {
    // 主面板
    private JPanel mainPanel;
    // 作者
    private JTextField author;
    // 版本
    private JTextField version;
    // 清理
    @Text
    private JButton clean;
    @Text
    private JLabel authorTitle;
    @Text
    private JLabel versionTitle;
    @Text
    private JLabel cleanCacheTitle;
    @Text
    private JButton reset;
    @Text
    private JLabel resetTitle;
    // 反显作者
    private String sAuthor;
    // 反显版本
    private String sVersion;

    public SettingsUI(String sAuthor, String sVersion) {
        this.sAuthor = sAuthor;
        this.sVersion = sVersion;
        init();
    }

    private void init() {
        LoadLanguage.getInstance().load(this);
        loadDefaultParams();
        listener();
    }

    private void listener() {
        addCleanListener();
        addResetListener();
    }

    /**
     * 反显默认信息
     */
    private void loadDefaultParams() {
        this.author.setText(this.sAuthor);
        this.version.setText(this.sVersion);
    }

    /**
     * 清理按钮监听
     */
    private void addCleanListener() {
        this.clean.addActionListener(e -> {
            // 获取缓存路径
            String path = PluginUtil.getCacheDir();
            // 清理选择的缓存路径下所有文件及文件夹
            boolean bool = FileUtil.delFile(path);
            if (bool) {
                DialogUtil dialog = new DialogUtil();
                dialog.showTimedOffDialog(Language.getInstance().getClean(), Language.getInstance().getCleanSuccess());
            }
        });
    }

    /**
     * 重置插件监听
     */
    private void addResetListener() {
        this.reset.addActionListener(e -> {
            // 获取插件资源根路径
            String path = PluginUtil.getPluginPath() + FileUtil.getTypeDir(CacheFileTypeConstant.TYPE_ROOT);
            // 重置资源文件
            boolean bool = FileUtil.delFile(path);
            if (bool) {
                DialogUtil dialog = new DialogUtil();
                dialog.showTimedOffDialog(Language.getInstance().getReset(), Language.getInstance().getSuccess());
            }
        });
    }

    /**
     * 刷新配置文件
     *
     * @param config 配置信息
     */
    public void refreshConfig(Config config) {
        this.sAuthor = this.author.getText();
        this.sVersion = this.version.getText();
        if (StringUtil.isNotEmpty(this.sAuthor)) {
            config.setAuthor(this.sAuthor);
        }
        if (StringUtil.isNotEmpty(this.sVersion)) {
            config.setVersion(this.sVersion);
        }
    }
}
