<template>
  <div class="p-2">
    <el-card shadow="never">
      <template #header>
        <el-row :gutter="10" class="mb8">
          <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
        </el-row>
      </template>
      <el-table v-loading="loading" :data="historyOrderInfoList">
        <el-table-column type="selection" width="55" align="center"/>
        <el-table-column label="历史id" align="center" prop="historyId" v-if="false"/>
        <el-table-column label="订单id" align="center" prop="orderId" v-if="false"/>
        <el-table-column label="流程名称" align="center" prop="schemeName"/>
        <el-table-column label="流程工序" align="center" prop="sort"/>
        <el-table-column label="流程审核人" align="center" prop="auditorName"/>
        <el-table-column label="已审核数量" align="center" prop="applicantAllNum"/>
        <el-table-column label="订单数量" align="center" prop="quantity"/>

        <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
          <template #default="scope">
            <el-tooltip content="提交申请" placement="top" v-if="scope.row.applicantAllNum < scope.row.quantity">
              <el-button link type="primary" @click="handleSubmit(scope.row)"
                         v-hasPermi="['system:historyOrderInfo:list']">
                提交申请
              </el-button>
            </el-tooltip>
          </template>
        </el-table-column>
      </el-table>

      <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum"
                  v-model:limit="queryParams.pageSize" @pagination="getList"/>
    </el-card>
  </div>
</template>

<script setup name="myHistoryOrderInfo" lang="ts">
import {listHistoryMyOrderInfo} from '@/api/system/historyOrderInfo';
import {HistoryOrderInfoVO, HistoryOrderInfoQuery, HistoryOrderInfoForm} from '@/api/system/historyOrderInfo/types';
import {useRoute, useRouter} from 'vue-router';
import {UserVO} from '@/api/system/user/types';

const {proxy} = getCurrentInstance() as ComponentInternalInstance;
const {
  is_enable
} = toRefs<any>(proxy?.useDict('is_enable'));
const route = useRoute(); // 获取路由实例
const router = useRouter(); // 获取路由实例
const historyOrderInfoList = ref<HistoryOrderInfoVO[]>([]);
const buttonLoading = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref<Array<string | number>>([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);
let weight = ref(0);
const queryFormRef = ref<ElFormInstance>();
const historyOrderInfoFormRef = ref<ElFormInstance>();


const dialog = reactive<DialogOption>({
  visible: false,
  title: ''
});

const initFormData: HistoryOrderInfoForm = {
  historyId: undefined,
  orderId: undefined,
  schemeId: undefined,
  schemeAuditor: undefined,
  schemeApplicant: undefined
}
const data = reactive<PageData<HistoryOrderInfoForm, HistoryOrderInfoQuery>>({
  form: {...initFormData},
  queryParams: {
    pageNum: 1,
    pageSize: 20,
    orderId: undefined,
    schemeId: undefined,
    schemeAuditor: undefined,
    schemeApplicant: undefined,
    params: {}
  }
});

const {queryParams, form, rules} = toRefs(data);

/** 查询订单历史记录列表 */
const getList = async () => {
  loading.value = true;
  historyOrderInfoList.value = [];
  const res = await listHistoryMyOrderInfo(queryParams.value);
  historyOrderInfoList.value = res.rows;
  total.value = res.total;
  loading.value = false;
}


/** 新增按钮操作 */
const handleSubmit = async (row?: HistoryOrderInfoVO) => {
  const _historyId = row?.historyId || ids.value[0]
  const _schemeName = row?.schemeName || ids.value[0]
  const _weight = weight
  await proxy.$tab.closePage(proxy.$route);
  await proxy.$router.push({
    path: `/system/agentEdit/index`,
    query: {
      historyId: _historyId,
      schemeName: _schemeName,
      weight: _weight,
      type: 'add'
    }
  });
};
// /**
//  * 查看详情按钮操作
//  */
// const handleView = async (row?: HistoryOrderInfoVO) => {
//   const _orderId = row?.orderId || ids.value[0]
//   await router.push({
//     path: '/order/historyOrderInfo',
//     query: {orderId: _orderId}
//   });
// }

onMounted(() => {
  // 如果需要，可以直接将查询参数赋值给 queryParams
  if (route.query.orderId) {
    queryParams.value.orderId = route.query.orderId;
    weight = route.query.weight;
  }
  getList();
});
</script>
