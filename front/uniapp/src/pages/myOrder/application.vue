<template>
  <div class="p-2">
    <view class="pwd-retrieve-container">
      <uni-forms ref="form" :model="application" label-width="80px" class="form-container" :rules="rules">
        <uni-forms-item name="applicantId" v-show="false">
          <uni-easyinput type="text" v-model="application.applicantId"/>
        </uni-forms-item>
        <uni-forms-item name="applicantNum" label="申请数量" required>
          <uni-easyinput type="digit" v-model="application.applicantNum" placeholder="请输入申请数量"/>
        </uni-forms-item>
<!--        <uni-forms-item name="applicantWeight" label="单件重量" required>-->
<!--          <view class="input-with-suffix">-->
<!--            <uni-easyinput type="digit" v-model="application.applicantWeight" disabled/>-->
<!--            <text class="suffix">&nbsp;&nbsp;千克</text>-->
<!--          </view>-->
<!--        </uni-forms-item>-->
<!--        <uni-forms-item name="totalWeight" label="总重量：" required>-->
<!--          <view class="input-with-suffix">-->
<!--            <uni-easyinput type="digit" v-model="totalWeight" disabled/>-->
<!--            <text class="suffix">&nbsp;&nbsp;千克</text>-->
<!--          </view>-->
<!--        </uni-forms-item>-->
        <uni-forms-item name="price" label="单件计费" required>
          <view class="input-with-suffix">
            <uni-easyinput type="digit" v-model="application.price" disabled/>
            <text class="suffix">&nbsp;&nbsp;元</text>
          </view>
        </uni-forms-item>
<!--        <uni-forms-item name="prices" label="总金额：" required>-->
<!--          <view class="input-with-suffix">-->
<!--            <uni-easyinput type="digit" v-model="prices" disabled/>-->
<!--            <text class="suffix">&nbsp;&nbsp;元</text>-->
<!--          </view>-->
<!--        </uni-forms-item>-->
        <uni-forms-item name="historySchemeId" v-show="false">
          <uni-easyinput type="text" v-model="application.historySchemeId"/>
        </uni-forms-item>
        <uni-forms-item name="schemeName" label="当前流程" required>
          <uni-easyinput type="text" v-model="application.schemeName" placeholder="请确认当前流程"/>
        </uni-forms-item>
        <uni-forms-item name="applicantOssId" label="上传凭证" required>
          <view class="upload-container">
            <view v-for="(file, index) in fileList" :key="index" class="image-box">
              <image :src="file.url" class="preview-image" @click="previewImage(file.url)"/>
              <view class="delete-button" @click="removeImage(index)">
                <uni-icons type="closeempty" size="15" color="#fff"></uni-icons>
              </view>
            </view>
            <view v-if="fileList.length < 1" class="upload-box" @click="chooseImage">
              <uni-icons type="image" size="40" color="#ccc"></uni-icons>
              <text>点击上传图片</text>
            </view>
          </view>
        </uni-forms-item>
      </uni-forms>
      <view>
        <jushi-signature base64 @change="signatureChange"
                         v-if="!signatureStatus"></jushi-signature>
        <view class="" style="margin-top: 20rpx;" v-if="signatureStatus">
          <text class="text">使用的签名</text>
          <view class="preview">
            <image :src="this.application.applicantSignature" mode="" style="width: 100%;" required></image>
          </view>
          <view class="btn-view">
            <view class="clear" @click="clear()" v-if="clearIf">重签</view>
          </view>
        </view>
      </view>
      <br/>
      <view class="button-container">
        <button type="primary" v-if="submitButton" @click="submit('submit')">提交</button>
        <button type="primary" v-if="approvalButton" @click="approvalVerifyOpen()">审批</button>
        <button type="default" @click="goBack()" style="float: right">返回</button>
      </view>
    </view>
  </div>
</template>


<script>
import {
  addAgentInfo, updateAgentInfo, getAgentInfo
} from "@/api/system/agentInfo/index";
import {
  startWorkFlow,
  completeTask
} from "@/api/workflow/task/index";
import {
  getToken
} from '@/utils/auth'
import config from '@/config'
import {nextTick} from 'vue';
import {getUserProfile, updateUserProfile} from "@/api/system/user";

const baseUrl = config.baseUrl
const clientID = config.clientID

