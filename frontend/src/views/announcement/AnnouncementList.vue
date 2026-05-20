<template>
  <div>
    <el-card v-loading="loading">
      <div slot="header">公告查看</div>
      <el-empty v-if="tableData.length === 0 && !loading" description="暂无公告"></el-empty>
      <el-table v-else :data="tableData" stripe>
        <el-table-column prop="title" label="标题"></el-table-column>
        <el-table-column label="类型" width="100">
          <template slot-scope="scope">{{ typeLabel(scope.row.announcementType) }}</template>
        </el-table-column>
        <el-table-column label="重要程度" width="100">
          <template slot-scope="scope">
            <el-tag :type="importanceTag(scope.row.importance)" size="small">{{ importanceLabel(scope.row.importance) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="releaseTime" label="发布时间" width="180"></el-table-column>
        <el-table-column label="操作" width="80">
          <template slot-scope="scope">
            <el-button type="text" @click="viewDetail(scope.row)">查看</el-button>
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
    <el-dialog :title="currentAnnouncement.title" :visible.sync="dialogVisible" width="50%">
      <p>{{ currentAnnouncement.content }}</p>
    </el-dialog>
  </div>
</template>

<script>
import request from '@/api/request'

export default {
  name: 'AnnouncementList',
  data() {
    return { tableData: [], dialogVisible: false, currentAnnouncement: {}, current: 1, size: 10, total: 0, loading: false }
  },
  mounted() { this.fetchData() },
  methods: {
    typeLabel(t) { return { notice: '公告', activity: '活动', rule: '规章' }[t] || t },
    importanceLabel(v) { return { high: '高', medium: '中', low: '低' }[v] || v },
    importanceTag(v) { return { high: 'danger', medium: 'warning', low: 'info' }[v] || 'info' },
    async fetchData() {
      this.loading = true
      try {
        const res = await request.get('/announcement/list', { params: { current: this.current, size: this.size } })
        if (res.code === 200) {
          this.tableData = res.data.records || []
          this.total = res.data.total || 0
        }
      } catch (e) { console.error(e) }
      finally { this.loading = false }
    },
    handlePageChange(page) { this.current = page; this.fetchData() },
    handleSizeChange(size) { this.size = size; this.current = 1; this.fetchData() },
    viewDetail(row) {
      this.currentAnnouncement = row
      this.dialogVisible = true
    }
  }
}
</script>
