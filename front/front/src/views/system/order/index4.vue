<template>
  <div class="p-2">
    <transition :enter-active-class="proxy?.animate.searchAnimate.enter"
                :leave-active-class="proxy?.animate.searchAnimate.leave">
      <div v-show="showSearch" class="mb-[10px]">
        <el-card shadow="hover">
          <el-form ref="queryFormRef" :model="queryParams" :inline="true">
            <el-form-item label="合同编号" prop="contractNumber">
              <el-input v-model="queryParams.contractNumber" placeholder="请输入合同编号" clearable
                        @keyup.enter="handleQuery"/>
            </el-form-item>
            <el-form-item label="商品名称" prop="productName">
              <el-input v-model="queryParams.productName" placeholder="请输入商品名称" clearable
                        @keyup.enter="handleQuery"/>
            </el-form-item>
            <el-form-item label="经办人" prop="handlerId">
              <el-badge :value="userSelectCount1" :max="10" class="item" v-model="queryParams.handlerId">
                <el-button v-model="queryParams.handlerId" type="primary" @click="openUserSelect1">选择经办人
                </el-button>
              </el-badge>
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
            <el-form-item label="单价" prop="contractAmount">
              <el-input v-model="queryParams.contractAmount" placeholder="请输入单价" clearable
                        @keyup.enter="handleQuery"/>
            </el-form-item>
            <el-form-item label="订单状态" prop="orderStatus">
              <el-select v-model="queryParams.orderStatus" placeholder="请选择订单状态" clearable>
                <el-option v-for="dict in order_status" :key="dict.value" :label="dict.label" :value="dict.value"/>
              </el-select>
            </el-form-item>
            <el-form-item label="订单类型" prop="orderType">
              <el-select v-model="queryParams.orderType" placeholder="请选择订单类型" clearable>
                <el-option v-for="dict in order_type" :key="dict.value" :label="dict.label" :value="dict.value"/>
              </el-select>
            </el-form-item>
            <el-form-item label="生产线" prop="productionType">
              <el-select v-model="queryParams.productionType" placeholder="请选择生产线">
                <el-option
                  v-for="dict in productList"
                  :key="dict.productId"
                  :label="dict.productName"
                  :value="dict.productId"
                ></el-option>
              </el-select>
            </el-form-item>
            <el-form-item label="生产状态" prop="productionStatus">
              <el-select v-model="queryParams.productionStatus" placeholder="请选择生产状态" clearable>
                <el-option v-for="dict in production_status" :key="dict.value" :label="dict.label" :value="dict.value"/>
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

      <el-table v-loading="loading" :data="orderList" @selection-change="handleSelectionChange">
<!--        <el-table-column type="selection" width="55" align="center"/>-->
<!--        <el-table-column label="序号" width="50" type="index" align="center">-->
<!--          <template #default="scope">-->
<!--            <span>{{ (queryParams.pageNum - 1) * queryParams.pageSize + scope.$index + 1 }}</span>-->
<!--          </template>-->
<!--        </el-table-column>-->
        <el-table-column label="操作" align="center" width="60">
          <template #default="scope">
            <el-tooltip content="开发票" placement="top">
              <el-button link v-if="shouldShowButton(scope.row)" type="primary" icon="Plus" @click="handleAudit(scope.row)"
                         v-hasPermi="['system:order:edit']"></el-button>
            </el-tooltip>
            <el-tooltip content="已付款" placement="top">
              <el-button link v-if="shouldShowButton2(scope.row)" type="primary" icon="SuccessFilled" @click="success(scope.row)"
                         v-hasPermi="['system:order:edit']"></el-button>
            </el-tooltip>
          </template>
        </el-table-column>
        <el-table-column label="合同编号" align="center" prop="contractNumber"/>
        <el-table-column label="行号" align="center" prop="line"/>
        <el-table-column label="物料号" align="center" prop="encode" />
        <el-table-column label="商品名称" align="center" prop="productName"/>
        <el-table-column label="数量" align="center" prop="quantity"/>
        <el-table-column label="单价" align="center" prop="contractAmount" width="100"/>
        <el-table-column label="经办人" align="center" prop="handlerName"/>
        <el-table-column label="交货时间" align="center" prop="deliveryTime" width="100">
          <template #default="scope">
            <span>{{ parseTime(scope.row.deliveryTime, '{y}-{m}-{d}') }}</span>
          </template>
        </el-table-column>