export default {
  computed: {
    signatureStatus() {
      return !!this.application.applicantSignature
    },
    clearIf() {
      return this.type === 'add' || this.type === 'update';
    },
    index() {
      return index
    },
    modal() {
      return modal
    },
    // 计算总重量
    totalWeight() {
      // 确保输入值为数字，避免非数字输入导致计算错误
      const num = parseFloat(this.application.applicantNum) || 0;
      const weight = parseFloat(this.application.applicantWeight) || 0;
      return num * weight;
    },
    //计算金额
    // prices() {
    //   // 确保输入值为数字，避免非数字输入导致计算错误
    //   const num = parseFloat(this.application.applicantNum) || 0;
    //   const price = parseFloat(this.application.price) || 0;
    //   return num * price;
    // },
    submitButton() {
      if (this.type === 'add' ||
          (this.type === 'update' && this.auditStatus && (this.auditStatus === 'draft' || this.auditStatus === 'cancel' || this.auditStatus === 'back'))) {
        return true; // 初始化提交按钮显示状态
      } else {
        return false;
      }
    },
    approvalButton() {
      if (this.type === 'approval' && this.auditStatus && this.auditStatus === 'waiting') {
        return true; // 初始化审批按钮显示状态
      } else {
        return false
      }
    }
  },
  data() {
    return {
      application: {
        applicantId: null,
        applicantNum: null,
        historySchemeId: null, // 用于存储historySchemeId
        applicantWeight: 0, // 用于存储weight
        price: 0,
        prices: 0,
        encode: null,
        schemeName: null,
        applicantOssId: null,
        applicantOssUrl: null,
        applicantTotalWeight: null,
        auditStatus: null,
        applicantSignature: null,
      }, // 用于存储申请信息
      submitFormData: {
        businessId: '',
        flowCode: '',
        variables: {},
      },
      formCS: {
        taskId: null,
        message: null,
        variables: {},
        messageType: ['1'],
        flowCopyList: [],
      },
      loadMore: 'more',
      flowCode: '',
      type: '',
      auditStatus: '',
      loading: false,
      buttonLoading: false, // 按钮加载状态
      //图片上传
      fileList: [],
      imageUrls: [],
      imageUrlsId: [],
      user: {
        id: "",
        signature: "",
      },
      rules: {
        applicantNum: {
          rules: [{
            required: true,
            errorMessage: '申请数量不能为空',
          }]
        },
        // applicantWeight: {
        //   rules: [{
        //     required: true,
        //     errorMessage: '单件重量不能为空'
        //   }]
        // },
        schemeName: {
          rules: [{
            required: true,
            errorMessage: '当前流程不能为空'
          }]
        },
        applicantOssId: {
          rules: [{
            required: true,
            errorMessage: '凭证不能为空'
          }]
        },
        applicantSignature: {
          rules: [{
            required: true,
            errorMessage: '签名不能为空'
          }]
        }
      }
    };
  },
  onLoad: function () {
    const eventChannel = this.getOpenerEventChannel();
    console.log(eventChannel, "eventChannel")
    eventChannel.on('orderIdData', (data) => {
      this.formCS.taskId = data.taskId;
      this.application.applicantId = data.businessId;
      this.application.historySchemeId = data.historySchemeId;
      this.application.schemeName = data.schemeName;
      this.application.applicantWeight = data.weight;
      this.application.encode = data.encode;
      this.application.price = data.price;
      this.application.prices = data.prices;
      this.type = data.type;
      console.log("这次收到的类型是：", this.type)
    });
    // 如果页面刷新，从localStorage中读取参数
    if (!this.historySchemeId) {
      const storedData = uni.getStorageSync('applicationData');
      if (storedData) {
        const {
          businessId,
          historySchemeId,
          schemeName,
          type,
          weight,
          price,
          prices,
          encode,
          taskId
        } = JSON.parse(storedData);
        this.formCS.taskId = taskId;
        this.application.applicantId = businessId;
        this.application.historySchemeId = historySchemeId;
        this.application.schemeName = schemeName;
        this.application.applicantWeight = weight;
        this.application.price = price;
        this.application.prices = prices;
        this.application.encode = encode;
        this.type = type;
      }
    }

    //等待getInfo执行完成之后在执行
    if (this.type === 'update' || this.type === 'view' || this.type === 'approval') {
      this.getInfo();
    }
    if (this.type === 'add') {
      this.getUser();
    }
  },
  methods: {

    clear() { //重签
      this.application.applicantSignature = ''
    },
    //先查询用户信息
    getUser() {
      getUserProfile().then(response => {
        this.user = response.data.user
        if (response.data.user.signature != null) {
          this.application.applicantSignature = response.data.user.signature
        }
      })
    },
    signatureChange(e) {
      this.user.signature = e;
      //将签名同步至系统
      this.$refs.form.validate().then(res => {
        updateUserProfile(this.user).then(response => {
          uni.showToast({
            title: '修改成功',
            mask: false,
            duration: 1000
          });
          this.getUser()
        })
      });
    },
    /**
     * 审批操作
     */
    approvalVerifyOpen() {
      // 打开审批弹窗
      uni.navigateTo({
        url: '/pages/myOrder/verify?taskId=' + this.formCS.taskId
      });
    },
    /** 获取详情 */
    async getInfo() {
      this.buttonLoading = true;
      nextTick(async () => {
        const res = await getAgentInfo(this.application.applicantId);
        this.application.historySchemeId = res.data.historySchemeId;
        this.application.schemeName = res.data.historySchemeName;
        this.application.applicantWeight = res.data.applicantWeight;
        this.application.price = res.data.price;
        this.application.prices = res.data.prices;
        this.application.encode = res.data.encode;
        this.application.applicantNum = res.data.applicantNum;
        this.application.applicantOssId = res.data.applicantOssId;
        this.application.applicantOssUrl = res.data.applicantOssUrl;
        this.application.applicantTotalWeight = res.data.applicantTotalWeight;
        this.auditStatus = res.data.auditStatus;
        this.application.applicantSignature = res.data.applicantSignature;
        this.fileList.push({
          url: this.application.applicantOssUrl, // 假设返回的 URL 是 response.data.url
        });
      });
    },
    // 选择图片
    chooseImage() {
      uni.chooseImage({
        count: 1 - this.fileList.length, // 允许选择的图片数量，最多9张
        sizeType: ['original'], // 只允许选择原图
        sourceType: ['album', 'camera'], // 可以指定来源是相册还是相机
        success: async (res) => {
          console.log('选择图片成功:', res);
          const newFiles = res.tempFilePaths.map((tempFilePath, index) => ({
            url: tempFilePath,
            name: res.tempFiles[index].name,
          }));
          // 校验图片类型
          const allowedTypes = ['jpg', 'png'];
          const validFiles = newFiles.filter(file => {
            const fileExtension = file.name.split('.').pop().toLowerCase();
            return allowedTypes.includes(fileExtension);
          });
          if (validFiles.length === 0) {
            uni.showToast({
              title: '请选择有效的图片格式（.jpg 或 .png）',
              icon: 'none',
            });
            return;
          }
          // 上传图片到 MinIO 服务器
          for (const file of validFiles) {
            try {
              //图片上传
              const response = await this.uploadFilePromise(file.url);
              if (response.code === 200) {
                console.log('上传成功:', response.data);
                // 将上传成功的图片添加到文件列表
                this.fileList.push({
                  url: response.data.url, // 假设返回的 URL 是 response.data.url
                  name: file.name,
                });
              } else {
                uni.showToast({
                  title: '上传失败',
                  icon: 'none',
                });
                console.error('上传失败:', response.data);
              }
            } catch (error) {
              uni.showToast({
                title: '上传失败',
                icon: 'none',
              });
              console.error('上传失败:', error);
            }
          }
        },
        fail: (err) => {
          console.error('选择图片失败:', err);
          uni.showToast({
            title: '选择图片失败',
            icon: 'none',
          });
        },
      });
    },

    //图片上传
    uploadFilePromise(url) {
      return new Promise((resolve, reject) => {
        let a = uni.uploadFile({
          url: baseUrl + "/resource/oss/upload",
          filePath: url,
          name: 'file',
          header: {
            Authorization: "Bearer " + getToken(),
            clientid: clientID,
          },
          success: (res) => {
            let result = JSON.parse(res.data)
            this.imageUrls.push(result.data.url);
            this.imageUrlsId.push(result.data.ossId)
            // 拼接成逗号分隔的字符串
            this.application.applicantOssId = this.imageUrlsId.join(',');
            this.application.applicantOssUrl = this.imageUrls.join(',');
            setTimeout(() => {
              resolve(result)
            }, 1000)
          }
        });
      })
    },
    // 预览图片
    previewImage(url) {
      uni.previewImage({
        current: url, // 当前要显示的图片url
        urls: this.fileList.value.map(file => file.url), // 需要预览的图片url列表数组
      });
    },

    // 删除图片
    removeImage(index) {
      this.fileList.value.splice(index, 1); // 从文件列表中移除对应的文件
    },

    async submit(type) {
      this.loading = true;
      try {
        // 验证表单
        const valid = await this.$refs.form.validate();
        // const signature = await this.$refs.signature.validate();
        console.log("表单验证：", valid)
        if (valid.applicantNum <= 0) {
          uni.showToast({
            title: '申请数量必须大于0',
            icon: 'none'
          });
          return;
        }
        if (!valid) {
          await uni.showToast({
            title: '表单验证失败',
            icon: 'none'
          });
          return;
        }
        if (!this.application.applicantSignature){
          await uni.showToast({
            title: '请签名',
            icon: 'none'
          });
          return;
        }
        // 准备提交的数据
        const submitData = {
          ...this.application
        };
        if (type === 'draft') {
          submitData.auditStatus = 'draft';
        } else {
          submitData.auditStatus = 'submit';
        }
        // 调用接口
        let response;

        if (this.application.applicantId) {
          response = await updateAgentInfo(submitData);
        } else {
          response = await addAgentInfo(submitData);
        }

        const returnData = response.data
        this.auditStatus = returnData.auditStatus;
        this.applicantId = returnData.applicantId;
        // 如果提交成功，可以跳转到其他页面或刷新当前页面
        if (type === 'submit') {
          // uni.navigateBack();
          if ((returnData.auditStatus === 'draft' && (this.flowCode === '' || this.flowCode ===
              null)) || this.type === 'add') {
            this.submitFormData.flowCode = 'product';
            submitFlow(returnData, this.submitFormData, this.submitFormData.flowCode);
            return;
          }
          if (this.flowCode === '' || this.flowCode === null) {
            this.submitFormData.flowCode = 'xx';
          }
          await handleStartWorkFlow(response.data, this.submitFormData, this.submitFormData
              .flowCode);
        } else {
          uni.showToast({
            title: '保存草稿成功',
            icon: 'success'
          });
          uni.navigateBack();
        }
      } catch (error) {
        console.error(error);
        uni.showToast({
          title: "提交失败",
          icon: 'none'
        });
      } finally {
        this.loading = false;
        this.buttonLoading = false;
      }
    },

    goBack() {
      uni.navigateBack();
    },
  }
}
const submitFlow = (returnData, submitFormData, flowCode) => {
  handleStartWorkFlow(returnData, submitFormData, flowCode);
};
const handleStartWorkFlow = async (data, submitFormData, flowCode) => {
  try {
    submitFormData.flowCode = flowCode;
    submitFormData.businessId = data.applicantId;
    const taskVariables = {
      historySchemeId: data.historySchemeId,
    };
    submitFormData.variables = taskVariables;
    const response = await startWorkFlow(submitFormData);
    const returnData = response.data; // 获取返回的数据
    await handleCompleteTask(returnData, taskVariables);
  } catch (error) {
    console.error(error);
  }
};

