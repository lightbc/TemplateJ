package com.lightbc.templatej.reflection;

import com.alibaba.fastjson.JSONObject;
import com.lightbc.templatej.annotation.Text;
import com.lightbc.templatej.annotation.TipText;
import com.lightbc.templatej.component.TextField;
import com.lightbc.templatej.entity.Language;
import com.lightbc.templatej.util.StringUtil;
import lombok.extern.slf4j.Slf4j;

import javax.swing.*;
import java.lang.reflect.Field;

/**
 * 加载语言包
 */
@Slf4j
public class LoadLanguage {
    private static LoadLanguage ourInstance = new LoadLanguage();

    public static LoadLanguage getInstance() {
        return ourInstance;
    }

    private LoadLanguage() {
    }

    /**
     * 加载语言包
     *
     * @param obj UI组件对象
     */
    public void load(Object obj) {
        // 获取UI组件对象字段
        Field[] fields = obj.getClass().getDeclaredFields();
        // 获取语言数据
        Language language = Language.getInstance();
        language.init();
        JSONObject json = language.toJson();
        if (fields.length > 0) {
            // 遍历匹配字段名称，相同名称则进行赋值操作
            for (Field field : fields) {
                String name = field.getName();
                // 获取字段上注解
                boolean hasTxt = field.isAnnotationPresent(Text.class);
                boolean hasTxtTitle = field.isAnnotationPresent(TipText.class);
                String txtAlias = hasTxt ? field.getAnnotation(Text.class).alias() : StringUtil.getEmpty();
                String tipTxtAlias = hasTxtTitle ? field.getAnnotation(TipText.class).alias() : StringUtil.getEmpty();
                // 判断赋值对象字段原名/别名，是否匹配语言包字段
                if (json.containsKey(name) || json.containsKey(txtAlias) || json.containsKey(tipTxtAlias)) {
                    try {
                        String languageValue = null;
                        if (json.containsKey(name)) {
                            languageValue = json.getString(name);
                        } else if (json.containsKey(txtAlias)) {
                            languageValue = json.getString(txtAlias);
                        } else if (json.containsKey(tipTxtAlias)) {
                            languageValue = json.getString(tipTxtAlias);
                        }
                        if (StringUtil.isEmpty(languageValue)) {
                            return;
                        }
                        // 组件属性赋值
                        field.setAccessible(true);
                        if (field.getType() == JLabel.class) {// JLabel
                            JLabel label = (JLabel) field.get(obj);
                            if (hasTxt) {
                                label.setText(languageValue);
                            } else if (hasTxtTitle) {
                                label.setToolTipText(languageValue);
                            }
                        } else if (field.getType() == JTabbedPane.class) {// JTabbedPane
                            JTabbedPane pane = (JTabbedPane) field.get(obj);
                            pane.setTitleAt(0, languageValue);
                        } else if (field.getType() == TextField.class) {// TextField
                            TextField textField = (TextField) field.get(obj);
                            textField.setPlaceholder(languageValue);
                        } else if (field.getType() == JRadioButton.class) {// JRadioButton
                            JRadioButton radioButton = (JRadioButton) field.get(obj);
                            if (hasTxt) {
                                radioButton.setText(languageValue);
                            } else if (hasTxtTitle) {
                                radioButton.setToolTipText(languageValue);
                            }
                        } else if (field.getType() == JButton.class) {// JButton
                            JButton button = (JButton) field.get(obj);
                            if (hasTxt) {
                                button.setText(languageValue);
                            } else if (hasTxtTitle) {
                                button.setToolTipText(languageValue);
                            }
                        } else if (field.getType() == JCheckBox.class) {// JCheckBox
                            JCheckBox checkBox = (JCheckBox) field.get(obj);
                            if (hasTxt) {
                                checkBox.setText(languageValue);
                            } else if (hasTxtTitle) {
                                checkBox.setToolTipText(languageValue);
                            }
                        }
                    } catch (IllegalAccessException e) {
                        log.error("Class:{},Load language error:{}", LoadLanguage.class.getName(), e.getMessage());
                    }
                }
            }
        }
    }
}
