package com.lightbc.templatej.ui;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.intellij.openapi.editor.Editor;
import com.lightbc.templatej.annotation.Text;
import com.lightbc.templatej.component.TextField;
import com.lightbc.templatej.constant.EditorConstant;
import com.lightbc.templatej.entity.Language;
import com.lightbc.templatej.entity.Table;
import com.lightbc.templatej.enums.EExtension;
import com.lightbc.templatej.reflection.LoadLanguage;
import com.lightbc.templatej.util.*;
import lombok.Data;

import javax.swing.*;
import javax.swing.tree.DefaultMutableTreeNode;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Objects;

/**
 * 数据库预览面板
 */
@Data
public class PreviewDataBaseUI {
    private JPanel mainPanel;
    private JPanel editorPanel;
    private JPanel searchPanel;
    private JSplitPane splitPane;
    private JPanel treePanel;
    // 查询输入框
    @Text(alias = "searchPlaceholderTip")
    private TextField search;
    // API文档效果预览按钮
    private JButton api;
    // 模板组
    private String group;
    // 模板名称
    private String templateFile;
    // 全局配置模板代码
    private String global;
    // 模板文件代码
    private String documentContent;
    // API模板代码
    private String apiDoc;
    // 树形数据库
    private JTree databaseTree;
    // 模板信息处理工具类
    private TemplateUtil templateUtil;
    // 数据库信息处理工具类
    private DatabaseUtil databaseUtil;
    // 编辑器工具类
    private EditorUtil editorUtil;
    // 生成器工具类
    private GeneratorUtil generatorUtil;
    // 对话框工具类
    private DialogUtil dialogUtil;
    // 数据表信息对象
    private Table table;

    public PreviewDataBaseUI(String group, String templateFile, JTree databaseTree, TemplateUtil templateUtil, DatabaseUtil databaseUtil) {
        this.group = group;
        this.templateFile = templateFile;
        this.databaseTree = databaseTree;
        this.templateUtil = templateUtil;
        this.databaseUtil = databaseUtil;
        this.dialogUtil = new DialogUtil();
        this.global = this.templateUtil.getGlobalDoc(this.group);
        this.generatorUtil = new GeneratorUtil(this.templateUtil.getGroup(this.group).getTemplateType());
        this.documentContent = this.templateUtil.getTemplateTxt(this.group, this.templateFile);
        this.apiDoc = this.templateUtil.getApiDoc(this.group);
        this.editorUtil = new EditorUtil(EditorConstant.FILE_NAME, EditorConstant.CONTENT, this.templateUtil.getTemplateType(this.group), true);
        init();
    }

    private void init() {
        LoadLanguage.getInstance().load(this);
        loadComponents();
        loadEditor(this.editorUtil.getEditor());
        listener();
    }

    private void listener() {
        addSearchTreeNodeListener();
        addApiPreviewListener();
        addSelectTableListener();
        addTreePopupMenuListener();
    }

    /**
     * 加载组件
     */
    private void loadComponents() {
        JScrollPane pane = new JScrollPane(this.databaseTree);
        this.treePanel.setLayout(new BorderLayout());
        this.treePanel.add(pane, BorderLayout.CENTER);
    }

    /**
     * 加载编辑器UI
     *
     * @param editor 编辑器对象
     */
    private void loadEditor(Editor editor) {
        this.editorPanel.removeAll();
        this.editorPanel.setLayout(new BorderLayout());
        this.editorPanel.add(editor.getComponent(), BorderLayout.CENTER);
        this.editorPanel.revalidate();
        this.editorPanel.repaint();
    }

