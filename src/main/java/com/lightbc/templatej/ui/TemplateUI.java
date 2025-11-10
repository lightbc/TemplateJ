package com.lightbc.templatej.ui;

import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.editor.Document;
import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.editor.event.*;
import com.intellij.openapi.ui.DialogBuilder;
import com.lightbc.templatej.action.group.EditorPopupMenuActionGroup;
import com.lightbc.templatej.annotation.TipText;
import com.lightbc.templatej.constant.*;
import com.lightbc.templatej.entity.*;
import com.lightbc.templatej.enums.EEngine;
import com.lightbc.templatej.reflection.LoadLanguage;
import com.lightbc.templatej.util.*;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;

import javax.swing.*;
import javax.swing.tree.TreeSelectionModel;
import java.awt.*;
import java.io.File;
import java.util.*;
import java.util.List;

/**
 * 模板编辑面板
 */
@Data
@Slf4j
public class TemplateUI implements EditorTypeConstant {
    private JPanel mainPanel;
    private JPanel editorPanel;
    // 新增模板/模板组
    @TipText
    private JButton add;
    // 复制模板/模板组
    @TipText
    private JButton copy;
    // 删除模板/模板组
    @TipText
    private JButton del;
    // 编辑Java type
    @TipText(alias = "typeMapperJava")
    private JButton javaType;
    // 编辑JDBC type
    @TipText(alias = "typeMapperJdbc")
    private JButton JdbcType;
    // 预览
    @TipText(alias = "preview")
    private JButton previewButton;
    private JSplitPane splitPane;
    // 模板选择联动面板
    private CommonTopUI selectArea;
    // API模板编辑
    @TipText(alias = "apiTip")
    private JButton api;
    // 修改模板/模板组名称
    @TipText(alias = "edit")
    private JButton editName;
    // 全局配置模板编辑
    @TipText
    private JButton global;
    // 确定
    private JButton ok;
    // 取消
    private JButton cancel;
    // 应用
    private JButton apply;
    // 重置
    @TipText
    private JButton reset;
    // 选择的模板组名称
    private String group;
    // 选择的模板文件名称
    private String templateFile;
    // 选择的模板文件下标
    private int templateFileIndex;
    // 对话框工具类
    private DialogUtil dialogUtil;
    // 模板信息处理工具类
    private TemplateUtil templateUtil;
    // 编辑器工具类
    private EditorUtil editorUtil;
    // 数据库信息处理工具类
    private DatabaseUtil databaseUtil;
    private DialogBuilder builder;
    // 当前模板文档长度
    private int currentDocLen;
    // 编辑模板文档长度
    private int editDocLen;
    private String defaultGroupName;

    public TemplateUI(DialogBuilder builder) {
        this.builder = builder;
        init();
    }

    private void init() {
        LoadLanguage.getInstance().load(this);
        this.defaultGroupName = Language.getInstance().getDefaultGroupFile();
        this.dialogUtil = new DialogUtil();
        this.databaseUtil = DatabaseUtil.getInstance().loadConfig();
        reloadParams();
        loadEditor();
        initSplitPane();
        listener();
    }

    private void listener() {
        addOkListener();
        addCancelListener();
        addGroupSelectListener();
        addGroupFileSelectListener();
        addPreviewListener();
        addAddListener();
        addEditListener();
        addCopyListener();
        addDelListener();
        addJavaTypeListener();
        addJdbcTypeListener();
        addApiListener();
        addGlobalListener();
        addResetListener();
    }

    private void initSplitPane() {
        this.splitPane.setDividerLocation(.8);
    }

    /**
     * 加载编辑器
     */
    private void loadEditor() {
        this.editorPanel.removeAll();
        if (Objects.isNull(this.editorUtil)) {
            this.editorUtil = new EditorUtil();
        }
        Editor editor = this.editorUtil.reloadEditor(this.templateFile, this.templateUtil.getTemplateTxt(this.group, this.templateFile), this.templateUtil.getTemplateType(this.group));
        this.editorPanel.setLayout(new BorderLayout());
        this.editorPanel.add(editor.getComponent(), BorderLayout.CENTER);
        this.editorPanel.revalidate();
        this.editorPanel.repaint();
        addApplyListener();
        addEditorListener();
        addDocListener();
    }

