package com.lightbc.templatej.ui;

import lombok.Data;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Vector;

/**
 * 类型匹配面板
 */
@Data
public class MatchTypeUI {
    private JPanel mainPanel;
    // 类型匹配表
    private JTable typeMapper;
    // 新增类型按钮
    private JButton add;
    // 移除类型按钮
    private JButton subtract;
    private JPanel tablePanel;
    // 表头
    private Object[] tableHeader;
    // 表主体
    private Object[][] data;
    // 表数据模型
    private DefaultTableModel tableModel;

    public MatchTypeUI() {
    }

    public MatchTypeUI(Object[] tableHeader, Object[][] data) {
        this.tableHeader = tableHeader;
        this.data = data;
        this.tableModel = new DefaultTableModel(this.data, this.tableHeader);
        init();
    }

    private void init() {
        load();
        listener();
    }

    private void load() {
        loadTable();
    }

    private void listener() {
        addListener();
        addSubtractListener();
    }

    /**
     * 加载类型匹配表
     */
    private void loadTable() {
        this.typeMapper.setModel(this.tableModel);
        // 设置行高
        this.typeMapper.setRowHeight(24);
        // 设置默认渲染器，设置文本左对齐
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer();
        renderer.setHorizontalAlignment(JLabel.LEFT);
        this.typeMapper.setDefaultRenderer(Object.class, renderer);
        this.typeMapper.getTableHeader().setDefaultRenderer(renderer);
        JScrollPane pane = new JScrollPane(this.typeMapper);
        this.tablePanel.setLayout(new BorderLayout());
        this.tablePanel.add(pane, BorderLayout.CENTER);
    }

    /**
     * 新增类型匹配监听
     */
    private void addListener() {
        this.add.addActionListener(e -> {
            // 添加新行
            this.tableModel.addRow(new Object[]{});
        });
    }

    /**
     * 移除匹配类型监听
     */
    private void addSubtractListener() {
        this.subtract.addActionListener(e -> {
            // 删除选中行
            int row = this.typeMapper.getSelectedRow();
            if (row != -1) {
                this.tableModel.removeRow(row);
            }
        });
    }

    /**
     * 获取匹配类型数据
     *
     * @return 匹配类型map
     */
    public Map<String, String> getTypeMap() {
        Map<String, String> map = new HashMap<>();
        Vector vectors = this.tableModel.getDataVector();
        for (int i = 0; i < vectors.size(); i++) {
            Vector vector = (Vector) vectors.get(i);
            // 表第一列（key）
            String k = vector.get(0).toString();
            // 表第二列（value）
            String v = vector.get(1).toString();
            map.put(k, v);
        }
        return map;
    }
}
