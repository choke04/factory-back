<template>
  <div class="p-2">
    <transition :enter-active-class="proxy?.animate.searchAnimate.enter" :leave-active-class="proxy?.animate.searchAnimate.leave">
      <div v-show="showSearch" class="mb-[10px]">
        <el-card shadow="hover">
          <el-form ref="queryFormRef" :model="queryParams" :inline="true">
            <el-form-item label="合同编号" prop="contractNumber">
              <el-input v-model="queryParams.contractNumber" placeholder="请输入合同编号" clearable @keyup.enter="handleQuery" />
            </el-form-item>
            <el-form-item label="商品名称" prop="productName">
              <el-input v-model="queryParams.productName" placeholder="请输入商品名称" clearable @keyup.enter="handleQuery" />
            </el-form-item>
<!--            <el-form-item label="数量" prop="quantity">
              <el-input v-model="queryParams.quantity" placeholder="请输入数量" clearable @keyup.enter="handleQuery" />
            </el-form-item> -->
            <el-form-item label="经办人" prop="handler">
              <el-input v-model="queryParams.handler" placeholder="请输入经办人" clearable @keyup.enter="handleQuery" />
            </el-form-item>
            <el-form-item label="原材料" prop="rawMaterials">
              <el-input v-model="queryParams.rawMaterials" placeholder="请输入原材料" clearable @keyup.enter="handleQuery" />
            </el-form-item>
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
            <el-form-item label="合同金额" prop="contractAmount">
              <el-input v-model="queryParams.contractAmount" placeholder="请输入合同金额" clearable @keyup.enter="handleQuery" />
            </el-form-item>
            <el-form-item label="订单状态" prop="orderStatus">
              <el-select v-model="queryParams.orderStatus" placeholder="请选择订单状态" clearable >
                <el-option v-for="dict in order_status" :key="dict.value" :label="dict.label" :value="dict.value"/>
              </el-select>
            </el-form-item>
            <el-form-item label="订单类型" prop="orderType">
              <el-select v-model="queryParams.orderType" placeholder="请选择订单类型" clearable >
                <el-option v-for="dict in order_type" :key="dict.value" :label="dict.label" :value="dict.value"/>
              </el-select>
            </el-form-item>
            <el-form-item label="生产类型" prop="productionType">
              <el-select v-model="queryParams.productionType" placeholder="请选择生产类型" clearable >
                <el-option v-for="dict in production_type" :key="dict.value" :label="dict.label" :value="dict.value"/>
              </el-select>
            </el-form-item>
            <el-form-item label="生产状态" prop="productionStatus">
              <el-select v-model="queryParams.productionStatus" placeholder="请选择生产状态" clearable >
                <el-option v-for="dict in production_status" :key="dict.value" :label="dict.label" :value="dict.value"/>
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
            <el-button type="primary" plain icon="Plus" @click="handleAdd" v-hasPermi="['system:order:add']">新增</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="success" plain icon="Edit" :disabled="single" @click="handleUpdate()" v-hasPermi="['system:order:edit']">修改</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="danger" plain icon="Delete" :disabled="multiple" @click="handleDelete()" v-hasPermi="['system:order:remove']">删除</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="warning" plain icon="Download" @click="handleExport" v-hasPermi="['system:order:export']">导出</el-button>
          </el-col>
          <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
        </el-row>
      </template>

      <el-table v-loading="loading" :data="orderList" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" align="center" />
        <!-- <el-table-column label="订单ID" align="center" prop="orderId" v-if="true" /> -->
        <el-table-column label="合同编号" align="center" prop="contractNumber" />
        <el-table-column label="商品名称" align="center" prop="productName" />
        <el-table-column label="数量" align="center" prop="quantity" />
        <el-table-column label="合同金额" align="center" prop="contractAmount" width="100"/>
        <el-table-column label="经办人" align="center" prop="handler" />
        <el-table-column label="交货时间" align="center" prop="deliveryTime" width="100">
          <template #default="scope">
            <span>{{ parseTime(scope.row.deliveryTime, '{y}-{m}-{d}') }}</span>
          </template>
        </el-table-column>
        <el-table-column label="备注" align="center" prop="remark" />
        <el-table-column label="原材料" align="center" prop="rawMaterials" />

        <!-- <el-table-column label="附件id" align="center" prop="attachment" /> -->
        <el-table-column label="审核人" align="center" prop="reviewer" />
        <el-table-column label="审核状态" align="center" prop="reviewStatus" />
        <el-table-column label="订单状态" align="center" prop="orderStatus">
          <template #default="scope">
            <dict-tag :options="order_status" :value="scope.row.orderStatus"/>
          </template>
        </el-table-column>
        <el-table-column label="订单类型" align="center" prop="orderType">
          <template #default="scope">
            <dict-tag :options="order_type" :value="scope.row.orderType"/>
          </template>
        </el-table-column>
        <el-table-column label="生产类型" align="center" prop="productionType">
          <template #default="scope">
            <dict-tag :options="production_type" :value="scope.row.productionType"/>
          </template>
        </el-table-column>
        <el-table-column label="生产状态" align="center" prop="productionStatus">
          <template #default="scope">
            <dict-tag :options="production_status" :value="scope.row.productionStatus"/>
          </template>
        </el-table-column>
        <!-- <el-table-column label="附件_url" align="center" prop="attachmentUrl" /> -->
        <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
          <template #default="scope">
            <el-tooltip content="修改" placement="top">
              <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)" v-hasPermi="['system:order:edit']"></el-button>
            </el-tooltip>
            <el-tooltip content="删除" placement="top">
              <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)" v-hasPermi="['system:order:remove']"></el-button>
            </el-tooltip>
          </template>
        </el-table-column>
      </el-table>

      <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" @pagination="getList" />
    </el-card>
    <!-- 添加或修改俊凯-订单对话框 -->
    <el-dialog :title="dialog.title" v-model="dialog.visible" width="500px" append-to-body>
      <el-form ref="orderFormRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="合同编号" prop="contractNumber">
          <el-input v-model="form.contractNumber" placeholder="请输入合同编号" />
        </el-form-item>
        <el-form-item label="商品名称" prop="productName">
          <el-input v-model="form.productName" placeholder="请输入商品名称" />
        </el-form-item>
        <el-form-item label="数量" prop="quantity">
          <el-input v-model="form.quantity" placeholder="请输入数量" />
        </el-form-item>
        <el-form-item label="经办人" prop="handler">
          <el-input v-model="form.handler" placeholder="请输入经办人" />
        </el-form-item>

        <el-form-item label="原材料" prop="rawMaterials">
          <el-input v-model="form.rawMaterials" placeholder="请输入原材料" />
        </el-form-item>
        <el-form-item label="交货时间" prop="deliveryTime">
          <el-date-picker clearable
            v-model="form.deliveryTime"
            type="datetime"
            value-format="YYYY-MM-DD HH:mm:ss"
            placeholder="请选择交货时间">
          </el-date-picker>
        </el-form-item>
        <el-form-item label="合同金额" prop="contractAmount">
          <el-input v-model="form.contractAmount" placeholder="请输入合同金额" />
        </el-form-item>
        <el-form-item label="附件" prop="attachment">