    /**
     * 模板组选择监听
     */
    private void addGroupSelectListener() {
        this.selectArea.getGroup().addItemListener(e -> {
            // 刷新选择信息
            refreshSelect();
            this.templateUtil.updateSelectGroup(this.group);
            // 加载模板文件列表
            List<String> fileList = this.templateUtil.getGroupFileList(this.group);
            ComponentUtil.addComboBoxItems(this.selectArea.getGroupFile(), fileList);
            // 设置默认选择模板文件
            String selectGroupFile = this.templateUtil.getConfig().getSelectTemplate();
            if (StringUtil.isEmpty(selectGroupFile)) {
                selectGroupFile = this.defaultGroupName;
            }
            this.selectArea.getGroupFile().setSelectedItem(selectGroupFile);
            // 设置Apply按钮不可操作
            if (this.templateFileIndex == 0) {
                this.editorUtil.updateDocument(EditorConstant.CONTENT);
                this.apply.setEnabled(false);
            }
        });
    }

    /**
     * 模板文件选择监听
     */
    private void addGroupFileSelectListener() {
        this.selectArea.getGroupFile().addItemListener(e -> {
            // 刷新信息
            refreshSelect();
            loadEditor();
            this.templateUtil.updateSelectGroupFile(this.group, this.templateFile);
            this.currentDocLen = this.editorUtil.getEditor().getDocument().getTextLength();
        });
    }

    /**
     * 预览监听
     */
    private void addPreviewListener() {
        this.previewButton.addActionListener(e -> {
            // 仅预览模板文件
            if (this.templateFileIndex == 0 && StringUtil.isNotEmpty(this.templateFile)) {
                this.dialogUtil.showTimedOffDialog(Language.getInstance().getInfo(), Language.getInstance().getSelectTemplate());
                return;
            }
            // 获取模板文件代码
            String templateContent = this.templateUtil.getTemplateTxt(this.group, this.templateFile);
            // 获取模板文件中的插件属性
            TemplateCodeUtil.getInstance().processProp(templateContent, false);
            TemplateCodeUtil tcu = TemplateCodeUtil.getInstance();

            // 自定模板预览
            String customKey = TemplatePropConstant.CUSTOM_PREVIEW_KEY;
            if (tcu.hasKey(customKey) && Boolean.parseBoolean(tcu.getValue(customKey))) {
                showCustomPreview(templateContent);
            } else {
                // 数据库模板预览
                DatabaseUtil util = DatabaseUtil.getInstance().loadConfig();
                List<DatabaseConnect> config = util.getConfig();
                if (config == null || config.size() == 0) {
                    this.dialogUtil.showTimedOffDialog(Language.getInstance().getInfo(), Language.getInstance().getDatabaseDisconnected());
                    return;
                }
                showDefaultPreview();
            }
        });
    }

    /**
     * 新增模板/模板组监听
     */
    private void addAddListener() {
        this.add.addActionListener(e -> {
            TemplateGroup tg = this.templateUtil.getGroup(this.group);
            // 获取当前模板组使用的模板引擎
            String tt = Objects.nonNull(tg) ? tg.getTemplateType() : null;
            AddTemplateUI ui = new AddTemplateUI(tt);
            int re = this.dialogUtil.showDialog(Language.getInstance().getAdd(), ui.getMainPanel());
            // 新增模板/模板组名称
            String name = ui.getName().getText();
            if (re == 0 && StringUtil.isNotEmpty(name)) {
                // 判断新增的模板/模板组是否已存在
                boolean gfr = ui.getGroupFileRadio().isSelected();
                boolean gr = ui.getGroupRadio().isSelected();

                // 新增模板
                if (gfr) {
                    if (existGroupFile(name)) {
                        return;
                    }
                    Template template = new Template();
                    template.setName(name);
                    // 新增
                    TemplateGroup group = this.templateUtil.getGroup(this.group);
                    List<Template> templateList = group.getTemplates();
                    if (templateList == null) {
                        templateList = new ArrayList<>();
                    }
                    templateList.add(template);
                    group.setTemplates(templateList);
                    // 默认选择的模板和模板组名称
                    this.templateUtil.getConfig().setSelectGroup(this.group);
                    this.templateUtil.getConfig().setSelectTemplate(name);
                } else if (gr) {
                    if (existGroup(name)) {
                        return;
                    }
                    TemplateGroup group = new TemplateGroup();
                    group.setGroupName(name);
                    group.setJavaType(this.templateUtil.getDefaultJavaType(this.group));
                    group.setJdbcType(this.templateUtil.getDefaultJdbcType(this.group));
                    String engine = (String) ui.getEngineType().getSelectedItem();
                    String templateType = EEngine.getType(engine);
                    group.setTemplateType(templateType);
                    // 添加模板组
                    this.templateUtil.getConfig().getGroups().add(group);
                    // 默认选择的模板和模板组名称
                    this.templateUtil.getConfig().setSelectGroup(name);
                    this.templateUtil.getConfig().setSelectTemplate(null);
                }

                refreshData();
            }
        });
    }

