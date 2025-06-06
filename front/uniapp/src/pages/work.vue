<template>
  <view class="container">
    <BsHeader :title="title" @back="handleBack" custom-back />

    <u-picker :show="pickerShow" ref="uPicker" :columns="pickerRange" keyName="label" @confirm="confirm"
      @cancel="cancel" @change="changeHandler"></u-picker>
    <view class="px-1 list-card">
      <LeeLoading color="#fff" :show="pageLoading"></LeeLoading>
      <view class="list">
        <u-line color="#e5e5e5" style="padding: 10rpx;"></u-line>
        <view class="" v-if="listData && listData.length > 0">
          <view class="mt-3 list-item" v-for="(item, index) in listData" :key="index">
            <view class="content-item" @click="handleOuterClick(item)">
              <view class="texts flex">
                <text class="text-grey1">合同编号</text>
                <text class="ml-2">{{ item.contractNumber }}</text>
              </view>
              <view class="texts flex">
                <text class="text-grey1">产品名称</text>
                <text class="ml-2">{{ item.productName }}</text>
              </view>
              <view class="texts flex">
                <text class="text-grey1">任务名称</text>
                <text class="ml-2">{{ item.schemeName }}</text>
              </view>
              <view class="texts flex">
                <text class="text-grey1">申请数量</text>
                <text class="ml-2">{{ item.applicantNum }}</text>
              </view>
              <view class="texts flex">
                <text class="text-grey1">流程状态</text>
                <text class="ml-2">{{ item.flowStatus }}</text>
              </view>
            </view>
            <view class="slot-box u-flex-justify">
              <view class="button-group">
                <button type="primary" size="small" @click="handleOpen(item, 'update')"
                  v-if="item.flowStatus === 'draft' || item.flowStatus === 'cancel' || item.flowStatus === 'back'"
                  class="button">
                  编辑
                </button>
                <button type="primary" size="small" @click="handleDelete(item)"
                  v-if="item.flowStatus === 'draft' || item.flowStatus === 'cancel' || item.flowStatus === 'back'"
                  class="button">
                  删除
                </button>
                <button type="default" size="small" @click="handleOpen(item, 'view')" class="button">
                  查看
                </button>
                <button type="warn" size="small" @click="handleCancelProcessApply(item.businessId)"
                  v-if="item.flowStatus === 'waiting'" class="button">
                  撤销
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
      <uni-load-more v-if="listData && listData.length > 0" :status="loadMore"></uni-load-more>
    </view>
  </view>
</template>

<script>
import { listMyApplicantInfo } from "@/api/myApplicant/myApplicant";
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
      listData: [], // 用于存储我发起的任务列表
      loadStatus: ['loadmore'], // 用于存储加载状态
      current: 0, // 当前加载的页码
      RouterJumpVo: {
        businessId: null,
        taskId: null,
        type: null,
        formCustom: null,
        formPath: null,
      }
    };
  },
  onLoad() {
    this.getOrderList(this.current);
  },
  methods: {

    handleOpen(item, type) {
      //跳转到application.vue页面
      uni.setStorageSync('applicationData', JSON.stringify({
        businessId: item.businessId,
        taskId: item.id,
        type: type,
        formCustom: item.formCustom,
        formPath: item.formPath
      }));
      uni.navigateTo({
        url: '/pages/myOrder/application',
        success: function (res) {
          // 通过eventChannel发送数据
          res.eventChannel.emit('orderIdData', {
            businessId: item.businessId,
            taskId: item.id,
            type: type,
            formCustom: item.formCustom,
            formPath: item.formPath
          });
        }.bind(this),
        fail: function (err) {
          console.log('跳转失败', err);
        }
      });
    },
    handleBack() {
      console.log('返回上一页');
      uni.navigateBack();
    },
    handleDelete(item) {
      console.log(`删除项目:`, item);
    },
    handleCancelProcessApply(businessId) {
      console.log(`撤销流程申请，业务ID: ${businessId}`);
    },
    handleOuterClick(item) {
      console.log(`外部点击，项目:`, item);
    },
    handleDownClick(item) {
      console.log(`内部点击，项目:`, item);
    },


    // 触底懒加载
    reachBottom() {
      this.loadStatus.splice(this.current, 1, "loading")
      setTimeout(() => {
        this.getOrderList(this.current);
      }, 1200);
    },
    // 页面数据
    getOrderList(current) {
      listMyApplicantInfo(current).then(response => {
        // 检查响应状态码是否为200
        if (response.code === 200) {
          console.log(response)
          this.listData = response.rows; // 将订单列表赋值给orderList
          this.total = response.total; // 如果需要，也可以获取总记录数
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
            width: 20%;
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