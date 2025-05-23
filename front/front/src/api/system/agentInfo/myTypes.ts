export interface MyAgentInfoVO {

  /**
   * 流程id
   */
  historySchemeId: string | number;

  /**
   * 订单id
   */
  orderId: string | number;
  /**
   * 订单合同编号
   */
  contractNumber: string;
  /**
   * 产品名称
   */
  productName: string;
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
  applicantOssUrl: string;

  /**
   * 审核凭证
   */
  auditOssId: string | number;

  /**
   * 审核凭证Url
   */
  auditOssUrl: string;
  /**
   * 审核原因
   */
  auditReason: string;

  /**
   * 任务名称
   */
  schemeName: string;
  /**
   * 申请时间
   */
  applicantTime: string;

  /**
   * 审核状态
   */
  auditStatus: string;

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
export interface MyAgentInfoQuery extends PageQuery {
  /**
   * 订单合同编号
   */
  contractNumber: string;
  /**
   * 产品名称
   */
  productName: string;
  /**
   * 日期范围参数
   */
  params?: any;
  category?: string | number;
  nodeName?: string;
  flowCode?: string;
  flowName?: string;
  createByIds?: string[] | number[];
  businessId?: string;
}



