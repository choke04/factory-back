export interface CompanyVO {
  /**
   * 公司id
   */
  companyId: string | number;

  /**
   * 公司名称
   */
  companyName: string;

  /**
   * 单价
   */
  unitPrice: number;

  /**
   * 商品名称
   */
  productName: string;

  /**
   * 物料编码
   */
  encode: string;
  attachment: string;
  attachmentUrl: string;
  dateTime: string;
}

export interface CompanyForm extends BaseEntity {
  /**
   * 公司id
   */
  companyId?: string | number;

  /**
   * 公司名称
   */
  companyName?: string;

  /**
   * 单价
   */
  unitPrice?: number;

  /**
   * 商品名称
   */
  productName?: string;

  /**
   * 物料编码
   */
  encode?: string;
  attachment: string;
  attachmentUrl: string;
  dateTime: string;

}

export interface CompanyQuery extends PageQuery {

  /**
   * 公司名称
   */
  companyName?: string;

  /**
   * 单价
   */
  unitPrice?: number;

  /**
   * 商品名称
   */
  productName?: string;

  /**
   * 物料编码
   */
  encode?: string;

    /**
     * 日期范围参数
     */
    params?: any;
  attachment: string;
  attachmentUrl: string;
  dateTime: string;
}