    /**
     * 修改模板/模板组名称
     */
    private void addEditListener() {
        this.editName.addActionListener(e -> {
            TemplateGroup group = this.templateUtil.getGroup(this.group);
            // 禁止编辑默认模板组名称
            if (this.group.equals(StringUtil.getTemplateGroupWithSuffix(group.getTemplateType())) && (this.templateFileIndex == 0)) {
                this.dialogUtil.showTimedOffDialog(Language.getInstance().getInfo(), Language.getInstance().getDelDefaultGroupForbid());
                return;
            }
            EditNameUI ui = new EditNameUI(this.templateFileIndex);
            int re = this.dialogUtil.showDialog(Language.getInstance().getEdit(), ui.getMainPanel(), OsUtil.getWidth() / 2);
            // 新的模板/模板组名称
            String name = ui.getName().getText();
            if (re == 0 && StringUtil.isNotEmpty(name)) {
                // 编辑模板名称
                if (this.templateFileIndex > 0) {
                    // 重复判断
                    if (existGroupFile(name)) {
                        return;
                    }
                    Template template = this.templateUtil.getTemplate(this.templateFile, group);
                    template.setName(name);
                    // 默认选择的模板和模板组名称
                    this.templateUtil.getConfig().setSelectGroup(this.group);
                    this.templateUtil.getConfig().setSelectTemplate(name);
                } else {
                    // 重复判断
                    if (existGroup(name)) {
                        return;
                    }
                    group.setGroupName(name);
                    // 默认选择的模板组名称
                    this.templateUtil.getConfig().setSelectGroup(name);
                }

                refreshData();
            }
        });
    }

    /**
     * 复制模板/模板组
     */
    private void addCopyListener() {
        this.copy.addActionListener(e -> {
            // 复制确认信息
            String confirmInfo = String.format(Language.getInstance().getCopyGroupConfirm(), this.group);
            if (this.templateFileIndex > 0) {
                confirmInfo = String.format(Language.getInstance().getCopyTemplateConfirm(), this.templateFile);
            }
            int re = this.dialogUtil.showDialog(Language.getInstance().getCopy(), confirmInfo);
            if (re == 0) {
                // 复制后缀
                String suffix = Language.getInstance().getDefaultCopySuffix();
                TemplateGroup group = this.templateUtil.getGroup(this.group);
                // 复制模板
                if (this.templateFileIndex > 0) {
                    Template template = this.templateUtil.getTemplate(this.templateFile, group);
                    // 添加后缀名称
                    String nName = FileUtil.copyName(template.getName(), suffix, StringUtil.getDot());
                    if (existGroupFile(nName)) {
                        return;
                    }
                    Template nt = new Template();
                    nt.setName(nName);
                    nt.setContent(template.getContent());
                    // 复制
                    this.templateUtil.getGroup(this.group).getTemplates().add(nt);
                    // 默认选择的模板和模板组名称
                    this.templateUtil.getConfig().setSelectGroup(this.group);
                    this.templateUtil.getConfig().setSelectTemplate(nName);
                } else {
                    // 添加后缀名称
                    String nName = this.group + suffix;
                    if (existGroup(nName)) {
                        return;
                    }
                    TemplateGroup nGroup = new TemplateGroup();
                    nGroup.setGroupName(nName);
                    nGroup.setTemplates(group.getTemplates());
                    nGroup.setJavaType(group.getJavaType());
                    nGroup.setJdbcType(group.getJdbcType());
                    nGroup.setApi(group.getApi());
                    nGroup.setGlobalConfig(group.getGlobalConfig());
                    nGroup.setTemplateType(group.getTemplateType());
                    // 复制模板组
                    this.templateUtil.getConfig().setSelectGroup(nName);
                    this.templateUtil.getConfig().getGroups().add(nGroup);
                }

                refreshData();
            }
        });
    }

