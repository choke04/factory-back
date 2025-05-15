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
<!--            <el-form-item label="数量" prop="quantity">
              <el-input v-model="queryParams.quantity" placeholder="请输入数量" clearable @keyup.enter="handleQuery" />
            </el-form-item> -->
            <el-form-item label="经办人" prop="handlerId">
              <el-badge :value="userSelectCount" :max="10" class="item" v-model="queryParams.handlerId">
                <el-button v-model="queryParams.handlerId" type="primary" @click="openUserSelect">选择经办人</el-button>
              </el-badge>
            </el-form-item>
            <el-form-item label="原材料" prop="rawMaterials">
              <el-input v-model="queryParams.rawMaterials" placeholder="请输入原材料" clearable @keyup.enter="handleQuery" />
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
            <el-form-item label="合同金额" prop="contractAmount">
              <el-input v-model="queryParams.contractAmount" placeholder="请输入合同金额" clearable @keyup.enter="handleQuery" />
            </el-form-item>
            <el-form-item label="订单状态" prop="orderStatus">
              <el-select v-model="queryParams.orderStatus" placeholder="请选择订单状态" clearable >
                <el-option v-for="dict in order_status" :key="dict.value" :label="dict.label" :value="dict.value"/>
              </el-select>
            </el-form-item>
            <el-form-item label="订单类型" prop="orderType">
              <el-select v-model="queryParams.orderType" placeholder="请选择订单类型" clearable >
                <el-option v-for="dict in order_type" :key="dict.value" :label="dict.label" :value="dict.value"/>
              </el-select>
            </el-form-item>
            <el-form-item label="生产类型" prop="productionType">
              <el-select v-model="queryParams.productionType" placeholder="请选择生产类型" clearable >
                <el-option v-for="dict in production_type" :key="dict.value" :label="dict.label" :value="dict.value"/>
              </el-select>
            </el-form-item>
            <el-form-item label="生产状态" prop="productionStatus">
              <el-select v-model="queryParams.productionStatus" placeholder="请选择生产状态" clearable >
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
      <template #header>
        <el-row :gutter="10" class="mb8">
          <el-col :span="1.5">
            <el-button type="primary" plain icon="Plus" @click="handleAdd" v-hasPermi="['system:order:add']">新增</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="success" plain icon="Edit" :disabled="single" @click="handleUpdate()" v-hasPermi="['system:order:edit']">修改</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="danger" plain icon="Delete" :disabled="multiple" @click="handleDelete()" v-hasPermi="['system:order:remove']">删除</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="warning" plain icon="Download" @click="handleExport" v-hasPermi="['system:order:export']">导出</el-button>
          </el-col>
          <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
        </el-row>
      </template>

      <el-table v-loading="loading" :data="orderList" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" align="center" />
        <!-- <el-table-column label="订单ID" align="center" prop="orderId" v-if="true" /> -->
        <el-table-column label="合同编号" align="center" prop="contractNumber" />
        <el-table-column label="商品名称" align="center" prop="productName" />
        <el-table-column label="数量" align="center" prop="quantity" />
        <el-table-column label="合同金额" align="center" prop="contractAmount" width="100"/>
        <el-table-column label="经办人" align="center" prop="handlerId" />
        <el-table-column label="交货时间" align="center" prop="deliveryTime" width="100">
          <template #default="scope">
            <span>{{ parseTime(scope.row.deliveryTime, '{y}-{m}-{d}') }}</span>
          </template>
        </el-table-column>
        <el-table-column label="备注" align="center" prop="remark" />
        <el-table-column label="原材料" align="center" prop="rawMaterials" />
        <el-table-column label="附件" align="center" prop="attachmentUrl" width="100">
          <template #default="scope">
            <image-preview :src="scope.row.attachmentUrl" :width="50" :height="50"/>
          </template>
        </el-table-column>
        <!-- <el-table-column label="附件id" align="center" prop="attachment" /> -->
        <el-table-column label="审核人" align="center" prop="reviewer" />
        <el-table-column label="审核状态" align="center" prop="reviewStatus" />
        <el-table-column label="订单状态" align="center" prop="orderStatus">
          <template #default="scope">
            <dict-tag :options="order_status" :value="scope.row.orderStatus"/>
          </template>
        </el-table-column>
        <el-table-column label="订单类型" align="center" prop="orderType">
          <template #default="scope">
            <dict-tag :options="order_type" :value="scope.row.orderType"/>
          </template>
        </el-table-column>
        <el-table-column label="生产类型" align="center" prop="productionType">
          <template #default="scope">
            <dict-tag :options="production_type" :value="scope.row.productionType"/>
          </template>
        </el-table-column>
        <el-table-column label="生产状态" align="center" prop="productionStatus">
          <template #default="scope">
            <dict-tag :options="production_status" :value="scope.row.productionStatus"/>
          </template>
        </el-table-column>
        <!-- <el-table-column label="附件_url" align="center" prop="attachmentUrl" /> -->
        <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
          <template #default="scope">
            <el-tooltip content="修改" placement="top">
              <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)" v-hasPermi="['system:order:edit']"></el-button>
            </el-tooltip>
            <el-tooltip content="删除" placement="top">
              <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)" v-hasPermi="['system:order:remove']"></el-button>
            </el-tooltip>
          </template>
        </el-table-column>
      </el-table>

      <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" @pagination="getList" />
    </el-card>
    <!-- 添加或修改俊凯-订单对话框 -->
    <el-dialog :title="dialog.title" v-model="dialog.visible" width="500px" append-to-body>
      <el-form ref="orderFormRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="合同编号" prop="contractNumber">
          <el-input v-model="form.contractNumber" placeholder="请输入合同编号" />
        </el-form-item>
        <el-form-item label="商品名称" prop="productName">
          <el-input v-model="form.productName" placeholder="请输入商品名称" />
        </el-form-item>
        <el-form-item label="数量" prop="quantity">
          <el-input v-model="form.quantity" placeholder="请输入数量" />
        </el-form-item>
        <el-form-item label="经办人" prop="handlerId">
          <el-badge :value="userSelectCount" :max="10" class="item" v-model="form.handlerId">
            <el-button v-model="form.handlerId" type="primary" @click="openUserSelect">选择经办人</el-button>
          </el-badge>
        </el-form-item>
        <el-form-item label="原材料" prop="rawMaterials">
          <el-input v-model="form.rawMaterials" placeholder="请输入原材料" />
        </el-form-item>
        <el-form-item label="交货时间" prop="deliveryTime">
          <el-date-picker clearable
            v-model="form.deliveryTime"
            type="datetime"
            value-format="YYYY-MM-DD HH:mm:ss"
            placeholder="请选择交货时间">
          </el-date-picker>
        </el-form-item>
        <el-form-item label="合同金额" prop="contractAmount">
          <el-input v-model="form.contractAmount" placeholder="请输入合同金额" />
        </el-form-item>
        <el-form-item label="附件" prop="attachment">
          <image-upload v-model="form.attachment"/>
        </el-form-item>
