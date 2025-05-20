<template>
  <div class="p-2">
<!--    <transition :enter-active-class="proxy?.animate.searchAnimate.enter" :leave-active-class="proxy?.animate.searchAnimate.leave">-->
<!--      <div v-show="showSearch" class="mb-[10px]">-->
<!--        <el-card shadow="hover">-->
<!--          <el-form ref="queryFormRef" :model="queryParams" :inline="true">-->
<!--            <el-form-item label="流程审核人" prop="schemeAuditor">-->
<!--              <el-input v-model="queryParams.schemeAuditor" placeholder="请输入流程审核人" clearable @keyup.enter="handleQuery" />-->
<!--            </el-form-item>-->
<!--            <el-form-item>-->
<!--              <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>-->
<!--              <el-button icon="Refresh" @click="resetQuery">重置</el-button>-->
<!--            </el-form-item>-->
<!--          </el-form>-->
<!--        </el-card>-->
<!--      </div>-->
<!--    </transition>-->

    <el-card shadow="never">
      <template #header>
        <el-row :gutter="10" class="mb8">
<!--          <el-col :span="1.5">-->
<!--            <el-button type="primary" plain icon="Plus" @click="handleAdd" v-hasPermi="['system:historyOrderInfo:add']">新增</el-button>-->
<!--          </el-col>-->
          <el-col :span="1.5">
            <el-button type="success" plain icon="Edit" :disabled="single" @click="handleUpdate()" v-hasPermi="['system:historyOrderInfo:edit']">修改</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="danger" plain icon="Delete" :disabled="multiple" @click="handleDelete()" v-hasPermi="['system:historyOrderInfo:remove']">删除</el-button>
          </el-col>
<!--          <el-col :span="1.5">-->
<!--            <el-button type="warning" plain icon="Download" @click="handleExport" v-hasPermi="['system:historyOrderInfo:export']">导出</el-button>-->
<!--          </el-col>-->
          <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
        </el-row>
      </template>

      <el-table v-loading="loading" :data="historyOrderInfoList" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column label="历史id" align="center" prop="historyId" v-if="false" />
        <el-table-column label="流程名称" align="center" prop="schemeName" />
        <el-table-column label="流程工序" align="center" prop="sort" />
        <el-table-column label="流程申请人" align="center" prop="applicantNameList" />
        <el-table-column label="流程审核人" align="center" prop="auditorName" />
        <el-table-column label="流程状态" align="center" prop="isEnable" >
          <template #default="scope">
            <dict-tag :options="is_enable" :value="scope.row.isEnable"/>
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
          <template #default="scope">
            <el-tooltip content="修改" placement="top">
              <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)" v-hasPermi="['system:historyOrderInfo:edit']"></el-button>
            </el-tooltip>
            <el-tooltip content="删除" placement="top">
              <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)" v-hasPermi="['system:historyOrderInfo:remove']"></el-button>
            </el-tooltip>
          </template>
        </el-table-column>
      </el-table>

      <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" @pagination="getList" />
    </el-card>
    <!-- 添加或修改订单历史记录对话框 -->
    <el-dialog :title="dialog.title" v-model="dialog.visible" width="500px" append-to-body>
      <el-form ref="historyOrderInfoFormRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="流程名称" prop="schemeName">
          <el-input v-model="form.schemeName" placeholder="请输入流程名称" />
        </el-form-item>
        <el-form-item label="流程工序" prop="sort">
          <el-input v-model="form.sort" placeholder="流程工序" />
        </el-form-item>
        <el-form-item label="流程申请人" prop="schemeApplicant">
          <el-select v-model="form.schemeApplicant" filterable multiple placeholder="请选择流程申请人">
            <el-option
              v-for="item in userList"
              :key="item.userId"
              :label="item.nickName"
              :value="item.userId"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="流程审核人" prop="schemeAuditor">
          <el-select v-model="form.schemeAuditor" placeholder="请选择流程审核人">
            <el-option
              v-for="dict in userList"
              :key="dict.userId"
              :label="dict.nickName"
              :value="dict.userId"
            ></el-option>
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button :loading="buttonLoading" type="primary" @click="submitForm">确 定</el-button>
          <el-button @click="cancel">取 消</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="HistoryOrderInfo" lang="ts">
