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
            <el-form-item label="商品名称" prop="productName">
              <el-input v-model="queryParams.productName" placeholder="请输入商品名称" clearable
                        @keyup.enter="handleQuery"/>
            </el-form-item>
            <!--            <el-form-item label="数量" prop="quantity">
                          <el-input v-model="queryParams.quantity" placeholder="请输入数量" clearable @keyup.enter="handleQuery" />
                        </el-form-item> -->
            <el-form-item label="经办人" prop="handlerId">
              <el-badge :value="userSelectCount1" :max="10" class="item" v-model="queryParams.handlerId">
                <el-button v-model="queryParams.handlerId" type="primary" @click="openUserSelect1">选择经办人
                </el-button>
              </el-badge>
            </el-form-item>
            <el-form-item label="材质" prop="rawMaterials">
              <el-input v-model="queryParams.rawMaterials" placeholder="请输入材质" clearable
                        @keyup.enter="handleQuery"/>
            </el-form-item>
            <el-form-item label="物料号" prop="encode">
              <el-input v-model="queryParams.encode" placeholder="请输入物料号" clearable
                        @keyup.enter="handleQuery"/>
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
            <el-form-item label="订单状态" prop="orderStatus">
              <el-select v-model="queryParams.orderStatus" placeholder="请选择订单状态" clearable>
                <el-option v-for="dict in order_status" :key="dict.value" :label="dict.label" :value="dict.value"/>
              </el-select>
            </el-form-item>
            <el-form-item label="订单类型" prop="orderType">
              <el-select v-model="queryParams.orderType" placeholder="请选择订单类型" clearable>
                <el-option v-for="dict in order_type" :key="dict.value" :label="dict.label" :value="dict.value"/>
              </el-select>
            </el-form-item>
            <el-form-item label="生产线" prop="productionType">
              <el-select v-model="queryParams.productionType" placeholder="请选择生产线">
                <el-option
                  v-for="dict in productList"
                  :key="dict.productId"
                  :label="dict.productName"
                  :value="dict.productId"
                ></el-option>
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
            <el-button type="primary" plain icon="Plus" @click="handleAdd" v-hasPermi="['system:order:add']">新增
            </el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="warning" plain icon="Download" @click="importTemplate" v-hasPermi="['system:order:export2']">
              下载模板
            </el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="warning" plain icon="Top" @click="handleImport" v-hasPermi="['system:order:export2']">
              导入
            </el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="warning" plain icon="Download" @click="handleExport" v-hasPermi="['system:order:export']">
              导出
            </el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="danger" plain icon="Delete" :disabled="multiple" @click="handleDelete()" v-hasPermi="['system:order:remove']">删除</el-button>
          </el-col>
          <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
        </el-row>
      </template>

      <el-table v-loading="loading" :data="orderList" @selection-change="handleSelectionChange"
                header-row-class-name="sticky-header"
                :max-height="tableMaxHeight"
                style="overflow: auto;">
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column label="操作" align="center" width="180">
          <template #default="scope">
            <el-tooltip content="生产详情" placement="top">
              <el-button link v-if="shouldShowButton4(scope.row)" type="primary" icon="View" @click="handleView(scope.row)"
                         v-hasPermi="['system:historyOrderInfo:list']"></el-button>
            </el-tooltip>
            <el-tooltip content="修改" placement="top">
              <el-button link v-if="shouldShowButton(scope.row)" type="primary" icon="Edit" @click="handleUpdate(scope.row)"
                         v-hasPermi="['system:order:edit']"></el-button>
            </el-tooltip>
            <el-tooltip content="审核" placement="top">
              <el-button link v-if="shouldShowButton2(scope.row)" type="primary" icon="Warning" @click="handleAudit(scope.row)"
                         v-hasPermi="['system:order:edit2']"></el-button>
            </el-tooltip>
            <el-tooltip content="订单加急" placement="top">
              <el-button link v-if="shouldShowButton3(scope.row)" type="primary" icon="Plus" @click="handleAudit2(scope.row)"
                         v-hasPermi="['system:order:edit3']"></el-button>
            </el-tooltip>
            <el-tooltip content="删除" placement="top">
              <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)"
                         v-hasPermi="['system:order:remove']"></el-button>
            </el-tooltip>
          </template>
        </el-table-column>
        <el-table-column label="序号" width="50" type="index" align="center" >
          <template #default="scope">
            <span :class="getDeliveryTimeColor(scope.row)">{{ (queryParams.pageNum - 1) * queryParams.pageSize + scope.$index + 1 }}</span>
          </template>
        </el-table-column>
