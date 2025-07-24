<template>
  <div class="page">
    <div class="page__hd">
    </div>
    <div class="page__bd page__bd_spacing">
      <div class="weui-flex">
        <div class="weui-flex__item">
          <div class="placeholder">
            <button style="position: relative; left: 0rpx; top: 581rpx; width: 239rpx; height: 89rpx; display: block; box-sizing: border-box; background: skyblue; color: white"
                    @click="getOauthUrl">前往授权
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import {oauthUrl} from '@/api/user'
import { mapGetters, mapActions } from 'vuex'
export default {
  name: "Auth",
  computed: {
    ...mapGetters([
      'userToken'
    ]),
    url() {
      return window.location.href
    }
  },
  methods: {
    getOauthUrl() {
      let oauthCallback = encodeURI(window.location.protocol + '//' + window.location.host + "/#/pages/AuthCallback")
      //console.log(oauthCallback)
      let params = {'oauth_callback': oauthCallback}
      oauthUrl(params).then((res) => {
        alert(res.data.oauth_url)
        window.location.href = res.data.oauth_url
      });
    },
  }
}
</script>

<style scoped>
.page__desc{
  font-size: 15px;
}
</style>
