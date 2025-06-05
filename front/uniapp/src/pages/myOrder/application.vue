<template>
	<div class="p-2">
		<view class="pwd-retrieve-container">
			<uni-forms ref="form" :model="application" label-width="80px" class="form-container" :rules="rules">
				<uni-forms-item name="applicationId" v-show="false">
					<uni-easyinput type="text" v-model="application.applicationId" />
				</uni-forms-item>
				<uni-forms-item name="applicantNum" label="申请数量" required>
					<uni-easyinput type="digit" v-model="application.applicantNum" placeholder="请输入申请数量" />
				</uni-forms-item>
				<uni-forms-item name="applicantWeight" label="单件重量" required>
					<uni-easyinput type="digit" v-model="application.applicantWeight" placeholder="请确认单件重量" />
				</uni-forms-item>
				<uni-forms-item name="historySchemeId" v-show="false">
					<uni-easyinput type="text" v-model="application.historySchemeId" />
				</uni-forms-item>
				<uni-forms-item name="schemeName" label="当前流程" required>
					<uni-easyinput type="text" v-model="application.schemeName" placeholder="请确认当前流程" />
				</uni-forms-item>
				<uni-forms-item name="applicantOssId" label="上传凭证" required>
					<uni-upload :file-list="fileList" :limit="1" :auto-upload="false" @on-change="onUploadChange"
						@on-remove="onUploadRemove" class="upload-container">
						<view class="upload-button">
							<button type="primary" class="upload-btn">
								<uni-icons type="image" size="15" color="#fff"></uni-icons>
								上传图片
							</button>
						</view>
					</uni-upload>
				</uni-forms-item>
			</uni-forms>
			<view class="button-container">
				<button type="primary" @click="submit('draft')" :loading="loading">暂存</button>
				<button type="primary" @click="submit('submit')" :loading="loading">提交</button>
				<button type="default" @click="goBack()" style="float: right">返回</button>
			</view>
		</view>
	</div>
</template>


