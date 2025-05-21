export interface WarehouseVO {
  /**
   * 材料id
   */
  materialId: string | number;

  /**
   * 材料编码
   */
  materialCode: string;

  /**
   * 材料名称
   */
  materialName: string;

  /**
   * 材料分类
   */
  materialType: string;

  /**
   * 库存数量
   */
  inventoryQuantity: number;

  /**
   * 备注
   */
  remark: string;

}

export interface WarehouseForm extends BaseEntity {
  /**
   * 材料id
   */
  materialId?: string | number;

  /**
   * 材料编码
   */
  materialCode?: string;

  /**
   * 材料名称
   */
  materialName?: string;

  /**
   * 材料分类
   */
  materialType?: string;

  /**
   * 库存数量
   */
  inventoryQuantity?: number;

  /**
   * 备注
   */
  remark?: string;

}

export interface WarehouseQuery extends PageQuery {

  /**
   * 材料编码
   */
  materialCode?: string;

  /**
   * 材料名称
   */
  materialName?: string;

  /**
   * 材料分类
   */
  materialType?: string;

    /**
     * 日期范围参数
     */
    params?: any;
}



