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



