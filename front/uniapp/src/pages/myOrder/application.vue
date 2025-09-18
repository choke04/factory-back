<template>
  <div class="p-2">
    <view class="pwd-retrieve-container">
      <uni-forms ref="form" :model="application" label-width="80px" class="form-container" :rules="rules">
        <uni-forms-item name="applicantId" v-show="false">
          <uni-easyinput type="text" v-model="application.applicantId"/>
        </uni-forms-item>
        <uni-forms-item name="applicantNum" label="申请数量" required>
          <uni-easyinput type="digit" v-model="application.applicantNum" :disabled="mode!=='approval'"
                         placeholder="请输入申请数量"/>
        </uni-forms-item>
        <uni-forms-item name="price" label="单件计费" required>
          <view class="input-with-suffix" :disabled="mode!=='approval'">
            <uni-easyinput type="digit" v-model="application.price" disabled/>
            <text class="suffix">&nbsp;&nbsp;元</text>
          </view>
        </uni-forms-item>
        <uni-forms-item name="prices" label="总金额：" required>
          <view class="input-with-suffix">
            <uni-easyinput type="digit" v-model="prices" disabled/>
            <text class="suffix">&nbsp;&nbsp;元</text>
          </view>
        </uni-forms-item>
        <uni-forms-item name="historySchemeId" v-show="false">
          <uni-easyinput type="text" v-model="application.historySchemeId"/>
        </uni-forms-item>
        <uni-forms-item name="schemeName" label="当前流程" required>
          <uni-easyinput type="text" v-model="application.schemeName" :disabled="mode!=='approval'"
                         placeholder="请确认当前流程" disabled/>
        </uni-forms-item>
        <!-- 上传凭证 -->
        <view class="upload-container">
          <!-- 1. 可上传模式 -->
          <template v-if="mode==='approval'">
            <uni-forms-item name="applicantOssId" label="上传凭证" required>
              <view v-for="(file, index) in fileList" :key="index" class="image-box">
                <image :src="file.url" class="preview-image" @click="previewImage(file.url)"/>
                <view class="delete-button" @click="removeImage(index)">
                  <uni-icons type="closeempty" size="15" color="#fff"/>
                </view>
              </view>
              <view v-if="fileList.length < 1" class="upload-box" @click="chooseImage">
                <uni-icons type="image" size="40" color="#ccc"/>
                <text>点击上传图片</text>
              </view>
            </uni-forms-item>
          </template>

          <!-- 2. 查看详情模式：只展示图片，不能上传/删除 -->
          <template v-else>
            <uni-forms-item label="上传凭证">
              <view v-if="fileList.length">
                <view v-for="(file, index) in fileList" :key="index" class="image-box">
                  <image :src="file.url" class="preview-image" @click="previewImage(file.url)"/>
                </view>
              </view>
              <view v-else class="text-muted">暂无凭证图片</view>
            </uni-forms-item>
          </template>
        </view>
        <!-- 独立 PDF 上传模块：仅当流程名称包含‘下料’时出现 -->
        <view v-if="application.schemeName && application.schemeName.includes('检验')">
          <uni-forms-item label="上传检验报告 (PDF)" required>
            <!-- 已选 PDF 列表 -->
            <view v-for="(file,index) in pdfList" :key="'pdf'+index" class="file-box">
              <image src="/static/pdf.png" class="file-icon" @click="openPdf(file.url)"/>
              <text class="file-name">{{file.name}}</text>
              <uni-icons type="closeempty" size="16" color="#fa3534" @click="removePdf"/>
            </view>

            <view v-if="pdfList.length===0" class="btn-box">
              <button type="primary" plain @click="choosePdf">
                <uni-icons type="paperclip" size="20" color="#1890ff"/>
                点击上传
              </button>
            </view>
          </uni-forms-item>
        </view>
        <view>
          <view class="" style="margin-top: 20rpx;" v-if="mode==='approval' && !signatureStatus">
            <jushi-signature base64 @change="signatureChange" v-if="!this.user.signature"></jushi-signature>
            <view class="" style="margin-top: 20rpx;" v-else>
              <text class="text">使用的签名</text>
              <view class="preview">
                <image :src="this.user.signature" mode="" style="width: 100%;"></image>
              </view>
              <view class="btn-view">
                <view class="clear" @click="clear()" v-if="mode==='approval'">重签</view>
              </view>
            </view>
          </view>
          <view class="" style="margin-top: 20rpx;" v-if="signatureStatus">
            <text class="text">申请人签名</text>
            <view class="preview">
              <image :src="this.application.applicantSignature" mode="" style="width: 100%;" required></image>
            </view>
          </view>
        </view>
        <view class="upload-container">
          <template v-if="mode==='view'||mode==='auditLook'">
            <uni-forms-item label="审核凭证">
              <view v-if="auditOssList.length">
                <view v-for="(file, index) in auditOssList" :key="index" class="image-box">
                  <image :src="file.url" class="preview-image" @click="previewImage(file.url)"/>
                </view>
              </view>
              <view v-else class="text-muted">暂无凭证图片</view>
            </uni-forms-item>
          </template>
        </view>
        <view class="section" v-if="mode==='auditLook'">
          <view class="title">审批意见：</view>
          <textarea v-model="this.application.auditReason" class="textarea" placeholder="请输入审批意见..."
                    required :disabled="mode==='auditLook'"></textarea>
        </view>
        <view v-if="mode==='auditLook'">
          <jushi-signature base64 @change="signatureChange"
                           v-if="mode==='auditLook' && !signatureAuditStatus"></jushi-signature>
          <view class="" style="margin-top: 20rpx;" v-if="signatureAuditStatus">
            <text class="text">审批人签名</text>
            <view class="preview">
              <image :src="this.application.auditSignature" mode="" style="width: 100%;" required></image>
            </view>
          </view>
        </view>
      </uni-forms>
      <br/>
      <view class="button-container">
        <button type="primary" v-if="mode==='approval'" @click="submit('submit')">提交</button>
        <button type="primary" v-if="mode==='audit'" @click="approvalVerifyOpen()">审批</button>
        <button type="default" @click="goBack()" style="float: right">返回</button>
      </view>
    </view>
  </div>
