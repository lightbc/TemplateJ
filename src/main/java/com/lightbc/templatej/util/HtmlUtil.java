package com.lightbc.templatej.util;

import com.lightbc.templatej.action.HelpAction;
import com.lightbc.templatej.constant.CacheFileTypeConstant;
import lombok.extern.slf4j.Slf4j;

import javax.swing.*;
import javax.swing.event.HyperlinkEvent;
import javax.swing.text.AttributeSet;
import javax.swing.text.Element;
import javax.swing.text.ElementIterator;
import javax.swing.text.html.HTML;
import javax.swing.text.html.HTMLDocument;
import javax.swing.text.html.HTMLEditorKit;
import java.awt.*;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * HTML文档处理工具类
 */
@Slf4j
public class HtmlUtil {
    private static HtmlUtil INSTANCE = new HtmlUtil();

    private HtmlUtil() {

    }

    public static HtmlUtil getInstance() {
        return INSTANCE;
    }

    /**
     * 打开地址（本地文件/超链接）
     *
     * @param url 打开地址
     */
    public void open(String url) {
        if (StringUtil.isEmpty(url)) {
            return;
        }
        Desktop desktop = Desktop.getDesktop();
        try {
            URI uri = new URI(url);
            desktop.browse(uri);
        } catch (URISyntaxException | IOException e) {
            log.error("Class:{},URL path open error:{}", HelpAction.class.getName(), e.getMessage());
        }
    }

    /**
     * 打开地址（本地文件/超链接）
     *
     * @param url 打开地址
     */
    public void open(URL url) {
        if (Objects.isNull(url)) {
            return;
        }
        Desktop desktop = Desktop.getDesktop();
        try {
            desktop.browse(url.toURI());
        } catch (IOException | URISyntaxException e) {
            log.error("Class:{},URL object open error:{}", HelpAction.class.getName(), e.getMessage());
        }
    }

    /**
     * 超链接事件监听
     *
     * @param pane 编辑面板对象
     */
    public void addHyperlinkListener(JEditorPane pane) {
        if (Objects.isNull(pane)) {
            return;
        }
        pane.addHyperlinkListener(e -> {
            if (e.getEventType() == HyperlinkEvent.EventType.ACTIVATED) {
                open(e.getURL());
            }
        });
    }

    /**
     * 提取HTML文档中所有的图片路径
     *
     * @param cachePath 帮助文件缓存路径
     */
    public void cacheExtractImages(String cachePath) {
        if (StringUtil.isEmpty(cachePath)) {
            return;
        }
        // 通过HTML文档字符串，获取文档中指定标签内容
        String content = FileUtil.read(cachePath);
        JEditorPane pane = new JEditorPane();
        pane.setEditorKit(new HTMLEditorKit());
        pane.setText(content);

        // 获取HTML文档对象
        HTMLDocument doc = (HTMLDocument) pane.getDocument();
        List<AttributeSet> tags = getTags(doc, "img");
        if (Objects.nonNull(tags) && tags.size() > 0) {
            tags.forEach(tag -> {
                // 获取图片标签SRC属性，缓存图片
                String src = getAttribute(tag, HTML.Attribute.SRC);
                if (StringUtil.isNotEmpty(src)) {
                    String imageName = src.substring(src.lastIndexOf("/") + 1);
                    PluginUtil.cache(imageName, CacheFileTypeConstant.TYPE_IMAGE);
                }
            });
        }
    }

    /**
     * 获取标签对象
     *
     * @param doc     HTML文档对象
     * @param tagName 标签名称
     * @return 标签对象列表
     */
    public List<AttributeSet> getTags(HTMLDocument doc, String tagName) {
        if (Objects.isNull(doc) || StringUtil.isEmpty(tagName)) {
            return null;
        }
        List<AttributeSet> list = new ArrayList<>();
        // 遍历文档中的元素
        ElementIterator iterator = new ElementIterator(doc);
        for (Element element = iterator.next(); Objects.nonNull(element); element = iterator.next()) {
            // 获取标签对象
            if (element.getName().equals(tagName)) {
                list.add(element.getAttributes());
            }
        }
        return list;
    }

    /**
     * 获取指定属性值
     *
     * @param tag 标签对象
     * @param key 标签名称
     * @return 属性值
     */
    public String getAttribute(AttributeSet tag, Object key) {
        return (String) tag.getAttribute(key);
    }
}
