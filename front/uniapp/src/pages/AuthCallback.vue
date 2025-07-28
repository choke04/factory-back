<template>
  <div class="page">
    <div class="page__hd">
    </div>
    <div class="page__bd page__bd_spacing">
      <div class="weui-flex">
        <div class="weui-flex__item">
          <div class="placeholder">
            <button
                style="position: relative; left: 0rpx; top: 581rpx; width: 239rpx; height: 89rpx; display: block; box-sizing: border-box; background: skyblue; color: white"
                @click="getOauthUser">登录
            </button>
          </div>
        </div>
      </div>

    </div>
  </div>
</template>

<script>
/**
 * 1.从vuex导入mapActions处理Actions中的函数
 * 2.如果函数在mutations就从vuex导入mapMutations
 * 3.如果函数在State就从vuex导入mapState
 */
import {mapActions} from 'vuex'
//调用用户api接口
import {oauthUser} from '@/api/user'
import {setToken} from "@/utils/auth";
import store from "@/store";
import config from '@/config'
export default {

  name: 'AuthCallback',
  created() {
  },
  computed: {
    //这里只是为了让页面显示当前url，无实际作用
    url() {
      return window.location.href
    }
  },
  data() {
    return {
      urlString: null,
    };
  },
  methods: {
    getOauthUser() {
      this.urlString = window.location.href;
      //从urlString中拆分出code
      const code = this.urlString.split('?code=')[1].split('&')[0];
      let params = {
        'code': code,
        'clientId': config.clientID,
      }
      oauthUser(params).then((res) => {
        //进行存储
        const data = res.data;
        setToken(data.access_token)
        loginSuccess()
        // this.$router.push("/pages/index");
      });
    }
  },
}

function loginSuccess(result) {
  // 设置用户信息
  store.dispatch('GetInfo').then(res => {
    // 弹出登录成功的提示消息
    uni.showToast({
      title: '登录成功', // 提示内容
      icon: 'success', // 图标类型，可选值：'success'、'loading'、'none'
      duration: 2000, // 提示的延迟时间，单位毫秒，默认为 1500
      success: () => {
        // 提示消息消失后跳转到首页
        uni.switchTab({
          url: '/pages/index'
        });
      }
    });
  }).catch(err => {
    // 如果获取用户信息失败，弹出错误提示
    uni.showToast({
      title: '登录失败，请重试',
      icon: 'none',
      duration: 2000
    });
  });
}
</script>
<style lang="less" scoped>
.page__desc {
  font-size: 15px;
}
</style>
