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
import { ref } from 'vue';
import * as echarts from 'echarts';
import { listOrder2 } from '@/api/system/order';
import { OrderVO} from '@/api/system/order/types';

const loading = ref(true);

// 定义时间范围和图表引用
const dateRangeDeliveryTime = ref<[Date | null, Date | null]>([null, null]);
const chart = ref<HTMLDivElement | null>(null);

const showSearch = ref(true);

// 初始化图表配置
const CHART_OPTION = {
  title: { text: '' },
  tooltip: {},
  xAxis: { type: 'category', data: [] ,axisLabel: {
      interval: 0, // 强制显示所有标签
      rotate: 15 // 可选：旋转标签以避免重叠
    }},
  yAxis: { type: 'value'
},
  series: [
    {
      data: [],
      type: 'bar',
      // 设置柱状图宽度
      barWidth: '40px', // 固定宽度，例如 50px 或者使用百分比宽度，例如 '60%'

      // 设置柱状图不同颜色
      itemStyle: {
        color: (params: any) => {
          // 定义一组颜色
          const colors = ['#91cc75','#5470c6',  '#fac858', '#ee6666', '#73c0de', '#3ba272', '#fc8452'];
          return colors[params.dataIndex % colors.length];
        }
      }
    }
  ]

};

// 获取订单数据并刷新图表
const fetchData = async () => {
  try {
    loading.value = true;
    queryParams.value.params = {};
    proxy?.addDateRange(queryParams.value, dateRangeDeliveryTime.value, 'DeliveryTime');

    // 调用接口获取订单数据并更新图表
    const response = await listOrder2(queryParams.value);
    updateChart(response.data);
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
const updateChart = (orderStatusCounts: { key: string; value: number }[]) => {
  if (!chart.value) return;
  const myChart = echarts.getInstanceByDom(chart.value);
  if (!myChart) return;
  console.log(orderStatusCounts);
  myChart.setOption({
    xAxis: { data: orderStatusCounts.map((item) => item.key) },
    series: [{ data: orderStatusCounts.map((item) => item.value) }]
  });
  console.log(myChart.series);
};

/** 搜索按钮操作 */
const handleQuery = () => {
  fetchData();
}

/** 重置按钮操作 */
const resetQuery = () => {
  dateRangeDeliveryTime.value = ['', ''];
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

//初始化接口
onMounted(() => {
  initChart();
  fetchData();
});
</script>
