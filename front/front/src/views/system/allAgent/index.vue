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
            <el-form-item label="状态" prop="auditStatus">
              <el-select v-model="queryParams.auditStatus" placeholder="请选择状态" clearable>
                <el-option
                  v-for="item in wf_business_status"
                  :key="item.value"
                  :label="item.label"
                  :value="item.value"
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
            <el-button type="warning" plain icon="Download" @click="handleExport" v-hasPermi="['system:agentInfo:export']">导出</el-button>
          </el-col>
          <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
        </el-row>
      </template>

      <el-table v-loading="loading" :data="agentInfoList" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column label="申请id" align="center" prop="applicantId" v-if="false" />
        <el-table-column label="合同编号" align="center" prop="contractNumber" />
        <el-table-column label="物料号" align="center" prop="encode" />
        <el-table-column label="产品名称" align="center" prop="productName" />
        <el-table-column label="当前流程" align="center" prop="schemeName" />
        <el-table-column label="申请人" align="center" prop="applicantName" />
        <el-table-column label="申请数量" align="center" prop="applicantNum" />
        <el-table-column label="单价" align="center" prop="price" />
        <el-table-column label="申请凭证" align="center" prop="applicantOssUrl" width="100">
          <template #default="scope">
            <image-preview :src="scope.row.applicantOssUrl" :width="50" :height="50"/>
          </template>
        </el-table-column>
        <el-table-column label="申请时间" align="center" prop="applicantTime" width="180">
          <template #default="scope">
            <span>{{ parseTime(scope.row.applicantTime, '{y}-{m}-{d} {h}:{i}:{s}') }}</span>
          </template>
        </el-table-column>
        <el-table-column align="center" label="流程状态" min-width="70">
          <template #default="scope">
            <dict-tag :options="wf_business_status" :value="scope.row.flowStatus"></dict-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
          <template #default="scope">
            <el-tooltip content="查看" placement="top">
              <el-button link type="primary" icon="view" @click="handleView(scope.row)" v-hasPermi="['system:agentInfo:query']">查看</el-button>
            </el-tooltip>
<!--            <el-tooltip content="删除" placement="top">-->
<!--              <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)" v-hasPermi="['system:agentInfo:remove']"></el-button>-->
<!--            </el-tooltip>-->
          </template>
        </el-table-column>
      </el-table>

      <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" @pagination="getList" />
    </el-card>
    <!-- 添加或修改生产审核数据对话框 -->
    <el-dialog :title="dialog.title" v-model="dialog.visible" width="500px" append-to-body>
      <el-form ref="agentInfoFormRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="合同编号" prop="contractNumber">
          <el-input v-model="form.contractNumber" :readonly="isReadonly"/>
        </el-form-item>
        <el-form-item label="产品名称" prop="productName">
          <el-input v-model="form.productName" :readonly="isReadonly"/>
        </el-form-item>
        <el-form-item label="当前流程" prop="schemeName">
          <el-input v-model="form.schemeName" :readonly="isReadonly"/>
        </el-form-item>
        <el-form-item label="申请数量" prop="applicantNum">
          <el-input v-model="form.applicantNum" placeholder="请输入申请数量" :readonly="isReadonly"/>
        </el-form-item>
        <el-form-item label="单价" prop="price">
          <el-input v-model="form.price" placeholder="请输入申请数量" :readonly="isReadonly"/>
        </el-form-item>
        <el-form-item label="申请凭证" prop="applicantOssId">
          <image-upload v-model="form.applicantOssId" :readonly="isReadonly"/>
        </el-form-item>
        <el-form-item label="流程状态" min-width="70">
            <dict-tag :options="wf_business_status" :value="form.flowStatus"></dict-tag>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="cancel">返 回</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="AgentInfo" lang="ts">
import {
  listAgentInfo,
  getAgentInfo,
  delAgentInfo,
  addAgentInfo,
  updateAgentInfo,
  listMyAgentInfo,
  listAllAgentInfo
} from '@/api/system/agentInfo';
import { AgentInfoVO, AgentInfoQuery, AgentInfoForm } from '@/api/system/agentInfo/types';

const { proxy } = getCurrentInstance() as ComponentInternalInstance;

const agentInfoList = ref<AgentInfoVO[]>([]);
const buttonLoading = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref<Array<string | number>>([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);

const queryFormRef = ref<ElFormInstance>();
const agentInfoFormRef = ref<ElFormInstance>();
const {wf_business_status} = toRefs<any>(proxy?.useDict('wf_business_status'));
const dialog = reactive<DialogOption>({
  visible: false,
  title: ''
});

const initFormData: AgentInfoForm = {
  applicantId: undefined,
  contractNumber: undefined,
  productName: undefined,
  schemeName: undefined,
  historySchemeId: undefined,
  applicantNum: undefined,
  applicantOssId: undefined,
  applicantOssUrl: undefined,
  applicantUserId: undefined,
  applicantTime: undefined,
  flowStatus: undefined,
}
const data = reactive<PageData<AgentInfoForm, AgentInfoQuery>>({
  form: {...initFormData},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    historySchemeId: undefined,
    applicantNum: undefined,
    applicantOssId: undefined,
    applicantOssUrl: undefined,
    applicantUserId: undefined,
    applicantTime: undefined,
    params: {
    }
  },
  rules: {
    applicantId: [
      { required: true, message: "申请id不能为空", trigger: "blur" }
    ],
  }
});

const { queryParams, form, rules } = toRefs(data);

/** 查询生产审核数据列表 */
const getList = async () => {
  loading.value = true;
  agentInfoList.value = [];
  const res = await listAllAgentInfo(queryParams.value);
  agentInfoList.value = res.rows;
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
  agentInfoFormRef.value?.resetFields();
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
const handleSelectionChange = (selection: AgentInfoVO[]) => {
  ids.value = selection.map(item => item.applicantId);
  single.value = selection.length != 1;
  multiple.value = !selection.length;
}

/** 新增按钮操作 */
const handleAdd = () => {
  reset();
  dialog.visible = true;
  dialog.title = "添加生产审核数据";
}

/** 修改按钮操作 */
const handleView = async (row?: AgentInfoVO) => {
  reset();
  const _applicantId = row?.applicantId || ids.value[0]
  const res = await getAgentInfo(_applicantId);
  Object.assign(form.value, res.data);
  dialog.visible = true;
  dialog.title = "生产审核详情";
}

/** 提交按钮 */
const submitForm = () => {
  agentInfoFormRef.value?.validate(async (valid: boolean) => {
    if (valid) {
      buttonLoading.value = true;
      if (form.value.applicantId) {
        await updateAgentInfo(form.value).finally(() =>  buttonLoading.value = false);
      } else {
        await addAgentInfo(form.value).finally(() =>  buttonLoading.value = false);
      }
      proxy?.$modal.msgSuccess("操作成功");
      dialog.visible = false;
      await getList();
    }
  });
}

/** 删除按钮操作 */
const handleDelete = async (row?: AgentInfoVO) => {
  const _applicantIds = row?.applicantId || ids.value;
  await proxy?.$modal.confirm('是否确认删除生产申请数据编号为"' + _applicantIds + '"的数据项？').finally(() => loading.value = false);
  await delAgentInfo(_applicantIds);
  proxy?.$modal.msgSuccess("删除成功");
  await getList();
}

/** 导出按钮操作 */
const handleExport = () => {
  proxy?.download('system/agentInfo/allAudit/export', {
    ...queryParams.value
  }, `myDocument_${new Date().getTime()}.xlsx`)
}

onMounted(() => {
  getList();
});
</script>
