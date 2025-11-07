<template>
  <div class="p-2">
    <transition :enter-active-class="proxy?.animate.searchAnimate.enter" :leave-active-class="proxy?.animate.searchAnimate.leave">
      <div v-show="showSearch" class="mb-[10px]">
        <el-card shadow="hover">
          <el-form ref="queryFormRef" :model="queryParams" :inline="true">
            <el-form-item label="合同编号" prop="contractNumber">
              <el-input v-model="queryParams.contractNumber" placeholder="请输入合同编号" clearable @keyup.enter="handleQuery" />
            </el-form-item>
            <el-form-item label="合同编号" prop="encode">
              <el-input v-model="queryParams.encode" placeholder="请输入物料号" clearable @keyup.enter="handleQuery" />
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
          <el-col :span="1.5">
            <el-button type="warning" plain icon="Download" @click="handleExport" v-hasPermi="['system:purchaseRecords:export']">
              导出
            </el-button>
          </el-col>
          <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
        </el-row>
      </template>


      <el-table v-loading="loading" :data="purchaseRecordsList" @selection-change="handleSelectionChange"
                header-row-class-name="sticky-header"
                :max-height="tableMaxHeight"
                style="overflow: auto;">
        <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
          <template #default="scope">
            <el-tooltip content="检验入库" placement="top">
              <el-button link v-if="shouldShowButton(scope.row)" type="primary" icon="Plus" @click="handlePlus(scope.row)" v-hasPermi="['system:purchaseRecords:rk']"></el-button>
            </el-tooltip>
            <el-tooltip content="上传合格证" placement="top">
              <el-button link v-if="shouldShowButton(scope.row)" type="primary" icon="Edit" @click="handleUpdate(scope.row)" v-hasPermi="['system:purchaseRecords:edit']"></el-button>
            </el-tooltip>
            <el-tooltip content="删除" placement="top">
              <el-button link v-if="shouldShowButton(scope.row)" type="primary" icon="Delete" @click="handleDelete(scope.row)" v-hasPermi="['system:purchaseRecords:remove']"></el-button>
            </el-tooltip>
          </template>
        </el-table-column>
        <el-table-column label="合同编号" align="center" prop="contractNumber" />
        <el-table-column label="物料号" align="center" prop="encode"  width="110"/>
        <el-table-column label="商品名称" align="center" prop="productName" />
        <el-table-column label="采购公司" align="center" prop="companyName" />
        <el-table-column label="数量" align="center" prop="quantity" />
        <el-table-column label="单价" align="center" prop="unitPrice" />
        <el-table-column label="总价" align="center" prop="price" />
        <el-table-column label="是否入库" align="center" prop="flag" />
        <el-table-column label="产品合格证" align="center" prop="finishedProductUrl" width="100">
          <template #default="scope" >
            <fileUpload2 v-model="scope.row.finishedProductFile"/>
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
        <el-form-item label="物料号" prop="encode" >
          <el-input v-model="form.encode" placeholder="请输入物料号" readonly />
        </el-form-item>
        <el-form-item label="商品名称" prop="productName">
          <el-input v-model="form.productName" placeholder="请输入商品名称" readonly/>
        </el-form-item>
        <el-form-item label="公司名称" prop="companyName">
          <el-input v-model="form.companyName" placeholder="请输入公司名称" readonly/>
        </el-form-item>
        <el-form-item label="数量" prop="quantity">
          <el-input v-model="form.quantity" placeholder="请输入数量" readonly/>
        </el-form-item>
        <el-form-item label="单价" prop="unitPrice">
          <el-input v-model="form.unitPrice" placeholder="请输入单价" readonly/>
        </el-form-item>
        <el-form-item label="总价" prop="price">
          <el-input v-model="price" placeholder="正在计算中。。。" readonly/>
        </el-form-item>
        <el-form-item label="产品合格证" prop="finishedProductFile">
          <fileUpload v-model="form.finishedProductFile"/>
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
import fileUpload2 from '@/components/FileUpload/index2.vue';
//设置表格的最大高度
import { ref, onMounted } from 'vue';
const tableMaxHeight = ref('700px'); // 可以根据需要调整最大高度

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
  encode: undefined,
  productName: undefined,
  quantity: undefined,
  companyName: undefined,
  unitPrice: undefined,
  price: undefined,
  flag: undefined,
  finishedProductFile: undefined,
  finishedProductUrl: undefined,
}
const data = reactive<PageData<PurchaseRecordsForm, PurchaseRecordsQuery>>({
  form: {...initFormData},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    contractNumber: undefined,
    encode: undefined,
    productName: undefined,
    companyName: undefined,
    flag: undefined,
    finishedProductFile: undefined,
    finishedProductUrl: undefined,
    params: {
    }
  },
  rules: {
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

  // 计算总页数
  const totalPages = Math.ceil(total.value / queryParams.value.pageSize);
  queryParams.value.pageNum = totalPages; // 设置为最后一页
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
// const handleAdd = () => {
//   reset();
//   dialog.visible = true;
//   dialog.title = "添加采购记录";
// }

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
      form.value.price = (form.value.quantity * form.value.unitPrice).toFixed(2);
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
  const _encode = row?.encode;
  const _purchaseRecordsIds = row?.purchaseRecordsId || ids.value;
  await proxy?.$modal.confirm('是否确认删除【合同编号】为【' + _contractNumber + '】的【' + _encode + '】采购记录？').finally(() => loading.value = false);
  await delPurchaseRecords(_purchaseRecordsIds);
  proxy?.$modal.msgSuccess("删除成功");
  await getList();
}

/** 入库按钮操作 */
const handlePlus = async (row?: PurchaseRecordsVO) => {
  const _contractNumber = row?.contractNumber;
  const _encode = row?.encode;
  if(!(row?.finishedProductUrl || row?.finishedProductFile) || (row?.finishedProductUrl === "" && row?.finishedProductFile === "")){
    proxy?.$modal.msgError("未上传产品合格证无法入库！！！");
  }else {
    await proxy?.$modal.confirm('是否确认【合同编号】为【' + _contractNumber + '】采购的【' + _encode + '】要入库！').finally(() => loading.value = false);
    row.flag = '已入库';
    await updatePurchaseRecords(row).finally(() =>  buttonLoading.value = false);
    proxy?.$modal.msgSuccess("入库成功");
    await getList();
  }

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
  // 示例："未入库之前可以修改"
  return row.flag === '未入库'|| row.flag === ''|| row.flag === undefined|| row.flag === null;
};

// 计算属性，用于计算采购金额
const price = computed(() => {
  return (form.value.quantity * form.value.unitPrice).toFixed(2)
})
</script>
