export interface ProductVO {
  /**
   * 产品id
   */
  productId: string | number;

  /**
   * 产品名称
   */
  productName: string;

  /**
   * 产品工序
   */
  schemeNames: string;
}

export interface ProductForm extends BaseEntity {
  /**
   * 产品id
   */
  productId?: string | number;

  /**
   * 产品名称
   */
  productName?: string;

  /**
   * 创建者
   */
  createBy?: number;

  /**
   * 创建时间
   */
  createTime?: string;

  /**
   * 创建部门
   */
  createDept?: number;

}

export interface ProductQuery extends PageQuery {

  /**
   * 产品名称
   */
  productName?: string;

    /**
     * 日期范围参数
     */
    params?: any;
}



