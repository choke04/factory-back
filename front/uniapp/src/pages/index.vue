<template>
  <view class="container">
    <view class="wrap">
      <swiper-item class="swiper-item" v-for="(orderlist, index) in orderList" :key="index">
        <scroll-view scroll-y style="height: 100%; width: 100%;" @scrolltolower="reachBottom"
          v-if="orderlist.length !== 0">
          <view class="page-box">
            <view class="order" v-for="(item, index) in orderList" :key="index">
              <view class="top">
                <view class="left">
                  <view class="store" v-if="false">订单编号：{{ item?.orderId || '未知' }}</view>
                  <view class="store">合同编号：{{ item?.contractNumber || '未知' }}</view>
                </view>
              </view>
              <view class="item">
                <view class="left" style="padding-left: 10px">商品名称：{{ item?.productName || '未知' }}</view>
                <view class="right">
                  <view class="number">x{{ item.quantity }}</view>
                </view>
              </view>
              <view class="bottom">
                <view class="exchange btn" @click="submitAuditList(item.orderId, item.weight)">提交审核</view>
                <view class="evaluate btn">去发货</view>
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
import { getMyOrderList } from "@/api/myOrder/myOrder";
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
      orderList: [], // 用于存储订单列表
      loadStatus: ['loadmore'], // 用于存储加载状态
      current: 0, // 当前加载的页码
    };
  },
  onLoad() {
    this.getOrderList(this.current);
  },
  methods: {
    // 触底懒加载
    reachBottom() {
      this.loadStatus.splice(this.current, 1, "loading")
      setTimeout(() => {
        this.getOrderList(this.current);
      }, 1200);
    },
    // 页面数据
    getOrderList(current) {
      getMyOrderList(current).then(response => {
        // 检查响应状态码是否为200
        if (response.code === 200) {
          console.log(response)
          this.orderList = response.rows; // 将订单列表赋值给orderList
          this.total = response.total; // 如果需要，也可以获取总记录数
          console.log('订单列表已更新', this.orderList);
        } else {
          console.error('获取订单列表失败', response.msg);
        }
      }).catch(error => {
        console.error('请求订单列表时发生错误', error);
      });
      this.loadStatus.splice(this.current, 1, "loadmore")
    },
    submitAuditList(orderId, weight) {
      // console.log(orderId)
      // 跳转到下一个页面，并传递orderId参数
      uni.setStorageSync('storedData', JSON.stringify({ orderId: orderId, weight: weight }));
      uni.navigateTo({
        url: '/pages/myOrder/submitAuditList', // 替换为你的目标页面路径
        events: {
          // 如果需要在目标页面接收事件，可以在这里定义
        },
        success: function (res) {
          // 通过eventChannel发送数据
          res.eventChannel.emit('orderIdData', { orderId: orderId, weight: weight });
        }.bind(this),
        fail: function (err) {
          console.log('跳转失败', err);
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
    justify-content: flex-end;
    /* 靠右排列 */
    align-items: center;
    /* 垂直居中 */
    gap: 10px;
    /* 按钮之间的间距 */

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
