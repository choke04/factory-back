<template>
  <div class="p-2">
    <transition :enter-active-class="proxy?.animate.searchAnimate.enter" :leave-active-class="proxy?.animate.searchAnimate.leave">
      <div v-show="showSearch" class="mb-[10px]">
        <el-card shadow="hover">
          <el-form ref="queryFormRef" :model="queryParams" :inline="true">
            <el-form-item label="合同编号" prop="contractNumber">
              <el-input v-model="queryParams.contractNumber" placeholder="请输入合同编号" clearable @keyup.enter="handleQuery" />
            </el-form-item>
            <el-form-item label="商品名称" prop="productName">
              <el-input v-model="queryParams.productName" placeholder="请输入商品名称" clearable @keyup.enter="handleQuery" />
            </el-form-item>
            <el-form-item label="经办人" prop="handlerId">
              <el-badge :value="userSelectCount1" :max="10" class="item" v-model="queryParams.handlerId">
                <el-button v-model="queryParams.handlerId" type="primary" @click="openUserSelect1">选择经办人 </el-button>
              </el-badge>
            </el-form-item>
            <el-form-item label="材质" prop="rawMaterials">
              <el-input v-model="queryParams.rawMaterials" placeholder="请输入材质" clearable @keyup.enter="handleQuery" />
            </el-form-item>
            <el-form-item label="交货时间" style="width: 308px">
              <el-date-picker
                v-model="dateRangeDeliveryTime"
                value-format="YYYY-MM-DD HH:mm:ss"
                type="daterange"
                range-separator="-"
                start-placeholder="开始日期"
                end-placeholder="结束日期"
                :default-time="[new Date(2000, 1, 1, 0, 0, 0), new Date(2000, 1, 1, 23, 59, 59)]"
              />
            </el-form-item>
            <el-form-item label="订单类型" prop="orderType">
              <el-select v-model="queryParams.orderType" placeholder="请选择订单类型" clearable>
                <el-option v-for="dict in order_type" :key="dict.value" :label="dict.label" :value="dict.value" />
              </el-select>
            </el-form-item>
            <el-form-item label="生产线" prop="productionType">
              <el-select v-model="queryParams.productionType" placeholder="请选择生产线">
                <el-option v-for="dict in productList" :key="dict.productId" :label="dict.productName" :value="dict.productId"></el-option>
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
              <el-button icon="Refresh" @click="resetQuery">重置</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </div>
    </transition>

    <el-card shadow="never">
      <el-table v-loading="loading" :data="orderList" @selection-change="handleSelectionChange"
                header-row-class-name="sticky-header"
                :max-height="tableMaxHeight"
                style="overflow: auto;">
        <el-table-column label="操作" align="center" width="180">
          <template #default="scope">
            <el-tooltip content="采购材料" placement="top">
              <el-button
                link
                type="primary"
                icon="Plus"
                @click="handleAudit(scope.row, '采购材料')"
                v-if="shouldShowButton2(scope.row)"
                v-hasPermi="['system:order:cgcl']"
              ></el-button>
            </el-tooltip>
            <el-tooltip content="来料检验" placement="top">
              <el-button
                link
                type="primary"
                icon="Edit"
                @click="handleAudit(scope.row, '来料检验')"
                v-if="shouldShowButton3(scope.row)"
                v-hasPermi="['system:order:lljy']"
              ></el-button>
            </el-tooltip>
            <el-tooltip content="投入生产" placement="top">
              <el-button
                link
                type="primary"
                icon="Edit"
                @click="handleAudit(scope.row, '投入生产')"
                v-if="shouldShowButton10(scope.row)"
                v-hasPermi="['system:order:trsc']"
              ></el-button>
            </el-tooltip>
            <el-tooltip content="采购成品" placement="top">
              <el-button
                link
                type="primary"
                icon="Edit"
                @click="handleAudit(scope.row, '采购成品')"
                v-if="shouldShowButton1(scope.row)"
                v-hasPermi="['system:order:cgcp']"
              ></el-button>
            </el-tooltip>

            <el-tooltip content="发起采购" placement="top">
              <el-button
                link
                v-if="shouldShowButton(scope.row)"
                type="primary"
                icon="Plus"
                @click="handleAdd(scope.row)"
                v-hasPermi="['system:order:fqcg']"
              ></el-button>
            </el-tooltip>
          </template>
        </el-table-column>
        <el-table-column label="合同编号" align="center" prop="contractNumber" />
        <el-table-column label="行号" align="center" prop="line" />
        <el-table-column label="物料号" align="center" prop="encode"  width="110"/>
        <el-table-column label="商品名称" align="center" prop="productName" />
        <el-table-column label="数量" align="center" prop="quantity" />
        <el-table-column label="单价" align="center" prop="contractAmount" width="100" />
        <el-table-column label="经办人" align="center" prop="handlerName" />
        <el-table-column label="交货时间" align="center" prop="deliveryTime" width="100">
          <template #default="scope">
            <span>{{ parseTime(scope.row.deliveryTime, '{y}-{m}-{d}') }}</span>
          </template>
        </el-table-column>

        <el-table-column label="材质" align="center" prop="rawMaterials" width="140" show-overflow-tooltip/>
        <el-table-column label="原料合格证" align="center" prop="rawMaterialsUrl" width="100">
          <template #default="scope">
            <fileUpload2 v-model="scope.row.rawMaterialsFile" />
          </template>
        </el-table-column>
        <!--        <el-table-column label="产品合格证" align="center" prop="finishedProductUrl" width="100">-->
        <!--          <template #default="scope">-->
        <!--            <image-preview :src="scope.row.finishedProductUrl" :width="50" :height="50"/>-->
        <!--          </template>-->
        <!--        </el-table-column>-->
        <el-table-column label="审核人" align="center" prop="reviewer" />
        <el-table-column label="审核状态" align="center" prop="reviewStatus" />
        <el-table-column label="订单状态" align="center" prop="orderStatus">
          <template #default="scope">
            <dict-tag :options="order_status" :value="scope.row.orderStatus" />
          </template>
        </el-table-column>
        <el-table-column label="订单类型" align="center" prop="orderType">
          <template #default="scope">
            <dict-tag :options="order_type" :value="scope.row.orderType" />
          </template>
        </el-table-column>
        <el-table-column label="生产线" align="center" prop="productionTypeName" />
        <el-table-column label="生产状态" align="center" prop="productionStatus">
          <template #default="scope">
            <dict-tag :options="production_status" :value="scope.row.productionStatus" />
          </template>
        </el-table-column>
        <el-table-column label="备注" align="center" prop="remark" />
      </el-table>

      <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" @pagination="getList" />
    </el-card>

    <el-dialog :title="dialog.title" v-model="dialog.visible" width="500px" append-to-body>
      <el-form ref="orderFormRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="合同编号" prop="contractNumber">
          <el-input v-model="form.contractNumber" placeholder="请输入合同编号" readonly />
        </el-form-item>
        <el-form-item label="商品名称" prop="productName">
          <el-input v-model="form.productName" placeholder="请输入商品名称" readonly />
        </el-form-item>
        <el-form-item label="数量" prop="quantity">
          <el-input v-model="form.quantity" placeholder="请输入数量" readonly />
        </el-form-item>
        <el-form-item label="材质" prop="rawMaterials">
          <el-input v-model="form.rawMaterials" placeholder="请输入材质" readonly />
        </el-form-item>
        <el-form-item label="交货时间" prop="deliveryTime">
          <el-date-picker
            clearable
            v-model="form.deliveryTime"
            type="datetime"
            value-format="YYYY-MM-DD HH:mm:ss"
            placeholder="请选择交货时间"
            readonly
          >
          </el-date-picker>
        </el-form-item>
        <el-form-item label="单价" prop="contractAmount">
          <el-input v-model="form.contractAmount" placeholder="请输入单价" readonly />
        </el-form-item>
        <el-form-item label="订单类型" prop="orderType">
          <el-select v-model="form.orderType" placeholder="请选择订单类型" disabled>
            <el-option v-for="dict in order_type" :key="dict.value" :label="dict.label" :value="parseInt(dict.value)"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="生产线" prop="productionType" v-if="form.orderType===1">
          <el-select v-model="form.productionType" placeholder="请选择生产线" disabled>
            <el-option v-for="dict in productList" :key="dict.productId" :label="dict.productName" :value="dict.productId"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="订单状态" prop="reviewStatus">
          <el-select v-model="form.reviewStatus" placeholder="请选择订单状态">
            <el-option v-for="item in filteredReviewStatusOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>

        <el-form-item label="原材料合格证" prop="rawMaterialsFile" v-if="dialog.title == '来料检验'">
          <fileUpload v-model="form.rawMaterialsFile" />
        </el-form-item>

        <!--        <el-form-item label="产品合格证" prop="finishedProductFile" v-if="dialog.title=='来料检验'">-->
        <!--          <fileUpload v-model="form.finishedProductFile"/>-->
        <!--        </el-form-item>-->

        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" placeholder="请输入备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button :loading="buttonLoading" type="primary" @click="submitForm">确 定</el-button>
          <el-button @click="cancel">取 消</el-button>
        </div>
      </template>
    </el-dialog>
    <!-- 搜索经办人 -->
    <UserSelect ref="userSelectRef1" :multiple="true" :data="selectUserIds1" @confirm-call-back="userSelectCallBack1"></UserSelect>

    <!-- 添加或修改采购记录对话框 -->
    <el-dialog :title="dialog2.title" v-model="dialog2.visible" width="500px" append-to-body>
      <el-form ref="purchaseRecordsFormRef" :model="queryParams2" :rules="rules2" label-width="80px">
        <el-form-item label="合同编号" prop="contractNumber" aria-readonly="true">
          <el-input v-model="queryParams2.contractNumber" placeholder="请输入合同编号" readonly />
        </el-form-item>
        <el-form-item label="商品名称" prop="productName" aria-readonly="true">
          <el-input v-model="queryParams2.productName" placeholder="请输入商品名称" readonly />
        </el-form-item>
        <el-form-item label="公司名称" prop="companyName" aria-readonly="true">
          <el-input v-model="queryParams2.companyName" placeholder="请输入公司名称" readonly />
        </el-form-item>
        <el-form-item label="单价" prop="unitPrice" aria-readonly="true">
          <el-input v-model="queryParams2.unitPrice" placeholder="请输入单价" readonly />
        </el-form-item>
        <el-form-item label="数量" prop="quantity">
          <el-input v-model="queryParams2.quantity" placeholder="请输入数量" />
        </el-form-item>
        <el-form-item label="总价" prop="price" aria-readonly="true">
          <el-input v-model="computedPrice" placeholder="正在计算。。。" readonly />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button :loading="buttonLoading" type="primary" @click="submitForm2">确 定</el-button>
          <el-button @click="cancel2">取 消</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="Order" lang="ts">
