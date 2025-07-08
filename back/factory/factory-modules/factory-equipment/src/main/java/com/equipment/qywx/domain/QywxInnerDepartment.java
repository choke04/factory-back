package com.equipment.qywx.domain;

import lombok.Data;

import java.util.List;

@Data
public class QywxInnerDepartment {

    private String id;
    private String corpId;
    private String departmentId;
    private String name;
    private String nameEn;
    private String parentid;
    private Integer order;
    private Integer status;
}
