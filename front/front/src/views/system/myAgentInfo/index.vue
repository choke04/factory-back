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
            <el-form-item>
              <el-badge :value="userSelectCount" :max="10" class="item">
                <el-button type="primary" @click="openUserSelect">选择申请人</el-button>
              </el-badge>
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
            <el-button type="warning" plain icon="Download" @click="handleExport"
                       v-hasPermi="['system:agentInfo:export']">导出
            </el-button>
          </el-col>
          <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
        </el-row>
      </template>

      <el-table v-loading="loading" :data="agentInfoList" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" align="center"/>
        <el-table-column label="申请id" align="center" prop="applicantId" v-if="false"/>
        <el-table-column label="合同编号" align="center" prop="contractNumber"/>
        <el-table-column label="产品名称" align="center" prop="productName"/>
        <el-table-column label="当前流程" align="center" prop="schemeName"/>
        <el-table-column label="申请数量" align="center" prop="applicantNum"/>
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
            <el-tooltip :content="scope.row.flowStatus === 'finish' ? '复核' : '查看'" placement="top">
              <el-button link type="primary" icon="view" @click="handleAction(scope.row)"
                         v-hasPermi="['system:agentInfo:query']">{{
                  scope.row.flowStatus === 'finish' ? '复核' : '查看'
                }}
              </el-button>
            </el-tooltip>
          </template>
        </el-table-column>
      </el-table>

      <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum"
                  v-model:limit="queryParams.pageSize" @pagination="getList"/>
    </el-card>
    <!-- 添加或修改生产审核数据对话框 -->
    <el-dialog :title="dialog.title" v-model="dialog.visible" width="500px" append-to-body>
      <el-form ref="auditFormRef" :model="auditForm" :rules="auditRules" label-width="120px">
        <el-form-item label="审核原因" prop="auditReason">
          <el-input v-model="auditForm.auditReason" type="textarea" placeholder="请输入审核原因"
                    :readonly="dialog.readonly"/>
        </el-form-item>
        <el-form-item label="审核状态" prop="auditStatus">
          <el-radio-group v-model="auditForm.auditStatus" v-if="!dialog.readonly">
            <el-radio label="verify">复核</el-radio>
            <el-radio label="back">退回</el-radio>
          </el-radio-group>
          <el-tag v-else :closable="false">{{ auditForm.flowStatus === 'verify' ? '已复核' : '已退回' }}</el-tag>
        </el-form-item>
        <el-form-item label="审核凭证" prop="auditOssId">
          <image-upload v-model="auditForm.auditOssId" :readonly="dialog.readonly"/>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="cancelAudit">返 回</el-button>
          <el-button type="primary" @click="submitAudit" v-if="!dialog.readonly">提 交</el-button>
        </div>
      </template>
    </el-dialog>
    <!-- 申请人 -->
    <UserSelect ref="userSelectRef" :multiple="true" :data="selectUserIds" @confirm-call-back="userSelectCallBack"></UserSelect>
  </div>
</template>

<script setup name="AgentInfo" lang="ts">
import {
  getAgentInfo,
  delAgentInfo,
  updateAgentInfo,
  listmyAuditInfo
} from '@/api/system/agentInfo';
import {AgentInfoVO, AgentInfoQuery, AgentInfoForm} from '@/api/system/agentInfo/types';
import {ref} from "vue";
import UserSelect from "@/components/UserSelect/index.vue";
import {UserVO} from "@/api/system/user/types";

const {proxy} = getCurrentInstance() as ComponentInternalInstance;

