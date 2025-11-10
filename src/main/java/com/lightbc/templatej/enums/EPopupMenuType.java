package com.lightbc.templatej.enums;

import com.lightbc.templatej.constant.TemplatePropConstant;

/**
 * 编辑器右键菜单枚举类型
 */
public enum EPopupMenuType implements TemplatePropConstant {
    CUSTOM_PREVIEW(0, DEFAULT_PROP_PREFIX + CUSTOM_PREVIEW_KEY + DEFAULT_SPLIT_VALUE),
    EXCLUDE_GLOBAL(1, DEFAULT_PROP_PREFIX + EXCLUDE_GLOBAL_KEY + DEFAULT_SPLIT_VALUE),
    SOURCE(2, DEFAULT_PROP_PREFIX + SOURCE_KEY + DEFAULT_SPLIT_VALUE);

    // 类型
    private int type;
    // 属性代码
    private String code;

    EPopupMenuType(int type, String code) {
        this.type = type;
        this.code = code;
    }

    public int getType() {
        return this.type;
    }

    public String getCode() {
        return this.code;
    }

    /**
     * 通过类型代码，获取属性代码
     *
     * @param type 类型
     * @return 属性代码
     */
    public static String getCodeByType(int type) {
        for (EPopupMenuType eType : EPopupMenuType.values()) {
            if (type == eType.getType()) {
                return eType.getCode();
            }
        }
        return null;
    }
}