<!--          <div class="form-group">-->
<!--              <div class="col-sm-10">-->
<!--                  <div class="fileinput fileinput-new input-group" data-provides="fileinput">-->
<!--                      <div class="form-control" data-trigger="fileinput" style="line-height: 15px;"> &lt;!&ndash;让图标文字居中&ndash;&gt;-->
<!--                      	<i class="glyphicon glyphicon-file fileinput-exists"></i>-->
<!--                      	<span class="fileinput-filename"></span> &lt;!&ndash;文件名显示&ndash;&gt;-->
<!--                      </div>-->
<!--                      <span class="input-group-addon btn btn-white btn-file">-->
<!--                      &lt;!&ndash; <span class="fileinput-new">选择文件</span>-->
<!--                      <span class="fileinput-exists">更改</span> &ndash;&gt;-->
<!--                      <input type="file" accept=".pdf,.png" multiple-->
<!--                             onchange="validateFiles(this)">-->
<!--                      </span>-->
<!--                      <input type="hidden" name="filePath">-->
<!--&lt;!&ndash;                      <a href="javascript:;" class="input-group-addon btn btn-white fileinput-exists"-->
<!--                         data-dismiss="fileinput">清除</a> &ndash;&gt;-->
<!--                  </div>-->
<!--                  <p style="margin-top: 15px;">-->
<!--                      <small class="form-text text-muted" style="font-size: 14px;">只能上传PDF、PNG，单个文件不超过5MB。</small>-->
<!--                  </p>-->
<!--              </div>-->
<!--          </div>-->

          <div class="upload-file">
            <el-upload
              ref="fileUploadRef"
              multiple
              :action="uploadFileUrl"
              :before-upload="handleBeforeUpload"
              :file-list="fileList"
              :limit="limit"
              :on-error="handleUploadError"
              :on-exceed="handleExceed"
              :on-success="handleUploadSuccess"
              :show-file-list="false"
              :headers="headers"
              class="upload-file-uploader"
            >
              <!-- 上传按钮 -->
              <el-button type="primary">选取文件</el-button>
            </el-upload>
            <!-- 上传提示 -->
            <div v-if="showTip" class="el-upload__tip">
              请上传
              <template v-if="fileSize">
                大小不超过 <b style="color: #f56c6c">{{ fileSize }}MB</b>
              </template>
              <template v-if="fileType">
                格式为 <b style="color: #f56c6c">{{ fileType.join('/') }}</b>
              </template>
              的文件
            </div>
            <!-- 文件列表 -->
            <transition-group class="upload-file-list el-upload-list el-upload-list--text" name="el-fade-in-linear" tag="ul">
              <li v-for="(file, index) in fileList" :key="file.uid" class="el-upload-list__item ele-upload-list__item-content">
                <el-link :href="`${file.url}`" :underline="false" target="_blank">
                  <span class="el-icon-document"> {{ getFileName(file.name) }} </span>
                </el-link>
                <div class="ele-upload-list__item-content-action">
                  <el-button type="danger" link @click="handleFileDelete(index)">删除</el-button>
                </div>
              </li>
            </transition-group>
          </div>



        </el-form-item>
