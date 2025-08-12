<template>
  <div class="p-2">
    <transition :enter-active-class="proxy?.animate.searchAnimate.enter" :leave-active-class="proxy?.animate.searchAnimate.leave">
      <div v-show="showSearch" class="mb-[10px]">
        <el-card shadow="hover">
          <el-form ref="queryFormRef" :model="queryParams" :inline="true">
            <el-form-item label="产品名称" prop="productionId">
              <el-select v-model="queryParams.productId" placeholder="请选择产品类型">
                <el-option
                  v-for="dict in productList"
                  :key="dict.productId"
                  :label="dict.productName"
                  :value="dict.productId"
                clearable @keyup.enter="handleQuery"></el-option>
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
            <el-button type="primary" plain icon="Plus" @click="handleAdd" v-hasPermi="['system:productScheme:add']">新增</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="danger" plain icon="Delete" :disabled="multiple" @click="handleDelete()" v-hasPermi="['system:productScheme:remove']">删除</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="warning" plain icon="Top" @click="handleImport" v-hasPermi="['system:productScheme:export']">
              导入
            </el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="warning" plain icon="Download" @click="handleExport" v-hasPermi="['system:productScheme:export']">导出</el-button>
          </el-col>
          <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
        </el-row>
      </template>

      <el-table v-loading="loading" :data="productSchemeList" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column label="序号" width="50" type="index" align="center">
          <template #default="scope">
            <span>{{ (queryParams.pageNum - 1) * queryParams.pageSize + scope.$index + 1 }}</span>
          </template>
        </el-table-column>
        <el-table-column label="流程id" align="center" prop="schemeId" v-if="false" />
        <el-table-column label="流程名称" align="center" prop="schemeName" />
        <el-table-column label="流程工序" align="center" prop="sort" />
        <el-table-column label="流程所属产品id" align="center" prop="productId" v-if="false" />
        <el-table-column label="产品名称" align="center" prop="productName"/>
        <el-table-column label="默认申请人id" align="center" prop="defaultApplicant" v-if="false" />
        <el-table-column label="默认申请人" align="center" prop="defaultApplicantNameList"/>
        <el-table-column label="默认审核人id" align="center" prop="productId" v-if="false" />
        <el-table-column label="默认审核人" align="center" prop="defaultAuditorName"/>
        <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
          <template #default="scope">
            <el-tooltip content="修改" placement="top">
              <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)" v-hasPermi="['system:productScheme:edit']"></el-button>
            </el-tooltip>
            <el-tooltip content="删除" placement="top">
              <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)" v-hasPermi="['system:productScheme:remove']"></el-button>
            </el-tooltip>
          </template>
        </el-table-column>
      </el-table>

      <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" @pagination="getList" />
    </el-card>
    <!-- 添加或修改产品生产流程对话框 -->
    <el-dialog :title="dialog.title" v-model="dialog.visible" width="500px" append-to-body>
      <el-form ref="productSchemeFormRef" :model="form" :rules="rules" label-width="100px" label-position="left">
        <el-form-item label="流程名称" prop="schemeName">
          <el-input v-model="form.schemeName" placeholder="请输入流程名称" />
        </el-form-item>
        <el-form-item label="流程工序" prop="sort">
          <el-input v-model="form.sort" placeholder="请输入流程工序" />
        </el-form-item>
        <el-form-item label="产品名称" prop="productId">
          <el-select v-model="form.productId" placeholder="请选择产品类型">
            <el-option
                v-for="dict in productList"
                :key="dict.productId"
                :label="dict.productName"
                :value="dict.productId"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="默认申请人" prop="defaultApplicant">
              <el-select v-model="form.defaultApplicant" filterable multiple placeholder="请选择默认申请人">
                <el-option
                  v-for="item in userList"
                  :key="item.userId"
                  :label="item.nickName"
                  :value="item.userId"
                ></el-option>
              </el-select>
        </el-form-item>
        <el-form-item label="默认审核人" prop="defaultAuditor">
          <el-select v-model="form.defaultAuditor" placeholder="请选择默认审核人">
            <el-option
                v-for="dict in userList"
                :key="dict.userId"
                :label="dict.nickName"
                :value="dict.userId"
            ></el-option>
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button :loading="buttonLoading" type="primary" @click="submitForm">确 定</el-button>
          <el-button @click="cancel">取 消</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 导入对话框 -->
    <el-dialog v-model="upload.open" :title="upload.title" width="400px" append-to-body>
      <el-upload
        ref="uploadRef"
        :limit="1"
        accept=".xlsx, .xls"
        :headers="upload.headers"
        :action="upload.url + '?updateSupport=' + upload.updateSupport"
        :disabled="upload.isUploading"
        :on-progress="handleFileUploadProgress"
        :on-success="handleFileSuccess"
        :auto-upload="false"
        drag>
        <el-icon class="el-icon--upload">
          <i-ep-upload-filled />
        </el-icon>
        <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
        <template #tip>
          <div class="text-center el-upload__tip">
            <span>仅允许导入xls、xlsx格式文件。</span>
            <el-link type="primary" :underline="false" style="font-size: 12px; vertical-align: baseline" @click="importTemplate">下载模板</el-link>
          </div>
        </template>
      </el-upload>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitFileForm">确 定</el-button>
          <el-button @click="upload.open = false">取 消</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="ProductScheme" lang="ts">
