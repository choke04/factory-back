export interface AgentInfoVO {
  /**
   * 申请id
   */
  applicantId: string | number;

  /**
   * 流程id
   */
  historySchemeId: string | number;

  /**
   * 申请数量
   */
  applicantNum: number;

  /**
   * 申请凭证
   */
  applicantOssId: string | number;

  /**
   * 申请凭证Url
   */
  applicantOssIdUrl: string;
  /**
   * 申请凭证url
   */
  applicantOssUrl: string;

  /**
   * 申请凭证urlUrl
   */
  applicantOssUrlUrl: string;
  /**
   * 申请人id
   */
  applicantUserId: string | number;

  /**
   * 申请时间
   */
  applicantTime: string;

  /**
   * 审核状态
   */
  auditStatus: string;

}

export interface AgentVO {
  /**
   * 申请id
   */
  applicantId: string | number;

  /**
   * 流程id
   */
  historySchemeId: string | number;

  /**
   * 申请数量
   */
  applicantNum: number;

  /**
   * 申请凭证
   */
  applicantOssId: string | number;

  /**
   * 申请凭证Url
   */
  applicantOssIdUrl: string;
  /**
   * 申请凭证url
   */
  applicantOssUrl: string;

  /**
   * 申请凭证urlUrl
   */
  applicantOssUrlUrl: string;
  /**
   * 申请人id
   */
  applicantUserId: string | number;

  /**
   * 申请时间
   */
  applicantTime: string;

  /**
   * 审核状态
   */
  auditStatus: string;

  /**
   * 审核原因
   */
  auditReason?: string;
  /**
   * 审核凭证
   */
  auditOssId?: string | number;
  /**
   * 审核时间
   */
  auditTime?: string;
  /**
   * 审核人
   */
  auditUserId?: string | number;

}

export interface AgentInfoForm extends BaseEntity {
  /**
   * 申请id
   */
  applicantId?: string | number;

  /**
   * 流程id
   */
  historySchemeId?: string | number;
  /**
   * 流程名称
   */
  historySchemeName?: string;
  /**
   * 申请数量
   */
  applicantNum?: number;
  /**
   * 单件重量
   */
  applicantWeight?: number;

  /**
   * 总重
   */
  applicantTotalWeight?: number;

  /**
   * 申请凭证
   */
  applicantOssId?: string | number;

  /**
   * 申请凭证url
   */
  applicantOssUrl?: string;

  /**
   * 申请人id
   */
  applicantUserId?: string | number;

  /**
   * 申请时间
   */
  applicantTime?: string;

  /**
   * 审核状态
   */
  auditStatus: string;

}

export interface AgentForm extends BaseEntity {
  /**
   * 申请id
   */
  applicantId?: string | number;

  /**
   * 流程id
   */
  historySchemeId?: string | number;
  /**
   * 流程名称
   */
  historySchemeName?: string;
  /**
   * 申请数量
   */
  applicantNum?: number;

  /**
   * 申请凭证
   */
  applicantOssId?: string | number;

  /**
   * 申请凭证url
   */
  applicantOssUrl?: string;

  /**
   * 申请人id
   */
  applicantUserId?: string | number;

  /**
   * 申请时间
   */
  applicantTime?: string;

  /**
   * 审核状态
   */
  auditStatus: string;
  /**
   * 审核原因
   */
  auditReason?: string;
  /**
   * 审核凭证
   */
  auditOssId?: string | number;
  /**
   * 审核时间
   */
  auditTime?: string;
  /**
   * 审核人
   */
  auditUserId?: string | number;
}

export interface AgentInfoQuery extends PageQuery {

  /**
   * 流程id
   */
  historySchemeId?: string | number;

  /**
   * 申请数量
   */
  applicantNum?: number;

  /**
   * 申请凭证
   */
  applicantOssId?: string | number;

  /**
   * 申请凭证url
   */
  applicantOssUrl?: string;

  /**
   * 申请人id
   */
  applicantUserId?: string | number;

  /**
   * 申请时间
   */
  applicantTime?: string;

    /**
     * 日期范围参数
     */
    params?: any;
}