import { listOrder, getOrder, updateOrder } from '@/api/system/order';
import { OrderVO, OrderQuery, OrderForm } from '@/api/system/order/types';
import { listProduct } from '@/api/system/product';
import { ProductVO } from '@/api/system/product/types';
import UserSelect from '@/components/UserSelect/index.vue';
import { UserVO } from '@/api/system/user/types';
import { listPurchaseRecords, addPurchaseRecords } from '@/api/system/purchaseRecords';
import { PurchaseRecordsQuery, PurchaseRecordsForm } from '@/api/system/purchaseRecords/types';
import { listCompany } from '@/api/system/company';
import { CompanyForm, CompanyQuery } from '@/api/system/company/types';
import fileUpload2 from '@/components/FileUpload/index2.vue';
//设置表格的最大高度
import { ref, onMounted } from 'vue';
const tableMaxHeight = ref('700px'); // 可以根据需要调整最大高度

//经办人窗口
const userSelectRef1 = ref<InstanceType<typeof UserSelect>>();
//经办人id
const selectUserIds1 = ref<Array<number | string>>([]);
//经办人选择数量
const userSelectCount1 = ref(0);

const { proxy } = getCurrentInstance() as ComponentInternalInstance;
const { order_status, production_status, order_type } = toRefs<any>(proxy?.useDict('order_status', 'production_status', 'order_type'));

