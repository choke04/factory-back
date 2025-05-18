<template>
  <div class="p-2">
    <el-card shadow="never">

      <transition :enter-active-class="proxy?.animate.searchAnimate.enter" :leave-active-class="proxy?.animate.searchAnimate.leave">
        <div v-show="showSearch" class="mb-[10px]">
          <el-card shadow="hover">
            <el-form ref="queryFormRef" :model="queryParams" :inline="true">
              <el-form-item label="交货时间" style="width: 308px">
                <el-date-picker
                  v-model="dateRangeDeliveryTime"
                  value-format="YYYY-MM-DD HH:mm:ss"
                  type="daterange"
                  range-separator="-"
                  start-placeholder="开始日期"
                  end-placeholder="结束日期"
                  :default-time="[new Date(2000, 1, 1, 0, 0, 0), new Date(2000, 1, 1, 23, 59, 59)]"
                />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
                <el-button icon="Refresh" @click="resetQuery">重置</el-button>
              </el-form-item>
            </el-form>
          </el-card>
        </div>
      </transition>

      <!-- 新增报表显示区域 -->
      <el-card class="mt-4" shadow="never">
        <h3>订单状态统计报表</h3>
        <div ref="chart" style="width: 100%; height: 400px;"></div>
      </el-card>


    </el-card>
  </div>
</template>

<script setup name="Index" lang="ts">
import { ref, onMounted } from 'vue';
import * as echarts from 'echarts';
import { listOrder } from '@/api/system/order';
import ImagePreview from '@/components/ImagePreview/index.vue';
import UserSelect from '@/components/UserSelect/index.vue';

const buttonLoading = ref(false);
const loading = ref(true);

// 定义时间范围和图表引用
const dateRangeDeliveryTime = ref<[Date | null, Date | null]>([null, null]);
const chart = ref<HTMLDivElement | null>(null);

const showSearch = ref(true);

// 初始化图表配置
const CHART_OPTION = {
  title: { text: '订单状态统计' },
  tooltip: {},
  xAxis: { type: 'category', data: [] },
  yAxis: { type: 'value' },
  series: [{ data: [], type: 'bar' }]
};

// 获取订单数据并刷新图表
const fetchData = async () => {
  try {
    loading.value = true;
    queryParams.value.params = {};
    proxy?.addDateRange(queryParams.value, dateRangeDeliveryTime.value, 'DeliveryTime');

    // 调用接口获取订单数据并更新图表
    const response = await listOrder(queryParams.value);

    const orderStatusCounts = calculateOrderStatusCounts(response.data);
    updateChart(orderStatusCounts);
  } catch (error) {
    console.error('获取订单数据失败:', error);
  } finally {
    loading.value = false;
  }
};

// 初始化图表
const initChart = () => {
  if (!chart.value) return;
  const myChart = echarts.init(chart.value);
  myChart.setOption(CHART_OPTION);
};

// 更新图表数据
const updateChart = (orderStatusCounts: { status: string; count: number }[]) => {
  if (!chart.value) return;
  const myChart = echarts.getInstanceByDom(chart.value);
  if (!myChart) return;

  myChart.setOption({
    xAxis: { data: orderStatusCounts.map((item) => item.status) },
    series: [{ data: orderStatusCounts.map((item) => item.count) }]
  });
};

// 统计不同状态的订单数量
const calculateOrderStatusCounts = (orders: { status: string }[]) => {
  const statusMap: Record<string, number> = {};
  orders.forEach((order) => {
    statusMap[order.status] = (statusMap[order.status] || 0) + 1;
  });
  return Object.entries(statusMap).map(([status, count]) => ({ status, count }));
};

/** 搜索按钮操作 */
const handleQuery = () => {
  fetchData();
}

/** 重置按钮操作 */
const resetQuery = () => {
  dateRangeDeliveryTime.value = ['', ''];
  queryFormRef.value?.resetFields();
  handleQuery();
}


const {proxy} = getCurrentInstance() as ComponentInternalInstance;

const initFormData: OrderForm = {
  deliveryTime: undefined
}

const data = reactive<PageData<OrderForm, OrderQuery>>({
  form: {...initFormData},
  queryParams: {
    params: {
      deliveryTime: undefined,
    }
  }
});

const { queryParams, form } = toRefs(data);
</script>
