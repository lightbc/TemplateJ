package com.lightbc.templatej.util;

import com.intellij.codeInsight.actions.FileInEditorProcessor;
import com.intellij.codeInsight.actions.LastRunReformatCodeOptionsProvider;
import com.intellij.codeInsight.actions.ReformatCodeRunOptions;
import com.intellij.codeInsight.actions.TextRangeType;
import com.intellij.ide.util.PropertiesComponent;
import com.intellij.openapi.command.WriteCommandAction;
import com.intellij.openapi.editor.Document;
import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.editor.EditorFactory;
import com.intellij.openapi.editor.EditorSettings;
import com.intellij.openapi.editor.event.EditorMouseEvent;
import com.intellij.openapi.fileTypes.FileType;
import com.intellij.openapi.fileTypes.FileTypeManager;
import com.intellij.openapi.project.Project;
import com.intellij.psi.PsiDocumentManager;
import com.intellij.psi.PsiFile;
import com.lightbc.templatej.action.group.EditorPopupMenuActionGroup;
import com.lightbc.templatej.constant.EditorConstant;
import com.lightbc.templatej.constant.TemplateEngineConstant;
import com.lightbc.templatej.enums.EExtension;
import lombok.Data;

import java.awt.event.MouseEvent;
import java.util.Objects;

/**
 * 编辑器工具类
 */
@Data
public class EditorUtil {
    // 编辑器
    private Editor editor;
    //文档名称
    private String fileName;
    // 文档内容
    private String content;
    // 模板类型
    private String templateType;
    // 编辑器是否只读，true-只读，false-可编辑
    private boolean readOnly;
    private final Project project = ProjectUtil.getProject();
    private final EditorFactory factory = EditorFactory.getInstance();


    public EditorUtil() {

    }

    public EditorUtil(String fileName, String content, String templateType) {
        this(fileName, content, templateType, false);
    }

    public EditorUtil(String fileName, String content, String templateType, boolean readOnly) {
        this.fileName = getFileName(fileName);
        this.content = getContent(content);
        this.readOnly = readOnly;
        this.templateType = StringUtil.isNotEmpty(templateType) ? templateType : TemplateEngineConstant.FREEMARKER_ENGINE;
        reloadEditor(this.fileName, this.content, this.templateType);
    }


    /**
     * 加载编辑器对象
     *
     * @param fileName     文件名称
     * @param content      文本内容
     * @param templateType 模板引擎类型
     * @return 编辑器对象
     */
    public Editor reloadEditor(String fileName, String content, String templateType) {
        releaseEditor();
        Document document = this.factory.createDocument(getContent(content));
        this.editor = this.factory.createEditor(document, this.project, getFileType(getFileName(fileName), templateType), this.readOnly);
        initSettings();
        return this.editor;
    }

    /**
     * 获取文件类型
     *
     * @param fileName     文件名称
     * @param templateType 模板类型
     * @return 文件类型
     */
    private FileType getFileType(String fileName, String templateType) {
        String ext = StringUtil.isNotEmpty(templateType) ? templateType : TemplateEngineConstant.FREEMARKER_ENGINE;
        if (StringUtil.isNotEmpty(fileName)) {
            int index = fileName.lastIndexOf(StringUtil.getDot());
            if (index != -1) {
                ext = fileName.substring(index + 1);
            }
        }
        return FileTypeManager.getInstance().getFileTypeByExtension(ext);
    }

    /**
     * 获取模板名称（名称为空返回默认名称）
     *
     * @param fileName 模板名称
     * @return 模板名称
     */
    private String getFileName(String fileName) {
        return StringUtil.isNotEmpty(fileName) ? fileName : EditorConstant.FILE_NAME + EExtension.FT.getExt();
    }

    /**
     * 获取模板内容（内容为空返回默认内容）
     *
     * @param content 模板内容
     * @return 模板内容
     */
    private String getContent(String content) {
        String nc = Objects.nonNull(content) ? content : EditorConstant.CONTENT;
        return processDoc(nc);
    }


    /**
     * 初始化编辑设置
     */
    private void initSettings() {
        EditorSettings settings = this.editor.getSettings();
        //关闭虚拟空间
        settings.setVirtualSpace(false);
        //关闭断点标记
        settings.setLineMarkerAreaShown(false);
        //关闭缩进指示
        settings.setIndentGuidesShown(false);
        //开启行号显示
        settings.setLineNumbersShown(true);
        //开启代码折叠
        settings.setFoldingOutlineShown(true);
        //关闭光标显示
        settings.setCaretRowShown(false);
    }

    /**
     * 更新文档
     *
     * @param replaceDoc 替换内容
     */
    public void updateDocument(String replaceDoc) {
        Document document = Objects.nonNull(this.editor) ? this.editor.getDocument() : null;
        updateDocument(document, replaceDoc);
    }

    /**
     * 更新文档
     *
     * @param document   文档对象
     * @param replaceDoc 替换内容
     */
    public static void updateDocument(Document document, String replaceDoc) {
        WriteCommandAction.runWriteCommandAction(ProjectUtil.getProject(), () -> {
            if (document != null) {
                // 清空文档，并插入替换文档
                document.setText(EditorConstant.CONTENT);
                document.insertString(0, processDoc(replaceDoc));
            }
        });
    }

    /**
     * 文本处理
     *
     * @param txt 文本
     * @return 处理后文本
     */
    public static String processDoc(String txt) {
        return txt.replaceAll(StringUtil.enterSeparator(), StringUtil.getEmpty());
    }

    /**
     * 释放编辑器
     */
    public void releaseEditor() {
        if (this.editor != null) {
            Editor[] editors = this.factory.getAllEditors();
            for (Editor ed : editors) {
                if (Objects.equals(this.editor, ed)) {
                    this.factory.releaseEditor(ed);
                }
            }
        }
    }

    /**
     * 显示编辑器右键菜单
     *
     * @param event 编辑器鼠标事件
     * @param b     是否显示菜单，true-显示，false-不显示
     */
    public void showPopupMenu(EditorMouseEvent event, boolean b) {
        // 右键事件
        if (event.getMouseEvent().getButton() == MouseEvent.BUTTON3) {
            showPopupMenu(b);
        }
    }

    /**
     * 显示编辑器右键菜单
     *
     * @param b 是否显示菜单，true-显示，false-不显示
     */
    public void showPopupMenu(boolean b) {
        if (b) {
            EditorPopupMenuActionGroup.updateChildren(EditorPopupMenuActionGroup.getMainEditorMenuActions(this.editor));
        } else {
            EditorPopupMenuActionGroup.updateChildren(null);
        }
    }

    /**
     * 格式化代码
     */
    public void formatCode() {
        if (Objects.nonNull(this.editor)) {
            PsiFile pf = PsiDocumentManager.getInstance(ProjectUtil.getProject()).getPsiFile(this.editor.getDocument());
            if (Objects.nonNull(pf)) {
                LastRunReformatCodeOptionsProvider provider = new LastRunReformatCodeOptionsProvider(PropertiesComponent.getInstance());
                ReformatCodeRunOptions options = provider.getLastRunOptions(pf);
                TextRangeType scope = TextRangeType.WHOLE_FILE;
                options.setProcessingScope(scope);
                FileInEditorProcessor processor = new FileInEditorProcessor(pf, this.editor, options);
                processor.processCode();
            }
        }
    }
}
