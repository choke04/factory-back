<template>
  <div class="page">
    <div class="page__hd">
    </div>
    <div class="page__bd page__bd_spacing">
      <div class="weui-flex">
        <div class="weui-flex__item">
          <div class="placeholder">
            <button
                type="info"
                size="large"
                class="question-botton" @click="getOauthUser">前往授权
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
      let params = {'code': code}
      oauthUser(params).then((res) => {
        //进行存储
        this.$router.push("/pages/index");
        alert(JSON.stringify(res))
      });
    }
  },
}
</script>
<style lang="less" scoped>
.page__desc {
  font-size: 15px;
}
</style>
