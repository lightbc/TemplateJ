package com.lightbc.templatej.util;

import com.intellij.util.lang.UrlClassLoader;
import lombok.extern.slf4j.Slf4j;

import java.io.File;
import java.lang.reflect.Method;
import java.net.URL;

/**
 * 外部JAR包导入工具类
 */
@Slf4j
public class ExternalJarLoaderUtil {

    /**
     * 加载外部JAR包到classpath中
     *
     * @param jarPath JAR包路径
     */
    public static void loadExternalJar(String jarPath) {
        File jarFile = new File(jarPath);
        if (!jarFile.exists()) {
            return;
        }
        try {
            // 将类加载器转换成IDEA路径加载器
            UrlClassLoader classLoader = (UrlClassLoader) ExternalJarLoaderUtil.class.getClassLoader();
            // 通过反射方式向IDEA类加载器加载外部JAR包
            Method method = UrlClassLoader.class.getDeclaredMethod("addURL", URL.class);
            // 设置方法可使用
            method.setAccessible(true);
            method.invoke(classLoader, jarFile.toURI().toURL());
        } catch (Exception e) {
            log.error("Class:{},Load JAR failure:{}", ExternalJarLoaderUtil.class.getName(), e.getMessage());
        }
        log.info("Successfully loaded JAR:{} ", jarPath);
    }

}
