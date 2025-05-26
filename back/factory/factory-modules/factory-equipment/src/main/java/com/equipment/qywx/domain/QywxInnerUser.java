package com.equipment.qywx.domain;


import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
public class QywxInnerUser {


    private Integer id;
    private String corpId;
    private String userId;
    private String name;
    private String mobile;
    private String avatar;
    private String qrCode;
    private Integer status;
    private QywxInnerCompany company;
    private List<QywxInnerDepartment> departmentList;
    private Integer userType;

}