const orderList = ref<OrderVO[]>([]);
const productList = ref<ProductVO[]>([]);
const buttonLoading = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref<Array<string | number>>([]);
const total = ref(0);
const dateRangeDeliveryTime = ref<[DateModelType, DateModelType]>(['', '']);

const queryFormRef = ref<OrderQuery>();
const orderFormRef = ref<OrderForm>();

const dialog = reactive<DialogOption>({
  visible: false,
  title: ''
});

const dialog2 = reactive<DialogOption>({
  visible: false,
  title: ''
});
const purchaseRecordsFormRef = ref<ElFormInstance>();

const initFormData: OrderForm = {
  orderId: undefined,
  contractNumber: undefined,
  productName: undefined,
  quantity: undefined,
  handlerId: undefined,
  remark: undefined,
  rawMaterials: undefined,
  deliveryTime: undefined,
  contractAmount: undefined,
  attachment: undefined,
  reviewerId: undefined,
  reviewStatus: '',
  orderStatus: undefined,
  orderType: undefined,
  productionType: undefined,
  productionStatus: undefined,
  attachmentUrl: undefined,
  rawMaterialsFile: undefined,
  rawMaterialsUrl: undefined,
  finishedProductFile: undefined,
  encode: undefined,
  finishedProductUrl: undefined
};
const data = reactive<PageData<OrderForm, OrderQuery>>({
  form: { ...initFormData },
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    contractNumber: undefined,
    productName: undefined,
    quantity: undefined,
    handlerId: undefined,
    rawMaterials: undefined,
    contractAmount: undefined,
    reviewerId: undefined,
    reviewStatus: '',
    orderStatus: undefined,
    orderType: undefined,
    productionType: undefined,
    productionStatus: undefined,
    encode: undefined,
    params: {
      deliveryTime: undefined
    }
  },
  rules: {}
});

