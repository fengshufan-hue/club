<template>
  <div>
    <el-card v-loading="loading">
      <div slot="header">
        <span>{{ pageTitle }}</span>
        <el-button v-if="role==='member'" type="primary" size="mini" style="float:right" @click="openDialog">提交申请</el-button>
      </div>
      <el-empty v-if="tableData.length === 0 && !loading" :description="emptyText"></el-empty>
      <el-table v-else :data="tableData" stripe>
        <el-table-column prop="memberName" label="申请人" width="100"></el-table-column>
        <el-table-column prop="currentVenue" label="当前场地" width="100"></el-table-column>
        <el-table-column prop="targetVenue" label="目标场地" width="100"></el-table-column>
        <el-table-column prop="currentDate" label="当前日期" width="110"></el-table-column>
        <el-table-column prop="targetDate" label="目标日期" width="110"></el-table-column>
        <el-table-column label="状态" width="120">
          <template slot-scope="scope">
            <el-tag :type="stateType(scope.row.state)" size="small">{{ stateLabel(scope.row.state) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="applyTime" label="申请时间" width="160"></el-table-column>
        <el-table-column label="操作" width="150">
          <template slot-scope="scope">
            <el-button v-if="role==='advisor' && scope.row.state==='pending_advisor'" type="success" size="mini" @click="review(scope.row, 'pending_admin')">通过</el-button>
            <el-button v-if="role==='advisor' && scope.row.state==='pending_advisor'" type="danger" size="mini" @click="review(scope.row, 'rejected')">拒绝</el-button>
            <el-button v-if="role==='clubAdmin' && scope.row.state==='pending_admin'" type="success" size="mini" @click="review(scope.row, 'approved')">通过</el-button>
            <el-button v-if="role==='clubAdmin' && scope.row.state==='pending_admin'" type="danger" size="mini" @click="review(scope.row, 'rejected')">拒绝</el-button>
          </template>
        </el-table-column>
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
    <el-dialog title="提交场地审批申请" :visible.sync="dialogVisible" width="50%" @close="resetForm">
      <el-form :model="form" :rules="rules" ref="venueForm" label-width="90px">
        <el-form-item label="当前场地" prop="currentVenue"><el-input v-model="form.currentVenue"></el-input></el-form-item>
        <el-form-item label="当前日期" prop="currentDate">
          <el-date-picker v-model="form.currentDate" type="date" value-format="yyyy-MM-dd" placeholder="选择日期" style="width:100%"></el-date-picker>
        </el-form-item>
        <el-form-item label="目标场地" prop="targetVenue"><el-input v-model="form.targetVenue"></el-input></el-form-item>
        <el-form-item label="目标日期" prop="targetDate">
          <el-date-picker v-model="form.targetDate" type="date" value-format="yyyy-MM-dd" placeholder="选择日期" style="width:100%"></el-date-picker>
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
      tableData: [], dialogVisible: false, submitting: false, loading: false,
      form: { currentVenue: '', currentDate: '', targetVenue: '', targetDate: '' },
      current: 1, size: 10, total: 0,
      rules: {
        currentVenue: [{ required: true, message: '请输入当前场地', trigger: 'blur' }],
        currentDate: [{ required: true, message: '请选择当前日期', trigger: 'change' }],
        targetVenue: [{ required: true, message: '请输入目标场地', trigger: 'blur' }],
        targetDate: [{ required: true, message: '请选择目标日期', trigger: 'change' }]
      }
    }
  },
  computed: {
    role() { return JSON.parse(localStorage.getItem('userInfo') || '{}').role || '' },
    pageTitle() {
      return { member: '我的场地申请', advisor: '场地审批（指导审核）', clubAdmin: '场地审批（管理审核）' }[this.role] || '场地审批'
    },
    emptyText() {
      return { member: '暂无申请记录', advisor: '暂无待审核申请', clubAdmin: '暂无待审核申请' }[this.role] || '暂无数据'
    },
    apiUrl() {
      return { member: '/venueApproval/member', advisor: '/venueApproval/advisor', clubAdmin: '/venueApproval/admin' }[this.role] || '/venueApproval/advisor'
    }
  },
  mounted() { this.fetchData() },
  methods: {
    stateLabel(s) {
      const map = { pending_advisor: '待指导审核', pending_admin: '待管理审核', approved: '已通过', rejected: '已拒绝' }
      return map[s] || s
    },
    stateType(s) {
      const map = { pending_advisor: 'warning', pending_admin: 'info', approved: 'success', rejected: 'danger' }
      return map[s] || 'info'
    },
    openDialog() { this.dialogVisible = true },
    resetForm() {
      this.form = { currentVenue: '', currentDate: '', targetVenue: '', targetDate: '' }
      if (this.$refs.venueForm) this.$refs.venueForm.clearValidate()
    },
    async fetchData() {
      this.loading = true
      try {
        const res = await request.get(this.apiUrl, { params: { current: this.current, size: this.size } })
        if (res.code === 200) {
          this.tableData = res.data.records || []
          this.total = res.data.total || 0
        }
      } catch (e) {
        console.error(e)
      } finally {
        this.loading = false
      }
    },
    handlePageChange(page) { this.current = page; this.fetchData() },
    handleSizeChange(size) { this.size = size; this.current = 1; this.fetchData() },
    async handleSubmit() {
      this.$refs.venueForm.validate(async (valid) => {
        if (!valid) return
        this.submitting = true
        try {
          const res = await request.post('/venueApproval/add', this.form)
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
    },
    async review(row, state) {
      const url = this.role === 'advisor' ? '/venueApproval/advisorReview' : '/venueApproval/adminReview'
      try {
        const res = await request.put(url, { approvalId: row.approvalId, state })
        if (res.code === 200) { this.$message.success('审核成功'); this.fetchData() }
        else this.$message.error(res.msg || '审核失败')
      } catch (e) {
        this.$message.error('网络异常')
      }
    }
  }
}
</script>
