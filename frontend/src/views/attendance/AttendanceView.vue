<template>
  <div>
    <el-card v-loading="loading">
      <div slot="header"><span>{{ pageTitle }}</span></div>
      <el-empty v-if="tableData.length === 0 && !loading" description="暂无考勤记录"></el-empty>
      <el-table v-else :data="tableData" stripe>
        <el-table-column prop="memberName" label="成员姓名" width="100"></el-table-column>
        <el-table-column prop="activityName" label="活动名称"></el-table-column>
        <el-table-column label="状态" width="100">
          <template slot-scope="scope">
            <el-tag :type="attTag(scope.row.status)" size="small">{{ attLabel(scope.row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="attendanceTime" label="考勤时间" width="180"></el-table-column>
        <el-table-column prop="recorder" label="记录人" width="100"></el-table-column>
        <el-table-column prop="reason" label="备注"></el-table-column>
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
  data() { return { tableData: [], current: 1, size: 10, total: 0, loading: false, isMember: false } },
  computed: {
    pageTitle() { return this.isMember ? '我的考勤记录' : '考勤记录' }
  },
  mounted() { this.fetchData() },
  methods: {
    attLabel(s) { return { present: '出勤', absent: '缺勤', late: '迟到' }[s] || s },
    attTag(s) { return { present: 'success', absent: 'danger', late: 'warning' }[s] || 'info' },
    async fetchData() {
      this.loading = true
      const data = JSON.parse(localStorage.getItem('userInfo') || '{}')
      const role = data.role || ''
      const userInfo = data.user || data

      try {
        if (role === 'member') {
          this.isMember = true
          const memberId = userInfo.memberId || ''
          if (!memberId) { this.tableData = []; return }
          const res = await request.get(`/attendance/member/${memberId}`, { params: { current: this.current, size: this.size } })
          if (res.code === 200) {
            this.tableData = res.data.records || []
            this.total = res.data.total || 0
          }
        } else {
          this.isMember = false
          const res = await request.get('/attendance/advisor', { params: { current: this.current, size: this.size } })
          if (res.code === 200) {
            this.tableData = res.data.records || []
            this.total = res.data.total || 0
          }
        }
      } catch (e) { console.error(e) }
      finally { this.loading = false }
    },
    handlePageChange(page) { this.current = page; this.fetchData() },
    handleSizeChange(size) { this.size = size; this.current = 1; this.fetchData() }
  }
}
</script>