<!--        <el-form-item label="订单状态" prop="orderStatus">
          <el-radio-group v-model="form.orderStatus">
            <el-radio
              v-for="dict in order_status"
              :key="dict.value"
              :value="parseInt(dict.value)"
            >{{dict.label}}</el-radio>
          </el-radio-group>
        </el-form-item> -->
        <el-form-item label="订单类型" prop="orderType">
          <el-select v-model="form.orderType" placeholder="请选择订单类型">
            <el-option
                v-for="dict in order_type"
                :key="dict.value"
                :label="dict.label"
                :value="parseInt(dict.value)"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="生产类型" prop="productionType">
          <el-select v-model="form.productionType" placeholder="请选择生产类型">
            <el-option
                v-for="dict in production_type"
                :key="dict.value"
                :label="dict.label"
                :value="parseInt(dict.value)"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" placeholder="请输入备注" />
        </el-form-item>
<!--        <el-form-item label="生产状态" prop="productionStatus">
          <el-radio-group v-model="form.productionStatus">
            <el-radio
              v-for="dict in production_status"
              :key="dict.value"
              :value="parseInt(dict.value)"
            >{{dict.label}}</el-radio>
          </el-radio-group>
        </el-form-item> -->
<!--        <el-form-item label="附件_url" prop="attachmentUrl">
          <el-input v-model="form.attachmentUrl" placeholder="请输入附件_url" />
        </el-form-item> -->
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button :loading="buttonLoading" type="primary" @click="submitForm">确 定</el-button>
          <el-button @click="cancel">取 消</el-button>
        </div>
      </template>
    </el-dialog>


    <!-- 经办人 -->
      <UserSelect ref="userSelectRef" :multiple="true" :data="selectUserIds" @confirm-call-back="userSelectCallBack"></UserSelect>

  </div>
</template>

<script setup name="Order" lang="ts">
import { listOrder, getOrder, delOrder, addOrder, updateOrder } from '@/api/system/order';
import { OrderVO, OrderQuery, OrderForm } from '@/api/system/order/types';