<!--        <el-form-item label="订单状态" prop="orderStatus">
          <el-radio-group v-model="form.orderStatus">
            <el-radio
              v-for="dict in order_status"
              :key="dict.value"
              :value="parseInt(dict.value)"
            >{{dict.label}}</el-radio>
          </el-radio-group>
        </el-form-item> -->
        <el-form-item label="订单类型" prop="orderType">
          <el-select v-model="form.orderType" placeholder="请选择订单类型">
            <el-option
                v-for="dict in order_type"
                :key="dict.value"
                :label="dict.label"
                :value="parseInt(dict.value)"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="生产类型" prop="productionType">
          <el-select v-model="form.productionType" placeholder="请选择生产类型">
            <el-option
                v-for="dict in production_type"
                :key="dict.value"
                :label="dict.label"
                :value="parseInt(dict.value)"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" placeholder="请输入备注" />
        </el-form-item>
<!--        <el-form-item label="生产状态" prop="productionStatus">
          <el-radio-group v-model="form.productionStatus">
            <el-radio
              v-for="dict in production_status"
              :key="dict.value"
              :value="parseInt(dict.value)"
            >{{dict.label}}</el-radio>
          </el-radio-group>
        </el-form-item> -->
<!--        <el-form-item label="附件_url" prop="attachmentUrl">
          <el-input v-model="form.attachmentUrl" placeholder="请输入附件_url" />
        </el-form-item> -->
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

