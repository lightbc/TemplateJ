package com.lightbc.templatej.action;

import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.editor.Document;
import com.intellij.openapi.editor.Editor;
import com.lightbc.templatej.constant.TemplatePropConstant;
import com.lightbc.templatej.entity.Language;
import com.lightbc.templatej.enums.EExtension;
import com.lightbc.templatej.enums.EPopupMenuType;
import com.lightbc.templatej.util.*;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.util.Objects;

/**
 * 编辑器菜单功能项
 */
public class EditorPopupMenuAction extends AnAction implements TemplatePropConstant {
    // 文件名称
    private String fileName;
    // 菜单项功能类型
    private int type;
    // 编辑器对象
    private Editor editor;

    public EditorPopupMenuAction(String text, Editor editor, Integer type) {
        super(text);
        this.editor = editor;
        this.type = type;
    }

    public EditorPopupMenuAction(String text, Editor editor, Integer type, String fileName) {
        super(text);
        this.fileName = fileName;
        this.editor = editor;
        this.type = type;
    }

    @Override
    public void actionPerformed(@NotNull AnActionEvent anActionEvent) {
        switch (this.type) {
            case EXPORT_TYPE:
                export();
                break;
            case SOURCE_TYPE:
                addSource();
                break;
            default:
                addPropCode();
        }
    }

    /**
     * 添加数源
     */
    private void addSource() {
        // 选择JSON类型数源文件
        String sourcePath = FileUtil.getSingleFile(EExtension.JSON.getNoDotExt());
        if (StringUtil.isNotEmpty(sourcePath)) {
            // 加载并解析文件数据内容
            Object data = FileUtil.getDataSource(sourcePath);
            if (Objects.isNull(data)) {
                DialogUtil dialog = new DialogUtil();
                dialog.showTimedOffDialog(Language.getInstance().getInfo(), Language.getInstance().getParseFail());
                return;
            }
            addPropCode(sourcePath);
        }
    }

    /**
     * 导出
     */
    private void export() {
        // 选择文件导出保存位置
        String exportDir = FileUtil.getSingleDir();
        if (StringUtil.isNotEmpty(exportDir)) {
            // 组合完整文件导出路径，处理文件名称中的模板类型拓展名称
            String filePath = exportDir + File.separator + this.fileName.substring(0, this.fileName.lastIndexOf(StringUtil.getDot()));
            // 获取编辑器文本内容
            String content = this.editor.getDocument().getText();
            // 导出内容
            boolean bool = FileUtil.write(filePath, content);
            DialogUtil util = new DialogUtil();
            if (bool) {
                util.showTimedOffDialog(Language.getInstance().getInfo(), Language.getInstance().getSuccess());
            }
        }
    }

    /**
     * 添加插件属性代码
     */
    private void addPropCode() {
        addPropCode(null);
    }

    /**
     * 添加插件属性代码
     *
     * @param value 属性value值（列如：导入的数源文件路径）
     */
    private void addPropCode(String value) {
        if (this.editor == null) {
            return;
        }

        // 获取编辑器文档对象
        Document document = this.editor.getDocument();
        // 获取文档文本内容
        String txt = document.getText();
        // 获取属性值
        String code = EPopupMenuType.getCodeByType(this.type);
        // 获取清除自定义属性的文档内容
        String nTxt = TemplateCodeUtil.getInstance().cleanRepeatProp(txt, code);
        // 获取新的完整属性
        String nCode = code + (StringUtil.isNotEmpty(value) ? value : DEFAULT_BOOLEAN_VALUE) + StringUtil.lineSeparator();
        // 更新文档
        EditorUtil.updateDocument(document, nCode + nTxt);

    }

}
