export interface ProductSchemeVO {
  /**
   * 流程名称
   */
  schemeName: string;

  /**
   * 流程工序
   */
  sort: number;

  /**
   * 流程所属产品
   */
  productId: string | number;

  /**
   * 流程所属产品名称
   */
  productName: string;

  /**
   * 默认申请人
   */
  defaultApplicant: string;

    /**
   * 默认审核人
   */
  defaultAuditor: string;

  /**
   * 默认申请人名称
   */
  defaultApplicantNameList: string;

  /**
   * 默认审核人名称
   */
  defaultAuditorName: string;

}

export interface ProductSchemeForm extends BaseEntity {
  /**
   * 流程名称
   */
  schemeName?: string;

  /**
   * 流程工序
   */
  sort?: number;

  /**
   * 流程所属产品
   */
  productId?: string | number;

  /**
   * 默认申请人
   */
  defaultApplicant?: any[];

  /**
   * 默认审核人
   */
  defaultAuditor: string;

}

export interface ProductSchemeQuery extends PageQuery {

  /**
   * 流程名称
   */
  schemeName?: string;

  /**
   * 流程工序
   */
  sort?: number;

  /**
   * 流程所属产品
   */
  productId?: string | number;

  /**
   * 日期范围参数
   */
    params?: any;
}



