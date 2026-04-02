<template>
	<div>
		<el-dialog class="edit_form" v-model="formVisible" :title="formType=='info'?'查看'+formName:(formType=='edit'?'修改'+formName:'新增'+formName)" width="70%" destroy-on-close>
			<el-form ref="ruleFormRef" :model="form" label-width="120px">
				<el-row>
					<el-col :span="24">
						<el-form-item label="通知编号">
							<el-input v-model="form.tongzhibianhao" disabled></el-input>
						</el-form-item>
					</el-col>
					<el-col :span="24">
						<el-form-item label="账号">
							<el-input v-model="form.zhanghao" disabled></el-input>
						</el-form-item>
					</el-col>
					<el-col :span="24">
						<el-form-item label="手机">
							<el-input v-model="form.shouji" disabled></el-input>
						</el-form-item>
					</el-col>
					<el-col :span="24">
						<el-form-item label="通知类型">
							<el-input v-model="form.sendType" disabled></el-input>
						</el-form-item>
					</el-col>
					<el-col :span="24">
						<el-form-item label="发送状态">
							<el-input v-model="form.sendStatus" disabled></el-input>
						</el-form-item>
					</el-col>
					<el-col :span="24">
						<el-form-item label="重试次数">
							<el-input v-model="form.retryCount" disabled></el-input>
						</el-form-item>
					</el-col>
					<el-col :span="24">
						<el-form-item label="最后发送时间">
							<el-input v-model="form.lastSendTime" disabled></el-input>
						</el-form-item>
					</el-col>
					<el-col :span="24">
						<el-form-item label="错误信息">
							<el-input v-model="form.errorMessage" type="textarea" disabled></el-input>
						</el-form-item>
					</el-col>
				</el-row>
			</el-form>
			<template #footer>
				<span class="dialog-footer">
					<el-button @click="formVisible=false">取消</el-button>
				</span>
			</template>
		</el-dialog>
	</div>
</template>

<script setup>
	import {
		ref,
		defineEmits,
		getCurrentInstance,
		nextTick,
	} from 'vue';
	const emit = defineEmits(['formModelChange'])
	const context = getCurrentInstance()?.appContext.config.globalProperties;
	const form = ref({})
	const tableName = 'tongzhisendrecord'
	const formName = '通知发送记录'
	const formVisible = ref(false)
	const formType = ref('add')
	const ruleFormRef = ref(null)
	const init = (id=null,type='add') => {
		formType.value = type
		if(id){
			context.$http({
				url: `${tableName}/info/${id}`,
				method: 'get'
			}).then(res => {
				form.value = JSON.parse(JSON.stringify(res.data.data))
				formVisible.value = true
			})
		}else{
			form.value = {}
			formVisible.value = true
		}
	}
	//声明父级调用
	defineExpose({
		init
	})
</script>

<style>
</style>
