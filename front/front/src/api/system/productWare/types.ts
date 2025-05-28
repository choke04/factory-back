export interface ProductWareVO {
  /**
   * 生产记录id
   */
  productSchemeId: string | number;

  /**
   * 订单ID
   */
  orderId: string | number;

  /**
   * 合同编号
   */
  contractNumber: string;

  /**
   * 商品名称
   */
  productName: string;

  /**
   * 数量
   */
  quantity: number;

  /**
   * 是否已入库
   */
  flag: string;

}

export interface ProductWareForm extends BaseEntity {
  /**
   * 生产记录id
   */
  productSchemeId?: string | number;

  /**
   * 订单ID
   */
  orderId?: string | number;

  /**
   * 合同编号
   */
  contractNumber?: string;

  /**
   * 商品名称
   */
  productName?: string;

  /**
   * 数量
   */
  quantity?: number;

  /**
   * 是否已入库
   */
  flag?: string;

}

export interface ProductWareQuery extends PageQuery {

  /**
   * 合同编号
   */
  contractNumber?: string;

  /**
   * 商品名称
   */
  productName?: string;

  /**
   * 是否已入库
   */
  flag?: string;

    /**
     * 日期范围参数
     */
    params?: any;
}



