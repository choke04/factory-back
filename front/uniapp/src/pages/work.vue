<template>
  <view class="container">
    <BsHeader custom-back/>

    <u-picker ref="uPicker" keyName="label"></u-picker>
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
                <text class="ml-2">
                  <text v-if="item.flowStatus === 'waiting'" class="text-waiting">待审核</text>
                  <text v-else-if="item.flowStatus === 'draft'" class="text-draft">草稿</text>
                  <text v-else-if="item.flowStatus === 'finish'" class="text-finish">审核通过</text>
                  <text v-else-if="item.flowStatus === 'back'" class="text-back">退回</text>
                  <text v-else-if="item.flowStatus === 'invalid'" class="text-invalid">作废</text>
                  <text v-else-if="item.flowStatus === 'termination'" class="text-termination">终止</text>
                  <text v-else-if="item.flowStatus === 'cancel'" class="text-cancel">已撤销</text>
                  <text v-else class="text-muted">未知状态</text>
                </text>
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
import {listMyApplicantInfo} from "@/api/myApplicant/myApplicant";
import {deleteByInstanceIds, cancelProcessApply} from "@/api/workflow/instance/index";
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
      pageLoading: true, // 页面加载状态
      loadMore: 'more', // 加载更多状态
      loadStatus: ['loadmore'], // 用于存储加载状态
      loadingType: 0,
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
  onShow() {
    // 每次页面显示时调用
    this.refreshPage();
  },
  // 触底加载
  onReachBottom() {
    if (this.loadingType !== 0) { // loadingType!=0;直接返回
      return false
    }
    this.loadingType = 1
    this.loadMore = 'loading'; // 显示加载动画
    this.queryParams.pageNum++;
    listMyApplicantInfo(this.current).then(response => {
      if (response.code === 200) {
        if (this.listData.length === response.total) { // 没有数据
          this.loadingType = 2
          this.loadMore = 'noMore'; // 关闭加载动画
          return false
        }
        let resData = response.rows || [];
        for (var i = 0; i < resData.length; i++) {
          this.listData = this.listData.concat(resData[i]) // 将数据拼接在一起
        }
        this.loadingType = 0 // 将loadingType归0重置
        this.loadMore = 'noMore'; // 关闭加载动画
      }
    })
  },
  methods: {
    refreshPage() {
      // 刷新页面的逻辑
      console.log('页面已刷新');
      // 例如，重新获取数据
      this.getOrderList(this.current);
    },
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
      this.loading = true;
      uni.showModal({
        title: '确认操作', // 对话框标题
        content: '是否确认删除？', // 对话框内容
        showCancel: true, // 是否显示取消按钮
        success: async (res) => {
          if (res.confirm) {
            console.log('用户点击了“确定”按钮');
            //删除单项数据
            deleteByInstanceIds(item.id).then(res => {
              if (res.code === 200) {
                uni.showToast({
                  title: '删除成功',
                  icon: 'success',
                  duration: 2000
                });
                console.log(`删除项目:`, item);
                this.getOrderList(this.current);
              } else {
                uni.showToast({
                  title: '删除失败',
                  icon: 'fail',
                  duration: 2000
                });
              }
            })
          } else if (res.cancel) {
            console.log('用户点击了“取消”按钮');
            this.loading = false;
          }
        },
        complete: () => {
          this.loading = false;
        }
      });
    },
    handleCancelProcessApply(businessId) {
      this.loading = true;
      uni.showModal({
        title: '确认操作', // 对话框标题
        content: '是否确认撤销当前单据？', // 对话框内容
        showCancel: true, // 是否显示取消按钮
        success: async (res) => {
          if (res.confirm) {
            console.log('用户点击了“确定”按钮');
            //撤销当前单据
            let data = {
              businessId: businessId,
              message: '申请人撤销流程！'
            }
            cancelProcessApply(data).then(res => {
              if (res.code === 200) {
                uni.showToast({
                  title: '撤销成功',
                  icon: 'success',
                  duration: 2000
                });
                this.loading = false;
                this.getOrderList(this.current);
              } else {
                uni.showToast({
                  title: '撤销失败',
                  icon: 'fail',
                  duration: 2000
                });
              }
            })
          } else if (res.cancel) {
            console.log('用户点击了“取消”按钮');
            this.loading = false;
          }
        },
        complete: () => {
          this.loading = false;
        }
      });
    },
    handleOuterClick(item) {
      this.handleOpen(item, 'view');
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
          this.pageLoading = false;
          uni.stopPullDownRefresh() //结束下拉刷新
          if (this.listData.length == response.total) { // 没有数据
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
/* 待审核 */
.text-waiting {
  color: #f0ad4e; /* 橙色 */
}

/* 草稿 */
.text-draft {
  color: #CCCCCC; /* 灰色 */
}

/* 审核通过 */
.text-finish {
  color: #5cb85c; /* 绿色 */
}

/* 退回 */
.text-back {
  color: #337ab7; /* 蓝色 */
}

/* 作废 */
.text-invalid {
  color: #d9534f; /* 红色 */
}

/* 终止 */
.text-termination {
  color: #8467d1; /* 紫色 */
}

/* 已撤销 */
.text-cancel {
  color: #5bc0de; /* 青色 */
}

/* 未知状态 */
.text-muted {
  color: #6c757d; /* 灰色 */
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
