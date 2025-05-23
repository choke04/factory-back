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
            <el-form-item label="产品名称" prop="productName">
              <el-input v-model="queryParams.productName" placeholder="请输入产品名称" clearable
                        @keyup.enter="handleQuery"/>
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
          <right-toolbar v-model:show-search="showSearch" @query-table="handleQuery"></right-toolbar>
        </el-row>
      </template>

      <el-table v-loading="loading" border :data="processInstanceList" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" align="center"/>
        <el-table-column align="center" type="index" label="序号" width="60"></el-table-column>
        <el-table-column v-if="false" align="center" prop="id" label="id"></el-table-column>
        <el-table-column align="center" prop="contractNumber" label="合同编号"></el-table-column>
        <el-table-column align="center" prop="productName" label="产品名称"></el-table-column>
        <el-table-column :show-overflow-tooltip="true" prop="schemeName" align="center"
                         label="任务名称"></el-table-column>
        <el-table-column align="center" prop="applicantNum" label="申请数量"></el-table-column>
        <el-table-column label="申请凭证" align="center" prop="applicantOssUrl" width="100">
          <template #default="scope">
            <image-preview :src="scope.row.applicantOssUrl" :width="50" :height="50"/>
          </template>
        </el-table-column>
        <el-table-column align="center" label="流程状态" min-width="70">
          <template #default="scope">
            <dict-tag :options="wf_business_status" :value="scope.row.flowStatus"></dict-tag>
          </template>
        </el-table-column>
        <el-table-column label="审核凭证" align="center" prop="auditOssUrl" width="100">
          <template #default="scope">
            <div v-if="scope.row.auditOssUrl">
              <image-preview :src="scope.row.auditOssUrl" :width="50" :height="50"/>
            </div>
            <div v-else>
              --
            </div>
          </template>
        </el-table-column>
        <el-table-column align="center" label="审核原因" width="180">
          <template #default="scope">
            {{ scope.row.auditReason || '--' }}
          </template>
        </el-table-column>
        <el-table-column align="center" prop="createTime" label="启动时间" width="160"></el-table-column>
        <el-table-column label="操作" align="center" width="162">
          <template #default="scope">
            <el-row :gutter="10" class="mb8">
              <el-col :span="1.5"
                      v-if="scope.row.flowStatus === 'draft' || scope.row.flowStatus === 'cancel' || scope.row.flowStatus === 'back'">
                <el-button type="primary" size="small" icon="Edit" @click="handleOpen(scope.row, 'update')">编辑
                </el-button>
              </el-col>
              <el-col :span="1.5"
                      v-if="scope.row.flowStatus === 'draft' || scope.row.flowStatus === 'cancel' || scope.row.flowStatus === 'back'">
                <el-button type="primary" size="small" icon="Delete" @click="handleDelete(scope.row)">删除</el-button>
              </el-col>
            </el-row>
            <el-row :gutter="10" class="mb8">
              <el-col :span="1.5">
                <el-button type="primary" size="small" icon="View" @click="handleOpen(scope.row, 'view')">查看
                </el-button>
              </el-col>
              <el-col :span="1.5" v-if="scope.row.flowStatus === 'waiting'">
                <el-button type="primary" size="small" icon="Notification"
                           @click="handleCancelProcessApply(scope.row.businessId)"
                >撤销
                </el-button
                >
              </el-col>
            </el-row>
          </template>
        </el-table-column>
      </el-table>
      <pagination
        v-show="total > 0"
        v-model:page="queryParams.pageNum"
        v-model:limit="queryParams.pageSize"
        :total="total"
        @pagination="getList"
      />
    </el-card>
    <!-- 提交组件 -->
    <submitVerify ref="submitVerifyRef" @submit-callback="getList"/>
  </div>
</template>

<script lang="ts" setup>
import {pageByCurrent, deleteByInstanceIds, cancelProcessApply} from '@/api/workflow/instance';

