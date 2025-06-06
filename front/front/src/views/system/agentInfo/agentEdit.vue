<template>
  <div class="p-2">
    <el-card shadow="never">
      <div style="display: flex; justify-content: space-between">
        <div>
<!--          <el-button v-if="submitButtonShow" :loading="buttonLoading" type="info" @click="submitForm('draft')">暂存-->
<!--          </el-button>-->
          <el-button v-if="submitButtonShow" :loading="buttonLoading" type="primary" @click="submitForm('submit')">提
            交
          </el-button>
          <el-button v-if="approvalButtonShow" :loading="buttonLoading" type="primary" @click="approvalVerifyOpen">
            审批
          </el-button>
          <el-button v-if="form && form.applicantId && form.auditStatus !== 'draft'" type="primary"
                     @click="handleApprovalRecord">流程进度
          </el-button>
        </div>
        <div>
          <el-button style="float: right" @click="goBack()">返回</el-button>
        </div>
      </div>
    </el-card>
    <el-card shadow="never" style="height: 78vh; overflow-y: auto">
      <el-form ref="agentFormRef" v-loading="loading" :disabled="routeParams.type === 'view'" :model="form"
               :rules="rules" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="7">
            <el-form-item label="申请数量" prop="applicantNum">
              <el-input v-model="form.applicantNum" placeholder="请输入申请数量"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="7">
            <el-form-item label="单件重量" prop="applicantWeight">
              <el-input v-model="form.applicantWeight" placeholder="请输入单件重量">
                <template #suffix>公斤</template>
              </el-input>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="7">
            <el-form-item label="总重量" prop="applicantTotalWeight">
              <el-input :value="applicantTotalWeight" readonly>
                <template #suffix>公斤</template>
              </el-input>
            </el-form-item>
          </el-col>
          <el-col :span="7">
            <el-form-item label="申请流程" prop="historySchemeId">
              <el-input v-model="form.historySchemeName" placeholder="请输入申请流程" readonly/>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="申请凭证" prop="applicantOssId">
          <image-upload v-model="form.applicantOssId"/>
        </el-form-item>
      </el-form>
    </el-card>
    <!-- 提交组件 -->
    <submitVerify ref="submitVerifyRef" :task-variables="taskVariables" @submit-callback="submitCallback"/>
    <!-- 审批记录 -->
    <approvalRecord ref="approvalRecordRef"/>
    <!--    <el-dialog v-model="dialogVisible.visible" :title="dialogVisible.title" :before-close="handleClose" width="500">-->
    <!--      <el-select v-model="flowCode" placeholder="Select" style="width: 240px">-->
    <!--        <el-option v-for="item in flowCodeOptions" :key="item.value" :label="item.label" :value="item.value"/>-->
    <!--      </el-select>-->
    <!--      <template #footer>-->
    <!--        <div class="dialog-footer">-->
    <!--          <el-button @click="handleClose">取消</el-button>-->
    <!--          <el-button type="primary" @click="submitFlow()"> 确认</el-button>-->
    <!--        </div>-->
    <!--      </template>-->
    <!--    </el-dialog>-->
  </div>
</template>


<script setup name="AgentInfo" lang="ts">
import {getAgentInfo, addAgentInfo, updateAgentInfo} from '@/api/system/agentInfo';
import {AgentInfoVO, AgentInfoQuery, AgentInfoForm} from '@/api/system/agentInfo/types';
import {completeTask, startWorkFlow} from '@/api/workflow/task';
import SubmitVerify from '@/components/Process/submitVerify.vue';
import ApprovalRecord from '@/components/Process/approvalRecord.vue';
import {AxiosResponse} from 'axios';
import {StartProcessBo} from '@/api/workflow/workflowCommon/types';
import {getHistoryOrderInfo} from "@/api/system/historyOrderInfo";
import {ref} from "vue";
import {UserVO} from "@/api/system/user/types";

const {proxy} = getCurrentInstance() as ComponentInternalInstance;

const buttonLoading = ref(false);
const loading = ref(true);
//路由参数
const routeParams = ref<Record<string, any>>({});
const flowCode = ref<string>('');


const dialogVisible = reactive<DialogOption>({
  visible: false,
  title: '流程定义'
});
//提交组件
const submitVerifyRef = ref<InstanceType<typeof SubmitVerify>>();
//审批记录组件
const approvalRecordRef = ref<InstanceType<typeof ApprovalRecord>>();
const agentFormRef = ref<ElFormInstance>();
const submitFormData = ref<StartProcessBo>({
  businessId: '',
  flowCode: '',
  variables: {}
});
const taskVariables = ref<Record<string, any>>({});
//按钮
const buttonDisabled = ref(true);
const props = defineProps({
  taskVariables: {
    type: Object as () => Record<string, any>,
    default: () => {
    }
  }
});
const initFormData: AgentInfoForm = ({
  applicantId: undefined,
  historySchemeId: undefined,
  applicantNum: undefined,
  applicantOssId: undefined,
  applicantOssUrl: undefined,
  applicantUserId: undefined,
  applicantTime: undefined,
  auditStatus: undefined,
  historySchemeName: undefined
});

const data = reactive<PageData<AgentInfoForm, AgentInfoQuery>>({
  form: {...initFormData},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    applicantNum: undefined,
    historySchemeId: undefined,
    applicantOssId: undefined
  },
  rules: {
    applicantId: [{required: true, message: '主键不能为空', trigger: 'blur'}],
    historySchemeId: [{required: true, message: '申请流程不能为空', trigger: 'blur'}],
    applicantNum: [{required: true, message: '申请数量不能为空', trigger: 'blur'}],
    applicantWeight: [{required: true, message: '单件重量不能为空', trigger: 'blur'}],
    applicantOssId: [{required: true, message: '请输入申请凭证', trigger: 'blur'}]
  }
});

