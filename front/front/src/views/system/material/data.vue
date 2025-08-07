<template>
  <div class="p-2">
    <transition :enter-active-class="proxy?.animate.searchAnimate.enter" :leave-active-class="proxy?.animate.searchAnimate.leave">
      <div v-show="showSearch" class="mb-[10px]">
        <el-card shadow="hover">
          <el-form ref="queryFormRef" :model="queryParams" :inline="true">
            <el-form-item label="物料名称" prop="materialType">
              <el-select v-model="queryParams.materialType">
                <el-option v-for="item in typeOptions" :key="item.materialId" :label="item.materialName" :value="item.materialType" />
              </el-select>
            </el-form-item>
            <el-form-item label="物料标签" prop="materialLabel">
              <el-input v-model="queryParams.materialLabel" placeholder="请输入物料标签" clearable @keyup.enter="handleQuery" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
              <el-button icon="Refresh" @click="resetQuery">重置</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </div>
    </transition>
    <el-card shadow="hover">
      <template #header>
        <el-row :gutter="10" class="mb8">
          <el-col :span="1.5">
            <el-button v-hasPermi="['system:material:add']" type="primary" plain icon="Plus" @click="handleAdd">新增</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button v-hasPermi="['system:material:edit']" type="success" plain icon="Edit" :disabled="single" @click="handleUpdate()">修改</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button v-hasPermi="['system:material:remove']" type="danger" plain icon="Delete" :disabled="multiple" @click="handleDelete()">
              删除
            </el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="warning" plain icon="Download" @click="importTemplate" v-hasPermi="['system:order:export']">
              下载模板
            </el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="warning" plain icon="Top" @click="handleImport" v-hasPermi="['system:order:export']">
              导入
            </el-button>
          </el-col>