    /**
     * 删除模板/模板组
     */
    private void addDelListener() {
        this.del.addActionListener(e -> {
            TemplateGroup group = this.templateUtil.getGroup(this.group);
            // 删除确认信息
            String confirmInfo = String.format(Language.getInstance().getDelGroupConfirm(), this.group);
            if (this.group.equals(StringUtil.getTemplateGroupWithSuffix(group.getTemplateType())) && (this.templateFileIndex == 0)) {
                // 禁止删除默认模板组
                this.dialogUtil.showTimedOffDialog(Language.getInstance().getInfo(), Language.getInstance().getDelDefaultGroupForbid());
                return;
            }
            if (this.templateFileIndex > 0) {
                confirmInfo = String.format(Language.getInstance().getDelTemplateConfirm(), this.templateFile);
            }
            int re = this.dialogUtil.showDialog(Language.getInstance().getDel(), confirmInfo);
            if (re == 0) {
                // 删除模板文件
                if (this.templateFileIndex > 0) {
                    // 删除
                    group.getTemplates().removeIf(item -> item.getName().equals(this.templateUtil.getTemplate(this.group, this.templateFile).getName()));
                    // 设置选择的模板文件
                    String groupFileName = (String) this.selectArea.getGroupFile().getItemAt(0);
                    this.templateUtil.getConfig().setSelectTemplate(groupFileName);
                } else {
                    this.templateUtil.getConfig().getGroups().removeIf(item -> item.getGroupName().equals(group.getGroupName()));
                    // 设置选择的模板组
                    String groupName = (String) this.selectArea.getGroup().getItemAt(0);
                    this.templateUtil.getConfig().setSelectGroup(groupName);
                }

                refreshData();
            }
        });
    }

    /**
     * 添加Java type 类型监听
     */
    private void addJavaTypeListener() {
        this.javaType.addActionListener(e -> matchType("JavaType", StringUtil.append("Java", Language.getInstance().getTypeMapper()), JAVA_TYPE));
    }

    /**
     * 添加JDBC type 类型监听
     */
    private void addJdbcTypeListener() {
        this.JdbcType.addActionListener(e -> matchType("JdbcType", StringUtil.append("JDBC", Language.getInstance().getTypeMapper()), JDBC_TYPE));
    }

    /**
     * 类型关联
     *
     * @param typeName 类型名称
     * @param title    标题
     * @param type     类型
     */
    private void matchType(String typeName, String title, int type) {
        // 表头
        Object[] tableHeader = new Object[]{"ColumnType", typeName};
        // 表数据
        Object[][] data = null;
        if (type == JAVA_TYPE) {
            data = this.templateUtil.getJavaType(this.group);
        } else if (type == JDBC_TYPE) {
            data = this.templateUtil.getJdbcType(this.group);
        }
        if (Objects.isNull(data)) {
            return;
        }
        MatchTypeUI ui = new MatchTypeUI(tableHeader, data);
        int re = this.dialogUtil.showFixedDialog(title, ui.getMainPanel());
        if (re == 0) {
            // 保存编辑结果
            TemplateGroup group = this.templateUtil.getGroup(this.group);
            Map<String, String> map = ui.getTypeMap();
            if (type == JAVA_TYPE) {
                group.setJavaType(map);
            } else {
                group.setJdbcType(map);
            }
            this.templateUtil.refreshConfig();
        }
    }

    /**
     * API模板代码编辑监听
     */
    private void addApiListener() {
        this.api.addActionListener(e -> {
            TemplateGroup group = this.templateUtil.getGroup(this.group);
            String content = group.getApi();
            addEditorListener("API", "Api.html", content, group, API);
        });
    }

    /**
     * 全局配置代码编辑监听
     */
    private void addGlobalListener() {
        this.global.addActionListener(e -> {
            TemplateGroup group = this.templateUtil.getGroup(this.group);
            String content = group.getGlobalConfig();
            addEditorListener(Language.getInstance().getGlobal(), "Global", content, group, GLOBAL);
        });
    }

    /**
     * 模板重置监听
     */
    private void addResetListener() {
        this.reset.addActionListener(e -> {
            // 重置插件模板
            boolean bool = reset();
            if (bool) {
                this.dialogUtil.showTimedOffDialog(Language.getInstance().getReset(), Language.getInstance().getSuccess());
                this.templateUtil = this.templateUtil.loadConfig();
                refreshData();
            }
        });
    }

