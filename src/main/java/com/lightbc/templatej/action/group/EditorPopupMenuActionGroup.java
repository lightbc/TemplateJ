package com.lightbc.templatej.action.group;

import com.intellij.openapi.actionSystem.ActionGroup;
import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.fileEditor.FileDocumentManager;
import com.intellij.openapi.vfs.VirtualFile;
import com.lightbc.templatej.action.EditorPopupMenuAction;
import com.lightbc.templatej.constant.DefaultParamsConstant;
import com.lightbc.templatej.constant.TemplatePropConstant;
import com.lightbc.templatej.entity.Language;
import com.lightbc.templatej.util.StringUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

/**
 * 编辑器右键菜单
 */
public class EditorPopupMenuActionGroup extends ActionGroup implements TemplatePropConstant {
    private static AnAction[] ACTIONS = AnAction.EMPTY_ARRAY;

    public EditorPopupMenuActionGroup() {
        super(DefaultParamsConstant.DEFAULT_PLUGIN_NAME, true);
    }

    @NotNull
    @Override
    public AnAction[] getChildren(@Nullable AnActionEvent anActionEvent) {
        return ACTIONS;
    }

    /**
     * 获取编辑器右键主功能菜单
     *
     * @param editor 编辑器对象
     * @return 菜单项
     */
    public static AnAction[] getMainEditorMenuActions(Editor editor) {
        Language language = Language.getInstance();
        // 导入外部数源
        EditorPopupMenuAction addSource = new EditorPopupMenuAction(language.getAddSource(), editor, SOURCE_TYPE);
        // 排除全局配置代码
        EditorPopupMenuAction excludeGlobal = new EditorPopupMenuAction(language.getExcludeGlobal(), editor, EXCLUDE_GLOBAL_TYPE);
        // 自定义模板预览
        EditorPopupMenuAction customPreview = new EditorPopupMenuAction(language.getCustomPreview(), editor, CUSTOM_PREVIEW_TYPE);
        return new AnAction[]{addSource, excludeGlobal, customPreview};
    }

    /**
     * 获取自定义模板预览编辑器右键导出功能菜单
     *
     * @param editor 编辑器对象
     * @return 菜单项
     */
    public static AnAction[] getExportEditorMenuActions(Editor editor) {
        // 获取编辑器文档虚拟文件对象
        VirtualFile vf = FileDocumentManager.getInstance().getFile(editor.getDocument());
        // 文件名称（用于导出文件默认文件名称）
        String fileName = Objects.nonNull(vf) ? vf.getName() : StringUtil.getUUID();
        // 导出
        EditorPopupMenuAction export = new EditorPopupMenuAction(Language.getInstance().getExport(), editor, EXPORT_TYPE, fileName);
        return new AnAction[]{export};
    }

    /**
     * 更新编辑器显示的菜单项
     *
     * @param actions 编辑器用于显示的菜单功能项
     */
    public static void updateChildren(AnAction[] actions) {
        if (actions != null) {
            ACTIONS = actions;
        } else {
            ACTIONS = AnAction.EMPTY_ARRAY;
        }
    }
}
