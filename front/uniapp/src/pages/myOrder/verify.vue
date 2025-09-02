<template>
  <view class="container">
    <view class="upload-container">
      <view class="title">审批凭证：</view>
      <view v-for="(file, index) in fileList" :key="index" class="image-box">
        <image name="auditOssId" :src="file.url" class="preview-image" @click="previewImage(file.url)" required/>
        <view class="delete-button" @click="removeImage(index)">
          <uni-icons type="closeempty" size="15" color="#fff"></uni-icons>
        </view>
      </view>
      <view v-if="fileList.length < 1" class="upload-box" @click="chooseImage">
        <uni-icons type="image" size="40" color="#ccc"></uni-icons>
        <text>点击上传凭证</text>
      </view>
    </view>

    <view class="section">
      <view class="title">审批意见：</view>
      <textarea v-model="this.fromAudit.auditReason" class="textarea" placeholder="请输入审批意见..."
                required></textarea>
    </view>

    <view>
      <uni-forms ref="form" :model="user" labelWidth="100px">
        <jushi-signature base64 @change="signatureChange"
                         v-if="!signatureStatus"></jushi-signature>
        <view class="" style="margin-top: 20rpx;" v-if="signatureStatus">
          <text class="text">使用的签名</text>
          <view class="preview">
            <image :src="this.fromAudit.auditSignature" mode="" style="width: 100%;" required></image>
          </view>
          <view class="btn-view">
            <view class="clear" @click="clear()">重签</view>
          </view>
        </view>
      </uni-forms>
    </view>

    <view class="footer">
      <button @click="handleOpen()">提交审批</button>
    </view>
    <view class="footer2">
      <button @click="handleBack()">驳回</button>
    </view>
  </view>
</template>

<script>
import {
  getToken
} from '@/utils/auth'
import {getUserProfile, updateUserProfile} from "@/api/system/user";
import {
  completeTask, backProcess
} from "@/api/workflow/task/index";
import config from '@/config'
import {updateAgentInfo} from "@/api/system/agentInfo";

const baseUrl = config.baseUrl
const clientID = config.clientID

