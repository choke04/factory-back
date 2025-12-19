<template>
  <div class="p-2">
    <el-card shadow="never">
      <!--      <transition :enter-active-class="proxy?.animate.searchAnimate.enter" :leave-active-class="proxy?.animate.searchAnimate.leave">-->
      <!--        <div v-show="showSearch" class="mb-[10px]">-->
      <!--          <el-card shadow="hover">-->
      <!--            <el-form ref="queryFormRef" :model="queryParams" :inline="true">-->
      <!--              <el-form-item label="交货时间" style="width: 308px">-->
      <!--                <el-date-picker-->
      <!--                  v-model="dateRangeDeliveryTime"-->
      <!--                  value-format="YYYY-MM-DD HH:mm:ss"-->
      <!--                  type="daterange"-->
      <!--                  range-separator="-"-->
      <!--                  start-placeholder="开始日期"-->
      <!--                  end-placeholder="结束日期"-->
      <!--                  :default-time="[new Date(2000, 1, 1, 0, 0, 0), new Date(2000, 1, 1, 23, 59, 59)]"-->
      <!--                />-->
      <!--              </el-form-item>-->
      <!--              <el-form-item>-->
      <!--                <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>-->
      <!--                <el-button icon="Refresh" @click="resetQuery">重置</el-button>-->
      <!--              </el-form-item>-->
      <!--            </el-form>-->
      <!--          </el-card>-->
      <!--        </div>-->
      <!--      </transition>-->

      <!--      &lt;!&ndash; 新增报表显示区域 &ndash;&gt;-->
      <!--      <el-card class="mt-4" shadow="never">-->
      <!--        <h3>订单状态统计报表</h3>-->
      <!--        <div ref="chart" style="width: 100%; height: 400px;"></div>-->
      <!--      </el-card>-->

      <el-table
        v-loading="loading"
        :data="orderList"
        @selection-change="handleSelectionChange"
        header-row-class-name="sticky-header"
        :max-height="tableMaxHeight"
        style="overflow: auto"
      >
        <!--        <el-table-column type="selection" width="55" align="center" />-->
