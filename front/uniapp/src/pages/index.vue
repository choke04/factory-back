<template>
  <view class="container">
    <u-picker ref="uPicker" keyName="label"></u-picker>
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
                <text class="text-grey1">合同金额：</text>
                <text class="ml-2">{{ item.contractAmount }} 元</text>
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
    this.current += 1
    // 重新获取列表数据
    this.getOrderList(this.current);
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
      this.getOrderList(this.current);
    }, 1200);
  },
  methods: {
    parseTime,
    // 打开链接
    openLink(url) {
      //截取url最后一个.后的数据作为类型名称
      let typeName = url.substring(url.lastIndexOf('.') + 1);
      console.log('e =====> 预览', url, 'typeName', typeName);
      //支持预览的文件类型
      //微信小程序
      let fileType = ['doc', 'xls', 'ppt', 'pdf', 'docx', 'xlsx', 'pptx'];
      if (!fileType.includes(typeName)) {
        return uni.showToast({
          title: '不支持预览当前文件类型',
          icon: 'none'
        })
      }
      uni.showLoading({
        title: '加载中',
        mask: true
      })
      //下载文件资源到本地
      uni.downloadFile({
        url: url,
        success: function (res) {
          console.log('downloadFile ==> ', res)
          uni.hideLoading();
          var filePath = res.tempFilePath;
          if (!fileType.includes(typeName)) {
            return false;
          }
          uni.showLoading({
            title: '正在打开',
            mask: true
          })
          // 新开页面打开文档，支持格式：doc, xls, ppt, pdf, docx, xlsx, pptx。
          uni.openDocument({
            filePath: filePath,
            fileType: typeName,// 文件类型，指定文件类型打开文件，有效值 doc, xls, ppt, pdf, docx, xlsx, pptx
            // showMenu: true, // 允许出现分享功能
            success: res => {
              uni.hideLoading();
              console.log('打开文档成功', res);
            },
            fail: openError => {
              uni.hideLoading();
              console.log('fail:' + JSON.stringify(openError));
            }
          });
        },
        fail: function (err) {
          uni.hideLoading();
          console.log('fail:' + JSON.stringify(err));
        }
      });
    },
    // 页面数据
    getOrderList(current) {
      this.loading = true;
      getMyOrderList(current).then(response => {
        // 检查响应状态码是否为200
        if (response.code === 200) {
          let resData = response.rows || [];
          for (let i = 0; i < resData.length; i++) {
            this.orderList = this.orderList.concat(resData[i]) // 将数据拼接在一起
          }
          this.total = response.total; // 如果需要，也可以获取总记录数
          // console.log('订单列表已更新', this.orderList);
          if (this.orderList.length === response.total) { // 没有数据
            this.loadingType = 2
            this.loadMore = 'noMore'; // 关闭加载动画
          } else {
            this.loadingType = 0 // 将loadingType归0重置
            this.loadMore = 'more'; // 还有更多数据
          }
          this.loading = false;
          //如果orderList中的attachmentUrl是逗号拼接的数据，将其转换为数组
          this.orderList.forEach(item => {
            if (item.attachmentUrl) {
              item.attachmentUrlList = item.attachmentUrl.split(','); // 将attachmentUrl转换为数组
            }
          });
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