<script setup name="Order" lang="ts">
import { listOrder, getOrder, delOrder, addOrder, updateOrder } from '@/api/system/order';
import { OrderVO, OrderQuery, OrderForm } from '@/api/system/order/types';
import { propTypes } from '@/utils/propTypes';
import { delOss, listByIds } from '@/api/system/oss';
import { globalHeaders } from '@/utils/request';
// import { listOss, delOss } from '@/api/system/oss';
import ImagePreview from '@/components/ImagePreview/index.vue';
import { OssForm, OssQuery, OssVO } from '@/api/system/oss/types';

const router = useRouter();
const ossList = ref<OssVO[]>([]);
const showTable = ref(true);
const type = ref(0);
const previewListResource = ref(true);
const dateRangeCreateTime = ref<[DateModelType, DateModelType]>(['', '']);


const {proxy} = getCurrentInstance() as ComponentInternalInstance;
const {
  order_status,
  production_status,
  order_type,
  production_type
} = toRefs<any>(proxy?.useDict('order_status', 'production_status', 'order_type', 'production_type'));

const orderList = ref<OrderVO[]>([]);
const buttonLoading = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref<Array<string | number>>([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);
const dateRangeDeliveryTime = ref<[DateModelType, DateModelType]>(['', '']);

const queryFormRef = ref<ElFormInstance>();
const orderFormRef = ref<ElFormInstance>();

const dialog = reactive<DialogOption>({
  visible: false,
  title: ''
});

const dialog2 = reactive<DialogOption>({
  visible: false,
  title: ''
});

const initFormData: OrderForm = {
  orderId: undefined,
  contractNumber: undefined,
  productName: undefined,
  quantity: undefined,
  handler: undefined,
  remark: undefined,
  rawMaterials: undefined,
  deliveryTime: undefined,
  contractAmount: undefined,
  attachment: undefined,
  reviewer: [],
  reviewStatus: undefined,
  orderStatus: undefined,
  orderType: undefined,
  productionType: undefined,
  productionStatus: undefined,
  attachmentUrl: undefined
}
const data = reactive<PageData<OrderForm, OrderQuery>>({
  form: {...initFormData},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    contractNumber: undefined,
    productName: undefined,
    quantity: undefined,
    handler: undefined,
    rawMaterials: undefined,
    contractAmount: undefined,
    reviewer: undefined,
    reviewStatus: undefined,
    orderStatus: undefined,
    orderType: undefined,
    productionType: undefined,
    productionStatus: undefined,
    params: {
      deliveryTime: undefined,
    }
  },
  rules: {
    orderId: [
      { required: true, message: "订单ID不能为空", trigger: "blur" }
    ],
    contractNumber: [
      { required: true, message: "合同编号不能为空", trigger: "blur" }
    ],
    quantity: [
      { required: true, message: "数量不能为空", trigger: "blur" }
    ],
    contractAmount: [
      { required: true, message: "合同金额不能为空", trigger: "blur" }
    ],
  }
});

const { queryParams, form, rules } = toRefs(data);

/** 查询俊凯-订单列表 */
const getList = async () => {
  loading.value = true;
  queryParams.value.params = {};
  proxy?.addDateRange(queryParams.value, dateRangeDeliveryTime.value, 'DeliveryTime');
  const res = await listOrder(queryParams.value);
  orderList.value = res.rows;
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
  orderFormRef.value?.resetFields();
}

/** 搜索按钮操作 */
const handleQuery = () => {
  queryParams.value.pageNum = 1;
  getList();
}

/** 重置按钮操作 */
const resetQuery = () => {
  dateRangeDeliveryTime.value = ['', ''];
  queryFormRef.value?.resetFields();
  handleQuery();
}

/** 多选框选中数据 */
const handleSelectionChange = (selection: OrderVO[]) => {
  ids.value = selection.map(item => item.orderId);
  single.value = selection.length != 1;
  multiple.value = !selection.length;
}

