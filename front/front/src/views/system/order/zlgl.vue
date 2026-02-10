<template>
  <div class="p-2">
    <transition :enter-active-class="proxy?.animate.searchAnimate.enter"
      :leave-active-class="proxy?.animate.searchAnimate.leave">
      <div v-show="showSearch" class="mb-[10px]">
        <el-card shadow="hover">
          <el-form ref="queryFormRef" :model="queryParams" :inline="true">
            <el-form-item label="合同编号" prop="contractNumber">
              <el-input v-model="queryParams.contractNumber" placeholder="请输入合同编号" clearable
                @keyup.enter="handleQuery" />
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
            <el-form-item label="物料号" prop="encode">
              <el-input v-model="queryParams.encode" placeholder="请输入物料号" clearable
                        @keyup.enter="handleQuery"/>
            </el-form-item>
            <el-form-item label="交货时间" style="width: 308px">
              <el-date-picker v-model="dateRangeDeliveryTime" value-format="YYYY-MM-DD HH:mm:ss" type="daterange"
                range-separator="-" start-placeholder="开始日期" end-placeholder="结束日期"
                :default-time="[new Date(2000, 1, 1, 0, 0, 0), new Date(2000, 1, 1, 23, 59, 59)]" />
            </el-form-item>
            <el-form-item label="订单类型" prop="orderType">
              <el-select v-model="queryParams.orderType" placeholder="请选择订单类型" clearable>
                <el-option v-for="dict in order_type" :key="dict.value" :label="dict.label" :value="dict.value" />
              </el-select>
            </el-form-item>
            <el-form-item label="生产线" prop="productionType">
              <el-select v-model="queryParams.productionType" placeholder="请选择生产线">
                <el-option v-for="dict in productList" :key="dict.productId" :label="dict.productName"
                  :value="dict.productId"></el-option>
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

      <template #header>
        <el-row :gutter="10" class="mb8">
          <el-col :span="1.5">
            <el-button type="warning" plain icon="Download" @click="handleExport" >
              导出
            </el-button>
          </el-col>
          <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
        </el-row>
      </template>

      <el-table v-loading="loading" :data="orderList" @selection-change="handleSelectionChange"
        header-row-class-name="sticky-header" :max-height="tableMaxHeight" style="overflow: auto;">
        <el-table-column label="操作" align="center" width="100">
          <template #default="scope">
            <el-tooltip content="来料检验" placement="top">
              <el-button link type="primary" icon="Edit" @click="handleAudit(scope.row, '来料检验')"
                v-if="shouldShowButton3(scope.row)" v-hasPermi="['system:order:lljy']"></el-button>
            </el-tooltip>
            <el-tooltip content="采购检验" placement="top">
              <el-button link type="primary" icon="Edit" @click="handleAudit(scope.row, '采购检验')"
                v-if="shouldShowButton1(scope.row)" v-hasPermi="['system:order:cgcp']"></el-button>
            </el-tooltip>
            <el-tooltip content="成品检验" placement="top">
              <el-button link v-if="shouldShowButton(scope.row)" type="primary" icon="Edit"
                @click="handleAudit(scope.row, '成品检验')" v-hasPermi="['system:order:fqcg']"></el-button>
            </el-tooltip>
          </template>
        </el-table-column>
        <el-table-column label="合同编号" align="center" prop="contractNumber" />
        <el-table-column label="行号" align="center" prop="line" />
        <el-table-column label="物料号" align="center" prop="encode" width="110" />
        <el-table-column label="商品名称" align="center" prop="productName" />
        <el-table-column label="订单数量" align="center" prop="quantity" />
        <el-table-column label="采购/生产数量" align="center" prop="byNumber" width="110" />
        <el-table-column label="检验合格数量" align="center" prop="checkNumber" width="110"/>
        <el-table-column label="不合格数量" align="center" prop="checkNoNumber" width="110"/>
        <el-table-column label="单价" align="center" prop="contractAmount" width="100" />
        <el-table-column label="经办人" align="center" prop="handlerName" />
        <el-table-column label="交货时间" align="center" prop="deliveryTime" width="100">
          <template #default="scope">
            <span>{{ parseTime(scope.row.deliveryTime, '{y}-{m}-{d}') }}</span>
          </template>
        </el-table-column>

        <el-table-column label="材质" align="center" prop="rawMaterials" width="140" show-overflow-tooltip />
        <el-table-column label="原料合格证" align="center" prop="rawMaterialsUrl" width="100">
          <template #default="scope">
            <fileUpload2 v-model="scope.row.rawMaterialsFile" />
          </template>
        </el-table-column>
        <el-table-column label="产品合格证" align="center" prop="finishedProductUrl" width="100">
          <template #default="scope">
            <fileUpload2 v-model="scope.row.finishedProductFile" />
          </template>
        </el-table-column>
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

      <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum"
        v-model:limit="queryParams.pageSize" @pagination="getList" />
    </el-card>

    <el-dialog :title="dialog.title" v-model="dialog.visible" width="500px" append-to-body>
      <el-form ref="orderFormRef" :model="form" :rules="rules" label-width="110px">
        <el-form-item label="合同编号" prop="contractNumber">
          <el-input v-model="form.contractNumber" placeholder="请输入合同编号" readonly />
        </el-form-item>
        <el-form-item label="商品名称" prop="productName">
          <el-input v-model="form.productName" placeholder="请输入商品名称" readonly />
        </el-form-item>
        <el-form-item label="订单数量" prop="quantity">
          <el-input v-model="form.quantity" placeholder="请输入数量" readonly />
        </el-form-item>
        <el-form-item label="采购/生产数量" prop="byNumber">
          <el-input v-model.number="form.byNumber" placeholder="请输入数量" readonly/>
        </el-form-item>
        <el-form-item label="已通过检验数量" prop="alreadyCheckNumber">
          <el-input v-model.number="form.alreadyCheckNumber" placeholder="请输入数量" readonly/>
        </el-form-item>
        <el-form-item label="本次检验数量" prop="checkNumber">
          <el-input v-model.number="form.checkNumber" placeholder="请输入数量" />
        </el-form-item>
        <el-form-item label="材质" prop="rawMaterials">
          <el-input v-model="form.rawMaterials" placeholder="请输入材质" readonly />
        </el-form-item>
        <el-form-item label="交货时间" prop="deliveryTime">
          <el-date-picker clearable v-model="form.deliveryTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss"
            placeholder="请选择交货时间" readonly>
          </el-date-picker>
        </el-form-item>
        <el-form-item label="单价" prop="contractAmount">
          <el-input v-model="form.contractAmount" placeholder="请输入单价" readonly />
        </el-form-item>
        <el-form-item label="订单类型" prop="orderType">
          <el-select v-model="form.orderType" placeholder="请选择订单类型" disabled>
            <el-option v-for="dict in order_type" :key="dict.value" :label="dict.label"
              :value="parseInt(dict.value)"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="生产线" prop="productionType" v-if="form.orderType===1">
          <el-select v-model="form.productionType" placeholder="请选择生产线" disabled>
            <el-option v-for="dict in productList" :key="dict.productId" :label="dict.productName"
              :value="dict.productId"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="订单状态" prop="orderStatus">
          <el-select v-model="form.orderStatus" placeholder="请选择订单状态">
            <el-option v-for="item in filteredReviewStatusOptions" :key="item.value" :label="item.label"
              :value="item.value" />
          </el-select>
        </el-form-item>

        <el-form-item label="原材料合格证" prop="rawMaterialsFile" v-if="dialog.title == '来料检验'">
          <fileUpload v-model="form.rawMaterialsFile" />
        </el-form-item>

        <el-form-item label="产品合格证" prop="finishedProductFile" v-if="dialog.title=='采购检验'">
          <fileUpload v-model="form.finishedProductFile" />
        </el-form-item>
        <el-form-item label="产品合格证" prop="finishedProductFile" v-if="dialog.title=='成品检验'">
          <fileUpload v-model="form.finishedProductFile" />
        </el-form-item>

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
    <UserSelect ref="userSelectRef1" :multiple="true" :data="selectUserIds1" @confirm-call-back="userSelectCallBack1">
    </UserSelect>

  </div>
