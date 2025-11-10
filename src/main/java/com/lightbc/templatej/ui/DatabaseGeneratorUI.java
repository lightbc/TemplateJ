package com.lightbc.templatej.ui;

import com.lightbc.templatej.annotation.Text;
import com.lightbc.templatej.entity.Generator;
import com.lightbc.templatej.entity.Table;
import com.lightbc.templatej.enums.EExtension;
import com.lightbc.templatej.reflection.LoadLanguage;
import com.lightbc.templatej.util.*;
import lombok.Data;

import javax.swing.*;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.TreePath;
import java.awt.*;
import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 模板生成器主面板
 */
@Data
public class DatabaseGeneratorUI {
    private JPanel mainPanel;
    // 模块选择列表
    private JComboBox module;
    // 生成器核心面板
    private DatabaseGeneratorCoreUI coreComponent;
    private JPanel corePanel;
    private JTabbedPane template;
    @Text
    private JLabel generatorModuleTitle;
    // 选择的模块名称
    private String selectModuleName;
    // 选择的数据库表节点路径
    private TreePath[] paths;
    // 多模块个性化配置面板记录
    private Map<String, DatabaseGeneratorCoreUI> panelMap;
    // 数据库信息处理工具类
    private DatabaseUtil databaseUtil;
    // 模板信息处理工具类
    private TemplateUtil templateUtil;
    // 项目路径
    private String projectDir = FileUtil.getProjectPath();

    public DatabaseGeneratorUI() {
    }

    public DatabaseGeneratorUI(TreePath[] paths) {
        this.paths = paths;
        init();
    }

    private void init() {
        LoadLanguage.getInstance().load(this);
        this.templateUtil = TemplateUtil.getInstance().loadConfig();
        this.databaseUtil = DatabaseUtil.getInstance().loadConfig();
        this.panelMap = new HashMap<>();
        ComponentUtil.addComboBoxItems(this.module, ProjectUtil.getModuleNames());
        this.selectModuleName = (String) this.module.getSelectedItem();
        load();
        listener();
    }

    private void load() {
        loadCorePanel();
    }

    private void listener() {
        addModuleListener();
    }

    /**
     * 模块选择监听
     */
    private void addModuleListener() {
        this.module.addItemListener(e -> loadCorePanel());
    }

    /**
     * 加载核心面板
     */
    private void loadCorePanel() {
        // 删除子组件
        this.corePanel.removeAll();
        this.selectModuleName = (String) this.module.getSelectedItem();
        this.coreComponent = getCoreUI(this.selectModuleName);
        this.coreComponent.setModuleName(this.selectModuleName);
        this.corePanel.setLayout(new BorderLayout());
        this.corePanel.add(this.coreComponent.getMainPanel(), BorderLayout.CENTER);
        // 重绘
        this.corePanel.revalidate();
        this.corePanel.repaint();
    }

    /**
     * 获取核心面板
     *
     * @param moduleName 模块名称
     * @return 核心面板对象
     */
    private DatabaseGeneratorCoreUI getCoreUI(String moduleName) {
        DatabaseGeneratorCoreUI ui;
        if (this.panelMap.containsKey(moduleName)) {
            ui = this.panelMap.get(moduleName);
        } else {
            ui = new DatabaseGeneratorCoreUI(moduleName);
            this.panelMap.put(moduleName, ui);
        }
        return ui;
    }

    /**
     * 生成器执行生成操作
     */
    public void generate() {
        // 选中的数据表（单表/多表）
        if (Objects.nonNull(this.paths) && this.paths.length > 0) {
            // 单模块/多模块个性配置
            if (Objects.nonNull(this.panelMap) && this.panelMap.size() > 0) {
                // 配置界面
                for (String key : this.panelMap.keySet()) {
                    // 模块配置界面
                    DatabaseGeneratorCoreUI ui = this.panelMap.get(key);
                    // 模板组名称
                    String groupName = (String) ui.getGroup().getSelectedItem();
                    // 模板引擎类型
                    String templateType = this.templateUtil.getGroup(groupName).getTemplateType();
                    // 生成器工具对象
                    GeneratorUtil util = new GeneratorUtil(templateType);
                    // 保存路径
                    String savePath = ui.getSaveBtn().getText();
                    // 包路径
                    String packagePath = ui.getPackageBtn().getText();
                    // 选中的模板组下模板文件
                    List<String> checkFiles = ComponentUtil.getCheckItems(ui.getTemplatesPanel());
                    // 全局通用配置代码
                    String globalCode = this.templateUtil.getGlobalDoc(groupName);
                    // 遍历选中的表
                    for (TreePath path : this.paths) {
                        // 根据数据表节点，加载数据表信息
                        DefaultMutableTreeNode node = (DefaultMutableTreeNode) path.getLastPathComponent();
                        Table table = this.databaseUtil.getTable(node);
                        // 数据模型
                        Object data = util.getDefaultDataModel(ui.getModulePath(), packagePath, this.templateUtil.getGroup(groupName), table);
                        if (Objects.nonNull(checkFiles) && checkFiles.size() > 0) {
                            // 生成API文档
                            // 判断API复选框是否勾选
                            if (ui.getApiCheck().isSelected()) {
                                // API模板内容
                                String api = this.templateUtil.getApiDoc(groupName);
                                // API HTML 文件名称
                                String apiHtmlName = groupName + EExtension.HTML.getExt();
                                // 数据模型
                                String apiHtmlContent = util.generator(apiHtmlName, api, globalCode, data);
                                Map dataMap = (Map) data;
                                // API PDF 文件名称
                                String apiPdfName = groupName;
                                if (dataMap.containsKey("generator")) {
                                    Generator generator = (Generator) dataMap.get("generator");
                                    if (StringUtil.isNotEmpty(generator.getFileName())) {
                                        apiPdfName = generator.getFileName();
                                    }
                                }
                                // API 文件保存路径
                                String apiSavePath = this.projectDir + File.separator + apiPdfName + EExtension.PDF.getExt();
                                // 生成API PDF文档
                                PdfUtil.htmlToPdf(apiSavePath, apiHtmlContent);
                            }
                            for (String file : checkFiles) {
                                // 模板代码
                                String templateCode = this.templateUtil.getTemplateTxt(groupName, file);
                                // 生成
                                Map mapData = (Map) data;
                                // 添加每个模板中设置的生成信息对象
                                Generator generator = new Generator();
                                generator.setGeneratorPath(savePath);
                                mapData.put("generator", generator);
                                util.generate(file, templateCode, globalCode, mapData);
                            }
                        }
                    }
                }

            }
        }
    }

}