<!--        <el-table-column label="操作" align="center" width="100">-->
<!--          <template #default="scope">-->
<!--            <el-tooltip content="生产详情" placement="top">-->
<!--              <el-button-->
<!--                link-->
<!--                v-if="shouldShowButton4(scope.row)"-->
<!--                type="primary"-->
<!--                icon="View"-->
<!--                @click="handleView(scope.row)"-->
<!--                v-hasPermi="['system:historyOrderInfo:list']"-->
<!--              ></el-button>-->
<!--            </el-tooltip>-->
<!--            <el-tooltip content="订单加急" placement="top">-->
<!--              <el-button-->
<!--                link-->
<!--                v-if="shouldShowButton3(scope.row)"-->
<!--                type="primary"-->
<!--                icon="Plus"-->
<!--                @click="handleAudit2(scope.row)"-->
<!--                v-hasPermi="['system:order:edit3']"-->
<!--              ></el-button>-->
<!--            </el-tooltip>-->
<!--          </template>-->
<!--        </el-table-column>-->
        <el-table-column label="序号" width="50" type="index" align="center">
          <template #default="scope">
            <span :class="getDeliveryTimeColor(scope.row)">{{ (queryParams.pageNum - 1) * queryParams.pageSize + scope.$index + 1 }}</span>
          </template>
        </el-table-column>
        <el-table-column label="合同编号" align="center" prop="contractNumber">
          <template #default="scope">
            <span :class="getDeliveryTimeColor(scope.row)">
              {{ scope.row.contractNumber }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="行号" align="center" prop="line" width="50">
          <template #default="scope">
            <span :class="getDeliveryTimeColor(scope.row)">
              {{ scope.row.line }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="物料号" align="center" prop="encode" width="110">
          <template #default="scope">
            <span :class="getDeliveryTimeColor(scope.row)">
              {{ scope.row.encode }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="商品名称" align="center" prop="productName" width="120">
          <template #default="scope">
            <span :class="getDeliveryTimeColor(scope.row)">
              {{ scope.row.productName }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="数量" align="center" prop="quantity" width="50">
          <template #default="scope">
            <span :class="getDeliveryTimeColor(scope.row)">
              {{ scope.row.quantity }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="重量" align="center" prop="weight" width="100">
          <template #default="scope">
            <span :class="getDeliveryTimeColor(scope.row)">
              {{ scope.row.weight }}
            </span>
          </template>
        </el-table-column>

        <el-table-column label="经办人" align="center" prop="handlerName">
          <template #default="scope">
            <span :class="getDeliveryTimeColor(scope.row)">
              {{ scope.row.handlerName }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="交货时间" align="center" prop="deliveryTime" width="100">
          <template #default="scope">
            <span :class="getDeliveryTimeColor(scope.row)">
              {{ parseTime(scope.row.deliveryTime, '{y}-{m}-{d}') }}
            </span>
          </template>
        </el-table-column>

        <el-table-column label="下单时间" align="center" prop="createTime" width="100">
          <template #default="scope">
            <span :class="getDeliveryTimeColor(scope.row)">
              {{ parseTime(scope.row.createTime, '{y}-{m}-{d}') }}
            </span>
          </template>
        </el-table-column>

        <el-table-column label="材质" align="center" prop="rawMaterials" width="140" show-overflow-tooltip>
          <template #default="scope">
            <span :class="getDeliveryTimeColor(scope.row)">
              {{ scope.row.rawMaterials }}
            </span>
          </template>
        </el-table-column>

        <el-table-column label="图纸名称" align="center" prop="drawingName" width="140" show-overflow-tooltip>
          <template #default="scope">
            <span :class="getDeliveryTimeColor(scope.row)">
              {{ scope.row.drawingName }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="图纸版本" align="center" prop="drawingVersion">
          <template #default="scope">
            <span :class="getDeliveryTimeColor(scope.row)">
              {{ scope.row.drawingVersion }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="附件" align="center" prop="attachmentUrl" width="100">
          <template #default="scope">
            <fileUpload2 v-model="scope.row.attachment" />
          </template>
        </el-table-column>
        <el-table-column label="审核人" align="center" prop="reviewer">
          <template #default="scope">
            <span :class="getDeliveryTimeColor(scope.row)">
              {{ scope.row.reviewer }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="审核状态" align="center" prop="reviewStatus">
          <template #default="scope">
            <span :class="getDeliveryTimeColor(scope.row)">
              {{ scope.row.reviewStatus }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="订单状态" align="center" prop="orderStatus">
          <template #default="scope">
            <dict-tag :options="order_status" :value="scope.row.orderStatus" />
          </template>
        </el-table-column>
        <el-table-column label="订单类型" align="center" prop="orderType">
          <template #default="scope">
            <dict-tag :options="order_type" :value="scope.row.orderType" />
          </template>
        </el-table-column>
        <el-table-column label="生产线" align="center" prop="productionTypeName" width="130">
          <template #default="scope">
            <span :class="getDeliveryTimeColor(scope.row)">
              {{ scope.row.productionTypeName }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="生产状态" align="center" prop="productionStatus">
          <template #default="scope">
            <span :class="getDeliveryTimeColor(scope.row)">
              {{ scope.row.productionStatus }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="备注" align="center" prop="remark">
          <template #default="scope">
            <span :class="getDeliveryTimeColor(scope.row)">
              {{ scope.row.remark }}
            </span>
          </template>
        </el-table-column>

        <el-table-column label="加急状态" align="center" prop="flag" width="100">
          <template #default="scope">
            <span :class="getDeliveryTimeColor(scope.row)">
              {{ scope.row.flag }}
            </span>
          </template>
        </el-table-column>

        <el-table-column label="加急时间" align="center" prop="flagTime" width="100">
          <template #default="scope">
            <span :class="getDeliveryTimeColor(scope.row)">
              {{ parseTime(scope.row.flagTime, '{y}-{m}-{d}') }}
            </span>
          </template>
        </el-table-column>

        <el-table-column label="原料合格证" align="center" prop="rawMaterialsUrl" width="100">
          <template #default="scope">
            <fileUpload2 v-model="scope.row.rawMaterialsFile" />
          </template>
        </el-table-column>
        <el-table-column label="产品合格证" align="center" prop="finishedProductUrl" width="100">
          <template #default="scope">
            <fileUpload2 v-model="scope.row.finishedProductFile" />
          </template>
        </el-table-column>
      </el-table>

      <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" @pagination="getList" />
    </el-card>
  </div>
</template>

<script setup name="Index" lang="ts">
import { ref } from 'vue';
import * as echarts from 'echarts';
import { listOrder2 } from '@/api/system/order';
import { OrderForm, OrderQuery, OrderVO } from '@/api/system/order/types';

const loading = ref(true);
//
// // 定义时间范围和图表引用
// const dateRangeDeliveryTime = ref<[Date | null, Date | null]>([null, null]);
// const chart = ref<HTMLDivElement | null>(null);
//
// const showSearch = ref(true);
//
// // 初始化图表配置
// const CHART_OPTION = {
//   title: { text: '' },
//   tooltip: {},
//   xAxis: { type: 'category', data: [] ,axisLabel: {
//       interval: 0, // 强制显示所有标签
//       rotate: 15 // 可选：旋转标签以避免重叠
//     }},
//   yAxis: { type: 'value'
// },
//   series: [
//     {
//       data: [],
//       type: 'bar',
//       // 设置柱状图宽度
//       barWidth: '40px', // 固定宽度，例如 50px 或者使用百分比宽度，例如 '60%'
//
//       // 设置柱状图不同颜色
//       itemStyle: {
//         color: (params: any) => {
//           // 定义一组颜色
//           const colors = ['#91cc75','#5470c6',  '#fac858', '#ee6666', '#73c0de', '#3ba272', '#fc8452'];
//           return colors[params.dataIndex % colors.length];
//         }
//       }
//     }
//   ]
//
// };
//
// // 获取订单数据并刷新图表
// const fetchData = async () => {
//   try {
//     loading.value = true;
//     queryParams.value.params = {};
//     proxy?.addDateRange(queryParams.value, dateRangeDeliveryTime.value, 'DeliveryTime');
//
//     // 调用接口获取订单数据并更新图表
//     const response = await listOrder2(queryParams.value);
//     updateChart(response.data);
//   } catch (error) {
//     console.error('获取订单数据失败:', error);
//   } finally {
//     loading.value = false;
//   }
// };
//
// // 初始化图表
// const initChart = () => {
//   if (!chart.value) return;
//   const myChart = echarts.init(chart.value);
//   myChart.setOption(CHART_OPTION);
//
// };
//
// // 更新图表数据
// const updateChart = (orderStatusCounts: { key: string; value: number }[]) => {
//   if (!chart.value) return;
//   const myChart = echarts.getInstanceByDom(chart.value);
//   if (!myChart) return;
//   console.log(orderStatusCounts);
//   myChart.setOption({
//     xAxis: { data: orderStatusCounts.map((item) => item.key) },
//     series: [{ data: orderStatusCounts.map((item) => item.value) }]
//   });
//   console.log(myChart.series);
// };
//
// /** 搜索按钮操作 */
// const handleQuery = () => {
//   fetchData();
// }
//
// /** 重置按钮操作 */
// const resetQuery = () => {
//   dateRangeDeliveryTime.value = ['', ''];
//   handleQuery();
// }
//
//
// const {proxy} = getCurrentInstance() as ComponentInternalInstance;
//
// const initFormData: OrderForm = {
//   deliveryTime: undefined
// }
//
// const data = reactive<PageData<OrderForm, OrderQuery>>({
//   form: {...initFormData},
//   queryParams: {
//     params: {
//       deliveryTime: undefined,
//     }
//   }
// });
//
// const { queryParams, form } = toRefs(data);

//初始化接口
onMounted(() => {
  // initChart();
  // fetchData();
  getList();
});

import {listOrder, getOrder, delOrder, addOrder, updateOrder} from '@/api/system/order';
//设置表格的最大高度
import {onMounted } from 'vue';
const tableMaxHeight = ref('700px'); // 可以根据需要调整最大高度


const {proxy} = getCurrentInstance() as ComponentInternalInstance;
const orderList = ref<OrderVO[]>([]);
const ids = ref<Array<string | number>>([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);
const dateRangeDeliveryTime = ref<[DateModelType, DateModelType]>(['', '']);
let totalPages = 1;


const initFormData: OrderForm = {
  orderId: undefined,
  contractNumber: undefined,
  productName: undefined,
  quantity: undefined,
  handlerId: undefined,
  remark: undefined,
  rawMaterials: undefined,
  encode: undefined,
  deliveryTime: undefined,
  createTime: undefined,
  contractAmount: undefined,
  attachment: undefined,
  reviewerId: undefined,
  reviewStatus: undefined,
  orderStatus: undefined,
  orderType: undefined,
  productionType: undefined,
  productionStatus: undefined,
  attachmentUrl: undefined,
  drawingName: undefined,
  drawingVersion: undefined
}
const data = reactive<PageData<OrderForm, OrderQuery>>({
  form: { ...initFormData },
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    contractNumber: undefined,
    productName: undefined,
    quantity: undefined,
    handlerId: undefined,
    rawMaterials: undefined,
    drawingName: undefined,
    drawingVersion: undefined,
    encode: undefined,
    contractAmount: undefined,
    reviewerId: undefined,
    reviewStatus: undefined,
    orderStatus: undefined,
    orderType: undefined,
    productionType: undefined,
    productionStatus: undefined,
    params: {
      deliveryTime: undefined
    }
  },
  rules: {
    contractNumber: [{ required: true, message: '合同编号不能为空', trigger: 'blur' }],
    productName: [{ required: true, message: '商品名称不能为空', trigger: 'blur' }],
    quantity: [{ required: true, message: '数量不能为空', trigger: 'blur' }],
    contractAmount: [{ required: true, message: '单价不能为空', trigger: 'blur' }],
    orderType: [{ required: true, message: '订单类型不能为空', trigger: 'blur' }]
  }
});

const { queryParams, form, rules } = toRefs(data);

//颜色显示
const getDeliveryTimeColor = (row?: OrderVO)=> {
  //如果订单没发货则显示
  if(![7,8,11].includes(row.orderStatus)){
    const currentDate = new Date();
    const deliveryDate = new Date(row.deliveryTime);
    if (deliveryDate < currentDate) {
      return 'red'; // 超过当前时间显示红色
    }

    const timeDifference = deliveryDate.getTime() - currentDate.getTime();
    const daysDifference = timeDifference / (1000 * 3600 * 24);

    if (daysDifference <= 7 && daysDifference >= 0) {
      return 'orange'; // 7天内显示黄色
    }
  }
  return ''; // 默认没有额外样式
}

/** 多选框选中数据 */
const handleSelectionChange = (selection: OrderVO[]) => {
  ids.value = selection.map(item => item.orderId);
  single.value = selection.length != 1;
  multiple.value = !selection.length;
}

const {
  order_status,
  production_status,
  order_type
} = toRefs<any>(proxy?.useDict('order_status', 'production_status', 'order_type'));

/** 查询俊凯-订单列表 */
const getList = async () => {
  loading.value = true;
  orderList.value = []
  queryParams.value.params = {};
  queryParams.value.orderStatus='4';
  proxy?.addDateRange(queryParams.value, dateRangeDeliveryTime.value, 'DeliveryTime');
  const res = await listOrder(queryParams.value);
  orderList.value = res.rows;
  total.value = res.total;
  loading.value = false;
  totalPages = Math.ceil(total.value / queryParams.value.pageSize);
}

// 判断是否显示按钮的逻辑
const shouldShowButton4 = (row?: OrderVO) => {
  // 仅当订单状态为 "自制"
  return row.orderType === 1;
};
const shouldShowButton3 = (row?: OrderVO) => {
  // 仅当订单，未加急过
  return (row.flag === "" || row.flag === null || row.flagTime === "" || row.flagTime === null) && row.orderStatus !=11  && row.orderStatus !=8 && row.orderStatus != 7;
};


// 初始化查询参数中的页码和每页大小
let currentPage = 1;


setInterval(function(){
  // 设置页码为下一页
  if (currentPage < totalPages) {
    currentPage++;
  } else {
    // 如果是最后一页，则重置到第一页
    currentPage = 1;
  }
  queryParams.value.pageNum = currentPage;
  getList();
}, 15000); // 每15秒刷新一次
</script>
