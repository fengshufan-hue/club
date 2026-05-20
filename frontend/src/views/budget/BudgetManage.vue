<template>
  <div>
    <el-card v-loading="loading">
      <div slot="header">
        <span>经费管理</span>
        <el-button type="primary" size="mini" style="float:right" @click="openDialog">添加记录</el-button>
      </div>
      <el-empty v-if="tableData.length === 0 && !loading" description="暂无经费记录"></el-empty>
      <el-table v-else :data="tableData" stripe>
        <el-table-column prop="clubName" label="社团" width="100"></el-table-column>
        <el-table-column prop="month" label="月份" width="100"></el-table-column>
        <el-table-column prop="totalBudget" label="总预算" width="100"></el-table-column>
        <el-table-column prop="usedAmount" label="已用" width="100"></el-table-column>
        <el-table-column prop="expenseItem" label="支出项目" width="120"></el-table-column>
        <el-table-column label="状态" width="80">
          <template slot-scope="scope">
            <el-tag :type="scope.row.status==='paid'?'success':'warning'" size="small">{{ scope.row.status==='paid'?'已支付':'未支付' }}</el-tag>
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
    <el-dialog title="添加经费记录" :visible.sync="dialogVisible" width="50%" @close="resetForm">
      <el-form :model="form" :rules="rules" ref="budgetForm" label-width="80px">
        <el-form-item label="社团名称">
          <el-input :value="clubName" disabled></el-input>
        </el-form-item>
        <el-form-item label="月份" prop="month"><el-input v-model="form.month"></el-input></el-form-item>
        <el-form-item label="总预算" prop="totalBudget"><el-input-number v-model="form.totalBudget" :min="0"></el-input-number></el-form-item>
        <el-form-item label="已用" prop="usedAmount"><el-input-number v-model="form.usedAmount" :min="0"></el-input-number></el-form-item>
        <el-form-item label="支出项目"><el-input v-model="form.expenseItem"></el-input></el-form-item>
        <el-form-item label="支付状态">
          <el-select v-model="form.status">
            <el-option label="未支付" value="unpaid"></el-option>
            <el-option label="已支付" value="paid"></el-option>
          </el-select>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="dialogVisible=false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">提交</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import request from '@/api/request'

export default {
  data() {
    return {
      tableData: [], dialogVisible: false, loading: false,
      form: { month: '', totalBudget: 0, usedAmount: 0, expenseItem: '', status: 'unpaid' },
      current: 1, size: 10, total: 0,
      rules: {
        month: [{ required: true, message: '请输入月份', trigger: 'blur' }],
        totalBudget: [{ required: true, message: '请输入总预算', trigger: 'blur' }]
      }
    }
  },
  computed: {
    clubName() {
      return JSON.parse(localStorage.getItem('userInfo') || '{}').clubName || ''
    }
  },
  mounted() { this.fetchData() },
  methods: {
    openDialog() { this.dialogVisible = true },
    resetForm() {
      this.form = { month: '', totalBudget: 0, usedAmount: 0, expenseItem: '', status: 'unpaid' }
      if (this.$refs.budgetForm) this.$refs.budgetForm.clearValidate()
    },
    async fetchData() {
      this.loading = true
      try {
        const res = await request.get('/budget/admin', { params: { current: this.current, size: this.size } })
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
      this.$refs.budgetForm.validate(async (valid) => {
        if (!valid) return
        try {
          this.form.clubName = this.clubName
          const res = await request.post('/budget/add', this.form)
          if (res.code === 200) { this.$message.success('添加成功'); this.dialogVisible = false; this.fetchData() }
          else this.$message.error(res.msg || '添加失败')
        } catch (e) { this.$message.error('网络异常') }
      })
    }
  }
}
</script>