import { listHistoryOrderInfo, getHistoryOrderInfo, delHistoryOrderInfo, addHistoryOrderInfo, updateHistoryOrderInfo } from '@/api/system/historyOrderInfo';
import { HistoryOrderInfoVO, HistoryOrderInfoQuery, HistoryOrderInfoForm } from '@/api/system/historyOrderInfo/types';
import {useRoute} from 'vue-router';
import { UserVO,UserQuery } from '@/api/system/user/types';
import {allocatedUserList} from "@/api/system/role";

const { proxy } = getCurrentInstance() as ComponentInternalInstance;
const {
  is_enable
} = toRefs<any>(proxy?.useDict('is_enable'));
const route = useRoute(); // 获取路由实例
const historyOrderInfoList = ref<HistoryOrderInfoVO[]>([]);
const buttonLoading = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref<Array<string | number>>([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);
const userList = ref<UserVO[]>([]);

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
    params: {
    }
  },
  rules: {
    schemeAuditor: [
      { required: true, message: "流程审核人不能为空", trigger: "blur" }
    ],
    schemeName: [
      { required: true, message: "流程名称不能为空", trigger: "blur" }
    ],
    sort: [
      { required: true, message: "产品工序不能为空", trigger: "blur" }
    ],
    schemeApplicant: [
      { required: true, message: "流程申请人不能为空", trigger: "blur" }
    ],
  }
});

const { queryParams, form, rules } = toRefs(data);

/** 查询订单历史记录列表 */
const getList = async () => {
  loading.value = true;
  const res = await listHistoryOrderInfo(queryParams.value);
  historyOrderInfoList.value = res.rows;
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
  historyOrderInfoFormRef.value?.resetFields();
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
const handleSelectionChange = (selection: HistoryOrderInfoVO[]) => {
  ids.value = selection.map(item => item.historyId);
  single.value = selection.length != 1;
  multiple.value = !selection.length;
}

/** 新增按钮操作 */
const handleAdd = () => {
  reset();
  dialog.visible = true;
  dialog.title = "添加订单历史记录";
}

/** 修改按钮操作 */
const handleUpdate = async (row?: HistoryOrderInfoVO) => {
  reset();
  const _historyId = row?.historyId || ids.value[0]
  const res = await getHistoryOrderInfo(_historyId);
  Object.assign(form.value, res.data);
  dialog.visible = true;
  dialog.title = "修改订单历史记录";
}

/** 提交按钮 */
const submitForm = () => {
  historyOrderInfoFormRef.value?.validate(async (valid: boolean) => {
    if (valid) {
      buttonLoading.value = true;
      if (form.value.historyId) {
        await updateHistoryOrderInfo(form.value).finally(() =>  buttonLoading.value = false);
      } else {
        await addHistoryOrderInfo(form.value).finally(() =>  buttonLoading.value = false);
      }
      proxy?.$modal.msgSuccess("操作成功");
      dialog.visible = false;
      await getList();
    }
  });
}

/** 删除按钮操作 */
const handleDelete = async (row?: HistoryOrderInfoVO) => {
  const _historyIds = row?.historyId || ids.value;
  await proxy?.$modal.confirm('是否确认删除订单历史记录编号为"' + _historyIds + '"的数据项？').finally(() => loading.value = false);
  await delHistoryOrderInfo(_historyIds);
  proxy?.$modal.msgSuccess("删除成功");
  await getList();
}

/** 导出按钮操作 */
const handleExport = () => {
  proxy?.download('system/historyOrderInfo/export', {
    ...queryParams.value
  }, `historyOrderInfo_${new Date().getTime()}.xlsx`)
}

const userQuery: UserQuery = {
  roleId: "3"
};

/**
 * 获取所有用户列表
 */
const getUserList = async () => {
  const res = await allocatedUserList();
  userList.value = res.rows;
}

onMounted(() => {
  console.log(route.query.orderId); // 打印传递的订单 ID
  // 如果需要，可以直接将查询参数赋值给 queryParams
  if (route.query.orderId) {
    queryParams.value.orderId = route.query.orderId;
  }
  getList();
  getUserList();
});
</script>
