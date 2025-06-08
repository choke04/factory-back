<template>
  <view class="container">
    <BsHeader custom-back/>
    <u-picker ref="uPicker" keyName="label"></u-picker>
    <view class="px-1 list-card">
      <LeeLoading color="#fff" :show="pageLoading"></LeeLoading>
      <view class="list">
        <u-line color="#e5e5e5" style="padding: 10rpx;"></u-line>
        <view class="" v-if="orderList && orderList.length > 0">
          <view class="mt-3 list-item" v-for="(item, index) in orderList" :key="index">
            <view class="content-item">
              <view class="texts flex">
                <text class="text-grey1">合同编号：</text>
                <text class="ml-2">{{ item.contractNumber }}</text>
              </view>
              <view class="texts flex">
                <text class="text-grey1">合同金额：</text>
                <text class="ml-2">{{ item.contractAmount }} 元</text>
              </view>
              <view class="texts flex">
                <text class="text-grey1">产品名称：</text>
                <text class="ml-2">{{ item.productName }}</text>
              </view>
              <view class="texts flex">
                <text class="text-grey1">附件地址：</text>
                <text class="link" v-if="item.attachmentUrl" @click="openLink(item.attachmentUrl)">查看附件</text>
                <text class="ml-2" v-if="!item.attachmentUrl">无附件</text>
              </view>
              <view class="texts flex">
                <text class="text-grey1">订单数量：</text>
                <text class="ml-2">{{ item.quantity }}</text>
              </view>
              <view class="texts flex">
                <text class="text-grey1">当前流程：</text>
                <text class="ml-2">{{ item.productionTypeName }}</text>
              </view>
            </view>
            <view class="slot-box u-flex-justify">
              <view class="button-group">
                <button type="primary" size="small" icon="Edit" @click="submitAuditList(item.orderId, item.weight)"
                        class="button">
                  查看流程信息
                </button>
              </view>
            </view>
          </view>
        </view>
        <view v-else class="noData">
          暂无数据
        </view>
      </view>
      <!-- 加载更多 -->
      <uni-load-more v-if="orderList && orderList.length > 0" :status="loadMore"></uni-load-more>
    </view>
  </view>
</template>

<script>
import {getMyOrderList} from "@/api/myOrder/myOrder";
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
      loadMore: 'more',
    };
  },
  onLoad() {
    this.getOrderList(this.current);
  },
  methods: {
    // 打开链接
    openLink(url) {
      uni.downloadFile({
        url: url,
        success: function (res) {
          if (res.statusCode === 200) {
            let filePath = res.tempFilePath;
            uni.openDocument({
              filePath: filePath,
              showMenu: true,
              success: function (res) {
                console.log('文档打开成功');
              },
              fail: function (err) {
                console.log('文档打开失败', err);
              }
            });
          }
        },
        fail: function (err) {
          console.log('文件下载失败', err);
        }
      });
    },
    // 触底懒加载
    reachBottom() {
      this.loadStatus.splice(this.current, 1, "loading")
      this.loadMore = 'loading'; // 显示加载动画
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
          if (this.orderList.length === response.total) { // 没有数据
            this.loadMore = 'noMore'; // 关闭加载动画
          }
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
      uni.setStorageSync('storedData', JSON.stringify({orderId: orderId, weight: weight}));
      uni.navigateTo({
        url: '/pages/myOrder/submitAuditList', // 替换为你的目标页面路径
        events: {
          // 如果需要在目标页面接收事件，可以在这里定义
        },
        success: function (res) {
          // 通过eventChannel发送数据
          res.eventChannel.emit('orderIdData', {orderId: orderId, weight: weight});
        }.bind(this),
        fail: function (err) {
          console.log('跳转失败', err);
        }
      });
    }
  }
};
</script>

<style lang="scss" scoped>
//按钮样式
.slot-box {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  width: 100%;
}

.button-group {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-bottom: 0px;
}

.button {
  padding: 1px 16px;
  background-color: #007bff;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
}

.button:hover {
  background-color: #0056b3;
}

.title {
  font-size: 16px;
  font-weight: bold;
  color: #333;
  cursor: pointer;
}

.Inspection {
  font-size: 14px;
  color: #007bff;
  cursor: pointer;
}

.Inspection:hover {
  text-decoration: underline;
}

.container {
  width: 100%;
  height: 100vh;

  .top_search_wrapper {
    background-color: #224EC1;

    .search-sty {
      width: 84%;
    }

    .screen {
      color: #fff;
      font-size: 24rpx;
      margin-left: 6rpx;
    }

  }

  .list-card {
    width: 100%;
    display: flex;
    align-items: center;
    flex-direction: column;

    .list {
      width: 94%;

      .list-item {
        border-radius: 10rpx;
        /* 设置border-radius为10px */
        overflow: hidden;
        /* 防止子元素超出list的边界 */
        background: #fff;
        /*下边框*/
        box-shadow: 0 0 1px rgba(0, 0, 0, 0.1);
        padding: 20rpx 0;
      }

      .slot-box {
        padding: 5rpx 20rpx;

        .Inspection {
          background: #224EC1;
          color: #fff;
          padding: 4rpx 10rpx;
          border-radius: 6rpx;
        }

        .title {
          font-weight: bold;
          font-size: 30rpx;
        }


      }

      .content-item {
        padding: 10rpx 20rpx;

        .texts {
          font-size: 28rpx;
          margin-top: 18rpx;

          .text-grey1 {
            width: 22%;
          }

          .link {
            color: blue;
            text-decoration: underline;
            cursor: pointer;
          }

          .ml-2 {
            flex: 1;
            display: -webkit-box;
            -webkit-box-orient: vertical;
            -webkit-line-clamp: 2;
            /* 定义文本的行数 */
            overflow: hidden;
            text-overflow: ellipsis;
          }
        }
      }
    }

    .noData {
      padding: 30px 15px;
      text-align: center;
      font-size: 14px;
    }

    .popup-box {
      padding: 20rpx;
      background: #fff;
      width: 80vw;
      position: relative;
      border-radius: 10rpx;

      .close {
        position: absolute;
        right: 10rpx;
        top: 10rpx;
        color: #fff;
        background: #e5e5e5;
        padding: 2rpx 8rpx;
        text-align: center;
        border-radius: 50%;
      }

      .texts {
        font-size: 28rpx;
        margin-top: 18rpx;

        .text-grey1 {
          width: 20%;
        }

        .ml-2 {
          width: 70%;
        }
      }

    }
  }
}
</style>
