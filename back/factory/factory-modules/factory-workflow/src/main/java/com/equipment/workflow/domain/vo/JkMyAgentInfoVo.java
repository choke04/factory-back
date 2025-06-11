package com.equipment.workflow.domain.vo;

import com.equipment.common.translation.annotation.Translation;
import com.equipment.common.translation.constant.TransConstant;
import com.equipment.workflow.common.constant.FlowConstant;
import lombok.Data;

import java.util.Date;

/**
 * 流程实例视图
 *
 * @author xzl
 */
@Data
public class JkMyAgentInfoVo {

    /**
     * 订单id
     */
    private Long orderId;
    /**
     * 订单合同编号
     */
    private String contractNumber;
    /**
     * 订单名称
     */
    private String productName;
    /**
     * 申请数量
     */
    private Integer applicantNum;
    /**
     * 申请附件
     */
    private String applicantOssId;
    /**
     * 申请凭证Url
     */
    @Translation(type = TransConstant.OSS_ID_TO_URL, mapper = "applicantOssId")
    private String applicantOssUrl;

    /**
     * 审核附件
     */
    private String auditOssId;
    /**
     * 审核凭证Url
     */
    @Translation(type = TransConstant.OSS_ID_TO_URL, mapper = "auditOssId")
    private String auditOssUrl;
    /**
     * 审核原因
     */
    private String auditReason;
    /**
     * 签名
     */
    private String auditSignature;
    /**
     * 申请人签名
     */
    private String applicantSignature;

    /**
     * 申请时间
     */
    private Date applicantTime;
    /**
     * 任务名称
     */
    private String schemeName;
    /**
     * 任务id
     */
    private Long historySchemeId;

    private Long id;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;

    /**
     * 租户ID
     */
    private String tenantId;

    /**
     * 删除标记
     */
    private String delFlag;

    /**
     * 对应flow_definition表的id
     */
    private Long definitionId;

    /**
     * 流程定义名称
     */
    private String flowName;

    /**
     * 流程定义编码
     */
    private String flowCode;

    /**
     * 业务id
     */
    private String businessId;

    /**
     * 节点类型（0开始节点 1中间节点 2结束节点 3互斥网关 4并行网关）
     */
    private Integer nodeType;

    /**
     * 流程节点编码   每个流程的nodeCode是唯一的,即definitionId+nodeCode唯一,在数据库层面做了控制
     */
    private String nodeCode;

    /**
     * 流程节点名称
     */
    private String nodeName;

    /**
     * 流程变量
     */
    private String variable;

    /**
     * 流程状态（0待提交 1审批中 2 审批通过 3自动通过 8已完成 9已退回 10失效）
     */
    private String flowStatus;

    /**
     * 流程状态
     */
    private String flowStatusName;

    /**
     * 流程激活状态（0挂起 1激活）
     */
    private Integer activityStatus;

    /**
     * 审批表单是否自定义（Y是 N否）
     */
    private String formCustom;

    /**
     * 审批表单路径
     */
    private String formPath;

    /**
     * 扩展字段，预留给业务系统使用
     */
    private String ext;

    /**
     * 流程定义版本
     */
    private String version;

    /**
     * 创建者
     */
    private String createBy;

    /**
     * 申请人
     */
    @Translation(type = TransConstant.USER_ID_TO_NICKNAME, mapper = "createBy")
    private String createByName;

    /**
     * 流程分类id
     */
    private String category;

    /**
     * 流程分类名称
     */
    @Translation(type = FlowConstant.CATEGORY_ID_TO_NAME, mapper = "category")
    private String categoryName;

}
