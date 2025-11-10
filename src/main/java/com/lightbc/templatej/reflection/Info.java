package com.lightbc.templatej.reflection;


import com.intellij.openapi.ui.TextFieldWithBrowseButton;
import lombok.extern.slf4j.Slf4j;

import javax.swing.*;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * 反射获取UI面板组件值
 *
 * @param <T> UI面板对象
 */
@Slf4j
public class Info<T> {
    private T t;

    public Info(T t) {
        this.t = t;
    }

    /**
     * 获取UI组件的值
     *
     * @return map key-value:字段名称-组件值
     */
    public Map<String, String> getInfo() {
        Map<String, String> map = new HashMap<>();
        // 获取类字段对象
        Field[] fields = this.t.getClass().getDeclaredFields();
        for (Field field : fields) {
            // 设置字段可编辑
            field.setAccessible(true);
            String name = field.getName();
            try {
                if (field.getType() == JTextField.class) {// JTextField
                    JTextField tx = (JTextField) field.get(t);
                    String v = tx.getText();
                    map.put(name, v);
                } else if (field.getType() == JComboBox.class) {// JComboBox
                    JComboBox cb = (JComboBox) field.get(t);
                    String v = String.valueOf(cb.getSelectedItem());
                    map.put(name, v);
                } else if (field.getType() == TextFieldWithBrowseButton.class) {// TextFieldWithBrowseButton
                    TextFieldWithBrowseButton button = (TextFieldWithBrowseButton) field.get(t);
                    String v = button.getText();
                    map.put(name, v);
                } else if (field.getType() == JPasswordField.class) {// JPasswordField
                    JPasswordField passwordField = (JPasswordField) field.get(t);
                    String v = new String(passwordField.getPassword());
                    map.put(name, v);
                }
            } catch (IllegalAccessException e) {
                log.error("Class:{},Get component value error:{}", Info.class.getName(), e.getMessage());
            }
        }
        return map;
    }
}