import { listOss, delOss } from '@/api/system/oss';
import ImagePreview from '@/components/ImagePreview/index.vue';
import { OssForm, OssQuery, OssVO } from '@/api/system/oss/types';

import UserSelect from '@/components/UserSelect/index.vue';
import { UserVO } from '@/api/system/user/types';

const userSelectRef = ref<InstanceType<typeof UserSelect>>();
//经办人id
const selectUserIds = ref<Array<number | string>>([]);
//经办人选择数量
const userSelectCount = ref(0);


const router = useRouter();
const ossList = ref<OssVO[]>([]);
const showTable = ref(true);
const type = ref(0);
const previewListResource = ref(true);
const dateRangeCreateTime = ref<[DateModelType, DateModelType]>(['', '']);



const { proxy } = getCurrentInstance() as ComponentInternalInstance;
const { order_status, production_status, order_type, production_type } = toRefs<any>(proxy?.useDict('order_status', 'production_status', 'order_type', 'production_type'));

const orderList = ref<OrderVO[]>([]);
const buttonLoading = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref<Array<string | number>>([]);
const single = ref(true);
const multiple = ref(true);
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

const initFormData: OrderForm = {
  orderId: undefined,
  contractNumber: undefined,
  productName: undefined,
  quantity: undefined,
  handlerId: [],
  remark: undefined,
  rawMaterials: undefined,
  deliveryTime: undefined,
  contractAmount: undefined,
  attachment: undefined,
  reviewer: [],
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
    handlerId: [],
    rawMaterials: undefined,
    contractAmount: undefined,
    reviewer: undefined,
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
    orderId: [
      { required: true, message: "订单ID不能为空", trigger: "blur" }
    ],
    contractNumber: [
      { required: true, message: "合同编号不能为空", trigger: "blur" }
    ],
    quantity: [
      { required: true, message: "数量不能为空", trigger: "blur" }
    ],
    contractAmount: [
      { required: true, message: "合同金额不能为空", trigger: "blur" }
    ],
  }
});

const { queryParams, form, rules } = toRefs(data);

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
  handleQuery();
}

/** 多选框选中数据 */
const handleSelectionChange = (selection: OrderVO[]) => {
  ids.value = selection.map(item => item.orderId);
  single.value = selection.length != 1;
  multiple.value = !selection.length;
}

/** 新增按钮操作 */
const handleAdd = () => {
  reset();
  dialog.visible = true;
  dialog.title = "添加俊凯-订单";
}

/** 修改按钮操作 */
const handleUpdate = async (row?: OrderVO) => {
  reset();
  const _orderId = row?.orderId || ids.value[0]
  const res = await getOrder(_orderId);
  Object.assign(form.value, res.data);
  form.value.reviewer = form.value.reviewer.split(",");
  dialog.visible = true;
  dialog.title = "修改俊凯-订单";
}

/** 提交按钮 */
const submitForm = () => {
  orderFormRef.value?.validate(async (valid: boolean) => {
    if (valid) {
      buttonLoading.value = true;
        form.value.reviewer = form.value.reviewer.join(",");
      if (form.value.orderId) {
        await updateOrder(form.value).finally(() =>  buttonLoading.value = false);
      } else {
        await addOrder(form.value).finally(() =>  buttonLoading.value = false);
      }
      proxy?.$modal.msgSuccess("操作成功");
      dialog.visible = false;
      await getList();
    }
  });
}

/** 删除按钮操作 */
const handleDelete = async (row?: OrderVO) => {
  const _orderIds = row?.orderId || ids.value;
  await proxy?.$modal.confirm('是否确认删除俊凯-订单编号为"' + _orderIds + '"的数据项？').finally(() => loading.value = false);
  await delOrder(_orderIds);
  proxy?.$modal.msgSuccess("删除成功");
  await getList();
}

/** 导出按钮操作 */
const handleExport = () => {
  proxy?.download('system/order/export', {
    ...queryParams.value
  }, `order_${new Date().getTime()}.xlsx`)
}
onMounted(() => {
  getList();
});



//打开经办人选择
const openUserSelect = () => {
  userSelectRef.value.open();
};

//确认选择申请人
const userSelectCallBack = (data: UserVO[]) => {
  userSelectCount.value = 0;
  if (data && data.length > 0) {
    userSelectCount.value = data.length;
    selectUserIds.value = data.map((item) => item.userId);
    // form.value.handlerId = selectUserIds.value;
    queryParams.value.handlerId = selectUserIds.value;
  }
};

</script>
