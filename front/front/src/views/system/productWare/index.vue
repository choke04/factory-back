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
            <el-button type="primary" plain icon="Plus" @click="handleAdd" v-hasPermi="['system:productWare:add']">新增</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="success" plain icon="Edit" :disabled="single" @click="handleUpdate()" v-hasPermi="['system:productWare:edit']">修改</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="danger" plain icon="Delete" :disabled="multiple" @click="handleDelete()" v-hasPermi="['system:productWare:remove']">删除</el-button>
          </el-col>
<!--          <el-col :span="1.5">-->
<!--            <el-button type="warning" plain icon="Download" @click="handleExport" v-hasPermi="['system:productWare:export']">导出</el-button>-->
<!--          </el-col>-->
          <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
        </el-row>
      </template>

      <el-table v-loading="loading" :data="productWareList" @selection-change="handleSelectionChange">
<!--        <el-table-column type="selection" width="55" align="center" />-->
<!--        <el-table-column label="生产记录id" align="center" prop="productSchemeId" v-if="true" />-->
<!--        <el-table-column label="订单ID" align="center" prop="orderId" />-->
        <el-table-column label="合同编号" align="center" prop="contractNumber" />
        <el-table-column label="商品名称" align="center" prop="productName" />
        <el-table-column label="数量" align="center" prop="quantity" />
        <el-table-column label="是否已入库" align="center" prop="flag" />
        <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
          <template #default="scope">
            <el-tooltip content="入库" placement="top">
              <el-button
                link
                type="primary"
                icon="Plus"
                @click="handlePlus(scope.row)"
                v-hasPermi="['system:purchaseRecords:edit']">
              </el-button>
            </el-tooltip>
            <el-tooltip content="修改" placement="top">
              <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)" v-hasPermi="['system:productWare:edit']"></el-button>
            </el-tooltip>
            <el-tooltip content="删除" placement="top">
              <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)" v-hasPermi="['system:productWare:remove']"></el-button>
            </el-tooltip>

          </template>
        </el-table-column>
      </el-table>

      <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" @pagination="getList" />
    </el-card>
    <!-- 添加或修改生产待入库对话框 -->
    <el-dialog :title="dialog.title" v-model="dialog.visible" width="500px" append-to-body>
      <el-form ref="productWareFormRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="合同编号" prop="contractNumber">
          <el-input v-model="form.contractNumber" placeholder="请输入合同编号" />
        </el-form-item>
        <el-form-item label="商品名称" prop="productName">
          <el-input v-model="form.productName" placeholder="请输入商品名称" />
        </el-form-item>
        <el-form-item label="数量" prop="quantity">
          <el-input v-model="form.quantity" placeholder="请输入数量" />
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

<script setup name="ProductWare" lang="ts">
import { listProductWare, getProductWare, delProductWare, addProductWare, updateProductWare } from '@/api/system/productWare';
import { ProductWareVO, ProductWareQuery, ProductWareForm } from '@/api/system/productWare/types';

const { proxy } = getCurrentInstance() as ComponentInternalInstance;

const productWareList = ref<ProductWareVO[]>([]);
const buttonLoading = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref<Array<string | number>>([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);

const queryFormRef = ref<ElFormInstance>();
const productWareFormRef = ref<ElFormInstance>();

const dialog = reactive<DialogOption>({
  visible: false,
  title: ''
});

const initFormData: ProductWareForm = {
  productSchemeId: undefined,
  orderId: undefined,
  contractNumber: undefined,
  productName: undefined,
  quantity: undefined,
  flag: undefined
}
const data = reactive<PageData<ProductWareForm, ProductWareQuery>>({
  form: {...initFormData},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    contractNumber: undefined,
    productName: undefined,
    flag: undefined,
    params: {
    }
  },
  rules: {
    productSchemeId: [
      { required: true, message: "生产记录id不能为空", trigger: "blur" }
    ],
    orderId: [
      { required: true, message: "订单ID不能为空", trigger: "blur" }
    ],
    contractNumber: [
      { required: true, message: "合同编号不能为空", trigger: "blur" }
    ],
    productName: [
      { required: true, message: "商品名称不能为空", trigger: "blur" }
    ],
    quantity: [
      { required: true, message: "数量不能为空", trigger: "blur" }
    ],
  }
});

const { queryParams, form, rules } = toRefs(data);

/** 查询生产待入库列表 */
const getList = async () => {
  loading.value = true;
  const res = await listProductWare(queryParams.value);
  productWareList.value = res.rows;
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
  productWareFormRef.value?.resetFields();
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
const handleSelectionChange = (selection: ProductWareVO[]) => {
  ids.value = selection.map(item => item.productSchemeId);
  single.value = selection.length != 1;
  multiple.value = !selection.length;
}

/** 新增按钮操作 */
const handleAdd = () => {
  reset();
  dialog.visible = true;
  dialog.title = "添加生产待入库";
}

/** 修改按钮操作 */
const handleUpdate = async (row?: ProductWareVO) => {
  reset();
  const _productSchemeId = row?.productSchemeId || ids.value[0]
  const res = await getProductWare(_productSchemeId);
  Object.assign(form.value, res.data);
  dialog.visible = true;
  dialog.title = "修改生产待入库";
}

/** 提交按钮 */
const submitForm = () => {
  productWareFormRef.value?.validate(async (valid: boolean) => {
    if (valid) {
      buttonLoading.value = true;
      if (form.value.productSchemeId) {
        await updateProductWare(form.value).finally(() =>  buttonLoading.value = false);
      } else {
        await addProductWare(form.value).finally(() =>  buttonLoading.value = false);
      }
      proxy?.$modal.msgSuccess("操作成功");
      dialog.visible = false;
      await getList();
    }
  });
}

/** 删除按钮操作 */
const handleDelete = async (row?: ProductWareVO) => {
  const _productSchemeIds = row?.productSchemeId || ids.value;
  await proxy?.$modal.confirm('是否确认删除生产待入库编号为"' + _productSchemeIds + '"的数据项？').finally(() => loading.value = false);
  await delProductWare(_productSchemeIds);
  proxy?.$modal.msgSuccess("删除成功");
  await getList();
}

/** 导出按钮操作 */
const handleExport = () => {
  proxy?.download('system/productWare/export', {
    ...queryParams.value
  }, `productWare_${new Date().getTime()}.xlsx`)
}

onMounted(() => {
  getList();
});

/** 入库按钮操作 */
const handlePlus = async (row?: ProductWareVO) => {
  const _contractNumber = row?.contractNumber;
  const _productName = row?.productName;
  await proxy?.$modal.confirm('是否确认【合同编号】为【' + _contractNumber + '】生产的【' + _productName + '】要入库！').finally(() => loading.value = false);
  row.flag = '已入库';

  await updateProductWare(row).finally(() =>  buttonLoading.value = false);
  proxy?.$modal.msgSuccess("入库成功");
  await getList();
}
</script>