    /**
     * 确认
     */
    private void addOkListener() {
        this.ok.addActionListener(e -> {
            saveDoc();
            close();
        });
    }

    /**
     * 取消
     */
    private void addCancelListener() {
        this.cancel.addActionListener(e -> close());
    }

    /**
     * 应用
     */
    private void addApplyListener() {
        this.apply.setEnabled(false);
        this.apply.addActionListener(e -> {
            if (templateFileIndex > 0) {
                saveDoc();
                // 按钮不可操作
                apply.setEnabled(false);
            }
        });
    }

    /**
     * 保存文档内容
     */
    private void saveDoc() {
        String content = this.editorUtil.getEditor().getDocument().getText();
        this.templateUtil.updateTemplate(this.group, this.templateFile, content);
    }

    /**
     * 关闭对话框
     */
    private void close() {
        this.builder.getWindow().dispose();
    }

    /**
     * 判断模板组是否存在（通过名称）
     *
     * @param name 新名称
     * @return 是否存在，true-存在，false-不存在
     */
    private boolean existGroup(String name) {
        // 重复添加判断
        if (this.templateUtil.existGroup(name)) {
            this.dialogUtil.showTimedOffDialog(Language.getInstance().getInfo(), Language.getInstance().getExistGroup());
            return true;
        }
        return false;
    }

    /**
     * 判断模板文件是否存在（通过名称）
     *
     * @param name 新名称
     * @return 是否存在，true-存在，false-不存在
     */
    private boolean existGroupFile(String name) {
        // 重复添加判断
        if (this.templateUtil.existGroupFile(this.group, name)) {
            this.dialogUtil.showTimedOffDialog(Language.getInstance().getInfo(), Language.getInstance().getExistTemplate());
            return true;
        }
        return false;
    }

    /**
     * 编辑器监听
     *
     * @param title    标题
     * @param fileName 模板文件名称
     * @param content  内容
     * @param group    模板组
     * @param type     类型
     */
    private void addEditorListener(String title, String fileName, String content, TemplateGroup group, int type) {
        // 菜单禁止
        this.editorUtil.showPopupMenu(false);
        String templateType = this.templateUtil.getTemplateType(this.group);
        Editor editor = new EditorUtil(fileName, content, templateType).getEditor();
        // 对话框关闭操作
        int re = this.dialogUtil.getBuilder(title, editor);
        if (re == 0) {
            // 获取编辑器文档内容，并更新配置文件
            String document = editor.getDocument().getText();
            if (type == GLOBAL) {
                group.setGlobalConfig(document);
            } else if (type == API) {
                group.setApi(document);
            }
            templateUtil.refreshConfig();
        }
    }

    /**
     * 编辑器监听
     */
    private void addEditorListener() {
        this.editorUtil.getEditor().addEditorMouseListener(new EditorMouseListener() {
            @Override
            public void mousePressed(@NotNull EditorMouseEvent event) {

            }

            @Override
            public void mouseClicked(@NotNull EditorMouseEvent event) {

            }

            @Override
            public void mouseReleased(@NotNull EditorMouseEvent event) {
                // 显示菜单
                editorUtil.showPopupMenu(event, true);
            }

            @Override
            public void mouseEntered(@NotNull EditorMouseEvent event) {

            }

            @Override
            public void mouseExited(@NotNull EditorMouseEvent event) {

            }
        });
    }

    /**
     * 编辑器文档对象监听
     */
    private void addDocListener() {
        Document document = this.editorUtil.getEditor().getDocument();
        document.addDocumentListener(new DocumentListener() {
            @Override
            public void documentChanged(@NotNull DocumentEvent event) {
                // 获取实时编辑文档长度
                editDocLen = document.getTextLength();
                if (templateFileIndex > 0) {
                    // 编辑文档长度不等于加载文档长度，启用应用按钮，否则禁用应用按钮
                    if (!(editDocLen == currentDocLen)) {
                        apply.setEnabled(true);
                    } else {
                        apply.setEnabled(false);
                    }
                }
            }
        });
    }

