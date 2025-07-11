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
    private String email;
    private String avatar;
    private String qrCode;
    private Integer status;
    private String isleader;
    private String main_department;
    //当前部门内是否为领导
    private String[] is_leader_in_dept;
    private QywxInnerCompany company;
    private List<String> department;
    private String open_userid;
    private Integer userType;

}