<script>
	import {
		addAgentInfo
	} from "@/api/system/agentInfo/index";
	import {
		startWorkFlow,completeTask
	} from "@/api/workflow/task/index";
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
				application: {
					applicationId: null,
					applicantNum: 1,
					historySchemeId: null, // 用于存储historySchemeId
					applicantWeight: 0, // 用于存储weight
					schemeName: null,
					applicantOssId: null,
					applicantTotalWeight: null,
				}, // 用于存储申请信息
				submitFormData: {
					businessId: '',
					flowCode: '',
					variables: {},
				},
				formCS: {
					taskId: null,
					message: null,
					variables: {},
					messageType: ['1'],
					flowCopyList: [],
				},
				flowCode: '',
				type: '',
				loading: false,
				rules: {
					applicantNum: {
						rules: [{
							required: true,
							errorMessage: '申请数量不能为空',
						}]
					},
					applicantWeight: {
						rules: [{
							required: true,
							errorMessage: '单件重量不能为空'
						}]
					},
					schemeName: {
						rules: [{
							required: true,
							errorMessage: '当前流程不能为空'
						}]
					},
					// applicantOssId: {
					// 	rules: [{
					// 		required: true,
					// 		errorMessage: '凭证不能为空'
					// 	}]
					// }
				}
			};
		},
		onLoad: function() {
			const eventChannel = this.getOpenerEventChannel();
			eventChannel.on('orderIdData', (data) => {
				this.application.historySchemeId = data.historySchemeId;
				this.application.schemeName = data.schemeName;
				this.application.applicantWeight = data.weight;
				this.type = data.type;
			});
			// 如果页面刷新，从localStorage中读取参数
			if (!this.historySchemeId) {
				const storedData = uni.getStorageSync('applicationData');
				if (storedData) {
					const {
						historySchemeId,
						schemeName,
						type,
						weight
					} = JSON.parse(storedData);
					this.application.historySchemeId = historySchemeId;
					this.application.schemeName = schemeName;
					this.application.applicantWeight = weight;
					this.type = type;
				}
			}
		},
		methods: {
			async submit(type) {
				this.loading = true;
				try {
					// 验证表单
					const valid = await this.$refs.form.validate();
					console.log("表单验证：", valid)
					if (valid.applicantNum <= 0) {
						uni.showToast({
							title: '申请数量必须大于0',
							icon: 'none'
						});
						return;
					}
					if (!valid) {
						uni.showToast({
							title: '表单验证失败',
							icon: 'none'
						});
						return;
					}
					// 准备提交的数据
					const submitData = {
						...this.application
					};
					if (type === 'draft') {
						submitData.auditStatus = 'draft';
					} else {
						submitData.auditStatus = 'submit';
					}
					// 调用接口
					let response;

					if (this.application.applicationId) {
						response = await updateAgentInfo(submitData);
					} else {
						response = await addAgentInfo(submitData);
					}

					const returnData = response.data
					// 如果提交成功，可以跳转到其他页面或刷新当前页面
					if (type === 'submit') {
						// uni.navigateBack();
						if ((returnData.auditStatus === 'draft' && (this.flowCode === '' || this.flowCode ===
								null)) || this.type === 'add') {
							this.submitFormData.flowCode = 'product';
							await submitFlow(returnData,this.submitFormData,this.submitFormData.flowCode);
							return;
						}
						if (this.flowCode === '' || this.flowCode === null) {
							this.submitFormData.flowCode = 'xx';
						}
						await handleStartWorkFlow(response.data,this.submitFormData,this.submitFormData.flowCode);
					}
				} catch (error) {
					console.error(error);
					uni.showToast({
						title: "提交失败",
						icon: 'none'
					});
				} finally {
					this.loading = false;
				}
			},

			goBack() {
				uni.navigateBack();
			},
			onUploadChange(event) {
				this.fileList = event.tempFiles;
				// 可以在这里处理文件上传逻辑
			},
			onUploadRemove(event) {
				this.fileList = this.fileList.filter(file => file.url !== event.url);
			},
		}
	}
	const submitFlow = (returnData,submitFormData,flowCode) => {
		handleStartWorkFlow(returnData,submitFormData,flowCode);
	};

	const handleStartWorkFlow = async (data,submitFormData,flowCode) => {
		try {
			console.log("jinruzuihouyibu")
			console.log("data",data)
			console.log("submitFormData",submitFormData)
			submitFormData.flowCode = flowCode;
			submitFormData.businessId = data.applicantId;
			const taskVariables = {
				historySchemeId: data.historySchemeId,
			};
			submitFormData.variables = taskVariables;
			const response = await startWorkFlow(submitFormData);
			console.log(response,"wuivdhv")
			const returnData = response.data; // 获取返回的数据
			await handleCompleteTask(returnData,taskVariables);
		} catch (error) {
			console.error(error);
		}
	};

	const handleCompleteTask = async (returnData,taskVariables) => {
		try {
			const formCS = {
				taskId: returnData.taskId,
				variables: taskVariables,
				messageType: ['1'],
				flowCopyList: []
			};
			await completeTask(formCS);
			uni.showToast({
				title: '操作成功',
				icon: 'success'
			});
			uni.navigateBack();
		} catch (error) {
			console.error(error);
			uni.showToast({
				title: '操作失败',
				icon: 'none'
			});
		}
	};
</script>

<style scoped>
	.pwd-retrieve-container {
		padding: 20px;
		background-color: #fff;
		border-radius: 8px;
		box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
	}

	.form-container {
		margin-bottom: 20px;
	}

	.button-container {
		display: flex;
		justify-content: space-between;
		align-items: center;
	}

	button {
		margin: 0 20px;
		padding: 0 20px;
		font-size: 15px;
		border-radius: 4px;
	}

	button[type="primary"] {
		background-color: #1890ff;
		color: #fff;
	}

	button[type="default"] {
		background-color: #fff;
		color: #333;
		border: 1px solid #dcdfe6;
	}

	.upload-container {
		display: flex;
		align-items: center;
	}

	.upload-button {
		display: flex;
		align-items: center;
	}

	.upload-button button {
		margin-left: 0px;
		/* 调整按钮与标签的间距 */
	}
</style>