package com.lightbc.templatej.util;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.intellij.openapi.fileChooser.FileChooser;
import com.intellij.openapi.fileChooser.FileChooserDescriptor;
import com.intellij.openapi.fileChooser.FileChooserDescriptorFactory;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.LocalFileSystem;
import com.intellij.openapi.vfs.VirtualFile;
import com.lightbc.templatej.constant.CacheFileTypeConstant;
import com.lightbc.templatej.constant.DefaultParamsConstant;
import com.lightbc.templatej.constant.ResourcesConstant;
import com.lightbc.templatej.entity.Config;
import com.lightbc.templatej.entity.Language;
import com.lightbc.templatej.entity.TemplateGroup;
import com.lightbc.templatej.enums.EExtension;
import lombok.extern.slf4j.Slf4j;

import java.io.*;
import java.net.URL;
import java.util.List;
import java.util.Objects;

/**
 * 文件处理工具类
 */
@Slf4j
public class FileUtil implements CacheFileTypeConstant {

    /**
     * 加载外部导入数源
     *
     * @param filePath 文件路径
     * @return 数据对象
     */
    public static Object getDataSource(String filePath) {
        String read = read(filePath);
        return StringUtil.isNotEmpty(read) && isJson(read) ? getJson(read) : null;
    }

    /**
     * 判断是否是JSON对象
     *
     * @param txt 文本
     * @return 是否是JSON对象，true-是，false-否
     */
    public static boolean isJson(String txt) {
        Object data = getJson(txt);
        return Objects.nonNull(data);
    }

    /**
     * 获取JSON对象
     *
     * @param txt 文本
     * @return 对象
     */
    public static Object getJson(String txt) {
        try {
            JSONObject json = JSON.parseObject(txt);
            if (Objects.nonNull(json)) {
                return json;
            }
        } catch (Exception e) {
            log.error("Class:{},Parse error:{}", FileUtil.class.getName(), e.getMessage());
            try {
                JSONArray arr = JSON.parseArray(txt);
                if (Objects.nonNull(arr)) {
                    return arr;
                }
            } catch (Exception ex) {
                log.error("Class:{},Parse error:{}", FileUtil.class.getName(), ex.getMessage());
            }
        }
        return null;
    }

    /**
     * 获取单文件目录路径
     *
     * @return 目录路径
     */
    public static String getSingleDir() {
        FileChooserDescriptor descriptor = FileChooserDescriptorFactory.createSingleFolderDescriptor();
        return getVirtualFilePath(descriptor);
    }

    /**
     * 获取JAR（单）文件路径
     *
     * @return JAR文件路径
     */
    public static String getSingleJarFile() {
        FileChooserDescriptor descriptor = new FileChooserDescriptor(false, false, true, true, true, false);
        return getVirtualFilePath(descriptor);
    }

    /**
     * 获取单文件路径
     *
     * @return 文件路径
     */
    public static String getSingleFile() {
        return getSingleFile(null);
    }

    /**
     * 获取单文件路径
     *
     * @param ext 拓展名称
     * @return 文件路径
     */
    public static String getSingleFile(String ext) {
        FileChooserDescriptor descriptor = StringUtil.isEmpty(ext) ? FileChooserDescriptorFactory.createSingleFileDescriptor() : FileChooserDescriptorFactory.createSingleFileDescriptor(ext);
        return getVirtualFilePath(descriptor);
    }

    /**
     * 获取虚拟文件路径
     *
     * @param descriptor 描述对象
     * @return 虚拟文件路径
     */
    private static String getVirtualFilePath(FileChooserDescriptor descriptor) {
        Project project = ProjectUtil.getProject();
        VirtualFile vf = FileChooser.chooseFile(descriptor, project, getProjectVirtualFile());
        return vf != null ? vf.getPath() : null;
    }

    /**
     * 获取项目文件路径
     *
     * @return 项目路径
     */
    public static String getProjectPath() {
        VirtualFile vf = getProjectVirtualFile();
        return vf != null ? vf.getPath() : null;
    }

    /**
     * 获取项目虚拟文件
     *
     * @return 虚拟文件对象
     */
    private static VirtualFile getProjectVirtualFile() {
        String basePath = ProjectUtil.getProject().getBasePath();
        if (basePath != null) {
            return LocalFileSystem.getInstance().findFileByPath(basePath);
        }
        return null;
    }

    /**
     * 路径是否存在
     *
     * @param path 路径
     * @return 是否存在，true-存在，false-不存在
     */
    public static boolean exist(String path) {
        File file = new File(path);
        return file.exists();
    }

    /**
     * 获取资源路径
     *
     * @param fileName 文件名称
     * @return 资源文件路径
     */
    public static String getResourcePath(String fileName) {
        URL url = FileUtil.class.getResource(fileName);
        return url.getPath();
    }

