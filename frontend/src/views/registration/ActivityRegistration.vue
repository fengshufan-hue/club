<template>
  <div>
    <el-card v-loading="loading">
      <div slot="header">
        <span>活动报名</span>
        <el-button type="primary" size="mini" style="float:right" @click="openDialog">提交报名</el-button>
      </div>
      <el-empty v-if="tableData.length === 0 && !loading" description="暂无报名记录"></el-empty>
      <el-table v-else :data="tableData" stripe>
        <el-table-column prop="activityName" label="活动名称"></el-table-column>
        <el-table-column prop="clubName" label="社团名称" width="120"></el-table-column>
        <el-table-column prop="memberName" label="姓名" width="100"></el-table-column>
        <el-table-column label="状态" width="100">
          <template slot-scope="scope">
            <el-tag :type="statusType(scope.row.status)" size="small">{{ statusLabel(scope.row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="registerTime" label="报名时间" width="180"></el-table-column>
      </el-table>
      <div style="margin-top:12px;text-align:right">
        <el-pagination
          background layout="prev, pager, next, total, sizes"
          :current-page="current" :page-size="size" :total="total"
          :page-sizes="[10, 20, 50]"
          @current-change="handlePageChange"
          @size-change="handleSizeChange">
        </el-pagination>
      </div>
    </el-card>
    <el-dialog title="提交活动报名" :visible.sync="dialogVisible" width="50%" @close="resetForm">
      <el-form :model="form" :rules="rules" ref="regForm" label-width="80px">
        <el-form-item label="活动名称" prop="activityName"><el-input v-model="form.activityName"></el-input></el-form-item>
        <el-form-item label="电话" prop="phoneNum"><el-input v-model="form.phoneNum"></el-input></el-form-item>
        <el-form-item label="原因" prop="reason"><el-input type="textarea" v-model="form.reason" :rows="3"></el-input></el-form-item>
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
      tableData: [], dialogVisible: false, submitting: false, loading: false,
      form: { activityName: '', phoneNum: '', reason: '' },
      current: 1, size: 10, total: 0,
      rules: {
        activityName: [{ required: true, message: '请输入活动名称', trigger: 'blur' }],
        phoneNum: [{ required: true, message: '请输入电话', trigger: 'blur' }],
        reason: [{ required: true, message: '请输入原因', trigger: 'blur' }]
      }
    }
  },
  mounted() { this.fetchData() },
  methods: {
    statusLabel(s) { return { pending: '待审核', approved: '已通过', rejected: '已拒绝' }[s] || s },
    statusType(s) { return { pending: 'warning', approved: 'success', rejected: 'danger' }[s] || 'info' },
    openDialog() { this.dialogVisible = true },
    resetForm() {
      this.form = { activityName: '', phoneNum: '', reason: '' }
      if (this.$refs.regForm) this.$refs.regForm.clearValidate()
    },
    async fetchData() {
      this.loading = true
      try {
        const user = JSON.parse(localStorage.getItem('userInfo') || '{}')
        const memberId = (user.user || user).memberId || ''
        const res = await request.get(`/registration/member/${memberId}`, { params: { current: this.current, size: this.size } })
        if (res.code === 200) {
          this.tableData = res.data.records || []
          this.total = res.data.total || 0
        }
      } catch (e) { console.error(e) }
      finally { this.loading = false }
    },
    handlePageChange(page) { this.current = page; this.fetchData() },
    handleSizeChange(size) { this.size = size; this.current = 1; this.fetchData() },
    async handleSubmit() {
      this.$refs.regForm.validate(async (valid) => {
        if (!valid) return
        this.submitting = true
        try {
          const user = JSON.parse(localStorage.getItem('userInfo') || '{}')
          const userInfo = user.user || user
          this.form.memberName = userInfo.memberName || ''
          const res = await request.post('/registration/add', this.form)
          if (res.code === 200) { this.$message.success('报名成功'); this.dialogVisible = false; this.fetchData() }
          else this.$message.error(res.msg || '报名失败')
        } catch (e) { this.$message.error('网络异常，请检查网络连接') }
        finally { this.submitting = false }
      })
    }
  }
}
</script>