<!--          <el-col :span="1.5">-->
<!--            <el-button v-hasPermi="['system:material:export']" type="warning" plain icon="Download" @click="handleExport">导出</el-button>-->
<!--          </el-col>-->
          <el-col :span="1.5">
            <el-button type="warning" plain icon="Close" @click="handleClose">关闭</el-button>
          </el-col>
          <right-toolbar v-model:show-search="showSearch" @query-table="getList"></right-toolbar>
        </el-row>
      </template>

      <el-table v-loading="loading" :data="dataList" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column v-if="false" label="物料号" align="center" prop="materialCode" />
        <el-table-column label="制作流程" align="center" prop="materialLabel">
          <template #default="scope">
            <span
              v-if="(scope.row.listClass === '' || scope.row.listClass === 'default') && (scope.row.cssClass === '' || scope.row.cssClass == null)"
              >{{ scope.row.materialLabel }}</span
            >
            <el-tag
              v-else
              :type="scope.row.listClass === 'primary' || scope.row.listClass === 'default' ? 'primary' : scope.row.listClass"
              :class="scope.row.cssClass"
              >{{ scope.row.materialLabel }}</el-tag
            >
          </template>
        </el-table-column>
        <el-table-column label="单个工价" align="center" prop="materialValue" />
        <el-table-column label="流程顺序" align="center" prop="materialSort" />
        <el-table-column label="备注" align="center" prop="remark" :show-overflow-tooltip="true" />
        <el-table-column label="创建时间" align="center" prop="createTime" width="180">
          <template #default="scope">
            <span>{{ proxy.parseTime(scope.row.createTime) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center" width="160" class-name="small-padding fixed-width">
          <template #default="scope">
            <el-tooltip content="修改" placement="top">
              <el-button v-hasPermi="['system:material:edit']" link type="primary" icon="Edit" @click="handleUpdate(scope.row)"></el-button>
            </el-tooltip>
            <el-tooltip content="删除" placement="top">
              <el-button v-hasPermi="['system:material:remove']" link type="primary" icon="Delete" @click="handleDelete(scope.row)"></el-button>
            </el-tooltip>
          </template>
        </el-table-column>
      </el-table>

      <pagination v-show="total > 0" v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" :total="total" @pagination="getList" />
    </el-card>
    <!-- 添加或修改参数配置对话框 -->
    <el-dialog v-model="dialog.visible" :title="dialog.title" width="500px" append-to-body>
      <el-form ref="dataFormRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="物料号">
          <el-input v-model="form.materialType" :disabled="true" />
        </el-form-item>
        <el-form-item label="流程" prop="materialLabel">
          <el-input v-model="form.materialLabel" placeholder="请输入数据标签" />
        </el-form-item>
        <el-form-item label="工价" prop="materialValue">
          <el-input v-model="form.materialValue" placeholder="请输入数据键值" />
        </el-form-item>

        <el-form-item label="显示排序" prop="materialSort">
          <el-input-number v-model="form.materialSort" controls-position="right" :min="0" />
        </el-form-item>

        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" type="textarea" placeholder="请输入内容"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitForm">确 定</el-button>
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

<script setup name="Data" lang="ts">
import { optionselect as getMaterialOptionselect, getType } from '@/api/system/material/type';
import { listData, getData, delData, addData, updateData } from '@/api/system/material/data';
import { MaterialTypeVO } from '@/api/system/material/type/types';
import { MaterialDataForm, MaterialDataQuery, MaterialDataVO } from '@/api/system/material/data/types';
import { RouteLocationNormalized } from 'vue-router';

const { proxy } = getCurrentInstance() as ComponentInternalInstance;
const route = useRoute();

const dataList = ref<MaterialDataVO[]>([]);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref<Array<string | number>>([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);
const defaultMaterialType = ref('');
const typeOptions = ref<MaterialTypeVO[]>([]);

const dataFormRef = ref<ElFormInstance>();
const queryFormRef = ref<ElFormInstance>();

const dialog = reactive<DialogOption>({
  visible: false,
  title: ''
});

// 数据标签回显样式
const listClassOptions = ref<Array<{ value: string; label: string }>>([
  { value: 'default', label: '默认' },
  { value: 'primary', label: '主要' },
  { value: 'success', label: '成功' },
  { value: 'info', label: '信息' },
  { value: 'warning', label: '警告' },
  { value: 'danger', label: '危险' }
]);

const initFormData: MaterialDataForm = {
  materialCode: undefined,
  materialLabel: '',
  materialValue: '',
  cssClass: '',
  listClass: 'primary',
  materialSort: 0,
  remark: ''
};
const data = reactive<PageData<MaterialDataForm, MaterialDataQuery>>({
  form: { ...initFormData },
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    materialName: '',
    materialType: '',
    materialLabel: ''
  },
  rules: {
    materialLabel: [{ required: true, message: '流程不能为空', trigger: 'blur' }],
    materialValue: [{ required: true, message: '工价不能为空', trigger: 'blur' }],
    // materialSort: [{ required: true, message: '数据顺序不能为空', trigger: 'blur' }]
  }
});

const { queryParams, form, rules } = toRefs(data);

/** 查询物料号详细 */
const getTypes = async (materialId: string | number) => {
  const { data } = await getType(materialId);
  queryParams.value.materialType = data.materialType;
  defaultMaterialType.value = data.materialType;
  getList();
};

/** 查询物料号列表 */
const getTypeList = async () => {
  const res = await getMaterialOptionselect();
  typeOptions.value = res.data;
};
/** 查询物料数据列表 */
const getList = async () => {
  loading.value = true;
  const res = await listData(queryParams.value);
  dataList.value = res.rows;
  total.value = res.total;
  loading.value = false;
};
/** 取消按钮 */
const cancel = () => {
  dialog.visible = false;
  reset();
};
/** 表单重置 */
const reset = () => {
  form.value = { ...initFormData };
  dataFormRef.value?.resetFields();
};
/** 搜索按钮操作 */
const handleQuery = () => {
  queryParams.value.pageNum = 1;
  getList();
};
/** 返回按钮操作 */
const handleClose = () => {
  const obj: RouteLocationNormalized = {
    fullPath: '',
    hash: '',
    matched: [],
    meta: undefined,
    name: undefined,
    params: undefined,
    query: undefined,
    redirectedFrom: undefined,
    path: '/warehouse/material'
  };
  proxy?.$tab.closeOpenPage(obj);
};
/** 重置按钮操作 */
const resetQuery = () => {
  queryFormRef.value?.resetFields();
  queryParams.value.materialType = defaultMaterialType.value;
  handleQuery();
};
/** 新增按钮操作 */
const handleAdd = () => {
  reset();
  form.value.materialType = queryParams.value.materialType;
  dialog.visible = true;
  dialog.title = '添加物料数据';
};
/** 多选框选中数据 */
const handleSelectionChange = (selection: MaterialDataVO[]) => {
  ids.value = selection.map((item) => item.materialCode);
  single.value = selection.length != 1;
  multiple.value = !selection.length;
};
/** 修改按钮操作 */
const handleUpdate = async (row?: MaterialDataVO) => {
  reset();
  const materialCode = row?.materialCode || ids.value[0];
  const res = await getData(materialCode);
  Object.assign(form.value, res.data);
  dialog.visible = true;
  dialog.title = '修改物料数据';
};
/** 提交按钮 */
const submitForm = () => {
  dataFormRef.value?.validate(async (valid: boolean) => {
    if (valid) {
      form.value.materialCode ? await updateData(form.value) : await addData(form.value);
      // useMaterialStore().removeMaterial(queryParams.value.materialType);
      proxy?.$modal.msgSuccess('操作成功');
      dialog.visible = false;
      await getList();
    }
  });
};
/** 删除按钮操作 */
const handleDelete = async (row?: MaterialDataVO) => {
  const materialCodes = row?.materialCode || ids.value;
  await proxy?.$modal.confirm('是否确认删除物料号为"' + materialCodes + '"的数据项？');
  await delData(materialCodes);
  await getList();
  proxy?.$modal.msgSuccess('删除成功');
  // useMaterialStore().removeMaterial(queryParams.value.materialType);
};
/** 导出按钮操作 */
const handleExport = () => {
  proxy?.download(
    'system/material/data/export',
    {
      ...queryParams.value
    },
    `material_data_${new Date().getTime()}.xlsx`
  );
};

/** 下载模板操作 */
const importTemplate = () => {
  proxy?.download('system/material/data/importTemplate', {}, `物料模板_${new Date().getDay()}.xlsx`);
};

const uploadRef = ref<ElUploadInstance>();
/** 导入按钮操作 */
const handleImport = () => {
  upload.title = '订单导入';
  upload.open = true;
};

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
  url: import.meta.env.VITE_APP_BASE_API + '/system/material/data/importData'
});

/**文件上传中处理 */
const handleFileUploadProgress = () => {
  upload.isUploading = true;
};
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

/** 提交上传文件 */
function submitFileForm() {
  uploadRef.value?.submit();
}


onMounted(() => {
  getTypes(route.params && (route.params.materialId as string));
  getTypeList();
});
</script>
