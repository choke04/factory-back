export interface MaterialDataQuery extends PageQuery {
  materialName: string;
  materialType: string;
  materialLabel: string;
}

export interface MaterialDataVO extends BaseEntity {
  materialCode: string;
  materialLabel: string;
  materialValue: string;
  cssClass: string;
  listClass: ElTagType;
  materialSort: number;
  remark: string;
}

export interface MaterialDataForm {
  materialType?: string;
  materialCode: string | undefined;
  materialLabel: string;
  materialValue: string;
  cssClass: string;
  listClass: ElTagType;
  materialSort: number;
  remark: string;
}