<!--        <el-table-column label="附件" align="center" prop="attachmentUrl" width="100">-->
<!--          <template #default="scope">-->
<!--            <image-preview :src="scope.row.attachmentUrl" :width="50" :height="50"/>-->
<!--          </template>-->
<!--        </el-table-column>-->
        <el-table-column label="订单状态" align="center" prop="orderStatus">
          <template #default="scope">
            <dict-tag :options="order_status" :value="scope.row.orderStatus"/>
          </template>
        </el-table-column>
<!--        <el-table-column label="订单类型" align="center" prop="orderType">-->
<!--          <template #default="scope">-->
<!--            <dict-tag :options="order_type" :value="scope.row.orderType"/>-->
<!--          </template>-->
<!--        </el-table-column>-->
        <el-table-column label="开票金额" align="center" prop="payMoney"/>
        <el-table-column label="付款截止时间" align="center" prop="payMoneyTime" width="120">
          <template #default="scope">
            <span>{{ parseTime(scope.row.payMoneyTime, '{y}-{m}-{d}') }}</span>
          </template>
        </el-table-column>
        <el-table-column label="备注" align="center" prop="remark"/>

      </el-table>
      <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum"
                  v-model:limit="queryParams.pageSize" @pagination="getList"/>
    </el-card>

    <!-- 搜索经办人 -->
    <UserSelect ref="userSelectRef1" :multiple="true" :data="selectUserIds1"
                @confirm-call-back="userSelectCallBack1"></UserSelect>
    <!--订单开票-->
    <el-dialog :title="dialog.title" v-model="dialog.visible" width="500px" append-to-body>
      <el-form ref="orderFormRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="合同编号" prop="contractNumber">
          <el-input v-model="form.contractNumber" placeholder="请输入合同编号" readonly/>
        </el-form-item>
        <el-form-item label="商品名称" prop="productName">
          <el-input v-model="form.productName" placeholder="请输入商品名称" readonly/>
        </el-form-item>
        <el-form-item label="数量" prop="quantity">
          <el-input v-model="form.quantity" placeholder="请输入数量" readonly/>
        </el-form-item>

        <el-form-item label="交货时间" prop="deliveryTime">
          <el-date-picker clearable
                          v-model="form.deliveryTime"
                          type="datetime"
                          value-format="YYYY-MM-DD HH:mm:ss"
                          placeholder="请选择交货时间"
                          readonly>
          </el-date-picker>
        </el-form-item>
        <el-form-item label="单价" prop="contractAmount">
          <el-input v-model="form.contractAmount" placeholder="请输入单价" type="number" readonly/>
        </el-form-item>
<!--        <el-form-item label="附件" prop="attachment" readonly >-->
<!--          <image-upload v-model="form.attachment" readonly disabled/>-->
<!--        </el-form-item>-->
<!--        <el-form-item label="生产线" prop="productionType">-->
<!--          <el-select v-model="form.productionType" placeholder="请选择生产线" disabled>-->
<!--            <el-option-->
<!--              v-for="dict in productList"-->
<!--              :key="dict.productId"-->
<!--              :label="dict.productName"-->
<!--              :value="dict.productId"-->
<!--            ></el-option>-->
<!--          </el-select>-->
<!--        </el-form-item>-->
        <el-form-item label="开票金额" prop="payMoney">
          <el-input v-model="form.payMoney" placeholder="请输入开票金额" type="number"/>
        </el-form-item>
        <el-form-item label="付款时间" prop="payMoneyTime">
          <el-date-picker clearable
                          v-model="form.payMoneyTime"
                          type="datetime"
                          value-format="YYYY-MM-DD HH:mm:ss"
                          placeholder="请选择付款截止时间"
                          >
          </el-date-picker>
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" placeholder="请输入备注"/>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button :loading="buttonLoading" type="primary" @click="submitForm">确 定</el-button>
          <el-button @click="cancel">取 消</el-button>
        </div>
      </template>
    </el-dialog>


  </div>
</template>

<script setup name="Order" lang="ts">
import {listOrder, getOrder, delOrder, updateOrder} from '@/api/system/order';
import {OrderVO, OrderQuery, OrderForm} from '@/api/system/order/types';
import {listProduct} from '@/api/system/product';
import {ProductVO} from '@/api/system/product/types';
import ImagePreview from '@/components/ImagePreview/index.vue';
import {useRouter} from 'vue-router';
import UserSelect from '@/components/UserSelect/index.vue';
import {UserVO} from '@/api/system/user/types';