    /**
     * 查询数据库树形结构，匹配首次匹配节点
     */
    private void addSearchTreeNodeListener() {
        this.search.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    DatabaseTreeUtil util = DatabaseTreeUtil.getInstance();
                    String wd = search.getText();
                    util.searchTreeNode(databaseTree, wd);
                }
            }
        });
    }

    /**
     * API文档预览监听
     */
    private void addApiPreviewListener() {
        this.api.addActionListener(e -> {
            if (Objects.isNull(this.table)) {
                this.dialogUtil.showTimedOffDialog(Language.getInstance().getWarn(), Language.getInstance().getSelectTable());
                return;
            }
            // api html 文件名称
            String apiHtmlName = this.group + EExtension.HTML.getExt();
            // api pdf 文件名称
            String apiPdfName = this.group + EExtension.PDF.getExt();
            // 缓存目录
            String cacheDir = PluginUtil.getCacheDir();
            // api预览文件缓存路径
            String cacheFilePath = cacheDir + apiPdfName;
            // 模板引擎类型
            String templateType = this.templateUtil.getGroup(this.group).getTemplateType();
            // 生成
            GeneratorUtil util = new GeneratorUtil(templateType);
            String apiHtmlContent = util.generateForPreview(apiHtmlName, this.apiDoc, this.global, getPreviewDataModel());
            // HTML转换成PDF
            boolean bool = PdfUtil.htmlToPdf(cacheFilePath, apiHtmlContent);
            if (!bool) {
                this.dialogUtil.showTimedOffDialog(Language.getInstance().getWarn(), Language.getInstance().getConvertTemplateFail());
                return;
            }
            // 预览
            boolean open = OsUtil.showLocalFile(cacheFilePath);
            if (!open) {
                this.dialogUtil.showTimedOffDialog(Language.getInstance().getWarn(), Language.getInstance().getPreviewFail());
            }
        });
    }

    /**
     * 预览首次查询匹配数据表内容
     */
    private void addSelectTableListener() {
        this.databaseTree.addTreeSelectionListener(e -> {
            // 判断节点级别（是否数据表节点）
            DefaultMutableTreeNode node = (DefaultMutableTreeNode) e.getPath().getLastPathComponent();
            if (node.getLevel() != 3) {
                this.table = null;
                this.editorUtil.updateDocument(EditorConstant.CONTENT);
                return;
            }
            // 获取选中的数据表数据
            DefaultMutableTreeNode table = (DefaultMutableTreeNode) this.databaseTree.getSelectionPath().getLastPathComponent();
            this.table = this.databaseUtil.getTable(table);
            // 获取生成器解析返回的模板信息
            String content = this.generatorUtil.generateForPreview(this.templateFile, documentContent, this.global, getPreviewDataModel());
            // 格式化生成内容，并展示内容
            Editor editor = this.editorUtil.reloadEditor(this.templateFile, content, this.templateUtil.getTemplateType(this.group));
            this.editorUtil.formatCode();
            loadEditor(editor);
        });
    }

    /**
     * 预览树形结构右键属性菜单监听
     */
    private void addTreePopupMenuListener() {
        this.databaseTree.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (SwingUtilities.isRightMouseButton(e)) {
                    DefaultMutableTreeNode node = (DefaultMutableTreeNode) databaseTree.getSelectionPath().getLastPathComponent();
                    if (node.getLevel() == 3) {
                        JPopupMenu menu = new JPopupMenu();
                        JMenuItem test = new JMenuItem(Language.getInstance().getViewData());
                        menu.add(test);
                        menu.show(databaseTree, e.getX(), e.getY());
                        // 查看数据模型事件监听
                        test.addActionListener(event -> {
                            String content = JSON.toJSONString(getPreviewDataModel(), SerializerFeature.PrettyFormat);
                            EditorUtil util = new EditorUtil(group + EExtension.JSON.getExt(), content, templateUtil.getTemplateType(group), true);
                            util.formatCode();
                            dialogUtil.showCloseDialog(Language.getInstance().getView(), util.getEditor().getComponent(), OsUtil.getWidth() * 2 / 3, OsUtil.getHeight() / 2);
                        });
                    }
                }
            }
        });
    }

    private Object getPreviewDataModel() {
        return this.generatorUtil.getPreviewDataModel(this.templateUtil.getGroup(this.group), this.table);
    }
}
