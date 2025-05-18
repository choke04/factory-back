package com.equipment.config;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum Params {
    //启用状态
    ENABLE("1"),
    //禁用状态
    DISABLE("0"),

    //未删除
    NOT_DEL("0"),
    //已删除
    DEL("1"),
    ;
    private String key;
}
