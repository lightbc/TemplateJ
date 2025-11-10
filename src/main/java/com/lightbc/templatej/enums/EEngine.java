package com.lightbc.templatej.enums;

/**
 * 模板引擎枚举类型
 */
public enum EEngine {
    FREEMARKER("FreeMarker", "ft"),
    VELOCITY("Velocity", "vm");

    // 引擎名称
    private String engine;
    // 拓展类型
    private String type;

    EEngine(String engine, String type) {
        this.engine = engine;
        this.type = type;
    }

    public String getEngine() {
        return this.engine;
    }

    public String getType() {
        return this.type;
    }

    /**
     * 通过拓展类型，获取引擎名称
     *
     * @param type 拓展类
     * @return 引擎名称
     */
    public static String getEngine(String type) {
        for (EEngine ee : EEngine.values()) {
            if (type.equals(ee.getType())) {
                return ee.getEngine();
            }
        }
        return null;
    }

    /**
     * 通过引擎类型，获取拓展类型
     *
     * @param engine 引擎类型
     * @return 拓展类型
     */
    public static String getType(String engine) {
        for (EEngine ee : EEngine.values()) {
            if (engine.equals(ee.getEngine())) {
                return ee.getType();
            }
        }
        return null;
    }
}
