<template>
  <div class="p-2">
    <el-dialog v-model="dialogVisible" title="审核表单" width="800px">
      <div class="p-2">
        <el-card shadow="never">
          <div style="display: flex; justify-content: space-between">
            <div>
              <el-button type="primary" @click="submitApproval">提交审核</el-button>
            </div>
            <div>
              <el-button style="float: right" @click="goBack()">返回</el-button>
            </div>
          </div>
        </el-card>
        <el-card shadow="never" style="height: 78vh; overflow-y: auto">
          <el-form ref="approvalFormRef" v-loading="loading" :model="approvalForm" :rules="rules" label-width="120px">
            <el-form-item label="申请人ID" prop="applicantId">
              <el-input v-model="approvalForm.applicantId" readonly />
            </el-form-item>
            <el-form-item label="审核证明" prop="proof">
              <el-input v-model="approvalForm.applicantOssId" type="textarea" placeholder="请输入审核证明" />
            </el-form-item>
            <el-form-item label="审核原因" prop="reason">
              <el-input v-model="approvalForm.auditReason" type="textarea" placeholder="请输入审核原因" />
            </el-form-item>
            <el-form-item label="审核结果" prop="result">
              <el-select v-model="approvalForm.auditReason" placeholder="请选择审核结果">
                <el-option label="通过" value="pass" />
                <el-option label="不通过" value="back" />
              </el-select>
            </el-form-item>
          </el-form>
        </el-card>
      </div>
    </el-dialog>
  </div>
</template>

<script setup name="ApprovalPage" lang="ts">
import {updateAgent,getAgentInfo} from '@/api/system/agentInfo'; // 假设你有一个审批接口
import { AgentForm } from '@/api/system/agentInfo/types';

const { proxy } = getCurrentInstance() as any;

const dialogVisible = ref(true);
const loading = ref(false);
const approvalFormRef = ref<any>(null);
//路由参数
const routeParams = ref<Record<string, any>>({});

const approvalForm = reactive(<AgentForm>{
  applicantId: undefined,
  historySchemeId: undefined,
  historySchemeName: undefined,
  applicantNum: undefined,
  applicantOssId: undefined,
  applicantOssUrl: undefined,
  applicantUserId: undefined,
  applicantTime: undefined,
  auditStatus: '', // 审核状态是必填字段，初始化为空字符串
  auditReason: undefined,
  auditOssId: undefined,
  auditTime: undefined,
  auditUserId: undefined,
});

const rules = reactive({
  proof: [
    { required: true, message: '请输入审核证明', trigger: 'blur' }
  ],
  reason: [
    { required: true, message: '请输入审核原因', trigger: 'blur' }
  ],
  result: [
    { required: true, message: '请选择审核结果', trigger: 'blur' }
  ]
});

const submitApproval = async () => {
  approvalFormRef.value?.validate(async (valid: boolean) => {
    if (valid) {
      try {
        loading.value = true;
        await updateAgent(approvalForm); // 调用审批接口
        ElMessage.success('审核提交成功');
        proxy.$router.go(-1); // 返回上一页
      } catch (error) {
        ElMessage.error('审核提交失败');
        console.error(error);
      } finally {
        loading.value = false;
      }
    }
  });
};

const goBack = () => {
  proxy.$router.go(-1);
};

/** 获取详情 */
const getInfo = () => {
  nextTick(async () => {
    try {
      const res = await getAgentInfo(routeParams.value.id);
      Object.assign(approvalForm, res.data);
    } catch (error) {
      console.error(error);
    }
  });
};

onMounted(() => {
  console.log("wojinlailo")
  nextTick(() => {
    routeParams.value = reactive(proxy.$route.query);
    approvalForm.applicantId = routeParams.value.id || '';
    getInfo();
  });
});
</script>
