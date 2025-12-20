export interface PurchaseRecordsVO {
  /**
   * 采购记录id
   */
  purchaseRecordsId: string | number;

  /**
   * 订单ID
   */
  orderId: string | number;

  /**
   * 合同编号
   */
  contractNumber: string;

  /**
   * 物料号
   */
  encode: string;

  /**
   * 商品名称
   */
  productName: string;

  /**
   * 数量
   */
  quantity: number;

  /**
   * 公司名称
   */
  companyName: string;

  /**
   * 单价
   */
  unitPrice: number;

  /**
   * 总价
   */
  price: number;
  /**
   * 是否入库
   */
  flag?: string;
  /*
 * 成品附件
 * */
  finishedProductFile?:String;

  /*
   * 成品附件url
   * */
  finishedProductUrl?:String;

}

export interface PurchaseRecordsForm extends BaseEntity {
  /**
   * 采购记录id
   */
  purchaseRecordsId?: string | number;

  /**
   * 订单ID
   */
  orderId?: string | number;

  /**
   * 合同编号
   */
  contractNumber?: string;

  /**
   * 物料号
   */
  encode?: string;

  /**
   * 商品名称
   */
  productName?: string;

  /**
   * 数量
   */
  quantity?: number;

  /**
   * 公司名称
   */
  companyName?: string;

  /**
   * 是否入库
   */
  flag?: string;

  /**
   * 单价
   */
  unitPrice?: number;

  /**
   * 总价
   */
  price?: number;

  /*
 * 成品附件
 * */
  finishedProductFile?:String;

  /*
   * 成品附件url
   * */
  finishedProductUrl?:String;
  byNumber?:number;
  checkNumber?:number;


}

export interface PurchaseRecordsQuery extends PageQuery {

  /**
   * 合同编号
   */
  contractNumber?: string;

  /**
   * 物料号
   */
  encode?: string;

  /**
   * 商品名称
   */
  productName?: string;

  /**
   * 公司名称
   */
  companyName?: string;
  /**
   * 是否入库
   */
  flag?: string;

    /**
     * 日期范围参数
     */
    params?: any;

  /*
* 成品附件
* */
  finishedProductFile?:String;

  /*
   * 成品附件url
   * */
  finishedProductUrl?:String;
}



