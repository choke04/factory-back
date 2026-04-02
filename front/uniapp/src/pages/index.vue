<template>
  <view class="container">
    <u-picker ref="uPicker" keyName="label"></u-picker>
    <view class="search-box">
      <u-search
          placeholder="输入物料编码筛选"
          v-model="encode"
          @search="handleSearch"
          @custom="handleSearch"
          @clear="handleSearch"
          :show-action="true"
          actionText="搜索"
          animation
      ></u-search>
    </view>
    <view class="px-1 list-card">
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
                <text class="text-grey1">产品名称：</text>
                <text class="ml-2">{{ item.productName }}</text>
              </view>
              <view class="texts flex">
                <text class="text-grey1">物料编码：</text>
                <text class="ml-2">{{ item.encode }}</text>
              </view>
              <view class="texts flex">
                <text class="text-grey1">附件地址：</text>
                <text class="link" v-for="(attachmentUrl, index1) in item.attachmentUrlList" :key="index1"
                      v-if="item.attachmentUrlList" @click="openLink(attachmentUrl)">查看附件{{ index1 + 1 }}
                  <text v-if="index1 < item.attachmentUrlList.length - 1">、</text>
                </text>
                <text class="ml-2" v-if="!item.attachmentUrlList">无附件</text>
              </view>
              <view class="texts flex">
                <text class="text-grey1">订单数量：</text>
                <text class="ml-2">{{ item.quantity }}</text>
              </view>
              <view class="texts flex">
                <text class="text-grey1">订单状态：</text>
                <text class="ml-2"
                      :class="{'text-medium-priority': item.flag === '加急','text-high-priority': item.flag === '非常加急'}">
                  {{ item.flag !== undefined ? item.flag : '--' }}
                </text>
              </view>
              <view class="texts flex" v-if="item.flag !== undefined">
                <text class="text-grey1">加急时间：</text>
                <text class="ml-2">{{ item.flagTime ? parseTime(item.flagTime, '{y}-{m}-{d}') : '--' }}</text>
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
      <uni-load-more v-if="orderList && orderList.length > 0" :status="loadAndMore"></uni-load-more>
    </view>
  </view>
</template>

<script>
import {getMyOrderList} from "@/api/myOrder/myOrder";
import modal from "@/plugins/modal";
import index from "vuex";
import {parseTime} from "@/utils/ruoyi";
import {Base64} from 'js-base64';

export default {
  computed: {
    loadAndMore() {
      return this.loadMore
    },
    index() {
      return index
    },
    modal() {
      return modal
    }
  },
  data() {
    return {
      // 优化：将筛选参数统一管理
      encode: '',
      orderList: [], // 用于存储订单列表
      loadStatus: ['loadmore'], // 用于存储加载状态
      current: 1, // 当前加载的页码
      loadMore: 'more',
      loadingType: 0,
      pageLoading: true, // 页面加载
      loading: false, // 是否正在加载
    };
  },
  onLoad() {
    this.getOrderList(this.current);
  },
  // 下拉刷新
  onPullDownRefresh() {
    // 🔥 改动开始 —— 清空旧数据，从第 1 页重新开始
    this.current = 1;
    this.getOrderList(this.current, false);   // false = 不追加，直接替换
    // 🔥 改动结束
  },
  // 触底懒加载
  onReachBottom() {
    if (this.loadingType !== 0) { // loadingType!=0;直接返回
      return false
    }
    this.loadStatus.splice(this.current, 1, "loading")
    this.loadMore = 'loading'; // 显示加载动画
    this.current++; // 页码加1
    setTimeout(() => {
      // 🔥 改动开始 —— 触底加载，追加新页
      this.getOrderList(this.current, true);  // true = 追加模式
      // 🔥 改动结束
    }, 1200);
  },
  methods: {
    parseTime,


// 🔍 点击搜索或清除时触发
    handleSearch() {
      this.current = 1; // 重置页码
      this.orderList = []; // 清空旧数据
      this.loadingType = 0; // 重置加载状态
      this.getOrderList(this.current, false); // 发起新查询
    },

    // 打开链接
    openLink(url) {
      if (!url) {
        return;
      }
      window.open(
          "http://admin.kj-hb.com:8012/onlinePreview?url=" +
          encodeURIComponent(Base64.encode(url))
      );
    },
    // 页面数据
    // 🔥 改动开始 —— 增加 append 参数，控制“追加”还是“覆盖”
    getOrderList(current, append = true) {
      // 🔥 改动结束
      if (this.loading) return;
      this.loading = true;
      getMyOrderList(current,this.encode).then(response => {
        // 检查响应状态码是否为200
        if (response.code === 200) {
          let resData = response.rows || [];

          // 处理附件列表逻辑
          resData.forEach(item => {
            if (item.attachmentUrl) {
              item.attachmentUrlList = item.attachmentUrl.split(',');
            }
          });

          if (append) {
            this.orderList = this.orderList.concat(resData);
          } else {
            this.orderList = resData;
          }

          // 判断是否加载完所有数据
          if (this.orderList.length >= response.total) {
            this.loadingType = 2;
            this.loadMore = 'noMore';
          } else {
            this.loadingType = 0;
            this.loadMore = 'more';
          }
        }
      }).finally(() => {
        this.loading = false;
        uni.stopPullDownRefresh();
      });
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

.text-high-priority {
  color: red; /* 非常加急（第二级）使用橙色 */
}

.text-medium-priority {
  color: orange; /* 加急（第一级）使用红色 */
}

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
    padding-top: 10rpx;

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
/* 搜索框吸顶样式 */
.search-box {
  background-color: #fff;
  padding: 20rpx 30rpx;
  position: sticky;
  top: 0;
  z-index: 99;
  border-bottom: 1rpx solid #f5f5f5;
}
</style>
