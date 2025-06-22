<template>
  <view class="container">
    <view class="wrap">
      <swiper-item class="swiper-item" v-for="(schemelist, index) in schemeList" :key="index">
        <scroll-view scroll-y style="height: 100%; width: 100%;" @scrolltolower="reachBottom"
                     v-if="schemelist.length !== 0">
          <view class="page-box">
            <view class="order" v-for="(item, index) in schemeList" :key="index">
              <view class="top">
                <view class="left">
                  <view class="store" v-if="false">所属流程：{{ item?.historyId || '未知' }}</view>
                  <view class="store">所属流程：{{ item?.schemeName || '未知' }}</view>
                  <view class="store">审核人：{{ item?.auditorName || '未知' }}</view>
                </view>
              </view>
              <view class="item">
                <view class="right" style="display: flex;">
                  <view class="number">已审核{{ item?.applicantAllNum || '0' }}</view>
                </view>
              </view>
              <view class="bottom">
                <view class="exchange btn" @click="submitAudit">提交</view>
              </view>
            </view>
            <u-loadmore :status="loadStatus[index]" bgColor="#f2f2f2"></u-loadmore>
          </view>
        </scroll-view>
        <scroll-view scroll-y style="height: 100%; width: 100%;" v-else>
          <view class="page-box">
            <view class="centre">
              <view class="explain">
                您还没有相关的订单
              </view>
            </view>
          </view>
        </scroll-view>
      </swiper-item>
    </view>
  </view>
</template>

<script>
import {getMySchemeList} from "@/api/myOrder/myOrder";
import modal from "@/plugins/modal";
import index from "vuex";

export default {
  computed: {
    index() {
      return index
    },
    modal() {
      return modal
    }
  },
  data() {
    return {
      schemeList: [], // 用于存储订单列表
      loadStatus: ['loadmore'], // 用于存储加载状态
      current: 0, // 当前加载的页码
      historyId: null, // 用于存储historyId
      orderId: null, // 用于存储orderId
      weight: null, // 用于存储weight
      schemeName: null,
      type: 'add'
    };
  },
  onLoad() {
    const eventChannel = this.getOpenerEventChannel();
    eventChannel.on('orderIdData', (data) => {
      // console.log('接收到的orderId:', data.orderId, 'weight:', data.weight);
      this.orderId = data.orderId;
      this.weight = data.weight;
    });
    // 如果页面刷新，从localStorage中读取参数
    if (!this.orderId) {
      const storedData = uni.getStorageSync('storedData');
      console.log("storedData", storedData)
      if (storedData) {
        const {orderId, weight} = JSON.parse(storedData);
        this.orderId = orderId;
        this.weight = weight;
        this.getMySchemeList(this.current, this.orderId);
      }
    } else {
      this.getMySchemeList(this.current, this.orderId);
    }
  },
  // 触底懒加载
  onReachBottom() {
    this.loadStatus.splice(this.current, 1, "loading")
    this.loadMore = 'loading'; // 显示加载动画
    this.current++; // 页码加1
    setTimeout(() => {
      this.getMySchemeList(this.current, this.orderId);
    }, 1200);
  },
  methods: {

    // 页面数据
    getMySchemeList(current, orderId) {
      console.log("调用使用" + orderId)
      getMySchemeList(current, orderId).then(response => {
        // 检查响应状态码是否为200
        if (response.code === 200) {
          console.log(response)
          this.schemeList = response.rows; // 将流程列表赋值给orderList
          this.total = response.total; // 如果需要，也可以获取总记录数
          // console.log('流程列表已更新', this.orderList);
        } else {
          // console.error('流程订单列表失败', response.msg);
        }
      }).catch(error => {
        // console.error('请求流程列表时发生错误', error);
      });
      this.loadStatus.splice(this.current, 1, "loadmore")
    },
    submitAudit() {
      // 假设orderId是当前页面的data中的一个变量
      const historyId = this.historyId;
      const schemeName = this.schemeName;
      const weight = this.weight;
      const type = this.type;

      uni.setStorageSync('storedData', JSON.stringify({
        historyId: historyId,
        schemeName: schemeName,
        weight: weight,
        type: type
      }));
      // 跳转到下一个页面，并传递orderId参数
      uni.navigateTo({
        url: '/pages/application', // 替换为你的目标页面路径
        events: {
          // 如果需要在目标页面接收事件，可以在这里定义
        },
        success: function (res) {
          // 通过eventChannel发送数据
          res.eventChannel.emit('orderIdData', {
            historyId: historyId,
            schemeName: schemeName,
            weight: weight,
            type: type
          });
        }
      });
    }
  }
};
</script>