    /**
     * 显示默认预览
     */
    private void showDefaultPreview() {
        // 禁用菜单
        this.editorUtil.showPopupMenu(false);
        JTree tree = DatabaseTreeUtil.getInstance().getTreeWithTreeNode();
        // 设置单选
        TreeSelectionModel model = tree.getSelectionModel();
        model.setSelectionMode(TreeSelectionModel.SINGLE_TREE_SELECTION);
        // 展开第一个节点
        tree.expandRow(0);
        PreviewDataBaseUI ui = new PreviewDataBaseUI(this.group, this.templateFile, tree, this.templateUtil, this.databaseUtil);
        this.dialogUtil.showCloseDialog(Language.getInstance().getPreview(), ui.getMainPanel(), (OsUtil.getWidth() * 4) / 5, (OsUtil.getHeight() * 2) / 3);
    }

    /**
     * 自定义预览
     *
     * @param doc 文档内容
     */
    private void showCustomPreview(String doc) {
        // 全局配置信息
        String global = this.templateUtil.getGlobalDoc(this.group);
        // 模板引擎类型
        String templateType = this.templateUtil.getGroup(this.group).getTemplateType();
        GeneratorUtil generatorUtil = new GeneratorUtil(templateType);
        // 数据模型
        Object data = generatorUtil.getPreviewDataModel(this.templateUtil.getGroup(this.group));
        // 生成的模板内容
        String nDoc = generatorUtil.generateForPreview(this.templateFile, doc, global, data);
        // 模板文件名称（含引擎类型拓展）
        String name = this.templateUtil.getTemplateFileNameWithExt(this.group, this.templateFile);
        EditorUtil eu = new EditorUtil(name, nDoc, this.templateUtil.getTemplateType(this.group), true);
        // 启用导出菜单
        AnAction[] export = EditorPopupMenuActionGroup.getExportEditorMenuActions(eu.getEditor());
        EditorPopupMenuActionGroup.updateChildren(export);
        JComponent component = eu.getEditor().getComponent();
        this.dialogUtil.showCloseDialog(Language.getInstance().getPreview(), component, (OsUtil.getWidth() * 4) / 5, (OsUtil.getHeight() * 2) / 3);
    }

    /**
     * 刷新
     */
    private void refreshData() {
        this.templateUtil.refreshConfig();
        reloadParams();
        loadEditor();
    }

    /**
     * 刷新选择信息
     */
    private void refreshSelect() {
        this.group = String.valueOf(this.selectArea.getGroup().getSelectedItem());
        this.templateFile = String.valueOf(this.selectArea.getGroupFile().getSelectedItem());
        this.templateFileIndex = this.selectArea.getGroupFile().getSelectedIndex();

    }

    /**
     * 重新加载参数
     */
    private void reloadParams() {
        this.templateUtil = TemplateUtil.getInstance().loadConfig();
        Config config = this.templateUtil.getConfig();
        String selectGroup = config.getSelectGroup();
        // 加载模板组列表
        JComboBox groupComboBox = this.selectArea.getGroup();
        List<String> groupList = this.templateUtil.getGroupList();
        // 设置默认选中模板组
        if (StringUtil.isEmpty(selectGroup) && groupList.size() > 0) {
            selectGroup = groupList.get(0);
        }
        ComponentUtil.addComboBoxItems(groupComboBox, selectGroup, groupList);
        // 加载模板文件列表
        JComboBox groupFileComboBox = this.selectArea.getGroupFile();
        List<String> groupFileList = this.templateUtil.getGroupFileList(selectGroup);
        // 设置默认选择模板
        String selectTemplate = this.templateUtil.getConfig().getSelectTemplate();
        if (StringUtil.isEmpty(selectTemplate)) {
            selectTemplate = this.defaultGroupName;
            this.templateFileIndex = 0;

        }
        ComponentUtil.addComboBoxItems(groupFileComboBox, selectTemplate, groupFileList);
        this.group = selectGroup;
        this.templateFile = selectTemplate;
        this.templateFileIndex = this.selectArea.getGroupFile().getSelectedIndex();
    }

    /**
     * @return 重置结果，true-成功，false-失败
     */
    public static boolean reset() {
        try {
            String defaultGroupPath = PluginUtil.getPluginPath() + FileUtil.getTypeDir(CacheFileTypeConstant.TYPE_DEFAULT_TEMPLATE);
            FileUtil.doDelFile(new File(defaultGroupPath));
            String configPath = PluginUtil.getTemplateConfigPath();
            TemplateUtil.loadDefaultConfig(configPath);
            return true;
        } catch (Exception e) {
            log.error("Class:{},Reset template error:{}", TemplateUtil.class, e.getMessage());
        }
        return false;
    }

}