//经办人窗口
const userSelectRef1 = ref<InstanceType<typeof UserSelect>>();
//经办人id
const selectUserIds1 = ref<Array<number | string>>([]);
//经办人选择数量
const userSelectCount1 = ref(0);

const router = useRouter();

const {proxy} = getCurrentInstance() as ComponentInternalInstance;
const {
  order_status,
  production_status,
  order_type
} = toRefs<any>(proxy?.useDict('order_status', 'production_status', 'order_type'));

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
  handlerId: undefined,
  remark: undefined,
  rawMaterials: undefined,
  deliveryTime: undefined,
  contractAmount: undefined,
  attachment: undefined,
  reviewerId: undefined,
  reviewStatus: undefined,
  orderStatus: undefined,
  orderType: undefined,
  productionType: undefined,
  productionStatus: undefined,
  attachmentUrl: undefined
}
const data = reactive<PageData<OrderForm, OrderQuery>>({
  form: {...initFormData},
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
    reviewStatus: undefined,
    orderStatus: undefined,
    orderType: undefined,
    productionType: undefined,
    productionStatus: undefined,
    params: {
      deliveryTime: undefined,
    }
  },
  rules: {
    contractNumber: [
      {required: true, message: "合同编号不能为空", trigger: "blur"}
    ],
    productName: [
      {required: true, message: "商品名称不能为空", trigger: "blur"}
    ],
    quantity: [
      {required: true, message: "数量不能为空", trigger: "blur"}
    ],
    contractAmount: [
      {required: true, message: "单价不能为空", trigger: "blur"}
    ],
    orderType: [
      {required: true, message: "订单类型不能为空", trigger: "blur"}
    ],
    productionType: [
      {required: true, message: "产品类型不能为空", trigger: "blur"}
    ],
  }
});

const {queryParams, form, rules} = toRefs(data);
/**
 * 获取所有产品列表
 */
const getProductList = async () => {
  const res = await listProduct();
  productList.value = res.rows;
}

/** 查询俊凯-订单列表 */
const getList = async () => {
  loading.value = true;
  queryParams.value.params = {};
  proxy?.addDateRange(queryParams.value, dateRangeDeliveryTime.value, 'DeliveryTime');
  const res = await listOrder(queryParams.value);
  orderList.value = res.rows;
  total.value = res.total;
  loading.value = false;
}

/** 取消按钮 */
const cancel = () => {
  reset();
  dialog.visible = false;
}

/** 表单重置 */
const reset = () => {
  form.value = {...initFormData};
  orderFormRef.value?.resetFields();
}

/** 搜索按钮操作 */
const handleQuery = () => {
  queryParams.value.pageNum = 1;
  getList();
}

/** 重置按钮操作 */
const resetQuery = () => {
  dateRangeDeliveryTime.value = ['', ''];
  queryFormRef.value?.resetFields();
  userSelectCount1.value = 0
  handleQuery();
}

/** 开票按钮操作 */
const handleAudit = async (row?: OrderVO) => {
  reset();
  const _orderId = row?.orderId || ids.value[0]
  const res = await getOrder(_orderId);
  Object.assign(form.value, res.data);
  dialog.visible = true;
  dialog.title = "订单开票";
}

const success = async (row?: OrderVO) => {
  const _orderIds = row?.orderId || ids.value;
  const _contractNumber = row?.contractNumber;
  const _productName = row?.productName;
  const _payMoney = row?.payMoney;
  await proxy?.$modal.confirm('是否确认-订单【' + _contractNumber + '的'+_productName+'】的'+_payMoney+'已经收到款项！').finally(() => loading.value = false);
  row.orderStatus = 11;
  await updateOrder(row);
  proxy?.$modal.msgSuccess("收款成功");
  await getList();
}

/** 提交按钮 */
const submitForm = () => {
  orderFormRef.value?.validate(async (valid: boolean) => {
    if (valid) {
      buttonLoading.value = true;
      form.value.orderStatus = 8;
      console.log(form.value);
      await updateOrder(form.value).finally(() => buttonLoading.value = false);
      proxy?.$modal.msgSuccess("操作成功");
      dialog.visible = false;
      await getList();
    }
  });
}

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
  // 仅当订单状态为 "已发货"
  return row.orderStatus === 7;
};
const shouldShowButton2 = (row?: OrderVO) => {
  // 仅当订单状态为 "已开票"
  return row.orderStatus === 8;
};

</script>
