package com.lightbc.templatej.util;

import lombok.extern.slf4j.Slf4j;

import java.io.File;
import java.io.IOException;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.jar.Attributes;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.jar.Manifest;

/**
 * 驱动JAR检测工具类
 */
@Slf4j
public class JdbcJarDetectorUtil {

    // 数据库类型与驱动类的映射关系
    private static final Map<String, String[]> DRIVER_CLASSES = new HashMap<>();

    static {
        // MySQL驱动类
        DRIVER_CLASSES.put("MySQL", new String[]{
                "com.mysql.jdbc.Driver",
                "com.mysql.cj.jdbc.Driver"
        });

        // Oracle驱动类
        DRIVER_CLASSES.put("Oracle", new String[]{
                "oracle.jdbc.OracleDriver",
                "oracle.jdbc.driver.OracleDriver"
        });

        // SQL Server驱动类
        DRIVER_CLASSES.put("SQL Server", new String[]{
                "com.microsoft.sqlserver.jdbc.SQLServerDriver"
        });

        // PostgreSQL驱动类
        DRIVER_CLASSES.put("PostgreSQL", new String[]{
                "org.postgresql.Driver"
        });

        // H2数据库驱动类
        DRIVER_CLASSES.put("H2", new String[]{
                "org.h2.Driver"
        });

        // Derby数据库驱动类
        DRIVER_CLASSES.put("Derby", new String[]{
                "org.apache.derby.jdbc.EmbeddedDriver",
                "org.apache.derby.jdbc.ClientDriver"
        });
    }

    /**
     * 检测JAR文件的数据库类型
     *
     * @param jarFilePath JAR文件路径
     * @return 数据库类型，如果无法识别返回"Unknown"
     */
    public static String detectDatabaseType(String jarFilePath) {
        try {
            JarFile jarFile = new JarFile(jarFilePath);

            // 方法1：检查驱动类
            String typeByClass = detectByDriverClass(jarFile);
            if (!"Unknown".equals(typeByClass)) {
                jarFile.close();
                return typeByClass;
            }

            // 方法2：检查MANIFEST文件
            String typeByManifest = detectByManifest(jarFile);
            if (!"Unknown".equals(typeByManifest)) {
                jarFile.close();
                return typeByManifest;
            }

            // 方法3：检查文件名和包名
            String typeByName = detectByFileNameAndPackage(jarFile, jarFilePath);
            jarFile.close();

            return typeByName;

        } catch (IOException e) {
            log.error("Class:{}, Read JAR file error:{}", JdbcJarDetectorUtil.class.getName(), e.getMessage());
            return "Unknown";
        }
    }

    /**
     * 通过驱动类检测数据库类型
     *
     * @param jarFile JAR文件对象
     * @return 数据库类型
     */
    private static String detectByDriverClass(JarFile jarFile) {
        Enumeration<JarEntry> entries = jarFile.entries();

        while (entries.hasMoreElements()) {
            JarEntry entry = entries.nextElement();
            String entryName = entry.getName();

            // 检查是否包含驱动类文件
            if (entryName.endsWith(".class")) {
                String className = entryName.replace('/', '.').replace(".class", "");

                for (Map.Entry<String, String[]> dbEntry : DRIVER_CLASSES.entrySet()) {
                    String dbType = dbEntry.getKey();
                    String[] driverClasses = dbEntry.getValue();

                    for (String driverClass : driverClasses) {
                        if (driverClass.equals(className)) {
                            return dbType;
                        }
                    }
                }
            }
        }
        return "Unknown";
    }

    /**
     * 通过MANIFEST文件检测数据库类型
     *
     * @param jarFile JAR文件对象
     * @return 数据库类型
     * @throws IOException e
     */
    private static String detectByManifest(JarFile jarFile) throws IOException {
        Manifest manifest = jarFile.getManifest();
        if (manifest != null) {
            Attributes mainAttributes = manifest.getMainAttributes();

            // 检查实现标题和厂商信息
            String implTitle = mainAttributes.getValue("Implementation-Title");
            String implVendor = mainAttributes.getValue("Implementation-Vendor");
            String bundleName = mainAttributes.getValue("Bundle-Name");

            if (implTitle != null) {
                String implTitleLower = implTitle.toLowerCase();
                if (implTitleLower.contains("mysql")) return "MySQL";
                if (implTitleLower.contains("oracle")) return "Oracle";
                if (implTitleLower.contains("sqlserver") || implTitleLower.contains("microsoft")) return "SQL Server";
                if (implTitleLower.contains("postgresql")) return "PostgreSQL";
            }

            if (implVendor != null) {
                String implVendorLower = implVendor.toLowerCase();
                if (implVendorLower.contains("mysql")) return "MySQL";
                if (implVendorLower.contains("oracle")) return "Oracle";
                if (implVendorLower.contains("microsoft")) return "SQL Server";
            }

            if (bundleName != null) {
                String bundleNameLower = bundleName.toLowerCase();
                if (bundleNameLower.contains("mysql")) return "MySQL";
                if (bundleNameLower.contains("oracle")) return "Oracle";
                if (bundleNameLower.contains("postgresql")) return "PostgreSQL";
            }
        }
        return "Unknown";
    }


