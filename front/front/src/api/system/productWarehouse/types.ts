export interface ProductWarehouseVO {
  /**
   * 产品id
   */
  productId: string | number;

  /**
   * 产品编码
   */
  productCode: string;

  /**
   * 产品名称
   */
  productName: string;

  /**
   * 产品分类
   */
  productType: string;

  /**
   * 库存数量
   */
  inventoryQuantity: number;

  /**
   * 备注
   */
  remark: string;

  /**
   * 合同编号
   */
  contractNumber: string;

  /**
   * 是否入库
   */
  flag: string;

}

export interface ProductWarehouseForm extends BaseEntity {
  /**
   * 产品id
   */
  productId?: string | number;

  /**
   * 产品编码
   */
  productCode?: string;

  /**
   * 产品名称
   */
  productName?: string;

  /**
   * 产品分类
   */
  productType?: string;

  /**
   * 库存数量
   */
  inventoryQuantity?: number;

  /**
   * 备注
   */
  remark?: string;

  /**
   * 合同编号
   */
  contractNumber?: string;
  /**
   * 是否入库
   */
  flag: string;

}

export interface ProductWarehouseQuery extends PageQuery {

  /**
   * 产品编码
   */
  productCode?: string;

  /**
   * 产品名称
   */
  productName?: string;

  /**
   * 产品分类
   */
  productType?: string;

  /**
   * 合同编号
   */
  contractNumber?: string;

    /**
     * 日期范围参数
     */
    params?: any;
  /**
   * 是否入库
   */
  flag: string;
}