<!--         <el-table-column label="订单ID" align="center" prop="orderId" v-if="true" /> -->
        <el-table-column label="合同编号" align="center" prop="contractNumber">
          <template #default="scope">
            <span :class="getDeliveryTimeColor(scope.row)">
              {{ (scope.row.contractNumber) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="行号" align="center" prop="line" width="50">
          <template #default="scope">
            <span :class="getDeliveryTimeColor(scope.row)">
              {{ (scope.row.line) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="物料号" align="center" prop="encode" width="110">
          <template #default="scope">
            <span :class="getDeliveryTimeColor(scope.row)">
              {{ (scope.row.encode) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="商品名称" align="center" prop="productName" width="120">
          <template #default="scope">
            <span :class="getDeliveryTimeColor(scope.row)">
              {{ (scope.row.productName) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="数量" align="center" prop="quantity"  width="50">
          <template #default="scope">
            <span :class="getDeliveryTimeColor(scope.row)">
              {{ (scope.row.quantity) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="重量" align="center" prop="weight" width="100">
          <template #default="scope">
            <span :class="getDeliveryTimeColor(scope.row)">
              {{ (scope.row.weight) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="单价" align="center" prop="contractAmount" width="100">
          <template #default="scope">
            <span :class="getDeliveryTimeColor(scope.row)">
              {{ (scope.row.contractAmount) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="总价" align="center" width="100">
          <template #default="scope">
            <span :class="getDeliveryTimeColor(scope.row)">
              {{ (scope.row.contractAmount * scope.row.quantity).toFixed(2) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="经办人" align="center" prop="handlerName">
        <template #default="scope">
            <span :class="getDeliveryTimeColor(scope.row)">
              {{ (scope.row.handlerName) }}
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
              {{ (scope.row.rawMaterials) }}
            </span>
        </template>
        </el-table-column>

        <el-table-column label="图纸名称" align="center" prop="drawingName" width="140" show-overflow-tooltip>
          <template #default="scope">
            <span :class="getDeliveryTimeColor(scope.row)">
              {{ (scope.row.drawingName) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="图纸版本" align="center" prop="drawingVersion">
          <template #default="scope">
            <span :class="getDeliveryTimeColor(scope.row)">
              {{ (scope.row.drawingVersion) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="附件" align="center" prop="attachmentUrl" width="100">
          <template #default="scope" >
            <fileUpload2 v-model="scope.row.attachment"/>
          </template>
        </el-table-column>
        <el-table-column label="审核人" align="center" prop="reviewer">
        <template #default="scope">
            <span :class="getDeliveryTimeColor(scope.row)">
              {{ (scope.row.reviewer) }}
            </span>
        </template>
        </el-table-column>
        <el-table-column label="审核状态" align="center" prop="reviewStatus">
        <template #default="scope">
            <span :class="getDeliveryTimeColor(scope.row)">
              {{ (scope.row.reviewStatus) }}
            </span>
        </template>
        </el-table-column>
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
        <el-table-column label="生产线" align="center" prop="productionTypeName" width="130">
        <template #default="scope">
            <span :class="getDeliveryTimeColor(scope.row)">
              {{ (scope.row.productionTypeName) }}
            </span>
        </template>
        </el-table-column>
        <el-table-column label="生产状态" align="center" prop="productionStatus">
        <template #default="scope">
            <span :class="getDeliveryTimeColor(scope.row)">
              {{ (scope.row.productionStatus) }}
            </span>
        </template>
        </el-table-column>
        <el-table-column label="备注" align="center" prop="remark">
        <template #default="scope">
            <span :class="getDeliveryTimeColor(scope.row)">
              {{ (scope.row.remark) }}
            </span>
        </template>
        </el-table-column>

        <el-table-column label="加急状态" align="center" prop="flag" width="100">
          <template #default="scope">
            <span :class="getDeliveryTimeColor(scope.row)">
              {{ (scope.row.flag) }}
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
        <el-table-column label="发货数量" align="center" prop="shipmentsNumber">
          <template #default="scope">
            <span :class="getDeliveryTimeColor(scope.row)">
              {{ (scope.row.shipmentsNumber) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="发货时间" align="center" prop="shipmentsTime" width="100">
          <template #default="scope">
            <span :class="getDeliveryTimeColor(scope.row)">
              {{ parseTime(scope.row.shipmentsTime, '{y}-{m}-{d}') }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="开票数量" align="center" prop="payNumber">
          <template #default="scope">
            <span :class="getDeliveryTimeColor(scope.row)">
              {{ (scope.row.payNumber) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="开票金额" align="center" prop="payMoney">
          <template #default="scope">
            <span :class="getDeliveryTimeColor(scope.row)">
              {{ (scope.row.payMoney) }}
            </span>
          </template>
        </el-table-column>


        <el-table-column label="原料合格证" align="center" prop="rawMaterialsUrl" width="100">
          <template #default="scope" >
            <fileUpload2 v-model="scope.row.rawMaterialsFile"/>
          </template>
        </el-table-column>
        <el-table-column label="产品合格证" align="center" prop="finishedProductUrl" width="100">
          <template #default="scope" >
            <fileUpload2 v-model="scope.row.finishedProductFile"/>
          </template>
        </el-table-column>
      </el-table>

      <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum"
                  v-model:limit="queryParams.pageSize" @pagination="getList"/>
    </el-card>
    <!-- 添加或修改俊凯-订单对话框 -->
    <el-dialog :title="dialog.title" v-model="dialog.visible" width="500px" append-to-body>
      <el-form ref="orderFormRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="合同编号" prop="contractNumber">
          <el-input v-model="form.contractNumber" placeholder="请输入合同编号"/>
        </el-form-item>
        <el-form-item label="商品名称" prop="productName">
          <el-input v-model="form.productName" placeholder="请输入商品名称"/>
        </el-form-item>
        <el-form-item label="数量" prop="quantity">
          <el-input v-model="form.quantity" placeholder="请输入数量" type="number" />
        </el-form-item>
        <el-form-item label="单个重量" prop="weight">
          <el-input v-model="form.weight" placeholder="请输入单个重量" type="number" />
        </el-form-item>
        <el-form-item label="经办人" prop="handlerId">
          <el-badge :value="userSelectCount2" :max="10" class="item" v-model="form.handlerId">
            <el-button v-model="form.handlerId" type="primary" @click="openUserSelect2">选择经办人</el-button>
          </el-badge>
        </el-form-item>

        <el-form-item label="审核人" prop="reviewerId">
          <el-badge :value="userSelectCount3" :max="10" class="item" v-model="form.reviewerId">
            <el-button v-model="form.reviewerId" type="primary" @click="openUserSelect3">选择审核人</el-button>
          </el-badge>
        </el-form-item>
        <el-form-item label="材质" prop="rawMaterials">
          <el-input v-model="form.rawMaterials" placeholder="请输入材质"/>
        </el-form-item>
        <el-form-item label="图纸名称" prop="drawingName">
          <el-input v-model="form.drawingName" placeholder="请输入图纸名称"/>
        </el-form-item>
        <el-form-item label="图纸版本" prop="drawingVersion">
          <el-input v-model="form.drawingVersion" placeholder="请输入图纸版本"/>
        </el-form-item>
        <el-form-item label="物料号" prop="encode">
          <el-input v-model="form.encode" placeholder="请输入物料号"/>
        </el-form-item>
        <el-form-item label="交货时间" prop="deliveryTime">
          <el-date-picker clearable
                          v-model="form.deliveryTime"
                          type="datetime"
                          value-format="YYYY-MM-DD HH:mm:ss"
                          placeholder="请选择交货时间">
          </el-date-picker>
        </el-form-item>
        <el-form-item label="单价" prop="contractAmount">
          <el-input v-model="form.contractAmount" placeholder="请输入单价" type="number" />
        </el-form-item>
        <el-form-item label="附件" prop="attachment">
          <file-upload v-model="form.attachment"/>
        </el-form-item>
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
        <el-form-item label="生产线" prop="productionType"  v-if="form.orderType===1">
          <el-select v-model="form.productionType" placeholder="请选择生产线">
            <el-option
              v-for="dict in productList"
              :key="dict.productId"
              :label="dict.productName"
              :value="dict.productId"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" placeholder="请输入备注"/>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button :loading="buttonLoading" type="primary" @click="submitForm">确 定</el-button>
          <el-button @click="cancel">取 消</el-button>
        </div>
      </template>
    </el-dialog>


    <!-- 搜索经办人 -->
    <UserSelect ref="userSelectRef1" :multiple="true" :data="selectUserIds1"
                @confirm-call-back="userSelectCallBack1"></UserSelect>
    <!-- 增加经办人 -->
    <UserSelect ref="userSelectRef2" :multiple="true" :data="selectUserIds2"
                @confirm-call-back="userSelectCallBack2"></UserSelect>
    <UserSelect ref="userSelectRef3" :multiple="true" :data="selectUserIds3"
                @confirm-call-back="userSelectCallBack3"></UserSelect>


    <!--    审核订单-->
    <el-dialog :title="dialog2.title" v-model="dialog2.visible" width="500px" append-to-body>
      <el-form ref="orderFormRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="合同编号" prop="contractNumber" aria-readonly="true">
          <el-input v-model="form.contractNumber" placeholder="请输入合同编号" readonly/>
        </el-form-item>
        <el-form-item label="商品名称" prop="productName" aria-readonly="true">
          <el-input v-model="form.productName" placeholder="请输入商品名称" readonly/>
        </el-form-item>
        <el-form-item label="数量" prop="quantity" aria-readonly="true">
          <el-input v-model="form.quantity" placeholder="请输入数量" readonly/>
        </el-form-item>
        <el-form-item label="材质" prop="rawMaterials" aria-readonly="true">
          <el-input v-model="form.rawMaterials" placeholder="请输入材质" readonly/>
        </el-form-item>
        <el-form-item label="图纸名称" prop="drawingName" aria-readonly="true">
          <el-input v-model="form.drawingName" placeholder="请输入图纸名称" readonly/>
        </el-form-item>
        <el-form-item label="图纸版本" prop="drawingVersion" aria-readonly="true">
          <el-input v-model="form.drawingVersion" placeholder="请输入图纸版本" readonly/>
        </el-form-item>
        <el-form-item label="物料号" prop="encode" aria-readonly="true">
          <el-input v-model="form.encode" placeholder="请输入物料号" readonly/>
        </el-form-item>
        <el-form-item label="交货时间" prop="deliveryTime" aria-readonly="true" >
          <el-date-picker clearable
                          v-model="form.deliveryTime"
                          type="datetime"
                          value-format="YYYY-MM-DD HH:mm:ss"
                          placeholder="请选择交货时间">
          </el-date-picker>
        </el-form-item>
        <el-form-item label="单价" prop="contractAmount" aria-readonly="true">
          <el-input v-model="form.contractAmount" placeholder="请输入单价" readonly/>
        </el-form-item>
        <el-form-item label="附件" prop="attachment" aria-readonly="true">
          <fileUpload v-model="form.attachment" aria-readonly="true"/>
        </el-form-item>
        <el-form-item label="订单类型" prop="orderType" aria-readonly="true">
          <el-select v-model="form.orderType" placeholder="请选择订单类型" aria-readonly="true">
            <el-option
              v-for="dict in order_type"
              :key="dict.value"
              :label="dict.label"
              :value="parseInt(dict.value)"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="生产线" prop="productionType" aria-readonly="true" v-if="form.orderType===1" >
          <el-select v-model="form.productionType" placeholder="请选择生产线" aria-readonly="true">
            <el-option
              v-for="dict in productList"
              :key="dict.productId"
              :label="dict.productName"
              :value="dict.productId"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="审核意见" prop="reviewStatus">
          <el-select v-model="form.reviewStatus" placeholder="请选择">
            <el-option
              v-for="item in options"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>

        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" placeholder="请输入备注"/>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button :loading="buttonLoading" type="primary" @click="submitForm">确 定</el-button>
          <el-button @click="cancel">取 消</el-button>
        </div>
      </template>
    </el-dialog>



    <!-- 导入对话框 -->
    <el-dialog v-model="upload.open" :title="upload.title" width="400px" append-to-body>
      <el-upload
        ref="uploadRef"
        :limit="1"
        accept=".xlsx, .xls"
        :headers="upload.headers"
        :action="upload.url + '?updateSupport=' + upload.updateSupport"
        :disabled="upload.isUploading"
        :on-progress="handleFileUploadProgress"
        :on-success="handleFileSuccess"
        :auto-upload="false"
        drag>
        <el-icon class="el-icon--upload">
          <i-ep-upload-filled />
        </el-icon>
        <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
        <template #tip>
          <div class="text-center el-upload__tip">
            <span>仅允许导入xls、xlsx格式文件。</span>
            <el-link type="primary" :underline="false" style="font-size: 12px; vertical-align: baseline" @click="importTemplate">下载模板</el-link>
          </div>
        </template>
      </el-upload>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitFileForm">确 定</el-button>
          <el-button @click="upload.open = false">取 消</el-button>
        </div>
      </template>
    </el-dialog>

    <!--加急订单-->
    <el-dialog :title="dialog3.title" v-model="dialog3.visible" width="500px" append-to-body>
      <el-form ref="orderFormRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="加急时间" prop="flagTime">
          <el-date-picker clearable
                          v-model="form.flagTime"
                          type="datetime"
                          value-format="YYYY-MM-DD HH:mm:ss"
                          placeholder="请选择加急时间"
          >
          </el-date-picker>
        </el-form-item>
        <el-form-item label="加急状态" prop="flag">
          <el-select v-model="form.flag" placeholder="请选择">
            <el-option
              v-for="item in options2"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button :loading="buttonLoading" type="primary" @click="submitForm2">确 定</el-button>
          <el-button @click="cancel">取 消</el-button>
        </div>
      </template>
    </el-dialog>




  </div>
</template>

<script setup name="Order" lang="ts">
import {listOrder, getOrder, delOrder, addOrder, updateOrder} from '@/api/system/order';
import {OrderVO, OrderQuery, OrderForm} from '@/api/system/order/types';
import {listProduct} from '@/api/system/product';
import {ProductVO} from '@/api/system/product/types';
import {HistoryOrderInfoVO} from '@/api/system/historyOrderInfo/types';
import {useRouter} from 'vue-router';
import UserSelect from '@/components/UserSelect/index.vue';
import {UserVO} from '@/api/system/user/types';
import { defineComponent } from 'vue';
import PdfThumbnail from './PdfThumbnail.vue';
import fileUpload2 from '@/components/FileUpload/index2.vue';

//设置表格的最大高度
import { ref, onMounted } from 'vue';
const tableMaxHeight = ref('700px'); // 可以根据需要调整最大高度


const defineComponent2 = defineComponent({
  components: {
    PdfThumbnail
  },
  data() {
    return {
      tableData: [
        { attachmentUrl: '' },
        // 其他数据...
      ]
    };
  }
});


//经办人窗口
const userSelectRef1 = ref<InstanceType<typeof UserSelect>>();
const userSelectRef2 = ref<InstanceType<typeof UserSelect>>();
const userSelectRef3 = ref<InstanceType<typeof UserSelect>>();
//经办人id
const selectUserIds1 = ref<Array<number | string>>([]);
const selectUserIds2 = ref<Array<number | string>>([]);
const selectUserIds3 = ref<Array<number | string>>([]);
//经办人选择数量
const userSelectCount1 = ref(0);
const userSelectCount2 = ref(0);
const userSelectCount3 = ref(0);


const router = useRouter();
const type = ref(0);


const {proxy} = getCurrentInstance() as ComponentInternalInstance;
const {
  order_status,
  production_status,
  order_type
} = toRefs<any>(proxy?.useDict('order_status', 'production_status', 'order_type'));

const orderList = ref<OrderVO[]>([]);
const productList = ref<ProductVO[]>([]);
const buttonLoading = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref<Array<string | number>>([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);
const dateRangeDeliveryTime = ref<[DateModelType, DateModelType]>(['', '']);

const queryFormRef = ref<OrderQuery>();
const orderFormRef = ref<OrderForm>();

const dialog = reactive<DialogOption>({
  visible: false,
  title: ''
});

const dialog2 = reactive<DialogOption>({
  visible: false,
  title: ''
});
const dialog3 = reactive<DialogOption>({
  visible: false,
  title: ''
});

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
  form: {...initFormData},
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
      deliveryTime: undefined,
    }
  },
  rules: {
    contractNumber: [
      {required: true, message: "合同编号不能为空", trigger: "blur"}
    ],
    productName: [
      {required: true, message: "商品名称不能为空", trigger: "blur"}
    ],
    quantity: [
      {required: true, message: "数量不能为空", trigger: "blur"}
    ],
    contractAmount: [
      {required: true, message: "单价不能为空", trigger: "blur"}
    ],
    orderType: [
      {required: true, message: "订单类型不能为空", trigger: "blur"}
    ],
  }
});

const initFormData2: MaterialDataForm = {
  materialCode: undefined,
  materialLabel: '',
  materialValue: '',
  cssClass: '',
  listClass: 'primary',
  materialSort: 0,
  remark: ''
};


const data2 = reactive<PageData<MaterialDataForm, MaterialDataQuery>>({
  form2: { ...initFormData2 },
  queryParams2: {
    pageNum: 1,
    pageSize: 10,
    materialName: '',
    materialType: '',
    materialLabel: ''
  },
  rules2: {
  }
});

const {queryParams, form, rules } = toRefs(data);
const {queryParams2, form2, rules2} = toRefs(data2);
/**
 * 获取所有产品列表
 */
const getProductList = async () => {
  const res = await listProduct();
  productList.value = res.rows;
}

/** 查询俊凯-订单列表 */
const getList = async () => {
  loading.value = true;
  queryParams.value.params = {};
  proxy?.addDateRange(queryParams.value, dateRangeDeliveryTime.value, 'DeliveryTime');
  const res = await listOrder(queryParams.value);
  orderList.value = res.rows;
  total.value = res.total;
  loading.value = false;

  // 计算总页数
  // const totalPages = Math.ceil(total.value / queryParams.value.pageSize);
  // queryParams.value.pageNum = totalPages; // 设置为最后一页
}

// /** 查询俊凯-订单详细 */
// const getOrderInfo = async (row: OrderVO) => {
//   const res = await getOrder(row.orderId);
//   Object.assign(form.value, res.data);
//   dialog2.visible = true;
//   dialog2.title = "订单详情";
// }

/** 取消按钮 */
const cancel = () => {
  reset();
  dialog.visible = false;
  dialog2.visible = false;
  dialog3.visible = false;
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
  userSelectCount1.value = 0;
  selectUserIds1.value = []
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
  dialog.title = "添加订单";
}

/** 修改按钮操作 */
const handleUpdate = async (row?: OrderVO) => {
  reset();
  const _orderId = row?.orderId || ids.value[0]
  const res = await getOrder(_orderId);
  if(res.data.handlerId){
    userSelectCount2.value = res.data.handlerId.split(',').length;
  }
  if(res.data.reviewerId){
    userSelectCount3.value = res.data.reviewerId.split(',').length;
  }
  if(res.data.handlerId){
    selectUserIds2.value = res.data.handlerId.split(',');
  }
  if(res.data.reviewerId){
    selectUserIds3.value = res.data.reviewerId.split(',');
  }
  Object.assign(form.value, res.data);
  dialog.visible = true;
  dialog.title = "修改订单";
}

/** 审核按钮操作 */
const handleAudit = async (row?: OrderVO) => {
  if(row.reviewStatus === "审核通过"||row.reviewStatus === "通过"){
    proxy?.$modal.msgError("已经审核通过，无法重复审核！！！");
    dialog2.visible = false;
  }else {
    reset();
    const _orderId = row?.orderId || ids.value[0]
    const res = await getOrder(_orderId);
    Object.assign(form.value, res.data);
    dialog2.visible = true;
    dialog2.title = "审核订单";
  }
}

/** 加急按钮操作 */
const handleAudit2 = async (row?: OrderVO) => {
  reset();
  const _orderId = row?.orderId || ids.value[0]
  const res = await getOrder(_orderId);
  Object.assign(form.value, res.data);
  dialog3.visible = true;
  dialog3.title = "订单加急";
}

/**
 * 查看详情按钮操作
 */
const handleView = async (row?: HistoryOrderInfoVO) => {
  reset();
  const _orderId = row?.orderId || ids.value[0]
  await router.push({
    path: '/order/historyOrderInfo',
    query: {orderId: _orderId}
  });
}

/** 提交按钮 */
const submitForm = () => {
  orderFormRef.value?.validate(async (valid: boolean) => {
    if (valid) {
      if(form.value.orderType == 1){
        // 校验是否有物料号
        if(!form.value.encode){
          proxy?.$modal.msgError("订单没有设置物料号，请先设置物料号，再操作！！");
          return;
        }
        buttonLoading.value = true;
        if (!form.value.reviewStatus) {
          form.value.reviewStatus = "待审核";
        }

        if(form.value.reviewStatus === "审核通过" || form.value.reviewStatus === "通过"){
          form.value.orderStatus = 2;
          // 如果是审核通过再校验//校验物料号是否有工价
          queryParams2.value.materialType = form.value.encode;
          const res = await listData(queryParams2.value);
          if(res.total === 0||res.total<0){
            proxy?.$modal.msgError("物料号没有工价，请先设置工价，再操作！！");
            buttonLoading.value = false; // 确保加载状态被重置
            return; // 这里添加return以阻止后续代码执行
          }
        }
        if(form.value.reviewStatus === "审核不通过" || form.value.reviewStatus === "不通过"){
          form.value.orderStatus = 9;
        }

        if (form.value.orderId) {
          await updateOrder(form.value).finally(() => buttonLoading.value = false);
        } else {
          await addOrder(form.value).finally(() => buttonLoading.value = false);
        }
        proxy?.$modal.msgSuccess("操作成功");
        dialog.visible = false;
        dialog2.visible = false;
        dialog3.visible = false;
        userSelectCount2.value = 0;
        userSelectCount3.value = 0;
        await getList();
      } else {
        buttonLoading.value = true;
        if (!form.value.reviewStatus) {
          form.value.reviewStatus = "待审核";
        }
        if(form.value.reviewStatus === "审核通过" || form.value.reviewStatus === "通过"){
          form.value.orderStatus = 2;
        }
        if(form.value.reviewStatus === "审核不通过" || form.value.reviewStatus === "不通过"){
          form.value.orderStatus = 9;
        }
        if (form.value.orderId) {
          await updateOrder(form.value).finally(() => buttonLoading.value = false);
        } else {
          await addOrder(form.value).finally(() => buttonLoading.value = false);
        }
        proxy?.$modal.msgSuccess("操作成功");
        dialog.visible = false;
        dialog2.visible = false;
        dialog3.visible = false;
        userSelectCount2.value = 0;
        userSelectCount3.value = 0;
        await getList();
      }
      getList();
    }
    getList();
  });
  getList();
}

/** 提交按钮 */
const submitForm2 = () => {
  orderFormRef.value?.validate(async (valid: boolean) => {
    if (valid) {
      buttonLoading.value = true;
      await updateOrder(form.value).finally(() => buttonLoading.value = false);
      proxy?.$modal.msgSuccess("操作成功");
      dialog.visible = false;
      dialog2.visible = false;
      dialog3.visible = false;
      userSelectCount2.value = 0;
      userSelectCount3.value = 0;
      await getList();
    }
    getList();
  });
  getList();
}


// /** 提交按钮 */
// const submitForm2 = () => {
//   orderFormRef.value?.validate(async (valid: boolean) => {
//     if (valid) {
//       buttonLoading.value = true;
//       form.value.orderStatus = 8;
//       console.log(form.value);
//       await updateOrder(form.value).finally(() => buttonLoading.value = false);
//       proxy?.$modal.msgSuccess("操作成功");
//       dialog.visible = false;
//       await getList();
//     }
//   });
// }

/** 删除按钮操作 */
const handleDelete = async (row?: OrderVO) => {
  const _orderIds = row?.orderId || ids.value;
  const _contractNumber = row?.contractNumber || ids.value;
  await proxy?.$modal.confirm('是否确认删除-合同编号为"' + _contractNumber + '"的数据项？').finally(() => loading.value = false);
  await delOrder(_orderIds);
  proxy?.$modal.msgSuccess("删除成功");
  await getList();
}

/** 导出按钮操作 */
const handleExport = () => {
  proxy?.download('system/order/export', {
    ...queryParams.value
  }, `导出订单_${new Date().getTime()}.xlsx`)
}
onMounted(() => {
  getList();
  getProductList();
});


//打开经办人选择
const openUserSelect1 = () => {
  userSelectRef1.value.open();
};
const openUserSelect2 = () => {
  userSelectRef2.value.open();
};
const openUserSelect3 = () => {
  userSelectRef3.value.open();
};

//确认选择申请人
const userSelectCallBack1 = (data: UserVO[]) => {
  userSelectCount1.value = 0;
  if (data && data.length > 0) {
    userSelectCount1.value = data.length;
    selectUserIds1.value = data.map((item) => item.userId).join(',');
    queryParams.value.handlerId = selectUserIds1.value;
  }
};
const userSelectCallBack2 = (data: UserVO[]) => {
  userSelectCount2.value = 0;
  if (data && data.length > 0) {
    userSelectCount2.value = data.length;
    selectUserIds2.value = data.map((item) => item.userId).join(',');
    form.value.handlerId = selectUserIds2.value ;
  }
};
const userSelectCallBack3 = (data: UserVO[]) => {
  userSelectCount3.value = 0;
  if (data && data.length > 0) {
    userSelectCount3.value = data.length;
    selectUserIds3.value = data.map((item) => item.userId).join(',');
    form.value.reviewerId = selectUserIds3.value;
  }
};


// 定义审核选项列表
const options = [
  {value: '审核通过', label: '通过'},
  {value: '审核不通过', label: '不通过'},
];

// 定义加急选项列表
const options2 = [
  {value: '加急', label: '加急'},
  {value: '非常加急', label: '非常加急'},
];

const userStore = useUserStore();
const userId = ref(userStore.userId);
// 判断是否显示按钮的逻辑
const shouldShowButton = (row?: OrderVO) => {
  // 仅当订单状态为 "待审核"或以拒绝
  return row.orderStatus === 1||row.orderStatus === 9;
};
const shouldShowButton2 = (row?: OrderVO) => {
  if (!row) return false;

  // 确保 reviewerId 和 userId 都是字符串
  const reviewerId = row.reviewerId.toString();
  const userIdStr = userId.value.toString();

  // 仅当订单状态为 "待审核"
  return (
    (row.orderStatus === 1 || row.orderStatus === 9) &&
    reviewerId.includes(userIdStr) &&
    (row.reviewStatus === '待审核' || row.reviewStatus.includes('不通过')) &&
    !['审核通过'].includes(row.reviewStatus)
  );
};
const shouldShowButton3 = (row?: OrderVO) => {
  // 仅当订单，未加急过
  return (row.flag === "" || row.flag === null || row.flagTime === "" || row.flagTime === null) && row.orderStatus !=11  && row.orderStatus !=8 && row.orderStatus != 7;
};

const shouldShowButton4 = (row?: OrderVO) => {
  // 仅当订单状态为 "自制"
  return row.orderType === 1;
};

import { globalHeaders } from '@/utils/request';
import useUserStore from '@/store/modules/user';
import { listData } from '@/api/system/material/data';
import { MaterialDataForm, MaterialDataQuery } from '@/api/system/material/data/types';

/*** 导入参数 */
const upload = reactive<ImportOption>({
  // 是否显示弹出层（导入）
  open: false,
  // 弹出层标题（导入）
  title: '',
  // 是否禁用上传
  isUploading: false,
  // 是否更新已经存在的数据
  updateSupport: 0,
  // 设置上传的请求头部
  headers: globalHeaders(),
  // 上传的地址
  url: import.meta.env.VITE_APP_BASE_API + '/system/order/importData'
});

const uploadRef = ref<ElUploadInstance>();
/** 导入按钮操作 */
const handleImport = () => {
  upload.title = '订单导入';
  upload.open = true;
};


/** 下载模板操作 */
const importTemplate = () => {
  proxy?.download('system/order/importTemplate', {}, `订单模板_${new Date().getTime()}.xlsx`);
};



/**文件上传中处理 */
const handleFileUploadProgress = () => {
  upload.isUploading = true;
};
/** 文件上传成功处理 */
const handleFileSuccess = (response: any, file: UploadFile) => {
  upload.open = false;
  upload.isUploading = false;
  uploadRef.value?.handleRemove(file);
  ElMessageBox.alert("<div style='overflow: auto;overflow-x: hidden;max-height: 70vh;padding: 10px 20px 0;'>" + response.msg + '</div>', '导入结果', {
    dangerouslyUseHTMLString: true
  });
  getList();
};

setInterval(function(){
  getList();
  getProductList();
}, 5000); // 每5秒刷新一次

/** 提交上传文件 */
function submitFileForm() {
  uploadRef.value?.submit();
}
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

</script>
<style scoped>
.red {
  color: red;
}
.yellow {
  color: yellow;
}
.orange {
  color: orange;
}
.sticky-header {
  position: sticky;
  top: 0;
  z-index: 1;
  background-color: #fff; /* 可以根据需要调整背景颜色 */
}
</style>