</template>


<script>
import {
  addAgentInfo, getAgentInfo
} from "@/api/system/agentInfo/index";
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
    signatureAuditStatus() {
      return !!this.application.auditSignature
    },
    index() {
      return index
    },
    modal() {
      return modal
    },
    //计算金额
    prices() {
      // 确保输入值为数字，避免非数字输入导致计算错误
      const num = parseFloat(this.application.applicantNum) || 0;
      const price = parseFloat(this.application.price) || 0;
      return num * price;
    },
  },
  data() {
    return {
      mode: 'view',   // view | approval
      application: {
        applicantId: null,
        applicantNum: null,
        historySchemeId: null, // 用于存储historySchemeId
        applicantWeight: 0, // 用于存储weight
        productNum: 0,
        price: 0,
        prices: 0,
        encode: null,
        schemeName: null,
        applicantOssId: null,
        applicantOssUrl: null,
        applicantTotalWeight: null,
        auditStatus: null,
        auditOssUrl: null,
        applicantSignature: null,
        auditSignature: null,
        auditReason: null,
      }, // 用于存储申请信息
      fromPageRoute: '', // 用于存储前一个页面的路由
      loadMore: 'more',
      flowCode: '',
      type: '',
      auditStatus: '',
      loading: false,
      buttonLoading: false, // 按钮加载状态
      //图片上传
      fileList: [],
      auditOssList: [],
      imageUrls: [],
      imageUrlsId: [],
      pdfList: [],// 专门存 PDF
      pdfOssId: '',// 提交时拼成逗号字符串
      userSignature: '', // 用户签名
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
    eventChannel.on('orderIdData', (application) => {
      this.application.applicantId = application.applicantId;
      this.application.applicantNum = application.applicantNum;
      this.application.historySchemeId = application.historySchemeId;
      this.application.schemeName = application.schemeName;
      this.application.productNum = application.productNum;
      this.application.applicantWeight = application.weight;
      this.application.price = application.price || 0;
      this.application.prices = application.prices;
      this.application.auditReason = application.auditReason;
      this.application.applicantOssUrl = application.applicantOssUrl;
      this.application.auditOssUrl = application.auditOssUrl;
      this.application.auditSignature = application.auditSignature;
      this.application.applicantSignature = application.applicantSignature;
      this.fromPageRoute = application.fromPageRoute;
      this.mode = application.type;           // 关键：view / approval
    });
    // 如果页面刷新，从localStorage中读取参数
    if (!this.historySchemeId) {
      const storedData = uni.getStorageSync('applicationData');
      if (storedData) {
        const {
          historySchemeId,
          applicantNum,
          productNum,
          schemeName,
          weight,
          price,
          prices,
          applicantOssUrl,
          auditOssUrl,
          auditReason,
          applicantSignature,
          auditSignature,
          fromPageRoute,
          type
        } = JSON.parse(storedData);
        this.application.productNum = productNum;
        this.application.applicantNum = applicantNum;
        this.application.historySchemeId = historySchemeId;
        this.application.schemeName = schemeName;
        this.application.applicantWeight = weight;
        this.application.auditReason = auditReason;
        this.application.auditSignature = auditSignature;
        this.application.price = price || 0;
        this.application.prices = prices;
        this.application.prices = prices;
        this.fromPageRoute = fromPageRoute;
        console.log(this.fromPageRoute)
        if (type !== 'approval') {
          this.fileList.push({
            url: applicantOssUrl, // 假设返回的 URL 是 response.data.url
          });
          if (auditOssUrl) {
            this.auditOssList.push({
              url: auditOssUrl, // 假设返回的 URL 是 response.data.url
            });
          }
        }
        this.application.applicantSignature = applicantSignature;
        this.mode = type;           // 关键：view / approval
      }
    }
    this.getUser();
  },
  methods: {
    clear() { //重签
      this.user.signature = ''
    },
    //先查询用户信息
    getUser() {
      getUserProfile().then(response => {
        this.user = response.data.user
        if (response.data.user.signature != null) {
          this.user.signature = response.data.user.signature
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
      // 打开审批页面
      uni.navigateTo({
        url: '/pages/myOrder/verify?applicantId=' + this.application.applicantId
      });
    },
    /** 获取详情 */
    async getInfo() {
      this.buttonLoading = true;
      await nextTick(async () => {
        const res = await getAgentInfo(this.application.applicantId);
        this.application.historySchemeId = res.data.historySchemeId;
        this.application.schemeName = res.data.schemeName;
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
        sizeType: ['original','compressed'], // 允许选择原图或缩略图
        sourceType: ['album', 'camera'], // 可以指定来源是相册还是相机
        success: async (res) => {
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
          // 原有图片上传完成后
          if(this.pdfList.length){
            const pdf = this.pdfList[0];
            uploadOss(pdf.path, 'pdf').then(ossId=>{
              this.pdfOssId = ossId;   // 后端单独字段或拼在 applicantOssId 里都行
              // 继续走原来的提交逻辑
              this.submit();
            })
          }else{
            this.submit();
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

    //PDF上传
    uploadFilePDF(url, dir = '') {
      return new Promise((resolve, reject) => {
        uni.showLoading({ title: '上传中...', mask: true });
        uni.uploadFile({
          url: baseUrl + '/resource/oss/upload',
          filePath: url,
          name: 'file',
          header: {
            Authorization: 'Bearer ' + getToken(),
            clientid: clientID
          },
          formData: { dir },          // 后端若支持目录可直接用
          success: (res) => {
            uni.hideLoading();
            const result = JSON.parse(res.data);
            resolve(result);          // 原样返回，里面已有 url & ossId
          },
          fail: (err) => {
            uni.hideLoading();
            reject(err);
          }
        });
      });
    },
    uploadFilePromise(url) {
      return new Promise((resolve, reject) => {
        // ➜ 上传开始
        uni.showLoading({title: '上传中...', mask: true});
        let a = uni.uploadFile({
          url: baseUrl + "/resource/oss/upload",
          filePath: url,
          name: 'file',
          header: {
            Authorization: "Bearer " + getToken(),
            clientid: clientID,
          },
          success: (res) => {
            uni.hideLoading(); // 上传成功关闭
            let result = JSON.parse(res.data)
            this.imageUrls.push(result.data.url);
            this.imageUrlsId.push(result.data.ossId)
            // 拼接成逗号分隔的字符串
            this.application.applicantOssId = this.imageUrlsId.join(',');
            this.application.applicantOssUrl = this.imageUrls.join(',');
            setTimeout(() => {
              resolve(result)
            }, 1000)
          },
          fail: (err) => {
            uni.hideLoading(); // 上传失败也要关
            reject(err);
          }
        });
      })
    },
    // 预览图片
    previewImage(url) {
      uni.previewImage({
        current: url, // 当前要显示的图片url
        urls: this.fileList.map(file => file.url), // 需要预览的图片url列表数组
      });
    },

    // 删除图片
    removeImage(index) {
      // 从 fileList 中移除对应的文件
      this.fileList.splice(index, 1);
      // 从 imageUrls 和 imageUrlsId 中移除对应的 URL 和 ID
      this.imageUrls.splice(index, 1);
      this.imageUrlsId.splice(index, 1);
      // 重新生成 applicantOssId 和 applicantOssUrl
      this.application.applicantOssId = this.imageUrlsId.join(',');
      this.application.applicantOssUrl = this.imageUrls.join(',');
      this.$forceUpdate(); // 强制更新视图
    },

    async submit() {
      this.loading = true;
      try {
        this.application.applicantSignature = this.user.signature;
        // 验证表单
        const valid = await this.$refs.form.validate();
        // const signature = await this.$refs.signature.validate();
        if (valid.applicantNum < 0) {
          await uni.showToast({
            title: '申请数量必须大于或等于0',
            icon: 'none'
          });
          return;
        }
        console.log(this.application.productNum)
        if (valid.applicantNum > this.application.productNum) {
          await uni.showToast({
            title: '申请数量不得大于剩余可申请数量',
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
        if (!this.application.applicantSignature) {
          await uni.showToast({
            title: '请签名',
            icon: 'none'
          });
          return;
        }
        // 准备提交的数据
        const submitData = {
          ...this.application,
          pdfOssId: this.pdfOssId
        };
        await addAgentInfo(submitData).then(res => {
          if (res.code === 200) {
            uni.showToast({
              title: '提交成功',
              icon: 'success'
            });
            // 如果不能，跳转到首页
            uni.reLaunch({
              url: `/${this.fromPageRoute}`
            });
          } else {
            uni.showToast({
              title: '提交失败',
              icon: 'none'
            });
          }
        })
      } catch (error) {
        await uni.showToast({
          title: '提交失败',
          icon: 'none'
        });
      } finally {
        this.loading = false;
        this.buttonLoading = false;
      }
    },
    goBack() {
      console.log(this.fromPageRoute);
      // 判断是否可以从页面栈返回
      if (getCurrentPages().length > 1) {
        uni.navigateBack(); // 如果可以，直接返回
      } else {
        // 如果不能，使用 navigateTo 跳转到指定页面
        uni.navigateTo({
          url: `/${this.fromPageRoute}` // 使用 fromPageRoute
        });
      }
    },
    /* 1. 选择 PDF */
    choosePdf() {
      uni.chooseFile({
        count: 1,
        type: 'file',
        extension: ['pdf'],
        success: async (res) => {
          const file = res.tempFiles[0];
          uni.showLoading({ title: 'PDF上传中…', mask: true });
          try {
            // 2. 直传 MinIO
            const up = await this.uploadFilePDF(file.path, 'pdf'); // 第二个参数随意标记
            if (up.code === 200) {
              this.pdfList = [{ name: file.name, url: up.data.url }];   // 本地预览
              this.pdfOssId = up.data.ossId;                            // 用于提交
              uni.showToast({ title: 'PDF上传成功', icon: 'success' });
            } else {
              throw new Error(up.msg || '上传失败');
            }
          } catch (e) {
            uni.showToast({ title: e.message || '上传失败', icon: 'none' });
          } finally {
            uni.hideLoading();
          }
        }
      });
    },

    // 删除 PDF
    removePdf(index){
      this.pdfList.splice(index,1);
    },
    // 打开 PDF（审核/查看时用）
    openPdf(url) {
          if (!url) {
              return;
            }
            window.open(
              "http://175.27.240.51:8012/onlinePreview?url=" +
                encodeURIComponent(Base64.encode(url))
            );
        },
  }
}
</script>

<style scoped>

.file-box{
  display:flex; align-items:center; margin-top:10rpx;
}
.file-icon{ width:60rpx; height:60rpx; margin-right:12rpx; }
.file-name{ flex:1; font-size:28rpx; color:#333; }

.btn-box{
  margin-top: 20rpx;
}
.btn-box button{
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 6rpx;
  height: 48rpx;      /* 原 72→48 */
  padding: 0 20rpx;   /* 原 32→20 */
  font-size: 24rpx;   /* 原 28→24 */
  line-height: 1;     /* 去掉默认行高，防止上下留白 */
}
.btn-box button .uni-icons{
  font-size: 18rpx !important; /* 图标同步缩小 */
}
.upload-container {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.text-muted {
  color: #6c757d;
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
