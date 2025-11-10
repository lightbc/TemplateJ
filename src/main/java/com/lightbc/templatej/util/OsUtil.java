package com.lightbc.templatej.util;

import lombok.extern.slf4j.Slf4j;

import java.awt.Dimension;
import java.awt.DisplayMode;
import java.awt.GraphicsEnvironment;
import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.util.Arrays;
import java.util.List;

/**
 * 操作系统信息处理工具类
 */
@Slf4j
public class OsUtil {

    /**
     * 获取桌面大小
     *
     * @return 桌面大小
     */
    public static Dimension getDesktopSize() {
        return new Dimension(getWidth(), getHeight());
    }

    /**
     * 获取桌面大小（一半大小）
     *
     * @return 桌面大小（一半大小）
     */
    public static Dimension getHalfDesktopSize() {
        return new Dimension(getWidth() / 2, getHeight() / 2);
    }

    /**
     * 获取显示模式信息
     *
     * @return 显示模式对象
     */
    public static DisplayMode getMode() {
        return GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice().getDisplayMode();
    }

    /**
     * 获取桌面宽度
     *
     * @return 宽度
     */
    public static int getWidth() {
        DisplayMode mode = getMode();
        return mode.getWidth();
    }

    /**
     * 获取桌面高度
     *
     * @return 高度
     */
    public static int getHeight() {
        DisplayMode mode = getMode();
        return mode.getHeight();
    }


    /**
     * 获取字体路径
     *
     * @return 字体路径
     */
    public static String getFontsDir() {
        List<String> fontDirList = Arrays.asList(
                "/usr/share/fonts", // Debian-based systems (e.g., Ubuntu)
                "/usr/local/share/fonts", // Some Linux distributions (e.g., Fedora)
                "/usr/share/X11/fonts", // X11 fonts directory on some systems
                "/System/Library/Fonts", // macOS system fonts directory
                System.getenv("WINDIR") + "\\Fonts" // Windows system fonts directory (assuming WINDIR is set)
        );

        for (String path : fontDirList) {
            File file = new File(path);
            if (file.exists()) {
                return file.getAbsolutePath();
            }
        }
        return null;
    }

    /**
     * 显示本地文件
     *
     * @param filePath 文件路径
     * @return 显示状态，true-成功，false-失败
     */
    public static boolean showLocalFile(String filePath) {
        if (StringUtil.isNotEmpty(filePath)) {
            File file = new File(filePath);
            if (file.exists() && file.isFile()) {
                Desktop desktop = Desktop.getDesktop();
                URI uri = file.toURI();
                try {
                    // 显示
                    desktop.browse(uri);
                    return true;
                } catch (IOException e) {
                    log.error("Class:{},Open local file error:{}", OsUtil.class.getName(), e.getMessage());
                }
            }
        }
        return false;
    }
}
