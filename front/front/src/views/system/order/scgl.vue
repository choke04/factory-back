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
            <el-form-item label="材质" prop="rawMaterials">
              <el-input v-model="queryParams.rawMaterials" placeholder="请输入材质" clearable
                        @keyup.enter="handleQuery"/>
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
<!--            <el-form-item label="订单状态" prop="orderStatus">-->
<!--              <el-select v-model="queryParams.orderStatus" placeholder="请选择订单状态" clearable>-->
<!--                <el-option v-for="dict in order_status" :key="dict.value" :label="dict.label" :value="dict.value"/>-->
<!--              </el-select>-->
<!--            </el-form-item>-->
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
<!--        <el-table-column type="selection" width="55" align="center" />-->
        <el-table-column label="操作" align="center" width="200">
          <template #default="scope">
            <el-tooltip content="一键外协" placement="top">
              <el-button link v-if="shouldShowButton6(scope.row)" type="primary" @click="handleOut(scope.row)"
                         v-hasPermi="['system:historyOrderInfo:list']">外协</el-button>
            </el-tooltip>

            <el-tooltip content="生产管理" placement="top">
              <el-button link v-if="shouldShowButton5(scope.row)" type="primary" icon="Edit" @click="handleView(scope.row)"
                         v-hasPermi="['system:historyOrderInfo:list']"></el-button>
            </el-tooltip>

            <el-tooltip content="生产详情" placement="top">
              <el-button link v-if="shouldShowButton4(scope.row)" type="primary" icon="View" @click="handleViewDetail(scope.row)"
                         v-hasPermi="['system:historyOrderInfo:list']"></el-button>
            </el-tooltip>

            <el-tooltip content="订单加急" placement="top">
              <el-button link v-if="shouldShowButton3(scope.row)" type="primary" icon="Plus" @click="handleAudit2(scope.row)"
                         v-hasPermi="['system:order:edit3']"></el-button>
            </el-tooltip>
          </template>
        </el-table-column>
        <el-table-column label="序号" width="50" type="index" align="center" >
          <template #default="scope">
            <span :class="getDeliveryTimeColor(scope.row)">{{ (queryParams.pageNum - 1) * queryParams.pageSize + scope.$index + 1 }}</span>
          </template>
        </el-table-column>
        <el-table-column label="合同编号" align="center" prop="contractNumber">
          <template #default="scope">
            <span :class="getDeliveryTimeColor(scope.row)">
              {{ (scope.row.contractNumber) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="行号" align="center" prop="line" width="50">
          <template #default="scope">
            <span :class="getDeliveryTimeColor(scope.row)">
              {{ (scope.row.line) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="物料号" align="center" prop="encode" width="110">
          <template #default="scope">
            <span :class="getDeliveryTimeColor(scope.row)">
              {{ (scope.row.encode) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="商品名称" align="center" prop="productName" width="120">
          <template #default="scope">
            <span :class="getDeliveryTimeColor(scope.row)">
              {{ (scope.row.productName) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="数量" align="center" prop="quantity"  width="50">
          <template #default="scope">
            <span :class="getDeliveryTimeColor(scope.row)">
              {{ (scope.row.quantity) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="检验合格数量" align="center" prop="checkNumber" width="110"/>
        <el-table-column label="重量" align="center" prop="weight" width="100">
          <template #default="scope">
            <span :class="getDeliveryTimeColor(scope.row)">
              {{ (scope.row.weight) }}
            </span>
          </template>
        </el-table-column>

        <el-table-column label="经办人" align="center" prop="handlerName">
        <template #default="scope">
            <span :class="getDeliveryTimeColor(scope.row)">
              {{ (scope.row.handlerName) }}
            </span>
        </template>
        </el-table-column>
        <el-table-column label="交货时间" align="center" prop="deliveryTime" width="100">
          <template #default="scope">
            <span :class="getDeliveryTimeColor(scope.row)">
              {{ parseTime(scope.row.deliveryTime, '{y}-{m}-{d}') }}
            </span>
          </template>
        </el-table-column>

        <el-table-column label="下单时间" align="center" prop="createTime" width="100">
          <template #default="scope">
            <span :class="getDeliveryTimeColor(scope.row)">
              {{ parseTime(scope.row.createTime, '{y}-{m}-{d}') }}
            </span>
          </template>
        </el-table-column>

        <el-table-column label="材质" align="center" prop="rawMaterials" width="140" show-overflow-tooltip>
        <template #default="scope">
            <span :class="getDeliveryTimeColor(scope.row)">
              {{ (scope.row.rawMaterials) }}
            </span>
        </template>
        </el-table-column>

        <el-table-column label="图纸名称" align="center" prop="drawingName" width="140" show-overflow-tooltip>
          <template #default="scope">
            <span :class="getDeliveryTimeColor(scope.row)">
              {{ (scope.row.drawingName) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="图纸版本" align="center" prop="drawingVersion">
          <template #default="scope">
            <span :class="getDeliveryTimeColor(scope.row)">
              {{ (scope.row.drawingVersion) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="附件" align="center" prop="attachmentUrl" width="100">
          <template #default="scope" >
            <fileUpload2 v-model="scope.row.attachment"/>
          </template>
        </el-table-column>
        <el-table-column label="审核人" align="center" prop="reviewer">
        <template #default="scope">
            <span :class="getDeliveryTimeColor(scope.row)">
              {{ (scope.row.reviewer) }}
            </span>
        </template>
        </el-table-column>
        <el-table-column label="审核状态" align="center" prop="reviewStatus">
        <template #default="scope">
            <span :class="getDeliveryTimeColor(scope.row)">
              {{ (scope.row.reviewStatus) }}
            </span>
        </template>
        </el-table-column>
        <el-table-column label="订单状态" align="center" prop="orderStatus" width="100">
          <template #default>
            <el-tag type="primary">生产中</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="订单类型" align="center" prop="orderType">
          <template #default="scope">
            <dict-tag :options="order_type" :value="scope.row.orderType"/>
          </template>
        </el-table-column>
        <el-table-column label="生产线" align="center" prop="productionTypeName" width="130">
        <template #default="scope">
            <span :class="getDeliveryTimeColor(scope.row)">
              {{ (scope.row.productionTypeName) }}
            </span>
        </template>
        </el-table-column>
        <el-table-column label="生产状态" align="center" prop="productionStatus">
        <template #default="scope">
            <span :class="getDeliveryTimeColor(scope.row)">
              {{ (scope.row.productionStatus) }}
            </span>
        </template>
        </el-table-column>
        <el-table-column label="生产负责人" align="center" prop="remark">
          <template #default="scope">
            <span :class="getDeliveryTimeColor(scope.row)">
              {{ scope.row.applicantNameList }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="备注" align="center" prop="remark">
        <template #default="scope">
            <span :class="getDeliveryTimeColor(scope.row)">
              {{ (scope.row.remark) }}
            </span>
        </template>
        </el-table-column>

        <el-table-column label="加急状态" align="center" prop="flag" width="100">
          <template #default="scope">
            <span :class="getDeliveryTimeColor(scope.row)">
              {{ (scope.row.flag) }}
            </span>
          </template>
        </el-table-column>

        <el-table-column label="加急时间" align="center" prop="flagTime" width="100">
          <template #default="scope">
            <span :class="getDeliveryTimeColor(scope.row)">
              {{ parseTime(scope.row.flagTime, '{y}-{m}-{d}') }}
            </span>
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

      <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum"
                  v-model:limit="queryParams.pageSize" @pagination="getList"/>
    </el-card>


    <!-- 搜索经办人 -->
    <UserSelect ref="userSelectRef1" :multiple="true" :data="selectUserIds1"
                @confirm-call-back="userSelectCallBack1"></UserSelect>

    <!--加急订单-->
    <el-dialog :title="dialog3.title" v-model="dialog3.visible" width="500px" append-to-body>
      <el-form ref="orderFormRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="加急时间" prop="flagTime">
          <el-date-picker clearable
                          v-model="form.flagTime"
                          type="datetime"
                          value-format="YYYY-MM-DD HH:mm:ss"
                          placeholder="请选择加急时间"
          >
          </el-date-picker>
        </el-form-item>
        <el-form-item label="加急状态" prop="flag">
          <el-select v-model="form.flag" placeholder="请选择">
            <el-option
              v-for="item in options2"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button :loading="buttonLoading" type="primary" @click="submitForm2">确 定</el-button>
          <el-button @click="cancel">取 消</el-button>
        </div>
      </template>
    </el-dialog>

  </div>
</template>

<script setup name="Order" lang="ts">
import {listOrder, getOrder, delOrder, addOrder, updateOrder,outsourceOrder} from '@/api/system/order';
import {OrderVO, OrderQuery, OrderForm} from '@/api/system/order/types';
import {listProduct} from '@/api/system/product';
import {ProductVO} from '@/api/system/product/types';
import {HistoryOrderInfoVO} from '@/api/system/historyOrderInfo/types';
import {useRouter} from 'vue-router';
import UserSelect from '@/components/UserSelect/index.vue';
import {UserVO} from '@/api/system/user/types';
import { defineComponent } from 'vue';
import PdfThumbnail from './PdfThumbnail.vue';
import fileUpload2 from '@/components/FileUpload/index2.vue';

//设置表格的最大高度
import { ref, onMounted } from 'vue';
const tableMaxHeight = ref('700px'); // 可以根据需要调整最大高度


const defineComponent2 = defineComponent({
  components: {
    PdfThumbnail
  },
  data() {
    return {
      tableData: [
        { attachmentUrl: '' },
        // 其他数据...
      ]
    };
  }
});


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
const contractNumbers = ref<Array<string | number>>([]);
const encodes = ref<Array<string | number>>([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);
const dateRangeDeliveryTime = ref<[DateModelType, DateModelType]>(['', '']);

const queryFormRef = ref<OrderQuery>();
const orderFormRef = ref<OrderForm>();

const initFormData: OrderForm = {
  orderId: undefined,
  contractNumber: undefined,
  productName: undefined,
  quantity: undefined,
  handlerId: undefined,
  remark: undefined,
  rawMaterials: undefined,
  encode: undefined,
  deliveryTime: undefined,
  createTime: undefined,
  contractAmount: undefined,
  attachment: undefined,
  reviewerId: undefined,
  reviewStatus: undefined,
  orderStatus: undefined,
  orderType: undefined,
  productionType: undefined,
  productionStatus: undefined,
  attachmentUrl: undefined,
  drawingName: undefined,
  drawingVersion: undefined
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
    drawingName: undefined,
    drawingVersion: undefined,
    encode: undefined,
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
  }
});


const {queryParams, form, rules } = toRefs(data);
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
  orderList.value = []
  queryParams.value.params = {};
  queryParams.value.params['flag'] = '7';
  proxy?.addDateRange(queryParams.value, dateRangeDeliveryTime.value, 'DeliveryTime');
  const res = await listOrder(queryParams.value);
  orderList.value = res.rows;
  total.value = res.total;
  loading.value = false;

}

/** 表单重置 */
const reset = () => {
  form.value = {...initFormData};
  orderFormRef.value?.resetFields();
  dialog3.visible = false;
}

/** 搜索按钮操作 */
const handleQuery = () => {
  queryParams.value.pageNum = 1;
  getList();
}
const dialog3 = reactive<DialogOption>({
  visible: false,
  title: ''
});

/** 加急按钮操作 */
const handleAudit2 = async (row?: OrderVO) => {
  reset();
  const _orderId = row?.orderId || ids.value[0]
  const res = await getOrder(_orderId);
  Object.assign(form.value, res.data);
  dialog3.visible = true;
  dialog3.title = "订单加急";
  await getList();
}

/** 重置按钮操作 */
const resetQuery = () => {
  dateRangeDeliveryTime.value = ['', ''];
  queryFormRef.value?.resetFields();
  userSelectCount1.value = 0;
  selectUserIds1.value = []
  dialog3.visible = false;
  handleQuery();
  getList();
}

/** 多选框选中数据 */
const handleSelectionChange = (selection: OrderVO[]) => {
  ids.value = selection.map(item => item.orderId);
  contractNumbers.value = selection.map(item => item.contractNumber);
  single.value = selection.length != 1;
  multiple.value = !selection.length;
}

/**
 * 管理按钮操作
 */
const handleView = async (row?: HistoryOrderInfoVO) => {
  reset();
  const _orderId = row?.orderId || ids.value[0]
  await router.push({
    path: '/order/historyOrderInfo',
    query: {orderId: _orderId}
  });
}

/**
 * 点击“外协”按钮：先弹框确认，确认后再跳转
 */
const handleOut = async (row?: OrderVO) => {
  const _orderId = row?.orderId ?? ids.value[0]
  const _contractNumber = row?.contractNumber ?? contractNumbers.value[0]
  const _encode = row?.encode ?? encodes.value[0]
  if (!_orderId) return
  if (!_contractNumber) return

  try {


    const { value: byNumber } = await ElMessageBox.prompt(
      `确认合同号“${_contractNumber}”，物料号“${_encode}”的订单需要外协吗？` +
      '\n\n请输入外协数量：',
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        inputPattern: /^[1-9]\d*$/,      // 正整数校验
        inputErrorMessage: '请输入大于 0 的整数',
        inputPlaceholder: '请输入外协数量'
      }
    )

    /* 2. 数量合法性校验 */
    const qty = Number(byNumber)
    if (qty > (row?.quantity ?? 0) - (row?.checkNumber ?? 0)) {
      ElMessage.error('外协数量不能大于订单剩余应生产数量！')
      return
    }
    // 用户点了“确定”
    await outsourceOrder(_orderId, byNumber)
    ElMessage.success('外协成功')
    await getList()   // ← 刷新列表
  } catch {
    // 用户点了“取消”，啥也不做
  }
}

/**
 * 查看详情按钮操作
 */
const handleViewDetail = async (row?: HistoryOrderInfoVO) => {
  reset();
  const _orderId = row?.orderId || ids.value[0]
  await router.push({
    path: '/order/historyOrderInfoDetail',
    query: {orderId: _orderId}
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
    queryParams.value.handlerId = selectUserIds1.value;
  }
};

// 判断是否显示按钮的逻辑
const shouldShowButton6 = (row?: OrderVO) => {
  // 仅当订单状态为 "自制"
  return row.orderType === 1;
};

// 判断是否显示按钮的逻辑
const shouldShowButton5 = (row?: OrderVO) => {
  // 仅当订单状态为 "自制"
  return row.orderType === 1;
};
// 判断是否显示按钮的逻辑
const shouldShowButton4 = (row?: OrderVO) => {
  // 仅当订单状态为 "自制"
  return row.orderType === 1;
};
const shouldShowButton3 = (row?: OrderVO) => {
  // 仅当订单，未加急过
  return (row.flag === "" || row.flag === null || row.flagTime === "" || row.flagTime === null) && row.orderStatus !=11  && row.orderStatus !=8 && row.orderStatus != 7;
};

const getDeliveryTimeColor = (row?: OrderVO)=> {
  //如果订单没发货则显示
  if(![7,8,11].includes(row.orderStatus)){
    const currentDate = new Date();
    const deliveryDate = new Date(row.deliveryTime);
    if (deliveryDate < currentDate) {
      return 'red'; // 超过当前时间显示红色
    }

    const timeDifference = deliveryDate.getTime() - currentDate.getTime();
    const daysDifference = timeDifference / (1000 * 3600 * 24);

    if (daysDifference <= 7 && daysDifference >= 0) {
      return 'orange'; // 7天内显示黄色
    }
  }
  return ''; // 默认没有额外样式
}
// 定义加急选项列表
const options2 = [
  {value: '加急', label: '加急'},
  {value: '非常加急', label: '非常加急'},
];

/** 提交按钮 */
const submitForm2 = () => {
  orderFormRef.value?.validate(async (valid: boolean) => {
    if (valid) {
      buttonLoading.value = true;
      await updateOrder(form.value).finally(() => buttonLoading.value = false);
      proxy?.$modal.msgSuccess("操作成功");
      dialog3.visible = false;
      await getList();
    }
    getList();
  });
  getList();
}
/** 取消按钮 */
const cancel = () => {
  reset();
  dialog3.visible = false;
}

/** 导出按钮操作 */
const handleExport = () => {
  queryParams.value.orderStatus='4';
  proxy?.addDateRange(queryParams.value, dateRangeDeliveryTime.value, 'DeliveryTime');
  proxy?.download('system/order/export', {
    ...queryParams.value
  }, `生产管理_${new Date().getTime()}.xlsx`)
}
</script>
<style scoped>
.red {
  color: red;
}
.yellow {
  color: yellow;
}
.orange {
  color: orange;
}
.sticky-header {
  position: sticky;
  top: 0;
  z-index: 1;
  background-color: #fff; /* 可以根据需要调整背景颜色 */
}
</style>



