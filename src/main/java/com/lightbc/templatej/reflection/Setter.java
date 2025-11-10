package com.lightbc.templatej.reflection;

import com.lightbc.templatej.annotation.Configuration;
import com.lightbc.templatej.annotation.Value;
import com.lightbc.templatej.util.PropertiesUtil;
import com.lightbc.templatej.util.StringUtil;
import lombok.extern.slf4j.Slf4j;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.Objects;

/**
 * 反射获取属性文件
 */
@Slf4j
public class Setter {

    /**
     * 初始化加载属性文件
     *
     * @param object  属性注解应用类
     * @param profile 配置文件后缀名称
     */
    public void init(Object object, String profile) {
        try {
            // 获取类上属性注解
            Configuration configuration = object.getClass().getAnnotation(Configuration.class);
            if (Objects.isNull(configuration)) {
                return;
            }
            // 获取默认加载的属性文件
            String cValue = configuration.value();
            String fileName = StringUtil.isNotEmpty(profile) ? PropertiesUtil.getInstance().getProfileName(cValue, profile) : cValue;
            Map<String, String> propMap = PropertiesUtil.getInstance().loadPropMap(fileName);
            // 获取类字段对象
            Field[] fields = object.getClass().getDeclaredFields();
            for (Field field : fields) {
                // 获取字段上的注解
                Value value = field.getAnnotation(Value.class);
                if (Objects.isNull(value)) {
                    continue;
                }
                // 设置字段可编辑
                field.setAccessible(true);
                String vValue = value.value();
                if (Objects.nonNull(propMap) && propMap.size() > 0) {
                    // 给绑定指定属性值的指端赋值
                    if (propMap.containsKey(vValue)) {
                        String v = propMap.get(vValue);
                        field.set(object, v);
                    }
                }
            }
        } catch (IllegalAccessException e) {
            log.error("Class:{},Setter value error:{}", Setter.class.getName(), e.getMessage());
        }
    }

}