    /**
     * 通过流的形式读取资源文件
     *
     * @param name 文件名称
     * @return 资源文件内容
     */
    public static String readResourceAsStream(String name) {
        StringBuilder builder = new StringBuilder();
        InputStream is = null;
        InputStreamReader isr = null;
        BufferedReader br = null;
        try {
            is = FileUtil.class.getResourceAsStream(name);
            isr = new InputStreamReader(is);
            br = new BufferedReader(isr);

            String line;
            while ((line = br.readLine()) != null) {
                builder.append(line)
                        .append(StringUtil.lineSeparator());
            }
        } catch (IOException e) {
            log.error("Class:{},Read properties error:{}", PropertiesUtil.class.getName(), e.getMessage());
        } finally {
            try {
                if (br != null) {
                    br.close();
                }
                if (isr != null) {
                    isr.close();
                }
                if (is != null) {
                    is.close();
                }
            } catch (IOException e) {
                log.error("Class:{},Closed read properties error:{}", PropertiesUtil.class.getName(), e.getMessage());
            }
            return builder.toString();
        }
    }

    /**
     * 文件读取
     *
     * @param filePath 文件路径
     * @return 文件内容
     */
    public static String read(String filePath) {
        return read(new File(filePath));
    }

    /**
     * 文件读取
     *
     * @param file 文件对象
     * @return 文件内容
     */
    public static String read(File file) {
        StringBuilder builder = new StringBuilder();
        FileInputStream fis = null;
        InputStreamReader isr = null;
        BufferedReader br = null;
        try {
            fis = new FileInputStream(file);
            isr = new InputStreamReader(fis, StringUtil.getDefaultCharset());
            br = new BufferedReader(isr);
            String line;
            while ((line = br.readLine()) != null) {
                builder.append(line).append(StringUtil.lineSeparator());
            }
        } catch (FileNotFoundException e) {
            log.error("File is not found.");
        } catch (IOException e) {
            log.error("Read Error:{}", e.getMessage());
        } finally {
            try {
                if (br != null) {
                    br.close();
                }
                if (isr != null) {
                    isr.close();
                }
                if (fis != null) {
                    fis.close();
                }
            } catch (IOException e) {
                log.error("I/O Close Error:{}", e.getMessage());
            }
            return builder.toString();
        }
    }

    /**
     * 文件写入
     *
     * @param path    文件路径
     * @param content 内容
     * @return 是否写入成功，true-成功，false-不成功
     */
    public static boolean write(String path, String content) {
        boolean bool = false;
        FileOutputStream fos = null;
        OutputStreamWriter osw = null;
        BufferedWriter bw = null;
        try {
            fos = new FileOutputStream(path);
            osw = new OutputStreamWriter(fos, StringUtil.getDefaultCharset());
            bw = new BufferedWriter(osw);
            bw.write(content);
            bw.newLine();
            bw.flush();
            bool = true;
        } catch (IOException e) {
            log.error("Class:{},Write error:{}", FileUtil.class.getName(), e.getMessage());
        } finally {
            try {
                if (bw != null) {
                    bw.close();
                }
                if (osw != null) {
                    osw.close();
                }
                if (fos != null) {
                    fos.close();
                }
            } catch (IOException e) {
                log.error("Class:{},I/O close error:{}", FileUtil.class.getName(), e.getMessage());
            }
            return bool;
        }
    }

    /**
     * 缓存
     *
     * @param resourcePath 资源文件路径
     * @param cachePath    缓存路径
     * @return 是否缓存成功，true-成功，false-不成功
     */
    public static boolean cache(String resourcePath, String cachePath) {
        boolean bool;
        InputStream is = null;
        BufferedInputStream bis = null;
        FileOutputStream fos = null;
        bool = createFile(cachePath);
        try {
            is = getResourceStream(resourcePath);
            bis = new BufferedInputStream(is);
            fos = new FileOutputStream(cachePath);
            byte[] buffer = new byte[1024];
            int len;
            while ((len = bis.read(buffer, 0, 1024)) > 0) {
                fos.write(buffer, 0, len);
            }
            fos.flush();
            bool = true;
        } catch (IOException e) {
            log.error("Class:{},Error:{}", FileUtil.class.getName(), e.getMessage());
        } finally {
            try {
                if (fos != null) {
                    fos.close();
                }
                if (bis != null) {
                    bis.close();
                }
                if (is != null) {
                    is.close();
                }
            } catch (IOException e) {
                log.error("Class:{},Close error:{}", FileUtil.class.getName(), e.getMessage());
            }
            return bool;
        }
    }

    /**
     * 模板生成保存
     *
     * @param filePath 文件路径
     * @param content  内容
     * @return 是否生成成功，true-成功，false-不成功
     */
    public static boolean generator(String filePath, String content) {
        if (!exist(filePath)) {
            createFile(filePath);
        }
        return write(filePath, content);
    }

    /**
     * 创建文件
     *
     * @param path 创建路径
     * @return 是否创建成功，true-创建成功，false-创建失败
     */
    public static boolean createFile(String path) {
        File file = new File(path);
        if (!file.exists()) {
            File parentFile = file.getParentFile();
            boolean bool = parentFile.mkdirs();
            if (bool) {
                try {
                    return file.createNewFile();
                } catch (IOException e) {
                    log.error("Class:{},Create file error:{}", FileUtil.class.getName(), e.getMessage());
                }
            }
        }
        return false;
    }

