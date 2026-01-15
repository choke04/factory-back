export interface OrderVO {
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
   * 开票数量
   */
  payNumber?: number;
  /**
   * 付款金额
   */
  payMoney?: number;

  /**
   * 付款时间
   */
  payMoneyTime?: string;
  /**
   * 发货时间
   */
  shipmentsTime?: string;

  /**
   * 发货数量
   */
  shipmentsNumber: number;
  /*
  * 单个重量
  * */
  weight: number;

  /**
   * 经办人
   */
  handlerId:string;
  handlerName:string;

  /**
   * 备注
   */
  remark: string;

  /**
   * 材质
   */
  rawMaterials: string;
  /**
   * 物料号
   */
  encode: string;

  /**
   * 交货时间
   */
  deliveryTime: string;

  /**
   * 下单时间
   */
  createTime: string;

  /**
   * 单价
   */
  contractAmount: number;

  /**
   * 附件id
   */
  attachment: string;
  drawingName: string;
  drawingVersion: string;

  /**
   * 审核人
   */
  reviewerId: string;
  reviewer: string;

  /**
   * 审核状态
   */
  reviewStatus: string;

  /**
   * 订单状态
   */
  orderStatus: number;

  /**
   * 订单类型：1自制；2外协
   */
  orderType: number;

  /**
   * 生产线
   */
  productionType: number;

  /**
   * 生产线名称
   */
  productionTypeName: string;

  /**
   * 生产状态
   */
  productionStatus: number;

  /**
   * 附件_url
   */
  attachmentUrl: string;

  /**
   * 是否加急
   */
  flag?: string;

  /**
   * 加急时间
   */
  flagTime?: string;

  /*
   * 原材料附件
   * */
  rawMaterialsFile?:String;

  /*
   * 原材料附件url
   * */
  rawMaterialsUrl?:String;
  /*
   * 成品附件
   * */
  finishedProductFile?:String;

  /*
   * 成品附件url
   * */
  finishedProductUrl?:String;

  /**
   * 检验数量
   * */
  checkNumber?:number;
  checkNoNumber?:number;

  /**
   * 采购数量
   * */
  byNumber?:number;
  /**
   * 可采购数量
   * */
  checkByNum?:number;

  /**
   * 库存
   * */
  inventoryQuantity?:number;

  /**
   * 方案申请人
   */
  schemeApplicantList?:String;
  applicantNameList?:String;

}

export interface OrderForm extends BaseEntity {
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
  /*
  * 单个重量
  * */
  weight?: number;
  /**
   * 开票数量
   */
  payNumber?: number;
  /**
   * 付款金额
   */
  payMoney?: number;

  /**
   * 付款时间
   */
  payMoneyTime?: string;
  /**
   * 发货时间
   */
  shipmentsTime?: string;
  /**
   * 发货数量
   */
  shipmentsNumber?: number;

  /**
   * 经办人
   */
  handlerId?: string;
  handlerName?: string;

  /**
   * 备注
   */
  remark?: string;

  /**
   * 材质
   */
  rawMaterials?: string;
  /**
   * 物料号
   */
  encode?: string;

  /**
   * 交货时间
   */
  deliveryTime?: string;

  /**
   * 下单时间
   */
  createTime?: string;

  /**
   * 单价
   */
  contractAmount?: number;

  /**
   * 附件id
   */
  attachment?: string;

  /**
   * 审核人
   */
  reviewerId?: string;
  reviewer?: string;

  /**
   * 审核状态
   */
  reviewStatus?: string;

  /**
   * 订单状态
   */
  orderStatus?: number;

  /**
   * 订单类型：1自制；2外协
   */
  orderType?: number;

  /**
   * 生产线
   */
  productionType?: number;

  /**
   * 生产状态
   */
  productionStatus?: number;

  /**
   * 附件_url
   */
  attachmentUrl?: string;
  drawingName?: string;
  drawingVersion?: string;
  /**
   * 是否加急
   */
  flag?: string;

  /**
   * 加急时间
   */
  flagTime?: string;

  /*
  * 原材料附件
  * */
  rawMaterialsFile?:String;

  /*
   * 原材料附件url
   * */
  rawMaterialsUrl?:String;
  /*
   * 成品附件
   * */
  finishedProductFile?:String;

  /*
   * 成品附件url
   * */
  finishedProductUrl?:String;

  /**
   * 检验数量
   * */
  checkNumber?:number;
  alreadyCheckNumber?:number;
  checkNoNumber?:number;

  /**
   * 采购数量
   * */
  byNumber?:number;
  /**
   * 可采购数量
   * */
  checkByNum?:number;

  /**
   * 库存
   * */
  inventoryQuantity?:number;

}

export interface OrderQuery extends PageQuery {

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
  /*
  * 单个重量
  * */
  weight?: number;
  /**
   * 开票数量
   */
  payNumber?: number;
  /**
   * 付款金额
   */
  payMoney?: number;

  /**
   * 付款时间
   */
  payMoneyTime?: string;
  /**
   * 发货时间
   */
  shipmentsTime?: string;
  /**
   * 发货数量
   */
  shipmentsNumber?: number;


  /**
   * 经办人
   */
  handlerId?: string;
  handlerName?: string;

  /**
   * 材质
   */
  rawMaterials?: string;
  /**
   * 物料号
   */
  encode?: string;

  /**
   * 交货时间
   */
  deliveryTime?: string;

  /**
   * 下单时间
   */
  createTime: string;

  /**
   * 单价
   */
  contractAmount?: number;

  /**
   * 审核人
   */
  reviewerId?: string;
  reviewer?: string;

  /**
   * 审核状态
   */
  reviewStatus?: string;

  /**
   * 订单状态
   */
  orderStatus?: number;

  /**
   * 订单类型：1自制；2外协
   */
  orderType?: number;

  /**
   * 生产线
   */
  productionType?: number;

  /**
   * 生产状态
   */
  productionStatus?: number;

    /**
     * 日期范围参数
     */
    params?: any;
  /**
   * 是否加急
   */
  flag?: string;

  /**
   * 加急时间
   */
  flagTime?: string;

  /*
  * 原材料附件
  * */
  rawMaterialsFile?:String;

  /*
   * 原材料附件url
   * */
  rawMaterialsUrl?:String;
  /*
   * 成品附件
   * */
  finishedProductFile?:String;

  /*
   * 成品附件url
   * */
  finishedProductUrl?:String;
  /**
   * 检验数量
   * */
  checkNumber?:number;

  /**
   * 采购数量
   * */
  byNumber?:number;
  /**
   * 可采购数量
   * */
  checkByNum?:number;

  /**
   * 库存
   * */
  inventoryQuantity?:number;
}