export default {
  computed: {
    signatureStatus() {
      return !!this.fromAudit.auditSignature
    }
  },
  data() {
    return {
      //图片上传
      fileList: [],
      imageUrls: [],
      imageUrlsId: [],
      fromAudit: {
        applicantId:'',
        auditOssId: '',
        auditOssUrl: '',
        auditReason: '',
        auditSignature: '',
        auditStatus: '',
      },
      backForm: {
        applicantId: ''
      },
      rules: {
        auditOssId: {
          rules: [{
            required: true,
            errorMessage: '审批凭证不能为空',
          }]
        },
        auditReason: {
          rules: [{
            required: true,
            errorMessage: '审批意见不能为空'
          }]
        },
        auditSignature: {
          rules: [{
            required: true,
            errorMessage: '签名不能为空'
          }]
        },
      },
      user: {
        id: "",
        signature: "",
      },
    };
  },
  onLoad(options) {
    this.fromAudit.applicantId = options.applicantId
    this.backForm.applicantId = options.applicantId
    this.getUser()
  },

  methods: {
    clear() { //重签
      this.fromAudit.auditSignature = ''
    },
    //先查询用户信息
    getUser() {
      getUserProfile().then(response => {
        this.user = response.data.user
        if (response.data.user.signature != null) {
          this.fromAudit.auditSignature = response.data.user.signature
        }
      })
    },
    signatureChange(e) {
      this.user.signature = e;
      //将签名同步至系统
      this.$refs.form.validate().then(() => {
        updateUserProfile(this.user).then(() => {
          uni.showToast({
            title: '修改成功',
            mask: false,
            duration: 1000
          });
          this.getUser()
        })
      });
    },
    mounted() {
      this.initCanvas();
    },
    // 选择图片
    chooseImage() {
      uni.chooseImage({
        count: 1 - this.fileList.length, // 允许选择的图片数量，最多9张
        sizeType: ['original','compressed'], // 允许选择原图或缩略图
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
            this.fromAudit.auditOssId = this.imageUrlsId.join(',');
            this.fromAudit.auditOssUrl = this.imageUrls.join(',');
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
        urls: this.fileList.value.map(file => file.url), // 需要预览的图片url列表数组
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
      this.fromAudit.auditOssId = this.imageUrlsId.join(',');
      this.fromAudit.auditOssUrl = this.imageUrls.join(',');
      this.$forceUpdate(); // 强制更新视图
    },
    handleOpen() {
      if (!this.fromAudit.auditOssId) {
        uni.showToast({
          title: '请上传附件',
          icon: 'none',
        });
        return;
      }
      if (!this.fromAudit.auditReason) {
        uni.showToast({
          title: '请输入审批意见',
          icon: 'none',
        });
        return;
      }
      if (!this.fromAudit.auditSignature) {
        uni.showToast({
          title: '请完成签名',
          icon: 'none',
        });
        return;
      }
      this.fromAudit.auditStatus = 'verify';
      uni.showModal({
        title: '确认操作', // 对话框标题
        content: '是否确认审批？', // 对话框内容
        showCancel: true, // 是否显示取消按钮
        success: async (res) => {
          if (res.confirm) {
            //执行审批操作
            // 准备提交的数据
            const submitData = {
              ...this.fromAudit,
            };
            this.handleCompleteTask(submitData);
          } else if (res.cancel) {
            this.loading = false;
          }
        },
        complete: () => {
          this.loading = false;
        }
      });
    },
    handleBack() {
      if (!this.fromAudit.auditOssId) {
        uni.showToast({
          title: '请上传附件',
          icon: 'none',
        });
        return;
      }
      if (!this.fromAudit.auditReason) {
        uni.showToast({
          title: '请输入审批意见',
          icon: 'none',
        });
        return;
      }
      if (!this.fromAudit.auditSignature) {
        uni.showToast({
          title: '请完成签名',
          icon: 'none',
        });
        return;
      }
      this.fromAudit.auditStatus = 'back';
      uni.showModal({
        title: '确认操作', // 对话框标题
        content: '是否确认退回？', // 对话框内容
        showCancel: true, // 是否显示取消按钮
        success: async (res) => {
          if (res.confirm) {
            //执行审批操作
            // 准备提交的数据
            const submitData = {
              ...this.fromAudit,
            };
            this.handleCompleteTask(submitData);
          } else if (res.cancel) {
            this.loading = false;
          }
        },
        complete: () => {
          this.loading = false;
        }
      });
    },
    /** 办理流程 */
    handleCompleteTask(submitData) {
      try {
        updateAgentInfo(submitData).then(res => {
          if (res.code === 200) {
            uni.showToast({
              title: '提交成功',
              icon: 'success'
            });
            uni.reLaunch({
              url: '/pages/template'
            })
          } else {
            uni.showToast({
              title: '提交失败',
              icon: 'none'
            });
          }
        });
      } catch (error) {
        //操作失败
        uni.showToast({
          title: '操作失败',
          icon: 'fail',
          duration: 2000
        });
      } finally {
        this.loading = false;
        this.buttonLoading = false;
      }
    },
  },

};
</script>

<style scoped>
.container {
  padding: 20px;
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

.section {
  margin-bottom: 20px;
}

.title {
  font-size: 16px;
  font-weight: bold;
  margin-bottom: 10px;
}

.upload-box {
  margin-bottom: 10px;
}

.textarea {
  width: 100%;
  height: 70px;
  border: 1px solid #ccc;
  padding: 10px;
  box-sizing: border-box;
}

.signature-btns button {
  flex: 1;
  margin: 0 5px;
}

.footer {
  margin-top: 50px;
}

.footer button {
  width: 100%;
  height: 40px;
  line-height: 40px;
  text-align: center;
  background-color: #007aff;
  color: #fff;
  border: none;
  border-radius: 5px;
}

.footer2 {
  margin-top: 5px;
}

.footer2 button {
  width: 100%;
  height: 40px;
  line-height: 40px;
  text-align: center;
  background-color: #ff5551;
  color: #fff;
  border: none;
  border-radius: 5px;
}

/**图片 */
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

.btn-view {
  margin-top: 20rpx;
  font-size: 14px;
  display: flex;
  justify-content: space-around;
  align-items: center;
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
</style>
