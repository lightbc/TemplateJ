package com.lightbc.templatej.action;

import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.lightbc.templatej.util.*;
import org.jetbrains.annotations.NotNull;

import javax.swing.*;

/**
 * 语言切换功能菜单
 */
public class LanguageAction extends AnAction {
    // 语言
    private String language;

    public LanguageAction(String txt, String language, Icon icon) {
        super(txt, null, icon);
        this.language = language;
    }

    @Override
    public void actionPerformed(@NotNull AnActionEvent anActionEvent) {
        loadLanguage();
    }

    /**
     * 加载选择的语言
     */
    private void loadLanguage() {
        // 加载选中的语言属性文件
        LanguageUtil.getInstance().setHasShow(false);
        LanguageUtil.getInstance().loadLanguage().refreshDisplay(this.language);
    }
}
