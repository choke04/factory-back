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
            <el-form-item label="公司名称" prop="companyName">
              <el-input v-model="queryParams.companyName" placeholder="请输入公司名称" clearable @keyup.enter="handleQuery" />
            </el-form-item>
            <el-form-item label="是否入库" prop="flag">
              <el-select v-model="queryParams.flag" placeholder="请选择订单状态">
                <el-option
                  v-for="item in options"
                  :key="item.value"
                  :label="item.label"
                  :value="item.value"
                />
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
<!--          <el-col :span="1.5">-->
<!--            <el-button type="primary" plain icon="Plus" @click="handleAdd" v-hasPermi="['system:purchaseRecords:add']">新增</el-button>-->
<!--          </el-col>-->
          <el-col :span="1.5">
            <el-button type="success" plain icon="Edit" :disabled="single" @click="handleUpdate()" v-hasPermi="['system:purchaseRecords:edit']">修改</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="danger" plain icon="Delete" :disabled="multiple" @click="handleDelete()" v-hasPermi="['system:purchaseRecords:remove']">删除</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="warning" plain icon="Download" @click="handleExport" v-hasPermi="['system:purchaseRecords:export']">导出</el-button>
          </el-col>
          <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
        </el-row>
      </template>

      <el-table v-loading="loading" :data="purchaseRecordsList" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" align="center" />
<!--        <el-table-column label="采购记录id" align="center" prop="purchaseRecordsId" v-if="true" />-->
<!--        <el-table-column label="订单ID" align="center" prop="orderId" />-->
        <el-table-column label="合同编号" align="center" prop="contractNumber" />
        <el-table-column label="商品名称" align="center" prop="productName" />
        <el-table-column label="采购公司" align="center" prop="companyName" />
        <el-table-column label="数量" align="center" prop="quantity" />
        <el-table-column label="单价" align="center" prop="unitPrice" />
        <el-table-column label="总价" align="center" prop="price" />
        <el-table-column label="是否入库" align="center" prop="flag" />
        <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
          <template #default="scope">
            <el-tooltip content="入库" placement="top">
              <el-button
                link
                v-if="shouldShowButton(scope.row)"
                type="primary"
                icon="Plus"
                @click="handlePlus(scope.row)"
                v-hasPermi="['system:purchaseRecords:edit']">
              </el-button>
            </el-tooltip>
            <el-tooltip content="修改" placement="top">
              <el-button link v-if="shouldShowButton(scope.row)" type="primary" icon="Edit" @click="handleUpdate(scope.row)" v-hasPermi="['system:purchaseRecords:edit']"></el-button>
            </el-tooltip>
            <el-tooltip content="删除" placement="top">
              <el-button link v-if="shouldShowButton(scope.row)" type="primary" icon="Delete" @click="handleDelete(scope.row)" v-hasPermi="['system:purchaseRecords:remove']"></el-button>
            </el-tooltip>
          </template>
        </el-table-column>
      </el-table>

      <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" @pagination="getList" />
    </el-card>
    <!-- 添加或修改采购记录对话框 -->
    <el-dialog :title="dialog.title" v-model="dialog.visible" width="500px" append-to-body>
      <el-form ref="purchaseRecordsFormRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="合同编号" prop="contractNumber" >
          <el-input v-model="form.contractNumber" placeholder="请输入合同编号" readonly />
        </el-form-item>
        <el-form-item label="商品名称" prop="productName">
          <el-input v-model="form.productName" placeholder="请输入商品名称" readonly/>
        </el-form-item>
        <el-form-item label="数量" prop="quantity">
          <el-input v-model="form.quantity" placeholder="请输入数量" />
        </el-form-item>
        <el-form-item label="公司名称" prop="companyName">
          <el-input v-model="form.companyName" placeholder="请输入公司名称" />
        </el-form-item>
        <el-form-item label="单价" prop="unitPrice">
          <el-input v-model="form.unitPrice" placeholder="请输入单价" />
        </el-form-item>
        <el-form-item label="总价" prop="price">
          <el-input v-model="form.price" placeholder="请输入总价" />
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

<script setup name="PurchaseRecords" lang="ts">
import { listPurchaseRecords, getPurchaseRecords, delPurchaseRecords, addPurchaseRecords, updatePurchaseRecords } from '@/api/system/purchaseRecords';
import { PurchaseRecordsVO, PurchaseRecordsQuery, PurchaseRecordsForm } from '@/api/system/purchaseRecords/types';

const { proxy } = getCurrentInstance() as ComponentInternalInstance;

