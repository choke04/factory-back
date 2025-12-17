<template>
  <div class="p-2">
    <el-card shadow="never">
      <template #header>
        <el-row :gutter="10" class="mb8">
          <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
        </el-row>
      </template>
      <el-table v-loading="loading" :data="orderList" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" align="center"/>
        <el-table-column label="序号" width="50" type="index" align="center">
          <template #default="scope">
            <span>{{ (queryParams.pageNum - 1) * queryParams.pageSize + scope.$index + 1 }}</span>
          </template>
        </el-table-column>
        <!-- <el-table-column label="订单ID" align="center" prop="orderId" v-if="true" /> -->
        <el-table-column label="合同编号" align="center" prop="contractNumber"/>
        <el-table-column label="商品名称" align="center" prop="productName"/>
        <el-table-column label="数量" align="center" prop="quantity"/>
        <el-table-column label="单个重量" align="center" prop="weight"/>
        <el-table-column label="单价" align="center" prop="contractAmount" width="100"/>
        <el-table-column label="交货时间" align="center" prop="deliveryTime" width="100">
          <template #default="scope">
            <span>{{ parseTime(scope.row.deliveryTime, '{y}-{m}-{d}') }}</span>
          </template>
        </el-table-column>
        <el-table-column label="材质" align="center" prop="rawMaterials" width="140" show-overflow-tooltip/>
        <el-table-column label="附件" align="center" prop="attachmentUrl" width="100">
          <template #default="scope">
            <image-preview :src="scope.row.attachmentUrl" :width="50" :height="50"/>
          </template>
        </el-table-column>
        <!-- <el-table-column label="附件id" align="center" prop="attachment" /> -->
        <el-table-column label="审核状态" align="center" prop="reviewStatus"/>
        <el-table-column label="生产线" align="center" prop="productionTypeName"/>
        <el-table-column label="操作" align="center" width="150">
          <template #default="scope">
            <el-tooltip content="查看" placement="top">
              <el-button link type="primary" @click="handleView(scope.row)"
                         v-hasPermi="['system:historyOrderInfo:list']">{{ '查看' }}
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

<script setup name="myOrder" lang="ts">
import {myOrderList} from '@/api/system/myOrder';
import {OrderVO, OrderQuery, OrderForm} from '@/api/system/myOrder/types';
import {useRouter} from "vue-router";
import ImagePreview from "@/components/ImagePreview/index.vue";
import {HistoryOrderInfoVO} from "@/api/system/historyOrderInfo/types";

const router = useRouter();
const {proxy} = getCurrentInstance() as ComponentInternalInstance;
const orderList = ref<OrderVO[]>([]);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref<Array<string | number>>([]);
const weights = ref<Array<string | number>>([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);


const queryParams = ref<OrderQuery>({pageNum: 1, pageSize: 20, params: {}});


/** 查询俊凯-订单列表 */
const getList = async () => {
  loading.value = true;
  orderList.value = [];
    queryParams.value.params = {};
  const res = await myOrderList(queryParams.value);
  orderList.value = res.rows;
  total.value = res.total;
  loading.value = false;
}

/** 多选框选中数据 */
const handleSelectionChange = (selection: OrderVO[]) => {
  ids.value = selection.map(item => item.orderId);
  weights.value = selection.map(item => item.weight);
  single.value = selection.length != 1;
  multiple.value = !selection.length;
}

/**
 * 查看详情按钮操作
 */
const handleView = async (row?: HistoryOrderInfoVO) => {
  const _orderId = row?.orderId || ids.value[0]
  const _weight = row?.weight || weights.value[0]
  await router.push({
    path: '/order/myHistoryOrderInfo',
    query: {
      orderId: _orderId,
      weight: _weight
    }
  });
}

onMounted(() => {
  getList();
});

</script>