import { listProductScheme, getProductScheme, delProductScheme, addProductScheme, updateProductScheme } from '@/api/system/productScheme';
import { ProductSchemeVO, ProductSchemeQuery, ProductSchemeForm } from '@/api/system/productScheme/types';
import { ProductVO} from '@/api/system/product/types';
import { listProduct} from '@/api/system/product';
import { UserVO,UserQuery } from '@/api/system/user/types';
import { allocatedUserList } from '@/api/system/role/index';
import { globalHeaders } from '@/utils/request';
/*** 导入参数 */
const upload = reactive<ImportOption>({
  // 是否显示弹出层（导入）
  open: false,
  // 弹出层标题（导入）
  title: '',
  // 是否禁用上传
  isUploading: false,
  // 是否更新已经存在的数据
  updateSupport: 0,
  // 设置上传的请求头部
  headers: globalHeaders(),
  // 上传的地址
  url: import.meta.env.VITE_APP_BASE_API + '/system/productScheme/importData'
});
const { proxy } = getCurrentInstance() as ComponentInternalInstance;

const productSchemeList = ref<ProductSchemeVO[]>([]);
const productList = ref<ProductVO[]>([]);
const userList = ref<UserVO[]>([]);
const buttonLoading = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref<Array<string | number>>([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);

const queryFormRef = ref<ElFormInstance>();
const productSchemeFormRef = ref<ElFormInstance>();

const dialog = reactive<DialogOption>({
  visible: false,
  title: ''
});

const initFormData: ProductSchemeForm = {
  productId: undefined
}
const data = reactive<PageData<ProductSchemeForm, ProductSchemeQuery>>({
  form: {...initFormData},
  queryParams: {
    pageNum: 1,
    pageSize: 50,
    productId: undefined,
    params: {
    }
  },
  rules: {
    schemeName: [
      { required: true, message: "流程名称不能为空", trigger: "blur" }
    ],
    sort: [
      { required: true, message: "流程工序不能为空", trigger: "blur" }
    ],
    productId: [
      { required: true, message: "产品名称不能为空", trigger: "blur" }
    ],
    defaultApplicant: [
      { required: true, message: '请选择至少一个默认申请人', trigger: 'change' }
    ],
    defaultAuditor: [
      { required: true, message: "默认审核人不能为空", trigger: "blur" }
    ]
  }
});

const { queryParams, form, rules } = toRefs(data);

/**
 * 获取所有产品列表
 */
const getProductList = async () => {
  const res = await listProduct();
  productList.value = res.rows;
}

const userQuery: UserQuery = {
  roleId: "3"
};

/**
 * 获取所有用户列表
 */
const getUserList = async () => {
  const res = await allocatedUserList();
  userList.value = res.rows;
}

/** 查询产品生产流程列表 */
const getList = async () => {
  loading.value = true;
  const res = await listProductScheme(queryParams.value);
  productSchemeList.value = res.rows;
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
  productSchemeFormRef.value?.resetFields();
}

/** 搜索按钮操作 */
const handleQuery = () => {
  queryParams.value.pageNum = 1;
  getList();
}

/** 重置按钮操作 */
const resetQuery = () => {
  queryFormRef.value?.resetFields();
  queryParams.value.pageNum = 1;
  queryParams.value.productId = undefined;
  handleQuery();
}

/** 多选框选中数据 */
const handleSelectionChange = (selection: ProductSchemeVO[]) => {
  ids.value = selection.map(item => item.schemeId);
  single.value = selection.length != 1;
  multiple.value = !selection.length;
}

/** 新增按钮操作 */
const handleAdd = () => {
  reset();
  dialog.visible = true;
  dialog.title = "添加产品生产流程";
}

/** 修改按钮操作 */
const handleUpdate = async (row?: ProductSchemeVO) => {
  reset();
  const _schemeId = row?.schemeId || ids.value[0]
  const res = await getProductScheme(_schemeId);
  Object.assign(form.value, res.data);
  dialog.visible = true;
  dialog.title = "修改产品生产流程";
}

/** 提交按钮 */
const submitForm = () => {
  productSchemeFormRef.value?.validate(async (valid: boolean) => {
    if (valid) {
      buttonLoading.value = true;
      if (form.value.schemeId) {
        await updateProductScheme(form.value).finally(() =>  buttonLoading.value = false);
      } else {
        await addProductScheme(form.value).finally(() =>  buttonLoading.value = false);
      }
      proxy?.$modal.msgSuccess("操作成功");
      dialog.visible = false;
      await getList();
    }
  });
}

/** 删除按钮操作 */
const handleDelete = async (row?: ProductSchemeVO) => {
  const _schemeIds = row?.schemeId || ids.value;
  await proxy?.$modal.confirm('是否确认删除产品生产流程编号为"' + _schemeIds + '"的数据项？').finally(() => loading.value = false);
  await delProductScheme(_schemeIds);
  proxy?.$modal.msgSuccess("删除成功");
  await getList();
}

/**文件上传中处理 */
const handleFileUploadProgress = () => {
  upload.isUploading = true;
};
const uploadRef = ref<ElUploadInstance>();
/** 文件上传成功处理 */
const handleFileSuccess = (response: any, file: UploadFile) => {
  upload.open = false;
  upload.isUploading = false;
  uploadRef.value?.handleRemove(file);
  ElMessageBox.alert("<div style='overflow: auto;overflow-x: hidden;max-height: 70vh;padding: 10px 20px 0;'>" + response.msg + '</div>', '导入结果', {
    dangerouslyUseHTMLString: true
  });
  getList();
};
/** 下载模板操作 */
const importTemplate = () => {
  proxy?.download('system/productScheme/importTemplate', {}, `生产流程模板_${new Date().getTime()}.xlsx`);
};
/** 提交上传文件 */
function submitFileForm() {
  uploadRef.value?.submit();
}
/** 导入按钮操作 */
const handleImport = () => {
  upload.title = '生产流程导入';
  upload.open = true;
};
/** 导出按钮操作 */
const handleExport = () => {
  proxy?.download('system/productScheme/export', {
    ...queryParams.value
  }, `productScheme_${new Date().getTime()}.xlsx`)
}

onMounted(() => {
  getList();
  getProductList();
  getUserList();
});
</script>
