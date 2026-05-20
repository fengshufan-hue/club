<template>
  <div>
    <el-card v-loading="loading">
      <div slot="header"><span>经费查看</span></div>
      <el-empty v-if="tableData.length === 0 && !loading" description="暂无经费记录"></el-empty>
      <el-table v-else :data="tableData" stripe>
        <el-table-column prop="clubName" label="社团名称" width="120"></el-table-column>
        <el-table-column prop="month" label="月份" width="100"></el-table-column>
        <el-table-column prop="totalBudget" label="总预算" width="100"></el-table-column>
        <el-table-column prop="usedAmount" label="已用" width="100"></el-table-column>
        <el-table-column prop="remaining" label="剩余" width="100"></el-table-column>
        <el-table-column label="状态" width="100">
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
  </div>
</template>

<script>
import request from '@/api/request'

export default {
  data() { return { tableData: [], current: 1, size: 10, total: 0, loading: false } },
  mounted() { this.fetchData() },
  methods: {
    async fetchData() {
      this.loading = true
      try {
        const res = await request.get('/budget/my', { params: { current: this.current, size: this.size } })
        if (res.code === 200) {
          this.tableData = res.data.records || []
          this.total = res.data.total || 0
        }
      } catch (e) { console.error(e) }
      finally { this.loading = false }
    },
    handlePageChange(page) { this.current = page; this.fetchData() },
    handleSizeChange(size) { this.size = size; this.current = 1; this.fetchData() }
  }
}
</script>