const handleCompleteTask = async (returnData, taskVariables) => {
  try {
    const formCS = {
      taskId: returnData.taskId,
      variables: taskVariables,
      messageType: ['1'],
      flowCopyList: []
    };
    await completeTask(formCS);
    await uni.showToast({
      title: '操作成功',
      icon: 'success'
    });
    await uni.navigateBack();
  } catch (error) {
    console.error(error);
    uni.showToast({
      title: '操作失败',
      icon: 'none'
    });
  }
};
</script>

<style scoped>
.upload-container {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.image-box {
  position: relative;
  width: 100px;
  height: 100px;
  border: 2px dashed #ccc;
  border-radius: 8px;
  overflow: hidden;
}

.preview-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.delete-button {
  position: absolute;
  top: 0px;
  right: 0px;
  background-color: #ff5551;
  color: #fff;
  border-radius: 50%;
  display: flex;
  justify-content: center;
  align-items: center;
  width: 15px;
  height: 15px;
  cursor: pointer;
}

.upload-box {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  width: 100px;
  height: 100px;
  border: 2px dashed #ccc;
  border-radius: 8px;
  cursor: pointer;
  color: #ccc;
}

.pwd-retrieve-container {
  padding: 20px;
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
}

.form-container {
  margin-bottom: 20px;
}

.button-container {
  display: flex;
  justify-content: flex-end;
  align-items: center;
}

button {
  margin: 0 10px;
  padding: 0 20px;
  font-size: 15px;
  border-radius: 4px;
}

button[type="primary"] {
  background-color: #1890ff;
  color: #fff;
}

button[type="default"] {
  background-color: #fff;
  color: #333;
  border: 1px solid #dcdfe6;
}

.upload-container {
  display: flex;
  align-items: center;
}

.upload-button {
  display: flex;
  align-items: center;
}

.upload-button button {
  margin-left: 0px;
  /* 调整按钮与标签的间距 */
}

.input-with-suffix {
  display: flex;
  align-items: center;
  justify-content: flex-start;
}

.suffix {
  margin-left: 4px;
  color: #666;
  font-size: 14px;
}

.clear {
  height: 70rpx;
  width: 200rpx;
  text-align: center;
  font-weight: bold;
  color: white;
  border-radius: 5rpx;
  align-items: center;
  justify-content: center;
  flex-direction: row;
  display: flex;
}

.clear {
  background: orange;
}

.preview {
  margin: 10rpx;
  border: 1rpx solid #aaaaaa;
  border-radius: 10rpx;
}

.text {
  margin: 20rpx;
  color: #aaaaaa;
}
</style>