</template>

<script setup name="Order" lang="ts">
  import { listOrder, getOrder, updateOrder } from '@/api/system/order';
  import { OrderVO, OrderQuery, OrderForm } from '@/api/system/order/types';
  import { listProduct } from '@/api/system/product';
  import { ProductVO } from '@/api/system/product/types';
  import UserSelect from '@/components/UserSelect/index.vue';
  import { UserVO } from '@/api/system/user/types';
  import { PurchaseRecordsQuery, PurchaseRecordsForm } from '@/api/system/purchaseRecords/types';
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

  const purchaseRecordsFormRef = ref<ElFormInstance>();

  const initFormData : OrderForm = {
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
    finishedProductUrl: undefined,
    alreadyCheckNumber: undefined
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
    rules: {
      checkNumber: [
        { required: true, message: '请输入检验数量', trigger: 'blur' },
        {
          validator: (rule, value, callback) => {
            const val = Number(value ?? 0)
            if (val === 0) callback(new Error('检验数量不能为 0'))
            else callback()
          },
          trigger: ['blur', 'change']
        },
        {
          validator: (rule, value, callback) => {
            const max = Number(form.value.byNumber ?? 0)
            const noCheck = Number(originalCheckNoNumber.value ?? 0)
            const alreadyCheck = Number(originalCheckNumber.value ?? 0)
            const quantity = Number(form.value.quantity ?? 0)
            const orderType = Number(form.value.orderType ?? 0)
            const val = Number(value ?? 0)
            if (orderType === 1){
              if (val + noCheck + alreadyCheck> max) callback(new Error('检验数量不能大于生产数量'))
              else callback()
            }else {
              if (val + noCheck + alreadyCheck> max) callback(new Error('检验数量不能大于采购数量'))
              else callback()
            }
          },
          trigger: ['blur', 'change']
        }
      ]
    }
  });

  const initFormData2 : PurchaseRecordsForm = {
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

  const initFormData3 : CompanyForm = {
    encode: undefined
  };
  const data3 = reactive<PageData<CompanyForm, CompanyQuery>>({
    form3: { ...initFormData3 },
    queryParams3: {
      companyName: undefined,
      productName: undefined,
      encode: undefined,
    },
    rules: {

    }
  });

  const { queryParams3, form3, rules3 } = toRefs(data3);
  const { queryParams, form, rules } = toRefs(data);
  const { queryParams2, form2, rules2 } = toRefs(data2);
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
    queryParams.value.params['flag'] = '6';
    proxy?.addDateRange(queryParams.value, dateRangeDeliveryTime.value, 'DeliveryTime');
    const res = await listOrder(queryParams.value);
    orderList.value = res.rows;
    total.value = res.total;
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
    getList();
  };
  const originalOrderStatus = ref<number | undefined>();
  const originalOrderType = ref<number | undefined>();
  const originalByNumber = ref<number | undefined>();
  const originalCheckNumber = ref<number | undefined>();
  const originalCheckNoNumber = ref<number | undefined>();
  /** 审核按钮操作 */
  const handleAudit = async (row ?: OrderVO, orderStatus ?: string) => {
    reset();
    const _orderId = row?.orderId || ids.value[0];
    const res = await getOrder(_orderId);
    res.data.reviewStatus = '';
    if (orderStatus === '成品检验') {
      res.data.reviewStatus = '生产检验';
    } else if (orderStatus === '采购检验') {
      res.data.reviewStatus = '采购成品';
    }
    Object.assign(form.value, res.data);
    originalOrderStatus.value = res.data.orderStatus; // ✅ 单独存一份
    originalCheckNumber.value = res.data.checkNumber; // ✅ 单独存一份
    originalCheckNoNumber.value = res.data.checkNoNumber; // ✅ 单独存一份
    originalByNumber.value = res.data.byNumber; // ✅ 单独存一份
    originalOrderType.value = res.data.orderType; // ✅ 单独存一份
    form.value.alreadyCheckNumber = originalCheckNumber.value;
    form.value.orderStatus = undefined;               // ✅ 界面字段清空
    form.value.checkNumber = null;
    dialog.visible = true;
    dialog.title = orderStatus;
    await getList();
  };

  /** 提交按钮 */
  const submitForm = () => {
    orderFormRef.value?.validate(async (valid : boolean) => {
      if (valid) {
        buttonLoading.value = true;
        if (!form.value.reviewStatus) {
          form.value.reviewStatus = undefined;
        }
        form.value.checkByNum = 0;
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
  const userSelectCallBack1 = (data : UserVO[]) => {
    userSelectCount1.value = 0;
    if (data && data.length > 0) {
      userSelectCount1.value = data.length;
      selectUserIds1.value = data.map((item) => item.userId).join(',');
      queryParams.value.handlerId = data.map((item) => item.userId);
    }
  };

  // 定义不同生产线的订单状态选项
  const reviewStatusOptions = {
    typeA: [
      { value: '10', label: '检验通过' },
      { value: '12', label: '检验不通过' }
    ],
    typeB: [
      { value: '17', label: '检验通过' },
      { value: '16', label: '检验不通过' }
    ],
    typeC: [
      { value: '18', label: '检验通过' },
      { value: '19', label: '检验不通过' }
    ]
  };
  // 动态过滤订单状态选项
  const filteredReviewStatusOptions = computed(() => {
    const s = originalOrderStatus.value;
    const type = originalOrderType.value;
    const flag = originalByNumber.value > originalCheckNumber.value;
    if (flag){
      //只要采购数量大于检验数量就可以操作
      //审核通过
      if (s === 13 || s === 12 || s === 10) {
        return reviewStatusOptions.typeA;
      }
      if (s === 14 || s === 16 || s === 17 || (type === 2 && s === 5)) {
        return reviewStatusOptions.typeB;
      }
      if (s === 15 || s === 19 || s === 18 || (type === 1 && s === 5)) {
        return reviewStatusOptions.typeC;
      }
    }


  });

  // 判断是否显示按钮的逻辑
  const shouldShowButton = (row ?: OrderVO) => {
    // 示例：仅当订单状态为 "生产待检验"且是“自制” 时显示按钮
    return (row.orderStatus === 15 || row.orderStatus === 19) && row.orderType === 1;
  };
  const shouldShowButton1 = (row ?: OrderVO) => {
    // 示例：仅当订单状态为 "采购中"且是“外协订单” 时显示按钮
    return (row.orderStatus === 14||row.byNumber>row.checkNumber || row.orderStatus === 16) && row.orderType === 2;
  };
  const shouldShowButton3 = (row ?: OrderVO) => {
    // 示例：仅当订单状态为 "采购中"时显示按钮
    return (row.orderStatus === 13 || row.orderStatus === 12 )&& row.orderType === 1 ;
  };

  /** 导出按钮操作 */
  const handleExport = () => {
    queryParams.value.params['flag'] = '6';
    proxy?.addDateRange(queryParams.value, dateRangeDeliveryTime.value, 'DeliveryTime');
    proxy?.download('system/order/export', {
      ...queryParams.value
    }, `质量管理_${new Date().getTime()}.xlsx`)
  }
</script>
