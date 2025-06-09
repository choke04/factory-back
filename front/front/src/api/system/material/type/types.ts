export interface MaterialTypeVO extends BaseEntity {
  materialId: number | string;
  materialName: string;
  materialType: string;
  remark: string;
}

export interface MaterialTypeForm {
  materialId: number | string | undefined;
  materialName: string;
  materialType: string;
  remark: string;
}

export interface MaterialTypeQuery extends PageQuery {
  materialName: string;
  materialType: string;
}