const initFormData2: PurchaseRecordsForm = {
  purchaseRecordsId: undefined,
  orderId: undefined,
  contractNumber: undefined,
  productName: undefined,
  quantity: undefined,
  companyName: undefined,
  unitPrice: undefined,
  price: undefined,
  encode: undefined,
  flag: undefined
};
const data2 = reactive<PageData<PurchaseRecordsForm, PurchaseRecordsQuery>>({
  from2: { ...initFormData2 },
  queryParams2: {
    pageNum: 1,
    pageSize: 10,
    orderId: undefined,
    contractNumber: undefined,
    productName: undefined,
    quantity: undefined,
    companyName: undefined,
    unitPrice: undefined,
    price: undefined,
    encode: undefined,
    flag: undefined,
    params: {}
  },
  rules2: {
    companyName: [{ required: true, message: '公司名称不能为空', trigger: 'blur' }],
    quantity: [{ required: true, message: '数量不能为空', trigger: 'blur' }],
    unitPrice: [{ required: true, message: '单价不能为空', trigger: 'blur' }]
  }
});

const initFormData3: CompanyForm = {
  encode: undefined
};
const data3 = reactive<PageData<CompanyForm, CompanyQuery>>({
  form3: {...initFormData3},
  queryParams3: {
    companyName: undefined,
    productName: undefined,
    encode: undefined,
  },
  rules: {

  }
});

const { queryParams3, form3, rules3 } = toRefs(data3);
const {queryParams, form, rules} = toRefs(data);
const {queryParams2, form2,rules2} = toRefs(data2);
/**
 * 获取所有产品列表
 */
