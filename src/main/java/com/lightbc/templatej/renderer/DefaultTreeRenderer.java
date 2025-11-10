package com.lightbc.templatej.renderer;

import javax.swing.*;
import javax.swing.tree.DefaultTreeCellRenderer;
import java.awt.*;

public class DefaultTreeRenderer extends DefaultTreeCellRenderer {
    private Icon icon;

    public DefaultTreeRenderer() {

    }

    public DefaultTreeRenderer(Icon icon) {
        this.icon = icon;
    }

    public Component getTreeCellRendererComponent(JTree tree, Object value, boolean selected, boolean expanded, boolean leaf, int row, boolean hasFocus) {
        super.getTreeCellRendererComponent(tree, value, selected, expanded, leaf, row, hasFocus);
        // 设置节点显示图标
        this.setIcon(this.icon);
        return this;
    }
}
