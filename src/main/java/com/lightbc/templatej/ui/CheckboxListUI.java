package com.lightbc.templatej.ui;

import com.lightbc.templatej.reflection.LoadLanguage;
import com.lightbc.templatej.util.ComponentUtil;
import lombok.Data;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 复选框列表面板
 */
@Data
public class CheckboxListUI {
    private JPanel mainPanel;
    // 全选
    private JCheckBox allCheck;
    private JPanel checkboxContainerPanel;
    private JScrollPane scrollPane;
    private JPanel checkboxPanel;
    // 全部数据
    private List<String> data;
    // 已选数据
    private List<String> sData;
    private int posY;

    public CheckboxListUI(List<String> data, List<String> sData, boolean allSelected) {
        this.data = data;
        this.sData = sData;
        this.allCheck.setSelected(allSelected);
        init();
    }

    private void init() {
        LoadLanguage.getInstance().load(this);
        loadComponents();
        allCheckListener();
    }

    private void loadComponents() {
        loadCheckboxList();
    }

    /**
     * 加载复选框列表
     */
    private void loadCheckboxList() {
        if (this.data != null && this.data.size() > 0) {
            this.checkboxContainerPanel.setLayout(new BorderLayout());
            // 勾选已选复选框数据
            this.checkboxPanel = ComponentUtil.getCheckBoxListPanel(this.data, this.sData, this.allCheck);
            this.checkboxContainerPanel.add(this.checkboxPanel, BorderLayout.CENTER);
        }
    }

    /**
     * 全选事件监听
     */
    private void allCheckListener() {
        this.allCheck.addItemListener(e -> ComponentUtil.enabledAllCheckBoxItems(this.checkboxPanel, this.allCheck.isSelected()));
    }

    /**
     * 获取已选数据列表
     *
     * @return 已选数据列表
     */
    public List<String> getSelectData() {
        List<String> select = ComponentUtil.getCheckItems(this.checkboxPanel);
        List<String> nodeList = new ArrayList<>();
        if (Objects.nonNull(this.data)) {
            for (Object node : this.data) {
                if (select.contains(node.toString())) {
                    nodeList.add((String) node);
                }
            }
        }
        return nodeList;
    }

}