import {categoryTree} from '@/api/workflow/category';
import {CategoryTreeVO} from '@/api/workflow/category/types';
import {FlowInstanceQuery, FlowInstanceVO} from '@/api/workflow/instance/types';
import workflowCommon from '@/api/workflow/workflowCommon';
import {RouterJumpVo} from '@/api/workflow/workflowCommon/types';
import {listMyAgentInfo} from "@/api/system/agentInfo";
import {MyAgentInfoQuery, MyAgentInfoVO} from "@/api/system/agentInfo/myTypes";

const {proxy} = getCurrentInstance() as ComponentInternalInstance;
const {wf_business_status} = toRefs<any>(proxy?.useDict('wf_business_status'));
const queryFormRef = ref<ElFormInstance>();
const categoryTreeRef = ref<ElTreeInstance>();

// 遮罩层
const loading = ref(true);
// 选中数组
const businessIds = ref<Array<number | string>>([]);
const instanceIds = ref<Array<number | string>>([]);
// 非单个禁用
const single = ref(true);
// 非多个禁用
const multiple = ref(true);
// 显示搜索条件
const showSearch = ref(true);
// 总条数
const total = ref(0);
// 模型定义表格数据
const processInstanceList = ref<MyAgentInfoVO[]>([]);
const tab = ref('running');
// 查询参数
const queryParams = ref<MyAgentInfoQuery>({
  pageNum: 1,
  pageSize: 10,
  flowCode: undefined,
  contractNumber: undefined,
  productName: undefined,

});

onMounted(() => {
  getList();
});

/** 节点单击事件 */
const handleNodeClick = (data: CategoryTreeVO) => {
  queryParams.value.category = data.id;
  if (data.id === '0') {
    queryParams.value.category = '';
  }
  handleQuery();
};

/** 搜索按钮操作 */
const handleQuery = () => {
  getList();
};
/** 重置按钮操作 */
const resetQuery = () => {
  queryFormRef.value?.resetFields();
  queryParams.value.category = '';
  queryParams.value.pageNum = 1;
  queryParams.value.pageSize = 10;
  handleQuery();
};
// 多选框选中数据
const handleSelectionChange = (selection: FlowInstanceVO[]) => {
  businessIds.value = selection.map((item: any) => item.businessId);
  instanceIds.value = selection.map((item: FlowInstanceVO) => item.id);
  single.value = selection.length !== 1;
  multiple.value = !selection.length;
};
//分页
const getList = () => {
  loading.value = true;
  listMyAgentInfo(queryParams.value).then((resp) => {
    processInstanceList.value = resp.rows;
    total.value = resp.total;
    loading.value = false;
  });
};

/** 删除按钮操作 */
const handleDelete = async (row: FlowInstanceVO) => {
  const instanceIdList = row.id || instanceIds.value;
  await proxy?.$modal.confirm('是否确认删除？');
  loading.value = true;
  if ('running' === tab.value) {
    await deleteByInstanceIds(instanceIdList).finally(() => (loading.value = false));
    getList();
  }
  proxy?.$modal.msgSuccess('删除成功');
};

/** 撤销按钮操作 */
const handleCancelProcessApply = async (businessId: string) => {
  await proxy?.$modal.confirm('是否确认撤销当前单据？');
  loading.value = true;
  if ('running' === tab.value) {
    let data = {
      businessId: businessId,
      message: '申请人撤销流程！'
    };
    await cancelProcessApply(data).finally(() => (loading.value = false));
    getList();
  }
  proxy?.$modal.msgSuccess('撤销成功');
};

//办理
const handleOpen = async (row, type) => {
  const routerJumpVo = reactive<RouterJumpVo>({
    businessId: row.businessId,
    taskId: row.id,
    type: type,
    formCustom: row.formCustom,
    formPath: row.formPath
  });
  workflowCommon.routerJump(routerJumpVo, proxy);
};
</script>
