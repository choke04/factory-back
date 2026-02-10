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
            <el-form-item label="物料号" prop="encode">
              <el-input v-model="queryParams.encode" placeholder="请输入物料号" clearable
                        @keyup.enter="handleQuery"/>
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
                header-row-class-name="sticky-header"
                :max-height="tableMaxHeight"
                style="overflow: auto;">
        <el-table-column label="操作" align="center" width="50">
          <template #default="scope">
            <el-tooltip content="订单发货" placement="top">
              <el-button
                link
                v-if="shouldShowButton(scope.row)"
                type="primary"
                icon="Edit"
                @click="handleAudit(scope.row)"
                v-hasPermi="['system:fh:edit']"
              ></el-button>
            </el-tooltip>
          </template>
        </el-table-column>
        <el-table-column label="合同编号" align="center" prop="contractNumber" />
        <el-table-column label="行号" align="center" prop="line"/>
        <el-table-column label="物料号" align="center" prop="encode" width="110"/>
        <el-table-column label="商品名称" align="center" prop="productName" />
        <el-table-column label="数量" align="center" prop="quantity" />
        <el-table-column label="库存数量" align="center" prop="inventoryQuantity" />
        <el-table-column label="单价" align="center" prop="contractAmount" width="100" type="number" />
        <el-table-column label="经办人" align="center" prop="handlerName" />
        <el-table-column label="交货时间" align="center" prop="deliveryTime" width="100">
          <template #default="scope">
            <span>{{ parseTime(scope.row.deliveryTime, '{y}-{m}-{d}') }}</span>
          </template>
        </el-table-column>
        <el-table-column label="备注" align="center" prop="remark" />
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
        <el-table-column label="已发货" align="center" prop="shipmentsNumber" />
        <el-table-column label="发货时间" align="center" prop="shipmentsTime" width="100" >
          <template #default="scope">
            <span>{{ parseTime(scope.row.shipmentsTime, '{y}-{m}-{d}') }}</span>
          </template>
        </el-table-column>

        <el-table-column label="原料合格证" align="center" prop="rawMaterialsUrl" width="100">
          <template #default="scope" >
            <fileUpload2 v-model="scope.row.rawMaterialsFile"/>
          </template>
        </el-table-column>
        <el-table-column label="产品合格证" align="center" prop="finishedProductUrl" width="100">
          <template #default="scope" >
            <fileUpload2 v-model="scope.row.finishedProductFile"/>
          </template>
        </el-table-column>

      </el-table>

      <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" @pagination="getList" />
    </el-card>

    <!--    订单发货-->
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
        <el-form-item label="库存数量" prop="inventoryQuantity">
          <el-input v-model="form.inventoryQuantity" placeholder="请输入数量" readonly />
        </el-form-item>
        <el-form-item label="材质" prop="rawMaterials">
          <el-input v-model="form.rawMaterials" placeholder="..." readonly />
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
        <el-form-item label="发货数量" prop="shipmentsNumber">
          <el-input v-model="form.shipmentsNumber" placeholder="请输入发货数量" type="number" />
        </el-form-item>
        <el-form-item label="发货时间" prop="shipmentsTime">
          <el-date-picker
            clearable
            v-model="form.shipmentsTime"
            type="datetime"
            value-format="YYYY-MM-DD HH:mm:ss"
            placeholder="请选择发货时间"
          >
          </el-date-picker>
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
    <UserSelect ref="userSelectRef1" :multiple="true" :data="selectUserIds1" @confirm-call-back="userSelectCallBack1"></UserSelect>
  </div>
</template>

<script setup name="Order" lang="ts">
import { listOrder, getOrder, updateByShipments} from '@/api/system/order';
import { OrderVO, OrderQuery, OrderForm } from '@/api/system/order/types';
import { listProduct } from '@/api/system/product';
import { ProductVO } from '@/api/system/product/types';
import UserSelect from '@/components/UserSelect/index.vue';
import { UserVO } from '@/api/system/user/types';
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

const initFormData: OrderForm = {
  orderId: undefined,
  contractNumber: undefined,
  productName: undefined,
  quantity: undefined,
  inventoryQuantity: undefined,
  handlerId: undefined,
  remark: undefined,
  rawMaterials: undefined,
  deliveryTime: undefined,
  contractAmount: undefined,
  attachment: undefined,
  reviewerId: undefined,
  orderStatus: undefined,
  orderType: undefined,
  productionType: undefined,
  productionStatus: undefined,
  attachmentUrl: undefined,
  shipmentsTime: undefined,
  shipmentsNumber: undefined,
};
const data = reactive<PageData<OrderForm, OrderQuery>>({
  form: { ...initFormData },
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    contractNumber: undefined,
    productName: undefined,
    quantity: undefined,
    inventoryQuantity: undefined,
    handlerId: undefined,
    rawMaterials: undefined,
    contractAmount: undefined,
    reviewerId: undefined,
    orderStatus: undefined,
    orderType: undefined,
    productionType: undefined,
    productionStatus: undefined,
    shipmentsTime: undefined,
    shipmentsNumber: undefined,
    remark: undefined,
    params: {
      deliveryTime: undefined
    }
  },
  rules: {
    shipmentsNumber: [
      { required: true, message: "发货数量不能为空", trigger: "blur" }
    ],
    shipmentsTime: [
      { required: true, message: "发货时间不能为空", trigger: "blur" }
    ],
 }
});

const { queryParams, form, rules } = toRefs(data);
/**
 * 获取所有产品列表
 */
const getProductList = async () => {
  const res = await listProduct();
  productList.value = res.rows;
};


/** 查询俊凯-订单列表 */
const getList = async () => {
  loading.value = true;
  orderList.value = [];
  queryParams.value.params['flag'] = '1';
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

/** 订单发货按钮操作 */
const handleAudit = async (row?: OrderVO) => {
  reset();
  const _orderId = row?.orderId || ids.value[0];
  const res = await getOrder(_orderId);
  Object.assign(form.value, res.data);
  form.value.shipmentsNumber=0;
  dialog.visible = true;
  dialog.title = '订单发货';
};

/** 提交按钮 */
const submitForm = () => {
  orderFormRef.value?.validate(async (valid: boolean) => {
    if (valid) {
      buttonLoading.value = true;
      form.value.orderStatus = 7;
      await updateByShipments(form.value).finally(() => (buttonLoading.value = false));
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

// 判断是否显示按钮的逻辑
const shouldShowButton = (row?: OrderVO) => {
  // 仅当订单状态为 "已入库"或者"已发货" 发货数量小于订单数量
  return (row.orderStatus === 5 || row.orderStatus === 7 || row.orderStatus === 8 ) && row.inventoryQuantity > 0;
};


/** 导出按钮操作 */
const handleExport = () => {
  queryParams.value.params['flag'] = '1';
  proxy?.addDateRange(queryParams.value, dateRangeDeliveryTime.value, 'DeliveryTime');
  proxy?.download('system/order/export', {
    ...queryParams.value
  }, `仓库管理_${new Date().getTime()}.xlsx`)
}

</script>