const getProductList = async () => {
  const res = await listProduct();
  productList.value = res.rows;
};

/** 查询俊凯-订单列表 */
const getList = async () => {
  orderList.value = [];
  loading.value = true;
  queryParams.value.params['flag'] = '3';
  proxy?.addDateRange(queryParams.value, dateRangeDeliveryTime.value, 'DeliveryTime');
  const res = await listOrder(queryParams.value);
  //循环校验.可优化
  for (let n = 0; n < res.total; n++) {
    queryParams2.value.encode = res.rows[n].encode;
    queryParams2.value.orderId = res.rows[n].orderId;
    queryParams2.value.contractNumber = res.rows[n].contractNumber;
    queryParams2.value.productName = res.rows[n].productName;
    const res2 = await listPurchaseRecords(queryParams2.value);
    if (res2.total === 0) {
      orderList.value.push(res.rows[n]);
    }
  }
  loading.value = false;
};

/** 取消按钮 */
const cancel = () => {
  reset();
  dialog.visible = false;
};

/** 表单重置 */
const reset = () => {
  form.value = { ...initFormData };
  orderFormRef.value?.resetFields();
  purchaseRecordsFormRef.value?.resetFields();
};

/** 搜索按钮操作 */
const handleQuery = () => {
  queryParams.value.pageNum = 1;
  getList();
};

/** 重置按钮操作 */
const resetQuery = () => {
  dateRangeDeliveryTime.value = ['', ''];
  queryFormRef.value?.resetFields();
  userSelectCount1.value = 0;
  handleQuery();
};

/** 审核按钮操作 */
const handleAudit = async (row?: OrderVO, orderStatus?: string) => {
  reset();
  const _orderId = row?.orderId || ids.value[0];
  const res = await getOrder(_orderId);
  res.data.reviewStatus = '';
  if (orderStatus === '投入生产') {
    res.data.orderStatus = 10;
  }
  Object.assign(form.value, res.data);
  dialog.visible = true;
  dialog.title = orderStatus;
};

/** 提交按钮 */
const submitForm = () => {
  orderFormRef.value?.validate(async (valid: boolean) => {
    if (valid) {
      buttonLoading.value = true;
      if (!form.value.reviewStatus) {
        form.value.reviewStatus = undefined;
      }
      await updateOrder(form.value).finally(() => (buttonLoading.value = false));
      proxy?.$modal.msgSuccess('操作成功');
      dialog.visible = false;
      await getList();
    }
  });
};

/** 提交按钮 */
const submitForm3 = async (reviewStatus: string) => {
  orderFormRef.value?.validate(async (valid: boolean) => {
    if (valid) {
      buttonLoading.value = true;
      form.value.reviewStatus = reviewStatus;
      await updateOrder(form.value).finally(() => (buttonLoading.value = false));
      proxy?.$modal.msgSuccess('操作成功');
      dialog.visible = false;
      await getList();
    }
  });
};

onMounted(() => {
  getList();
  getProductList();
});

//打开经办人选择
const openUserSelect1 = () => {
  userSelectRef1.value.open();
};

//确认选择申请人
const userSelectCallBack1 = (data: UserVO[]) => {
  userSelectCount1.value = 0;
  if (data && data.length > 0) {
    userSelectCount1.value = data.length;
    selectUserIds1.value = data.map((item) => item.userId).join(',');
    queryParams.value.handlerId = data.map((item) => item.userId);
  }
};

// 定义审核选项列表
const options = [
  { value: '采购材料', label: '采购材料' },
  { value: '来料检验', label: '来料检验' },
  { value: '生产', label: '生产' },
  { value: '采购成品', label: '采购成品' }
];

