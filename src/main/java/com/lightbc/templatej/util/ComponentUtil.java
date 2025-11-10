package com.lightbc.templatej.util;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * SWING组件工具类
 */
public class ComponentUtil {

    /**
     * 获取JList组件元素列表
     *
     * @param list JList组件
     * @return 元素列表
     */
    public static List<String> getJListItems(JList list) {
        List<String> itemList = null;
        if (Objects.nonNull(list) && Objects.nonNull(list.getModel())) {
            ListModel model = list.getModel();
            int size = model.getSize();
            itemList = new ArrayList<>();
            for (int i = 0; i < size; i++) {
                String item = (String) model.getElementAt(i);
                itemList.add(item);
            }
        }
        return itemList;
    }

    /**
     * 向JList组件添加元素
     *
     * @param list JList组件
     * @param item 最佳元素
     */
    public static void addListItem(JList list, String item) {
        if (Objects.nonNull(list) && StringUtil.isNotEmpty(item)) {
            int size = list.getModel().getSize();
            if (size <= 0) {
                list.setModel(new DefaultListModel());
            }
            DefaultListModel model = (DefaultListModel) list.getModel();
            model.addElement(item);
        }
    }

    /**
     * 向JComboBox组件添加数据模型
     *
     * @param comboBox JComboBox组件
     * @param data     数据列表
     */
    public static void addComboBoxItems(JComboBox comboBox, List<String> data) {
        addComboBoxItems(comboBox, null, data);
    }

    /**
     * 向JComboBox组件添加数据模型
     *
     * @param comboBox   JComboBox组件
     * @param selectItem 选择的元素列表
     * @param data       数据列表
     */
    public static void addComboBoxItems(JComboBox comboBox, String selectItem, List<String> data) {
        if (comboBox != null) {
            DefaultComboBoxModel model = getComboBoxModel(data);
            if (StringUtil.isNotEmpty(selectItem)) {
                model.setSelectedItem(selectItem);
            }
            comboBox.setModel(model);
        }
    }

    /**
     * 向JComboBox添加数据模型
     *
     * @param data 数据列表
     * @return 数据模型
     */
    public static DefaultComboBoxModel getComboBoxModel(List<String> data) {
        DefaultComboBoxModel model = new DefaultComboBoxModel();
        if (data != null) {
            for (String s : data) {
                model.addElement(s);
            }
        }
        return model;
    }

    /**
     * 获取复选框列表面板
     *
     * @param list 数据列表
     * @return 复选框列表面板
     */
    public static JPanel getCheckBoxListPanel(List list) {
        return getCheckBoxListPanel(list, null, null);
    }

    /**
     * 获取复选框列表面板
     *
     * @param list       数据列表
     * @param selectList 选择列表
     * @param allCheck   全选复选框
     * @return 复选框列表面板
     */
    public static JPanel getCheckBoxListPanel(List list, List selectList, JCheckBox allCheck) {
        JPanel panel = new JPanel(new GridLayout(list.size(), 1));
        // 向复选框面板组件中添加复选框组件
        if (list.size() > 0) {
            for (Object node : list) {
                if (node == null) {
                    continue;
                }
                String checkName = node.toString();
                JCheckBox checkBox = new JCheckBox(checkName);
                if (selectList != null && !allCheck.isSelected()) {
                    // 勾选已选择项
                    if (selectList.contains(node)) {
                        checkBox.setSelected(true);
                    }
                }
                // 全选勾选，全部复选框禁用
                if (allCheck != null) {
                    checkBox.setEnabled(!allCheck.isSelected());
                }
                panel.add(checkBox);
            }
        }
        return panel;
    }


    /**
     * 全选
     *
     * @param panel       复选框列表面板
     * @param allCheckBox 全选复选框
     */
    public static void allCheck(JPanel panel, JCheckBox allCheckBox) {
        if (panel != null) {
            Component[] components = panel.getComponents();
            if (components != null && components.length > 0) {
                for (Component component : components) {
                    JCheckBox box = (JCheckBox) component;
                    box.setSelected(allCheckBox.isSelected());
                }
            }
        }
    }

    /**
     * 全选禁用
     *
     * @param panel    复选框列表面板
     * @param readOnly 是否禁用，true-禁用，false-启用
     */
    public static void enabledAllCheckBoxItems(JPanel panel, boolean readOnly) {
        if (panel != null) {
            Component[] components = panel.getComponents();
            if (components != null && components.length > 0) {
                for (Component component : components) {
                    JCheckBox box = (JCheckBox) component;
                    if (readOnly) {
                        box.setEnabled(false);
                    } else {
                        box.setEnabled(true);
                    }
                }
            }
        }
    }


    /**
     * 获取选择复选框列表
     *
     * @param panel 复选框列表面板
     * @return 选择列表项
     */
    public static List<String> getCheckItems(JPanel panel) {
        List<String> list = null;
        if (panel != null) {
            Component[] components = panel.getComponents();
            if (components != null && components.length > 0) {
                list = new ArrayList<>();
                for (Component component : components) {
                    JCheckBox box = (JCheckBox) component;
                    if (box.isSelected()) {
                        list.add(box.getText());
                    }
                }
            }
        }
        return list;
    }

}