    /**
     * 通过文件名和包名检测数据库类型
     *
     * @param jarFile     JAR文件对象
     * @param jarFilePath 文件路径
     * @return 数据库类型
     */
    private static String detectByFileNameAndPackage(JarFile jarFile, String jarFilePath) {
        String fileName = new File(jarFilePath).getName().toLowerCase();

        if (fileName.contains("mysql")) return "MySQL";
        if (fileName.contains("oracle") || fileName.contains("ojdbc")) return "Oracle";
        if (fileName.contains("sqlserver") || fileName.contains("mssql") || fileName.contains("microsoft"))
            return "SQL Server";
        if (fileName.contains("postgresql")) return "PostgreSQL";
        if (fileName.contains("derby")) return "Derby";
        if (fileName.contains("h2")) return "H2";

        // 检查包名前缀
        Enumeration<JarEntry> entries = jarFile.entries();
        while (entries.hasMoreElements()) {
            JarEntry entry = entries.nextElement();
            String entryName = entry.getName();

            if (entryName.startsWith("com/mysql/")) return "MySQL";
            if (entryName.startsWith("oracle/")) return "Oracle";
            if (entryName.startsWith("com/microsoft/sqlserver/")) return "SQL Server";
            if (entryName.startsWith("org/postgresql/")) return "PostgreSQL";
            if (entryName.startsWith("org/h2/")) return "H2";
            if (entryName.startsWith("org/apache/derby/")) return "Derby";
        }

        return "Unknown";
    }

    /**
     * 获取JAR包的详细信息
     *
     * @param jarFilePath 文件路径
     * @return 详细信息
     */
    public static Map<String, String> getJarDetails(String jarFilePath) {
        Map<String, String> details = new LinkedHashMap<>();

        try {
            JarFile jarFile = new JarFile(jarFilePath);

            // 基本信息
            details.put("文件名", new File(jarFilePath).getName());
            details.put("文件大小", String.format("%.2f MB", new File(jarFilePath).length() / (1024.0 * 1024.0)));

            // 检测数据库类型
            String dbType = detectDatabaseType(jarFilePath);
            details.put("数据库类型", dbType);

            // MANIFEST信息
            Manifest manifest = jarFile.getManifest();
            if (manifest != null) {
                Attributes mainAttributes = manifest.getMainAttributes();
                addIfNotNull(details, "实现标题", mainAttributes.getValue("Implementation-Title"));
                addIfNotNull(details, "实现厂商", mainAttributes.getValue("Implementation-Vendor"));
                addIfNotNull(details, "实现版本", mainAttributes.getValue("Implementation-Version"));
                addIfNotNull(details, "规范标题", mainAttributes.getValue("Specification-Title"));
                addIfNotNull(details, "规范厂商", mainAttributes.getValue("Specification-Vendor"));
                addIfNotNull(details, "主类", mainAttributes.getValue("Main-Class"));
            }

            jarFile.close();

        } catch (IOException e) {
            details.put("错误", "无法读取JAR文件: " + e.getMessage());
        }

        return details;
    }

    /**
     * 获取JAR包数据库类型
     *
     * @param jarFilePath 文件路径
     * @return 数据库类型
     */
    public static String getJarType(String jarFilePath) {
        // 检测数据库类型
        return detectDatabaseType(jarFilePath);
    }

    /**
     * 过滤未检测出的信息
     *
     * @param map   信息列表
     * @param key   键
     * @param value 值
     */
    private static void addIfNotNull(Map<String, String> map, String key, String value) {
        if (value != null && !value.trim().isEmpty()) {
            map.put(key, value);
        }
    }

}