const agentInfoList = ref<AgentInfoVO[]>([]);
const buttonLoading = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref<Array<string | number>>([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);
const userSelectRef = ref<InstanceType<typeof UserSelect>>();
//申请人id
const selectUserIds = ref<Array<number | string>>([]);
//申请人选择数量
const userSelectCount = ref(0);
const queryFormRef = ref<ElFormInstance>();
const auditFormRef = ref<ElFormInstance>();
const {wf_business_status} = toRefs<any>(proxy?.useDict('wf_business_status'));
const dialog = reactive<DialogOption>({
  visible: false,
  title: '',
  readonly: false
});
const auditForm = reactive({
  applicantId: undefined,
  auditReason: '',
  auditStatus: '',
  auditOssId: undefined,
  flowStatus: undefined,
  historySchemeId: undefined,
});
const auditRules = {
  auditReason: [
    {required: true, message: "审核原因不能为空", trigger: "blur"}
  ],
  auditStatus: [
    {required: true, message: "审核状态不能为空", trigger: "blur"}
  ],
  auditOssId: [
    {required: true, message: "审核凭证不能为空", trigger: "blur"}
  ]
};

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
    auditStatus: undefined,
    contractNumber: undefined,
    historySchemeId: undefined,
    applicantNum: undefined,
    applicantOssId: undefined,
    applicantOssUrl: undefined,
    applicantUserId: undefined,
    applicantTime: undefined,
    createByIds: [],
    params: {}
  },
  rules: {
    applicantId: [
      {required: true, message: "申请id不能为空", trigger: "blur"}
    ],
  }
});

const {queryParams, form, rules} = toRefs(data);

/** 查询生产审核数据列表 */
const getList = async () => {
  loading.value = true;
  agentInfoList.value = [];
  const res = await listmyAuditInfo(queryParams.value);
  agentInfoList.value = res.rows;
  total.value = res.total;
  loading.value = false;
}

/** 取消按钮 */
const cancelAudit = () => {
  resetAudit();
  dialog.visible = false;
};

/** 表单重置 */
const resetAudit = () => {
  auditForm.applicantId = undefined;
  auditForm.auditReason = '';
  auditForm.auditStatus = '';
  auditForm.auditOssId = undefined;
  auditFormRef.value?.resetFields();
};


/** 搜索按钮操作 */
const handleQuery = () => {
  queryParams.value.pageNum = 1;
  getList();
}

/** 重置按钮操作 */
const resetQuery = () => {
  queryFormRef.value?.resetFields();
  queryParams.auditStatus = undefined; // 重置 auditStatus 字段
  userSelectCount.value = 0;
  selectUserIds.value = []
  handleQuery();
}

/** 多选框选中数据 */
const handleSelectionChange = (selection: AgentInfoVO[]) => {
  ids.value = selection.map(item => item.applicantId);
  single.value = selection.length != 1;
  multiple.value = !selection.length;
}

/** 操作按钮操作 */
const handleAction = async (row: AgentInfoVO) => {
  resetAudit();
  dialog.title = row.flowStatus === 'finish' ? '审核确认' : '查看审核信息';
  dialog.readonly = row.flowStatus !== 'finish';
  auditForm.applicantId = row.applicantId;
  auditForm.historySchemeId = row.historySchemeId;
  if (row.flowStatus !== 'finish') {
    // 如果是查看，填充审核信息
    const auditRes = await getAgentInfo(row.applicantId); // 假设有一个获取审核信息的接口
    Object.assign(auditForm, auditRes.data);
    auditForm.auditStatus = auditRes.data.flowStatus;
  }
  dialog.visible = true;
};

/** 提交审核信息 */
const submitAudit = () => {
  auditFormRef.value?.validate(async (valid: boolean) => {
    if (valid) {
      buttonLoading.value = true;
      await updateAgentInfo(auditForm).finally(() => buttonLoading.value = false);
      proxy?.$modal.msgSuccess("操作成功");
      dialog.visible = false;
      await getList();
    }
  });
};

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
  proxy?.download('system/agentInfo/audit/export', {
    ...queryParams.value
  }, `audit_${new Date().getTime()}.xlsx`)
}
//打开申请人选择
const openUserSelect = () => {
  userSelectRef.value.open();
};
//确认选择申请人
const userSelectCallBack = (data: UserVO[]) => {
  userSelectCount.value = 0;
  if (data && data.length > 0) {
    userSelectCount.value = data.length;
    selectUserIds.value = data.map((item) => item.userId);
    queryParams.value.createByIds = selectUserIds.value;
  }
};
onMounted(() => {
  getList();
});
</script>
