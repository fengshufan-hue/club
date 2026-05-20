<template>
  <div>
    <el-card v-loading="loading">
      <div slot="header">
        <span>活动结果管理</span>
        <el-button type="primary" size="mini" style="float:right" @click="openDialog">提交结果</el-button>
      </div>
      <el-empty v-if="tableData.length === 0 && !loading" description="暂无活动结果"></el-empty>
      <el-table v-else :data="tableData" stripe>
        <el-table-column prop="applicationId" label="申请编号" width="100"></el-table-column>
        <el-table-column label="状态" width="100">
          <template slot-scope="scope">
            <el-tag :type="statusType(scope.row.resultStatus)" size="small">{{ statusLabel(scope.row.resultStatus) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="finishTime" label="完成时间" width="180"></el-table-column>
        <el-table-column prop="resultDescription" label="情况描述"></el-table-column>
      </el-table>
    </el-card>
    <el-dialog title="提交活动结果" :visible.sync="dialogVisible" width="50%" @close="resetForm">
      <el-form :model="form" :rules="rules" ref="resultForm" label-width="80px">
        <el-form-item label="申请编号" prop="applicationId">
          <el-input-number v-model="form.applicationId" :min="1" style="width:100%"></el-input-number>
        </el-form-item>
        <el-form-item label="状态" prop="resultStatus">
          <el-select v-model="form.resultStatus" style="width:100%">
            <el-option label="已完成" value="completed"></el-option>
            <el-option label="已取消" value="cancelled"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="描述" prop="resultDescription">
          <el-input type="textarea" v-model="form.resultDescription" :rows="4"></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="dialogVisible=false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">提交</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import request from '@/api/request'

export default {
  data() {
    return {
      tableData: [],
      dialogVisible: false,
      form: { applicationId: undefined, resultStatus: '', resultDescription: '' },
      submitting: false,
      loading: false,
      rules: {
        applicationId: [{ required: true, message: '请输入申请编号', trigger: 'blur' }],
        resultStatus: [{ required: true, message: '请选择状态', trigger: 'change' }],
        resultDescription: [{ required: true, message: '请输入描述', trigger: 'blur' }]
      }
    }
  },
  mounted() { this.fetchData() },
  methods: {
    statusLabel(s) { return { completed: '已完成', cancelled: '已取消' }[s] || s },
    statusType(s) { return { completed: 'success', cancelled: 'danger' }[s] || 'info' },
    openDialog() { this.dialogVisible = true },
    resetForm() {
      this.form = { applicationId: undefined, resultStatus: '', resultDescription: '' }
      if (this.$refs.resultForm) this.$refs.resultForm.clearValidate()
    },
    async fetchData() {
      this.loading = true
      try {
        const res = await request.get('/activity/result', { params: { current: 1, size: 50 } })
        if (res.code === 200) {
          this.tableData = res.data.records || []
        }
      } catch (e) {
        console.error(e)
      } finally {
        this.loading = false
      }
    },
    async handleSubmit() {
      this.$refs.resultForm.validate(async (valid) => {
        if (!valid) return
        this.submitting = true
        try {
          const res = await request.post('/activity/result', this.form)
          if (res.code === 200) {
            this.$message.success('提交成功')
            this.dialogVisible = false
            this.fetchData()
          } else {
            this.$message.error(res.msg || '提交失败')
          }
        } catch (e) {
          this.$message.error('网络异常，请检查网络连接')
        } finally {
          this.submitting = false
        }
      })
    }
  }
}
</script>