    /**
     * 删除文件及包含文件夹
     *
     * @param path 文件路径
     * @return 是否删除成功，true-成功，false-失败
     */
    public static boolean delFile(String path) {
        File file = new File(path);
        try {
            doDelFile(file);
        } catch (Exception e) {
            log.error("Class:{},Del file error:{}", FileUtil.class.getName(), e.getMessage());
            return false;
        }
        return true;
    }

    /**
     * 执行删除
     *
     * @param file 文件对象
     */
    public static void doDelFile(File file) {
        if (file.exists()) {
            File[] files = file.listFiles();
            if (files != null) {
                for (File f : files) {
                    // 文件夹递归删除
                    if (f.isDirectory()) {
                        doDelFile(f);
                    } else {
                        f.delete();
                    }
                }
            }
            //删除本级文件
            file.delete();
        }
    }

    /**
     * 名称复制
     *
     * @param fileName 文件名称
     * @param insert   插入文本
     * @param c        插入位置
     * @return 复制名称
     */
    public static String copyName(String fileName, String insert, String c) {
        int index = fileName.indexOf(c);
        if (index > 0) {
            // 左部（不含插入位置字符串）
            String left = fileName.substring(0, index);
            // 右部（含插入位置字符串）
            String right = fileName.substring(index);
            return left + insert + right;
        }
        return fileName + Language.getInstance().getDefaultCopySuffix();
    }


    /**
     * 模板导出
     *
     * @param selectDir 导出位置路径
     * @return 是否导出成功，true-成功，false-不成功
     */
    public static boolean exportTo(String selectDir) {
        try {
            File file = new File(selectDir);
            if (file.exists() && file.isDirectory()) {
                // 加载模板信息
                TemplateUtil templateUtil = TemplateUtil.getInstance().loadConfig();
                Config config = templateUtil.getConfig();
                List<TemplateGroup> groupList = config.getGroups();
                String content = StringUtil.toJsonStr(groupList);
                //导入模板信息
                String filePath = selectDir + File.separator + DefaultParamsConstant.DEFAULT_PLUGIN_NAME + EExtension.CFG.getExt();
                return write(filePath, content);
            }
        } catch (Exception e) {
            log.error("Class:{},Import error:{}", FileUtil.class.getName(), e.getMessage());
        }
        return false;
    }

    /**
     * 模板导入
     *
     * @param selectFilePath 导入文本
     * @return 是否导入成功，true-成功，false-失败
     */
    public static boolean importFor(String selectFilePath) {
        try {
            File file = new File(selectFilePath);
            if (file.exists() && file.isFile()) {
                TemplateUtil templateUtil = TemplateUtil.getInstance().loadConfig();
                // 解析导入文件中的模板组列表
                String groupContent = read(file);
                List<TemplateGroup> importGroupList = JSONArray.parseArray(groupContent, TemplateGroup.class);
                // 当前模板组列表
                List<TemplateGroup> currentGroupList = templateUtil.getConfig().getGroups();
                // 校验模板组是否存在，并自动修改导入模板组的名称
                for (TemplateGroup currGroup : currentGroupList) {
                    for (TemplateGroup importGroup : importGroupList) {
                        // 模板组名称冲突，修改导入模板组名称
                        if (currGroup.getGroupName().equals(importGroup.getGroupName())) {
                            String importGroupName = importGroup.getGroupName();
                            String nName = importGroupName + Language.getInstance().getDefaultCopySuffix();
                            importGroup.setGroupName(nName);
                        }
                    }
                }
                // 刷新配置
                templateUtil.getConfig().getGroups().addAll(importGroupList);
                templateUtil.refreshConfig();
                return true;
            }
        } catch (Exception e) {
            log.error("Class:{},Import error:{}", FileUtil.class.getName(), e.getMessage());
        }
        return false;
    }

    /**
     * 获取资源文件流
     *
     * @param path 资源路径
     * @return 资源文件流
     */
    private static InputStream getResourceStream(String path) {
        return FileUtil.class.getResourceAsStream(path);
    }

    /**
     * 获取指定类型文件的缓存目录
     *
     * @param type 文件类型
     * @return 缓存目录
     */
    public static String getTypeDir(int type) {
        switch (type) {
            case TYPE_IMAGE:
                return ResourcesConstant.CACHE_IMAGE_DIR;
            case TYPE_PAGE:
                return ResourcesConstant.CACHE_PAGES_DIR;
            case TYPE_DEFAULT_TEMPLATE:
                return ResourcesConstant.CACHE_DEFAULT_TEMPLATE_DIR;
            case TYPE_ROOT:
                return ResourcesConstant.CACHE_PREFIX;
            case TYPE_CACHE:
                return ResourcesConstant.CACHE_DEFAULT_DIR;
        }
        return "";
    }
}
