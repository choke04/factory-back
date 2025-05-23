<template>
  <div class="p-2">
    <transition :enter-active-class="proxy?.animate.searchAnimate.enter" :leave-active-class="proxy?.animate.searchAnimate.leave">
      <div v-show="showSearch" class="mb-[10px]">
        <el-card shadow="hover">
          <el-form ref="queryFormRef" :model="queryParams" :inline="true">
<!--            <el-form-item label="产品编码" prop="productCode">-->
<!--              <el-input v-model="queryParams.productCode" placeholder="请输入产品编码" clearable @keyup.enter="handleQuery" />-->
<!--            </el-form-item>-->
            <el-form-item label="产品名称" prop="productName">
              <el-input v-model="queryParams.productName" placeholder="请输入产品名称" clearable @keyup.enter="handleQuery" />
            </el-form-item>
            <el-form-item label="产品分类" prop="productType">
              <el-select v-model="queryParams.productType" placeholder="请选择产品分类" clearable >
                <el-option v-for="dict in production_type" :key="dict.value" :label="dict.label" :value="dict.value"/>
              </el-select>
            </el-form-item>
            <el-form-item label="合同编号" prop="contractNumber">
              <el-input v-model="queryParams.contractNumber" placeholder="请输入合同编号" clearable @keyup.enter="handleQuery" />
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
<!--            <el-button type="primary" plain icon="Plus" @click="handleAdd" v-hasPermi="['system:productWarehouse:add']">新增</el-button>-->
<!--          </el-col>-->
          <el-col :span="1.5">
            <el-button type="success" plain icon="Edit" :disabled="single" @click="handleUpdate()" v-hasPermi="['system:productWarehouse:edit']">修改</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="danger" plain icon="Delete" :disabled="multiple" @click="handleDelete()" v-hasPermi="['system:productWarehouse:remove']">删除</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="warning" plain icon="Download" @click="handleExport" v-hasPermi="['system:productWarehouse:export']">导出</el-button>
          </el-col>
          <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
        </el-row>
      </template>

      <el-table v-loading="loading" :data="productWarehouseList" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column label="产品id" align="center" prop="productId" v-if="false" />
<!--        <el-table-column label="产品编码" align="center" prop="productCode" />-->
        <el-table-column label="订单ID" align="center" prop="orderId" v-if="false" />
        <el-table-column label="合同编号" align="center" prop="contractNumber" v-if="true" />
        <el-table-column label="产品名称" align="center" prop="productName" />
        <el-table-column label="产品分类" align="center" prop="productType">
          <template #default="scope">
            <dict-tag :options="production_type" :value="scope.row.productType"/>
          </template>
        </el-table-column>
        <el-table-column label="库存数量" align="center" prop="inventoryQuantity" />
        <el-table-column label="备注" align="center" prop="remark" />

        <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
          <template #default="scope">
            <el-tooltip content="修改" placement="top">
              <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)" v-hasPermi="['system:productWarehouse:edit']"></el-button>
            </el-tooltip>
            <el-tooltip content="删除" placement="top">
              <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)" v-hasPermi="['system:productWarehouse:remove']"></el-button>
            </el-tooltip>
          </template>
        </el-table-column>
      </el-table>

      <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" @pagination="getList" />
    </el-card>
    <!-- 添加或修改产品仓库对话框 -->
    <el-dialog :title="dialog.title" v-model="dialog.visible" width="500px" append-to-body>
      <el-form ref="productWarehouseFormRef" :model="form" :rules="rules" label-width="80px">
<!--        <el-form-item label="产品编码" prop="productCode">-->
<!--          <el-input v-model="form.productCode" placeholder="请输入产品编码" />-->
<!--        </el-form-item>-->
        <el-form-item label="产品名称" prop="productName">
          <el-input v-model="form.productName" placeholder="请输入产品名称" />
        </el-form-item>
        <el-form-item label="产品分类" prop="productType">
          <el-select v-model="form.productType" placeholder="请选择产品分类">
            <el-option
                v-for="dict in production_type"
                :key="dict.value"
                :label="dict.label"
                :value="dict.value"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="库存数量" prop="inventoryQuantity">
          <el-input v-model="form.inventoryQuantity" placeholder="请输入库存数量" />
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
  </div>