<style>
/* #ifndef H5 */
page {
  height: 100%;
  background-color: #f2f2f2;
}

/* #endif */
</style>

<style lang="scss" scoped>
.order {
  width: 710rpx;
  background-color: #ffffff;
  margin: 20rpx auto;
  border-radius: 20rpx;
  box-sizing: border-box;
  padding: 20rpx;
  font-size: 28rpx;

  .top {
    display: flex;
    justify-content: space-between;

    .left {
      display: flex;
      align-items: center;

      .store {
        margin: 0 10rpx;
        font-size: 32rpx;
        font-weight: bold;
      }
    }

    .right {
      display: flex;
      text-align: right;
      margin: 0 10rpx;
      font-size: 32rpx;
      font-weight: bold;

    }

    .dark {
      color: $u-warning-dark;
    }
  }

  .item {
    display: flex;
    margin: 20rpx 0 0;

    .left {
      margin-right: 20rpx;

      image {
        width: 200rpx;
        height: 200rpx;
        border-radius: 10rpx;
      }
    }

    .content {
      .title {
        font-size: 28rpx;
        line-height: 50rpx;
      }

      .type {
        margin: 10rpx 0;
        font-size: 24rpx;
        color: $u-tips-color;
      }

      .delivery-time {
        color: #e5d001;
        font-size: 24rpx;
      }
    }

    .right {
      margin-left: 10rpx;
      padding-top: 20rpx;
      text-align: right;

      .decimal {
        font-size: 24rpx;
      }

      .number {
        color: $u-tips-color;
        font-size: 24rpx;
        text-align: right;
      }
    }
  }

  .total {
    margin-top: 20rpx;
    text-align: right;
    font-size: 24rpx;

    .total-price {
      font-size: 32rpx;
    }
  }

  .bottom {
    display: flex;
    margin-top: 40rpx;
    padding: 0 10rpx;
    justify-content: flex-end; /* 靠右排列 */
    align-items: center; /* 垂直居中 */
    gap: 10px; /* 按钮之间的间距 */

    .btn {
      line-height: 52rpx;
      width: 160rpx;
      border-radius: 26rpx;
      border: 2rpx solid $u-border-color;
      font-size: 26rpx;
      text-align: center;
      color: $u-info-dark;
    }

    .evaluate {
      color: $u-warning-dark;
      border-color: $u-warning-dark;
    }
  }
}

.centre {
  text-align: center;
  margin: 200rpx auto;
  font-size: 32rpx;

  image {
    width: 164rpx;
    height: 164rpx;
    border-radius: 50%;
    margin-bottom: 20rpx;
  }

  .tips {
    font-size: 24rpx;
    color: #999999;
    margin-top: 20rpx;
  }

  .btn {
    margin: 80rpx auto;
    width: 200rpx;
    border-radius: 32rpx;
    line-height: 64rpx;
    color: #ffffff;
    font-size: 26rpx;
    background: linear-gradient(270deg, rgba(249, 116, 90, 1) 0%, rgba(255, 158, 1, 1) 100%);
  }
}

.wrap {
  display: flex;
  flex-direction: column;
  height: calc(100vh - var(--window-top));
  width: 100%;
}

.swiper-box {
  flex: 1;
}

.swiper-item {
  height: 100%;
}
</style>
