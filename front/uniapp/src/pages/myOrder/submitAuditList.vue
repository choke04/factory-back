<template>
  <view class="container">
    <u-picker ref="uPicker" keyName="label"></u-picker>
    <view class="px-1 list-card">
      <view class="list">
        <u-line color="#e5e5e5" style="padding: 10rpx;"></u-line>
        <view class="" v-if="schemeList && schemeList.length > 0">
          <view class="mt-3 list-item" v-for="(item, index) in schemeList" :key="index">
            <view class="content-item">
              <view class="texts flex">
                <text class="text-grey1">物料编码：</text>
                <text class="ml-2">{{ item.encode }}</text>
              </view>
              <view class="texts flex">
                <text class="text-grey1">所属流程：</text>
                <text class="ml-2">{{ item.schemeName }}</text>
              </view>
              <view class="texts flex">
                <text class="text-grey1">审核人：</text>
                <text class="ml-2">{{ item.auditorName }}</text>
              </view>
              <view class="texts flex">
                <text class="text-grey1">已审核：</text>
                <text class="ml-2" v-if="item.applicantAllNum">{{ item.applicantAllNum }} 件</text>
                <text class="ml-2" v-if="!item.applicantAllNum">--</text>
              </view>
              <view class="texts flex">
                <text class="text-grey1">可申请数量：</text>
                <text class="ml-2" v-if="item.productNum">{{ item.productNum }} 件</text>
                <text class="ml-2" v-if="!item.productNum">--</text>
              </view>
              <view class="texts flex">
                <text class="text-grey1">订单数量：</text>
                <text class="ml-2">{{ item.quantity }} 件</text>
              </view>
            </view>
            <view class="slot-box u-flex-justify">
              <view class="button-group">
                <button type="primary" size="small" icon="Edit"
                        @click="submitAudit(item.historyId,item.schemeName,item.materialPrice,item.productNum)"
                        class="button" v-if="item.applicantAllNum < item.quantity">
                  申请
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
      <uni-load-more v-if="schemeList && schemeList.length > 0" :status="loadMore"></uni-load-more>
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
      current: 1, // 当前加载的页码
      historyId: null, // 用于存储historyId
      orderId: null, // 用于存储orderId
      weight: null, // 用于存储weight
      price: null,
      schemeName: null,
      loadMore: 'more',
      loadingType: 0,
      loading: false, // 是否正在加载
    };
  },
  onLoad() {
    const eventChannel = this.getOpenerEventChannel();
    eventChannel.on('orderIdData', (data) => {
      // console.log('接收到的orderId:', data.orderId, 'weight:', data.weight);
      this.orderId = data.orderId;
      this.weight = data.weight;
      this.price = data.price;
    });
    // 如果页面刷新，从localStorage中读取参数
    if (!this.orderId) {
      const storedData = uni.getStorageSync('storedData');
      console.log("storedData", storedData)
      if (storedData) {
        const {orderId, weight, price} = JSON.parse(storedData);
        this.orderId = orderId;
        this.weight = weight;
        this.price = price;
        this.getMySchemeList(this.current, this.orderId);
      }
    } else {
      this.getMySchemeList(this.current, this.orderId);
    }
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
      this.getMySchemeList(this.current, this.orderId);
    }, 1200);
  },
  methods: {

    // 页面数据
    getMySchemeList(current, orderId) {
      this.loading = true;
      getMySchemeList(current, orderId).then(response => {
        // 检查响应状态码是否为200
        if (response.code === 200) {
          if (current === 0) {
            this.schemeList = response.rows; // 如果是第一页，直接赋值
          } else {
            this.schemeList = this.schemeList.concat(response.rows); // 如果不是第一页，追加数据
          }
          this.total = response.total; // 如果需要，也可以获取总记录数
          if (this.schemeList.length === response.total) { // 没有更多数据
            this.loadingType = 2
            this.loadMore = 'noMore'; // 关闭加载动画
          } else {
            this.loadingType = 0 // 将loadingType归0重置
            this.loadMore = 'more'; // 还有更多数据
          }
          this.loadStatus.splice(this.current, 1, "loadmore")
          this.loading = false;
        }
      });
    },
    submitAudit(historyId, schemeName, materialPrice, productNum) {
      // 获取当前页面的路由信息
      const pages = getCurrentPages();
      console.log(pages)
      const currentPage = pages[pages.length - 1];
      const fromPage = pages[pages.length - 2]; // 前一个页面
      const fromPageRoute = 'pages/index'; // 默认跳转到首页

      // 假设orderId是当前页面的data中的一个变量
      const weight = this.weight;
      const price = materialPrice;
      // 存储数据到本地存储
      uni.setStorageSync('applicationData', JSON.stringify({
        historySchemeId: historyId,
        schemeName: schemeName,
        productNum: productNum,
        weight: weight,
        price: price,
        type: 'approval',
        fromPageRoute: fromPageRoute, // 存储前一个页面的路由
      }));
      // 跳转到下一个页面，并传递orderId参数
      uni.navigateTo({
        url: '/pages/myOrder/application', // 替换为你的目标页面路径
        success: function (res) {
          // 通过eventChannel发送数据
          res.eventChannel.emit('orderIdData', {
            historySchemeId: historyId,
            schemeName: schemeName,
            productNum: productNum,
            weight: weight,
            price: price,
            type: 'approval',
            fromPageRoute: fromPageRoute, // 存储前一个页面的路由
          });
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
        border-radius: 20rpx;
        /* 设置border-radius为10px */
        overflow: hidden;
        /* 防止子元素超出list的边界 */
        background: #fff;
        /*下边框*/
        box-shadow: 0 0 1px rgba(0, 0, 0, 0.1);
        padding: 10rpx 0;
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
            width: 27%;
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