const purchaseRecordsList = ref<PurchaseRecordsVO[]>([]);
const buttonLoading = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref<Array<string | number>>([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);

const queryFormRef = ref<ElFormInstance>();
const purchaseRecordsFormRef = ref<ElFormInstance>();

const dialog = reactive<DialogOption>({
  visible: false,
  title: ''
});

const initFormData: PurchaseRecordsForm = {
  purchaseRecordsId: undefined,
  orderId: undefined,
  contractNumber: undefined,
  productName: undefined,
  quantity: undefined,
  companyName: undefined,
  unitPrice: undefined,
  price: undefined,
  flag: undefined,
}
const data = reactive<PageData<PurchaseRecordsForm, PurchaseRecordsQuery>>({
  form: {...initFormData},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    contractNumber: undefined,
    productName: undefined,
    companyName: undefined,
    flag: undefined,
    params: {
    }
  },
  rules: {
    purchaseRecordsId: [
      { required: true, message: "采购记录id不能为空", trigger: "blur" }
    ],
    orderId: [
      { required: true, message: "订单ID不能为空", trigger: "blur" }
    ],
    contractNumber: [
      { required: true, message: "合同编号不能为空", trigger: "blur" }
    ],
    companyName: [
      { required: true, message: "公司名称不能为空", trigger: "blur" }
    ],
  }
});

const { queryParams, form, rules } = toRefs(data);

/** 查询采购记录列表 */
const getList = async () => {
  loading.value = true;
  const res = await listPurchaseRecords(queryParams.value);
  purchaseRecordsList.value = res.rows;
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
  purchaseRecordsFormRef.value?.resetFields();
}

/** 搜索按钮操作 */
const handleQuery = () => {
  queryParams.value.pageNum = 1;
  getList();
}

/** 重置按钮操作 */
const resetQuery = () => {
  queryFormRef.value?.resetFields();
  handleQuery();
}

/** 多选框选中数据 */
const handleSelectionChange = (selection: PurchaseRecordsVO[]) => {
  ids.value = selection.map(item => item.purchaseRecordsId);
  single.value = selection.length != 1;
  multiple.value = !selection.length;
}

/** 新增按钮操作 */
const handleAdd = () => {
  reset();
  dialog.visible = true;
  dialog.title = "添加采购记录";
}

/** 修改按钮操作 */
const handleUpdate = async (row?: PurchaseRecordsVO) => {
  reset();
  const _purchaseRecordsId = row?.purchaseRecordsId || ids.value[0]
  const res = await getPurchaseRecords(_purchaseRecordsId);
  Object.assign(form.value, res.data);
  dialog.visible = true;
  dialog.title = "修改采购记录";
}

/** 提交按钮 */
const submitForm = () => {
  purchaseRecordsFormRef.value?.validate(async (valid: boolean) => {
    if (valid) {
      buttonLoading.value = true;
      if (form.value.purchaseRecordsId) {
        await updatePurchaseRecords(form.value).finally(() =>  buttonLoading.value = false);
      } else {
        await addPurchaseRecords(form.value).finally(() =>  buttonLoading.value = false);
      }
      proxy?.$modal.msgSuccess("操作成功");
      dialog.visible = false;
      await getList();
    }
  });
}

/** 删除按钮操作 */
const handleDelete = async (row?: PurchaseRecordsVO) => {
  const _contractNumber = row?.contractNumber;
  const _purchaseRecordsIds = row?.purchaseRecordsId || ids.value;
  await proxy?.$modal.confirm('是否确认删除【合同编号】为【' + _contractNumber + '】的采购记录？').finally(() => loading.value = false);
  await delPurchaseRecords(_purchaseRecordsIds);
  proxy?.$modal.msgSuccess("删除成功");
  await getList();
}

/** 入库按钮操作 */
const handlePlus = async (row?: PurchaseRecordsVO) => {
  const _contractNumber = row?.contractNumber;
  const _productName = row?.productName;
  const _purchaseRecordsIds = row?.purchaseRecordsId || ids.value;
  await proxy?.$modal.confirm('是否确认【合同编号】为【' + _contractNumber + '】采购的【' + _productName + '】要入库！').finally(() => loading.value = false);
  row.flag = '已入库';
  await updatePurchaseRecords(row).finally(() =>  buttonLoading.value = false);
  proxy?.$modal.msgSuccess("入库成功");
  await getList();
}

/** 导出按钮操作 */
const handleExport = () => {
  proxy?.download('system/purchaseRecords/export', {
    ...queryParams.value
  }, `purchaseRecords_${new Date().getTime()}.xlsx`)
}

onMounted(() => {
  getList();
});

// 定义审核选项列表
const options = [
  {value: '已入库', label: '已入库'},
  {value: '未入库', label: '未入库'},
];

// 判断是否显示按钮的逻辑
const shouldShowButton = (row?: PurchaseRecordsVO) => {
  console.log(row.flag);
  // 示例：仅当订单状态为 "采购中"且是“外协订单” 时显示按钮
  return row.flag === '未入库'|| row.flag === ''|| row.flag === undefined|| row.flag === null;
};
</script>
