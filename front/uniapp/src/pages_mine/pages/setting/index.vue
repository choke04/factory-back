<template>
  <view>
    <uni-forms ref="form" :model="user" labelWidth="80px">
        <jushi-signature :settings="settings" base64 @change="signatureChange"></jushi-signature>
        <view class="" style="margin-top: 20rpx;">
          <text class="text">使用的签名</text>
          <view class="preview">
            <image :src="user.signature" mode="" style="width: 100%;"></image>
          </view>
        </view>
    </uni-forms>
  </view>
</template>

<script>
import {getUserProfile, updateUserSignature} from "@/api/system/user";

export default {
  data() {
    return {
      settings:{ //签名设置
        width: '750',//签名区域的宽
        height: '500',//签名区域的高
        lineWidth:3,//签名时线宽
        textColor:'#007AFF' //签名文字颜色
      },
      user: {
        id: "",
        signature:"",
      },
    }
  },
  onLoad() {
    this.getUser()
  },

  methods: {
    //先查询用户信息
    getUser() {
      getUserProfile().then(response => {
        this.user = response.data.user
      })
    },
    signatureChange(e) {
      this.user.signature = e;
      //将签名同步至系统
      this.$refs.form.validate().then(res => {
        updateUserSignature(this.user).then(response => {
          uni.showToast({
            title: '修改成功',
            mask: false,
            duration: 1000
          });
          // uni.navigateBack();
        })
      });
    }


  }
}
</script>

<style>
.preview{
  margin: 10rpx;
  border: 1rpx solid #aaaaaa;
  border-radius: 10rpx;
}
.text {
  margin: 20rpx;
  color: #aaaaaa;
}
</style>