/** 新增按钮操作 */
const handleAdd = () => {
  reset();
  dialog.visible = true;
  dialog.title = "添加俊凯-订单";
}

/** 修改按钮操作 */
const handleUpdate = async (row?: OrderVO) => {
  reset();
  const _orderId = row?.orderId || ids.value[0]
  const res = await getOrder(_orderId);
  Object.assign(form.value, res.data);
  form.value.reviewer = form.value.reviewer.split(",");
  dialog.visible = true;
  dialog.title = "修改俊凯-订单";
}

/** 提交按钮 */
const submitForm = () => {
  orderFormRef.value?.validate(async (valid: boolean) => {
    if (valid) {
      buttonLoading.value = true;
        form.value.reviewer = form.value.reviewer.join(",");
      if (form.value.orderId) {
        await updateOrder(form.value).finally(() =>  buttonLoading.value = false);
      } else {
        await addOrder(form.value).finally(() =>  buttonLoading.value = false);
      }
      proxy?.$modal.msgSuccess("操作成功");
      dialog.visible = false;
      await getList();
    }
  });
}

/** 删除按钮操作 */
const handleDelete = async (row?: OrderVO) => {
  const _orderIds = row?.orderId || ids.value;
  await proxy?.$modal.confirm('是否确认删除俊凯-订单编号为"' + _orderIds + '"的数据项？').finally(() => loading.value = false);
  await delOrder(_orderIds);
  proxy?.$modal.msgSuccess("删除成功");
  await getList();
}

/** 导出按钮操作 */
const handleExport = () => {
  proxy?.download('system/order/export', {
    ...queryParams.value
  }, `order_${new Date().getTime()}.xlsx`)
}
onMounted(() => {
  getList();
});


function validateFiles(input) {
        var files = input.files;
        var maxSize = 5 * 1024 * 1024; // 5MB
        var formData = new FormData();

        for (var i = 0; i < files.length; i++) {
            var file = files[i];
            var fileSize = file.size;
            formData.append('files', files[i]); // 将每个文件添加到 FormData 对象中

            if (fileSize > maxSize) {
                alert('文件 "' + file.name + '" 大小超过限制，单个文件不超过5MB。');
                input.value = ''; // 清空文件输入框中的内容
                return false;
            }

            var allowedExtensions = /(\.pdf|\.xls|\.xlsx|\.doc|\.docx)$/i; // 只允许PDF、Excel和Word文件
            if (!allowedExtensions.exec(file.name)) {
                alert('文件 "' + file.name + '" 类型不支持，只能上传PDF、Excel和Word文件。');
                input.value = ''; // 清空文件输入框中的内容
                return false;
            }
        }

        $.ajax({
            url: '/common/uploads',
            type: 'POST',
            data: formData,
            processData: false,
            contentType: false,
            success: function(response) {
                 if (response.code === 0){
                     $('input[name="filePath"]').val(response.fileNames);
                 }
            },
            error: function(xhr, status, error) {
                console.error('Error uploading files:', error);
            }
        });

        return true;
    }

const props = defineProps({
  modelValue: {
    type: [String, Object, Array],
    default: () => []
  },
  // 数量限制
  limit: propTypes.number.def(5),
  // 大小限制(MB)
  fileSize: propTypes.number.def(5),
  // 文件类型, 例如['png', 'jpg', 'jpeg']
  fileType: propTypes.array.def(['doc','docx','xlsx', 'xls', 'ppt', 'txt', 'pdf']),
  // 是否显示提示
  isShowTip: propTypes.bool.def(true)
});

const { proxy1 } = getCurrentInstance() as ComponentInternalInstance;
const emit = defineEmits(['update:modelValue']);
const number = ref(0);
const uploadList = ref<any[]>([]);

const baseUrl = import.meta.env.VITE_APP_BASE_API;
const uploadFileUrl = ref(baseUrl + '/resource/oss/upload'); // 上传文件服务器地址
const headers = ref(globalHeaders());