const applicantTotalWeight = computed(() => {
  if (form.value.applicantNum !== undefined && form.value.applicantWeight !== undefined) {
    return form.value.applicantNum * form.value.applicantWeight;
  } else {
    return null;
  }
});

const handleClose = () => {
  dialogVisible.visible = false;
  flowCode.value = '';
  buttonLoading.value = false;
};

const {form, rules} = toRefs(data);

/** 表单重置 */
const reset = () => {
  form.value = {...initFormData};
  agentFormRef.value?.resetFields();
};

/** 获取详情 */
const getInfo = () => {
  loading.value = true;
  buttonLoading.value = false;
  nextTick(async () => {
    const res = await getAgentInfo(routeParams.value.id);
    console.log(res.data)
    Object.assign(form.value, res.data);
    loading.value = false;
    buttonLoading.value = false;
  });
};

/** 提交按钮 */
const submitForm = (status: string) => {
  try {
    agentFormRef.value?.validate(async (valid: boolean) => {
      if (valid) {
        let res: AxiosResponse<AgentInfoVO>;
        if (form.value.applicantId) {
          res = await updateAgentInfo(form.value);
        } else {
          res = await addAgentInfo(form.value);
        }
        form.value = res.data;
        if (status === 'draft') {
          buttonLoading.value = false;
          proxy?.$modal.msgSuccess('暂存成功');
          proxy.$tab.closePage(proxy.$route);
          proxy.$router.go(-1);
        } else {
          if ((form.value.auditStatus === 'draft' && (flowCode.value === '' || flowCode.value === null)) || routeParams.value.type === 'add') {
            flowCode.value = 'product';
            await submitFlow();
            return;
          }
          if (flowCode.value === '' || flowCode.value === null) {
            flowCode.value = 'xx';
          }
          await handleStartWorkFlow(res.data);
        }
      }
    });
  } catch (error) {
    console.error(error);
  } finally {
    buttonLoading.value = false;
  }
};
//启动流程
const submitFlow = async () => {
  handleStartWorkFlow(form.value);
  dialogVisible.visible = false;
};
//提交申请
const handleStartWorkFlow = async (data: AgentInfoForm) => {
  try {
    submitFormData.value.flowCode = flowCode.value;
    submitFormData.value.businessId = data.applicantId;
    //流程变量
    taskVariables.value = {
      historySchemeId: data.historySchemeId,
    };
    submitFormData.value.variables = taskVariables.value;
    const resp = await startWorkFlow(submitFormData.value);
    if (submitVerifyRef.value) {
      buttonLoading.value = false;
      // submitVerifyRef.value.openDialog(resp.data.taskId);
      await handleCompleteTask(resp.data);
    }
  } catch (error) {
    console.error(error);
  } finally {
    buttonLoading.value = false;
  }
};

const formCS = ref<Record<string, any>>({
  taskId: undefined,
  message: undefined,
  variables: {},
  messageType: ['1'],
  flowCopyList: []
});

/** 办理流程 */
const handleCompleteTask = async (data) => {
  console.log(data.taskId.value)
  formCS.value.taskId = data.taskId;
  formCS.value.taskVariables = props.taskVariables;
  let flowCopyList = [];
  formCS.value.flowCopyList = flowCopyList;
  await proxy?.$modal.confirm('是否确认提交？');
  // loading.value = true;
  // buttonDisabled.value = true;
  try {
    await completeTask(formCS.value);
    // dialog.visible = false;
    // emits('submitCallback');
    proxy?.$modal.msgSuccess('操作成功');
    goBack();
  } finally {
    loading.value = false;
    buttonDisabled.value = false;
  }
};

//审批记录
const handleApprovalRecord = () => {
  approvalRecordRef.value.init(form.value.applicantId);
};
//提交回调
const submitCallback = async () => {
  await proxy.$tab.closePage(proxy.$route);
  proxy.$router.go(-1);
};

//返回
const goBack = () => {
  proxy.$tab.closePage(proxy.$route);
  proxy.$router.go(-1);
};
//审批
const approvalVerifyOpen = async () => {
  submitVerifyRef.value.openDialog(routeParams.value.taskId);
};
//校验提交按钮是否显示
const submitButtonShow = computed(() => {
  return (
    routeParams.value.type === 'add' ||
    (routeParams.value.type === 'update' &&
      form.value.auditStatus &&
      (form.value.auditStatus === 'draft' || form.value.auditStatus === 'cancel' || form.value.auditStatus === 'back'))
  );
});


//校验审批按钮是否显示
const approvalButtonShow = computed(() => {
  return routeParams.value.type === 'approval' && form.value.auditStatus && form.value.auditStatus === 'waiting';
});

onMounted(() => {
  nextTick(async () => {
    routeParams.value = reactive(proxy.$route.query);
    reset();
    if (routeParams.value.schemeName !== '') {
      form.value.historySchemeId = routeParams.value.historyId
      form.value.historySchemeName = routeParams.value.schemeName
      form.value.applicantWeight = routeParams.value.weight
    }
    loading.value = false;
    if (routeParams.value.type === 'update' || routeParams.value.type === 'view' || routeParams.value.type === 'approval') {
      getInfo();
    }
  });
});
</script>