// 定义不同生产线的订单状态选项
const reviewStatusOptions = {
  typeA: [
    { value: '采购材料', label: '采购材料' }
  ],
  typeB: [{ value: '采购成品', label: '采购成品' }],
  typeC: [
    { value: '检验通过', label: '检验通过' },
    { value: '检验不通过', label: '检验不通过' }
  ],
  typeD: [{ value: '开始生产', label: '开始生产' }]
};
// 动态过滤订单状态选项
const filteredReviewStatusOptions = computed(() => {
  if (form.value.orderType === 1) {
    //审核通过
    if (form.value.orderStatus === 2) {
      return reviewStatusOptions.typeA;
    }
    if (form.value.orderStatus === 3) {
      return reviewStatusOptions.typeC;
    }
    if (form.value.orderStatus === 10) {
      return reviewStatusOptions.typeD;
    }
    return reviewStatusOptions.typeA;
  } else if (form.value.orderType === 2) {
    return reviewStatusOptions.typeB;
  }
  // 默认返回全部
  return options;
});

// 判断是否显示按钮的逻辑
const shouldShowButton = (row?: OrderVO) => {
  // 示例：仅当订单状态为 "采购中"且是“外协订单” 时显示按钮
  return row.orderStatus === 3 && row.orderType === 2;
};
const shouldShowButton1 = (row?: OrderVO) => {
  // 示例：仅当订单状态为 "审核通过"且是“外协订单” 时显示按钮
  return row.orderStatus === 2 && row.orderType === 2;
};
const shouldShowButton2 = (row?: OrderVO) => {
  // 示例：仅当订单状态为 审核通过，且是自制订单 时显示按钮
  return (row.orderStatus === 2 || row.orderStatus === 12) && row.orderType === 1;
};
const shouldShowButton3 = (row?: OrderVO) => {
  // 示例：仅当订单状态为 "采购中"时显示按钮
  return row.orderStatus === 3 && row.orderType === 1;
};
const shouldShowButton10 = (row?: OrderVO) => {
  // 示例：仅当订单状态为 来料检验时显示按钮
  return (row.orderStatus === 2 || row.orderStatus === 10) && row.orderType === 1;
};

/** 新增按钮操作 */
const handleAdd = async (row?: OrderVO) => {
  reset();
  //根据物料号查询公司相关信息

  queryParams3.value.encode = row?.encode;
  const res2 = await listCompany(queryParams3.value);
  if (res2.total === 0) {
    proxy?.$modal.msgError(row?.encode + '没有采购公司信息，请核实！');
    dialog2.visible = false;
  } else {
    queryParams2.value.companyName = res2.rows[0].companyName;
    queryParams2.value.unitPrice = res2.rows[0].unitPrice;

    queryParams2.value.encode = row?.encode;
    queryParams2.value.orderId = row?.orderId;
    queryParams2.value.contractNumber = row?.contractNumber;
    queryParams2.value.productName = row?.productName;
    const res = await listPurchaseRecords(queryParams2.value);
    if (res.total > 0) {
      proxy?.$modal.msgError('已经存在采购订单，请核实！');
      dialog2.visible = false;
    } else {
      dialog2.visible = true;
      dialog2.title = '添加采购记录';
    }
  }
};

/** 提交按钮 */
const submitForm2 = () => {
  purchaseRecordsFormRef.value?.validate(async (valid: boolean) => {
    if (valid) {
      buttonLoading.value = true;
      queryParams2.value.price = (queryParams2.value.quantity * queryParams2.value.unitPrice).toFixed(2);
      await addPurchaseRecords(queryParams2.value).finally(() => (buttonLoading.value = false));
      proxy?.$modal.msgSuccess('操作成功');
      dialog2.visible = false;
      await getList();
    }
  });
};
/** 取消按钮 */
const cancel2 = () => {
  reset();
  dialog2.visible = false;
};

setInterval(function () {
  getList();
  getProductList();
}, 10000); // 每10秒刷新一次

// 计算属性，用于计算开票金额
const computedPrice = computed(() => {
  return (queryParams2.value.quantity * queryParams2.value.unitPrice).toFixed(2);
});
</script>
