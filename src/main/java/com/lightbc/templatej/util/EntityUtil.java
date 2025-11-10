package com.lightbc.templatej.util;

import lombok.extern.slf4j.Slf4j;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.util.Map;

/**
 * 实体类处理工具类
 *
 * @param <T> 处理对象
 */
@Slf4j
public class EntityUtil<T> {
    private Object obj;
    private Class<T> tClass;

    public EntityUtil(Object obj, Class<T> tClass) {
        this.obj = obj;
        this.tClass = tClass;
    }

    /**
     * 获取处理对象
     *
     * @return 处理对象
     */
    public T getObj() {
        T t = null;
        try {
            // 实例化对象
            t = getInstance();
            if (obj instanceof Map) {// map
                // 获取类字段
                Field[] fields = this.tClass.getDeclaredFields();
                for (Field field : fields) {
                    // 设置字段可编辑
                    field.setAccessible(true);
                    String name = field.getName();
                    Map map = (Map) obj;
                    // 字段赋值（map中key值与类字段名称相同，则进行赋值操作）
                    if (map.containsKey(name)) {
                        String v = String.valueOf(map.get(name));
                        field.set(t, v);
                    }
                }
            }
        } catch (IllegalAccessException | InstantiationException e) {
            log.error("Class:{},Error:{}", EntityUtil.class.getName(), e.getMessage());
        } finally {
            return t;
        }
    }


    /**
     * 获取实例对象
     *
     * @return 实例对象
     * @throws NoSuchMethodException     e
     * @throws IllegalAccessException    e
     * @throws InvocationTargetException e
     * @throws InstantiationException    e
     */
    private T getInstance() throws NoSuchMethodException, IllegalAccessException, InvocationTargetException, InstantiationException {
        Constructor<?> constructor = this.tClass.getConstructor();
        return (T) constructor.newInstance();
    }
}
