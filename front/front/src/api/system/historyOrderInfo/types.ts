export interface HistoryOrderInfoVO {
  /**
   * 历史id
   */
  historyId: string | number;

  /**
   * 订单id
   */
  orderId: string | number;

  /**
   * 流程id
   */
  schemeId: string | number;

  /**
   * 流程审核人
   */
  schemeAuditor: number;

  /**
   * 流程审核人名称
   */
  auditorName: string;

  /**
   * 流程申请人名称
   */
  applicantNameList: string;

  /**
   * 默认申请人
   */
  schemeApplicant: string;

  /**
   * 流程名称
   */
  schemeName: string;
  /**
   * 流程工序
   */
  sort: number;
  /**
   * 已申请数量
   */
  applicantAllNum: number;
  /**
   * 订单数量
   */
  quantity: number;
  /**
   * 单个重量
   */
  weight: number;
  /**
   * 流程状态
   */
  isEnable: string;
  /**
   * 需求数量
   */
  productNum: number;
}

export interface HistoryOrderInfoForm extends BaseEntity {
  /**
   * 历史id
   */
  historyId?: string | number;

  /**
   * 流程名称
   */
  schemeName?: string;

  /**
   * 流程工序
   */
  sort?: number;

  /**
   * 流程审核人
   */
  schemeAuditor?: number;

  /**
   * 默认申请人
   */
  schemeApplicant?: string;

}

export interface HistoryOrderInfoQuery extends PageQuery {

  /**
   * 订单id
   */
  orderId?: string | number;

  /**
   * 流程审核人
   */
  schemeAuditor?: number;

  /**
   * 默认申请人
   */
  schemeApplicant?: string;

    /**
     * 日期范围参数
     */
    params?: any;
}



