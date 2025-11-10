package com.lightbc.templatej.entity;

import lombok.Data;

/**
 * 请求返回实体类
 *
 * @param <T> 返回数据
 */
@Data
public class Result<T> {
    // 返回状态，true-成功，false-失败
    private boolean bool;
    // 返回描述信息
    private String msg;
    // 返回数据
    private T data;
}