const fileList = ref<any[]>([]);
const showTip = computed(() => props.isShowTip && (props.fileType || props.fileSize));

const fileUploadRef = ref<ElUploadInstance>();

watch(
  () => props.modelValue,
  async (val) => {
    if (val) {
      let temp = 1;
      // 首先将值转为数组
      let list: any[] = [];
      if (Array.isArray(val)) {
        list = val;
      } else {
        const res = await listByIds(val);
        list = res.data.map((oss) => {
          return {
            name: oss.originalName,
            url: oss.url,
            ossId: oss.ossId
          };
        });
      }
      // 然后将数组转为对象数组
      fileList.value = list.map((item) => {
        item = { name: item.name, url: item.url, ossId: item.ossId };
        item.uid = item.uid || new Date().getTime() + temp++;
        return item;
      });
    } else {
      fileList.value = [];
      return [];
    }
  },
  { deep: true, immediate: true }
);

// 上传前校检格式和大小
const handleBeforeUpload = (file: any) => {
  // 校检文件类型
  if (props.fileType.length) {
    const fileName = file.name.split('.');
    const fileExt = fileName[fileName.length - 1];
    const isTypeOk = props.fileType.indexOf(fileExt) >= 0;
    if (!isTypeOk) {
      proxy?.$modal.msgError(`文件格式不正确, 请上传${props.fileType.join('/')}格式文件!`);
      return false;
    }
  }
  // 校检文件名是否包含特殊字符
  if (file.name.includes(',')) {
    proxy?.$modal.msgError('文件名不正确，不能包含英文逗号!');
    return false;
  }
  // 校检文件大小
  if (props.fileSize) {
    const isLt = file.size / 1024 / 1024 < props.fileSize;
    if (!isLt) {
      proxy?.$modal.msgError(`上传文件大小不能超过 ${props.fileSize} MB!`);
      return false;
    }
  }
  proxy?.$modal.loading('正在上传文件，请稍候...');
  number.value++;
  return true;
};

// 文件个数超出
const handleExceed = () => {
  proxy?.$modal.msgError(`上传文件数量不能超过 ${props.limit} 个!`);
};

// 上传失败
const handleUploadError = () => {
  proxy?.$modal.msgError('上传文件失败');
};

// 上传成功回调
const handleUploadSuccess = (res: any, file: UploadFile) => {
  if (res.code === 200) {
    uploadList.value.push({
      name: res.data.fileName,
      url: res.data.url,
      ossId: res.data.ossId
    });
    uploadedSuccessfully();
  } else {
    number.value--;
    proxy?.$modal.closeLoading();
    proxy?.$modal.msgError(res.msg);
    fileUploadRef.value?.handleRemove(file);
    uploadedSuccessfully();
  }
};

// 删除文件
const handleFileDelete = (index: number) => {
  let ossId = fileList.value[index].ossId;
  delOss(ossId);
  fileList.value.splice(index, 1);
  emit('update:modelValue', listToString(fileList.value));
};

// 上传结束处理
const uploadedSuccessfully = () => {
  if (number.value > 0 && uploadList.value.length === number.value) {
    fileList.value = fileList.value.filter((f) => f.url !== undefined).concat(uploadList.value);
    uploadList.value = [];
    number.value = 0;
    emit('update:modelValue', listToString(fileList.value));
    proxy?.$modal.closeLoading();
  }
};

// 获取文件名称
const getFileName = (name: string) => {
  // 如果是url那么取最后的名字 如果不是直接返回
  if (name.lastIndexOf('/') > -1) {
    return name.slice(name.lastIndexOf('/') + 1);
  } else {
    return name;
  }
};

// 对象转成指定字符串分隔
const listToString = (list: any[], separator?: string) => {
  let strs = '';
  separator = separator || ',';
  list.forEach((item) => {
    if (item.ossId) {
      strs += item.ossId + separator;
    }
  });
  return strs != '' ? strs.substring(0, strs.length - 1) : '';
};
</script>
