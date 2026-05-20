<template>
  <div>
    <el-card v-loading="loading">
      <div slot="header"><span>活动报名管理</span></div>
      <el-empty v-if="tableData.length === 0 && !loading" description="暂无报名记录"></el-empty>
      <el-table v-else :data="tableData" stripe>
        <el-table-column prop="activityName" label="活动名称"></el-table-column>
        <el-table-column prop="memberName" label="姓名" width="100"></el-table-column>
        <el-table-column prop="phoneNum" label="电话" width="120"></el-table-column>
        <el-table-column label="状态" width="100">
          <template slot-scope="scope">
            <el-tag :type="statusType(scope.row.status)" size="small">{{ statusLabel(scope.row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template slot-scope="scope">
            <el-button type="success" size="mini" @click="updateStatus(scope.row, 'approved')">通过</el-button>
            <el-button type="danger" size="mini" @click="updateStatus(scope.row, 'rejected')">拒绝</el-button>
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
  </div>
</template>

<script>
import request from '@/api/request'

export default {
  data() { return { tableData: [], current: 1, size: 10, total: 0, loading: false } },
  mounted() { this.fetchData() },
  methods: {
    statusLabel(s) { return { pending: '待审核', approved: '已通过', rejected: '已拒绝' }[s] || s },
    statusType(s) { return { pending: 'warning', approved: 'success', rejected: 'danger' }[s] || 'info' },
    async fetchData() {
      this.loading = true
      try {
        const res = await request.get('/registration/admin', { params: { current: this.current, size: this.size } })
        if (res.code === 200) {
          this.tableData = res.data.records || []
          this.total = res.data.total || 0
        }
      } catch (e) { console.error(e) }
      finally { this.loading = false }
    },
    handlePageChange(page) { this.current = page; this.fetchData() },
    handleSizeChange(size) { this.size = size; this.current = 1; this.fetchData() },
    async updateStatus(row, status) {
      try {
        const res = await request.put('/registration/status', { registrationId: row.registrationId, status })
        if (res.code === 200) { this.$message.success('操作成功'); this.fetchData() }
        else this.$message.error(res.msg || '操作失败')
      } catch (e) { this.$message.error('网络异常') }
    }
  }
}
</script>
