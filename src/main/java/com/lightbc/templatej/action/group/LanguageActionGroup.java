package com.lightbc.templatej.action.group;

import com.alibaba.fastjson.JSONObject;
import com.intellij.openapi.actionSystem.ActionGroup;
import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.lightbc.templatej.action.LanguageAction;
import com.lightbc.templatej.util.IconUtil;
import com.lightbc.templatej.util.LanguageUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.swing.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 语言功能菜单
 */
public class LanguageActionGroup extends ActionGroup {

    @NotNull
    @Override
    public AnAction[] getChildren(@Nullable AnActionEvent anActionEvent) {
        return getActions();
    }

    /**
     * 右键功能菜单列表项
     *
     * @return 语言选择列表
     */
    private AnAction[] getActions() {
        List<LanguageAction> list = new ArrayList<>();
        LanguageUtil util = LanguageUtil.getInstance().loadLanguage();
        JSONObject config = util.getConfig();
        if (Objects.isNull(config) || config.size() == 0) {
            return AnAction.EMPTY_ARRAY;
        }
        String display = util.getDisplayLanguage();
        JSONObject language = util.getLanguage();
        for (String key : language.keySet()) {
            // 语言
            String value = (String) language.get(key);
            Icon icon = null;
            // 处理默认显示语言
            if (value.equals(display)) {
                // 勾选
                icon = IconUtil.ICON_CHECK;
                // 显示语言
                util.showLanguage();
            }
            // 添加语言功能列表菜单
            LanguageAction action = new LanguageAction(key, value, icon);
            list.add(action);
        }
        return list.toArray(new AnAction[]{});
    }

}
