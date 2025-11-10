package com.lightbc.templatej.factory;

import com.intellij.openapi.project.Project;
import com.intellij.openapi.wm.ToolWindow;
import com.intellij.openapi.wm.ToolWindowFactory;
import com.intellij.ui.content.Content;
import com.intellij.ui.content.ContentFactory;
import com.lightbc.templatej.ui.TemplateJDataBaseToolsUI;
import com.lightbc.templatej.util.*;
import org.jetbrains.annotations.NotNull;

import javax.swing.*;
import java.awt.*;

/**
 * IDEA右侧工具栏
 */
public class RightToolWindowFactory implements ToolWindowFactory {
    @Override
    public void createToolWindowContent(@NotNull Project project, @NotNull ToolWindow toolWindow) {
        ContentFactory factory = ContentFactory.SERVICE.getInstance();
        LanguageUtil.getInstance().loadLanguage().showLanguage();

        // 向IDEA右侧侧边栏添加插件数据库工具栏
        JPanel panel = new JPanel(new BorderLayout());
        TemplateJDataBaseToolsUI ui = new TemplateJDataBaseToolsUI();
        panel.add(ui.getMainPanel(), BorderLayout.CENTER);
        Content content = factory.createContent(panel, StringUtil.getEmpty(), false);

        toolWindow.getContentManager().addContent(content);
    }
}