</template>

<script setup name="ProductWarehouse" lang="ts">
import { listProductWarehouse, getProductWarehouse, delProductWarehouse, addProductWarehouse, updateProductWarehouse } from '@/api/system/productWarehouse';
import { ProductWarehouseVO, ProductWarehouseQuery, ProductWarehouseForm } from '@/api/system/productWarehouse/types';

const { proxy } = getCurrentInstance() as ComponentInternalInstance;
const { production_type } = toRefs<any>(proxy?.useDict('production_type'));

const productWarehouseList = ref<ProductWarehouseVO[]>([]);
const buttonLoading = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref<Array<string | number>>([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);

const queryFormRef = ref<ElFormInstance>();
const productWarehouseFormRef = ref<ElFormInstance>();

const dialog = reactive<DialogOption>({
  visible: false,
  title: ''
});

const initFormData: ProductWarehouseForm = {
  productId: undefined,
  productCode: undefined,
  productName: undefined,
  productType: undefined,
  inventoryQuantity: undefined,
  remark: undefined,
  contractNumber: undefined
}
const data = reactive<PageData<ProductWarehouseForm, ProductWarehouseQuery>>({
  form: {...initFormData},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    productCode: undefined,
    productName: undefined,
    productType: undefined,
    contractNumber: undefined,
    params: {
    }
  },
  rules: {
    productId: [
      { required: true, message: "产品id不能为空", trigger: "blur" }
    ],
    productName: [
      { required: true, message: "产品名称不能为空", trigger: "blur" }
    ],
    inventoryQuantity: [
      { required: true, message: "库存数量不能为空", trigger: "blur" }
    ],
    contractNumber: [
      { required: true, message: "合同编号不能为空", trigger: "blur" }
    ]
  }
});

const { queryParams, form, rules } = toRefs(data);

/** 查询产品仓库列表 */
const getList = async () => {
  loading.value = true;
  const res = await listProductWarehouse(queryParams.value);
  productWarehouseList.value = res.rows;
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
  productWarehouseFormRef.value?.resetFields();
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
const handleSelectionChange = (selection: ProductWarehouseVO[]) => {
  ids.value = selection.map(item => item.productId);
  single.value = selection.length != 1;
  multiple.value = !selection.length;
}

/** 新增按钮操作 */
const handleAdd = () => {
  reset();
  dialog.visible = true;
  dialog.title = "添加产品仓库";
}

/** 修改按钮操作 */
const handleUpdate = async (row?: ProductWarehouseVO) => {
  reset();
  const _productId = row?.productId || ids.value[0]
  const res = await getProductWarehouse(_productId);
  Object.assign(form.value, res.data);
  dialog.visible = true;
  dialog.title = "修改产品仓库";
}

/** 提交按钮 */
const submitForm = () => {
  productWarehouseFormRef.value?.validate(async (valid: boolean) => {
    if (valid) {
      buttonLoading.value = true;
      if (form.value.productId) {
        await updateProductWarehouse(form.value).finally(() =>  buttonLoading.value = false);
      } else {
        await addProductWarehouse(form.value).finally(() =>  buttonLoading.value = false);
      }
      proxy?.$modal.msgSuccess("操作成功");
      dialog.visible = false;
      await getList();
    }
  });
}

/** 删除按钮操作 */
const handleDelete = async (row?: ProductWarehouseVO) => {
  const _productIds = row?.productId || ids.value;
  await proxy?.$modal.confirm('是否确认删除产品仓库编号为"' + _productIds + '"的数据项？').finally(() => loading.value = false);
  await delProductWarehouse(_productIds);
  proxy?.$modal.msgSuccess("删除成功");
  await getList();
}

/** 导出按钮操作 */
const handleExport = () => {
  proxy?.download('system/productWarehouse/export', {
    ...queryParams.value
  }, `productWarehouse_${new Date().getTime()}.xlsx`)
}

onMounted(() => {
  getList();
});
</script>
