package com.lightbc.templatej.entity;

import lombok.Data;

/**
 * 数据库连接实体类
 */
@Data
public class Jdbc {
    // 用户名
    private String userName;
    // 密码
    private String password;
    // 数据库连接URL
    private String url;
    // 驱动类
    private String driver;
    // 数据库类型
    private String dbType;

    public Jdbc() {

    }

    public Jdbc(String userName, String password, String url, String driver, String dbType) {
        this.userName = userName;
        this.password = password;
        this.url = url;
        this.driver = driver;
        this.dbType = dbType;
    }
}
