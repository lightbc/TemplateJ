package com.lightbc.templatej.ui;

import javax.swing.*;

import groovy.util.logging.Slf4j;
import lombok.Data;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

/**
 * Description:pdf预览器UI界面
 * Package:com.lightbc.templatej.ui
 *
 * @author lightbc
 * @version 1.0
 */
@Data
@Slf4j
public class PDFPreviewerUI {
    private JPanel mainPanel;

    // pdf图片默认缩放大小
    private float scale = 1f;
    // pdf文档
    private PDDocument document;
    // pdf总页数
    private int pages;
    // 布局方式
    private GridLayout gridLayout;
    // pdf缓存文件路径
    private String filePath;

    PDFPreviewerUI(String filePath) {
        this.filePath = filePath;
        init();
    }

    private void init() {
        try {
            loadDocument(this.filePath);
            loadGridLayout();
            loadPanel();
        } catch (IOException e) {
            this.mainPanel.add(new JLabel("Error loading PDF"));
        }
    }

    /**
     * 加载主UI组件
     */
    private void loadPanel() {
        this.mainPanel.setLayout(this.gridLayout);
        this.mainPanel.setBackground(new Color(43, 43, 43));

        for (int page = 0; page < this.pages; page++) {
            BufferedImage image = null;
            try {
                image = getScaleImage(page);
            } catch (IOException e) {
                this.mainPanel.add(new JLabel("Convert To Image Error."));
            }
            JLabel label = new JLabel(new ImageIcon(image));
            this.mainPanel.add(label);
        }
    }

    /**
     * 加载主UI界面的布局方式
     */
    private void loadGridLayout() {
        this.gridLayout = new GridLayout(this.pages, 1, 0, 10);
    }

    /**
     * 加载PDF文档
     *
     * @param filePath pdf文件路径
     * @throws IOException
     */
    private void loadDocument(String filePath) throws IOException {
        this.document = PDDocument.load(new File(filePath));
        this.pages = this.document.getNumberOfPages();
    }

    /**
     * 获取指定缩放大小的图片（pdf指定页）
     *
     * @param page 指定页
     * @return 图片
     * @throws IOException
     */
    private BufferedImage getScaleImage(int page) throws IOException {
        return this.document != null ? new PDFRenderer(this.document).renderImage(page, this.scale) : null;
    }

}
