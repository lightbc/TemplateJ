package com.lightbc.templatej.util;

import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.ui.DialogBuilder;
import com.lightbc.templatej.ui.DialogActionUI;

import javax.swing.*;
import java.awt.*;

/**
 * 对话框工具类
 */
public class DialogUtil {

    /**
     * 显示对话框
     *
     * @param title 标题
     * @param msg   文本内容
     * @return 返回值，0-确认退出，1-取消/关闭退出
     */
    public int showDialog(String title, String msg) {
        return showDialog(title, new JLabel(msg), null);
    }

    /**
     * 显示对话框
     *
     * @param title     标题
     * @param component 显示组件
     * @return 返回值，0-确认退出，1-取消/关闭退出
     */
    public int showDialog(String title, JComponent component) {
        return showDialog(title, component, null);
    }

    /**
     * 显示固定大小对话框
     *
     * @param title     标题
     * @param component 显示组件
     * @return 返回值，0-确认退出，1-取消/关闭退出
     */
    public int showFixedDialog(String title, JComponent component) {
        return showDialog(title, component, OsUtil.getHalfDesktopSize());
    }

    /**
     * 显示固定高度对话框
     *
     * @param title     标题
     * @param component 显示组件
     * @param w         宽度
     * @return 返回值，0-确认退出，1-取消/关闭退出
     */
    public int showDialog(String title, JComponent component, int w) {
        return showDialog(title, component, w, -1);
    }

    /**
     * 显示对话框
     *
     * @param title     标题
     * @param component 显示组件
     * @param w         宽度
     * @param h         高度
     * @return 返回值，0-确认退出，1-取消/关闭退出
     */
    public int showDialog(String title, JComponent component, int w, int h) {
        return showDialog(title, component, new Dimension(w, h));
    }

    /**
     * 显示对话框
     *
     * @param title     标题
     * @param component 显示组件
     * @param size      组件大小
     * @return 返回值，0-确认退出，1-取消/关闭退出
     */
    public int showDialog(String title, JComponent component, Dimension size) {
        return getBuilder(title, component, size).show();
    }

    /**
     * 获取IDEA对话框
     *
     * @param title  标题
     * @param editor 编辑器
     * @return 对话框
     */
    public int getBuilder(String title, Editor editor) {
        DialogUtil dialog = new DialogUtil();
        DialogBuilder builder = dialog.getBuilder(title, editor.getComponent(), OsUtil.getHalfDesktopSize());
        return builder.show();
    }

    /**
     * 获取IDEA对话框
     *
     * @param title     标题
     * @param component 组件
     * @param size      大小
     * @return 对话框
     */
    public DialogBuilder getBuilder(String title, JComponent component, Dimension size) {
        DialogBuilder builder = new DialogBuilder();
        builder.setTitle(title);
        // 移除按钮组
        builder.removeAllActions();

        JPanel panel = new JPanel(new BorderLayout());
        DialogActionUI dau = new DialogActionUI();
        dau.addListener(builder);
        panel.add(component, BorderLayout.CENTER);
        panel.add(dau.getMainPanel(), BorderLayout.SOUTH);

        builder.setCenterPanel(panel);
        builder.getCenterPanel().setPreferredSize(size);
        return builder;
    }

    /**
     * 获取IDEA对话框
     *
     * @param title     标题
     * @param component 组件
     * @param w         宽度
     * @param h         高度
     * @return 对话框
     */
    public DialogBuilder getDefaultBuilder(String title, JComponent component, int w, int h) {
        DialogBuilder builder = new DialogBuilder();
        builder.setTitle(title);
        builder.setCenterPanel(component);
        builder.getCenterPanel().setPreferredSize(new Dimension(w, h));
        return builder;
    }

    /**
     * 显示对话框（仅含关闭按钮）
     *
     * @param title     标题
     * @param component 显示组件
     * @param w         宽度
     * @param h         高度
     */
    public void showCloseDialog(String title, JComponent component, int w, int h) {
        DialogBuilder builder = getDefaultBuilder(title, component, w, h);
        builder.addCancelAction();
        builder.getCancelAction().setText("Close");
        builder.show();
    }

    /**
     * 显示定时关闭提示对话框
     *
     * @param title 标题
     * @param msg   文本内容
     */
    public void showTimedOffDialog(String title, String msg) {
        showTimedOffDialog(title, msg, 1000);
    }

    /**
     * 显示定时关闭提示对话框
     *
     * @param title 标题
     * @param msg   文本内容
     * @param delay 延迟关闭事件（毫秒）
     */
    public void showTimedOffDialog(String title, String msg, int delay) {
        JDialog dialog = new JDialog();
        dialog.setTitle(title);
        dialog.setSize(500, 100);
        // 屏幕剧中显示
        dialog.setLocationRelativeTo(null);
        // 设置最顶层
        dialog.setAlwaysOnTop(true);
        // 排除模态影响
        dialog.setModalExclusionType(Dialog.ModalExclusionType.APPLICATION_EXCLUDE);
        // 默认行为
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JLabel label = new JLabel(msg);
        dialog.setContentPane(label);
        dialog.setVisible(true);

        Timer timer = new Timer(delay, e -> dialog.dispose());
        // 只执行一次
        timer.setRepeats(false);
        timer.start();
    }

}
