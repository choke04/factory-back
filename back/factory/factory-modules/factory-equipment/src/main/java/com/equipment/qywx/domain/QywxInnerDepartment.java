package com.equipment.qywx.domain;

import lombok.Data;

@Data
public class QywxInnerDepartment {

    private Long id;
    private String corpId;
    private String departmentId;
    private String name;
    private String nameEn;
    private String parentid;
    private Integer Order;
    private Integer status;
}
