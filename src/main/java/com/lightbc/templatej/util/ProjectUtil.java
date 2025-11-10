package com.lightbc.templatej.util;

import com.intellij.openapi.module.Module;
import com.intellij.openapi.module.ModuleManager;
import com.intellij.openapi.module.ModuleUtil;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.project.ProjectManager;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.openapi.wm.WindowManager;
import lombok.extern.slf4j.Slf4j;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 项目工程工具类
 */
@Slf4j
public class ProjectUtil {

    /**
     * 获取项目对象
     *
     * @return Project-项目对象
     */
    @SuppressWarnings({"finally", "ReturnInsideFinallyBlock"})
    public static Project getProject() {
        // 项目管理器
        ProjectManager projectManager = ProjectManager.getInstance();
        // 默认项目
        Project project = projectManager.getDefaultProject();
        try {
            // 所有打开的项目
            Project[] projects = projectManager.getOpenProjects();
            // 窗体管理器
            WindowManager windowManager = WindowManager.getInstance();
            if (projects.length > 0) {
                for (Project p : projects) {
                    // 判断当前活动窗体的打开项目
                    Window window = windowManager.suggestParentWindow(p);
                    if (window != null && window.isActive()) {
                        project = p;
                    }
                }
            }
        } catch (Exception e) {
            log.error("Class:{},Get project object error:{}", ProjectUtil.class.getName(), e.getMessage());
        } finally {
            return project;
        }
    }

    /**
     * 获取模块路径
     *
     * @param moduleName 模块名称
     * @return 模块路径
     */
    public static String getModulePath(String moduleName) {
        Module module = getModule(moduleName);
        VirtualFile vf = module.getModuleFile();
        VirtualFile pvf = Objects.nonNull(vf) ? vf.getParent() : null;
        return Objects.nonNull(pvf) ? pvf.getPath() : null;
    }

    /**
     * 获取模块对象
     *
     * @param moduleName 模块名称
     * @return 模块对象
     */
    public static Module getModule(String moduleName) {
        Project project = getProject();
        Module[] modules = getModules();
        for (Module module : modules) {
            if (moduleName.equals(module.getName())) {
                return module;
            }
        }
        return ModuleUtil.findModuleForFile(Objects.requireNonNull(project.getProjectFile()), project);
    }

    /**
     * 获取模块名称列表（多模块工程）
     *
     * @return 模块名称列表
     */
    public static List<String> getModuleNames() {
        List<String> moduleNames = new ArrayList<>();
        Module[] modules = getModules();
        for (Module module : modules) {
            moduleNames.add(module.getName());
        }
        return moduleNames;
    }

    /**
     * 获取模块对象（多模块工程）
     *
     * @return 模块对象列表
     */
    private static Module[] getModules() {
        return ModuleManager.getInstance(getProject()).getModules();
    }
}
