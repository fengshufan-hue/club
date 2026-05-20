<template>
  <div>
    <el-card v-loading="loading">
      <div slot="header">
        <span>公告管理</span>
        <el-button type="primary" size="mini" style="float:right" @click="openDialog">发布公告</el-button>
      </div>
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
        <el-table-column prop="author" label="发布人" width="100"></el-table-column>
        <el-table-column prop="releaseTime" label="发布时间" width="180"></el-table-column>
        <el-table-column label="操作" width="150">
          <template slot-scope="scope">
            <el-button type="text" @click="editRow(scope.row)">编辑</el-button>
            <el-button type="text" style="color:red" @click="deleteRow(scope.row.announcementId)">删除</el-button>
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
    <el-dialog :title="form.announcementId?'编辑公告':'发布公告'" :visible.sync="dialogVisible" width="50%" @close="resetForm">
      <el-form :model="form" :rules="rules" ref="annForm" label-width="80px">
        <el-form-item label="标题" prop="title"><el-input v-model="form.title"></el-input></el-form-item>
        <el-form-item label="类型" prop="announcementType">
          <el-select v-model="form.announcementType" style="width:100%">
            <el-option label="通知" value="notice"></el-option>
            <el-option label="活动" value="activity"></el-option>
            <el-option label="规则" value="rule"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="重要程度" prop="importance">
          <el-select v-model="form.importance" style="width:100%">
            <el-option label="高" value="high"></el-option>
            <el-option label="中" value="medium"></el-option>
            <el-option label="低" value="low"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="内容" prop="content"><el-input type="textarea" v-model="form.content" :rows="5"></el-input></el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="dialogVisible=false">取消</el-button>
        <el-button type="primary" @click="handleSave">确定</el-button>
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
      form: { announcementId: undefined, title: '', announcementType: 'notice', importance: 'medium', content: '' },
      current: 1, size: 10, total: 0,
      rules: {
        title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
        content: [{ required: true, message: '请输入内容', trigger: 'blur' }],
        announcementType: [{ required: true, message: '请选择类型', trigger: 'change' }],
        importance: [{ required: true, message: '请选择重要程度', trigger: 'change' }]
      }
    }
  },
  mounted() { this.fetchData() },
  methods: {
    typeLabel(t) { return { notice: '通知', activity: '活动', rule: '规章' }[t] || t },
    importanceLabel(v) { return { high: '高', medium: '中', low: '低' }[v] || v },
    importanceTag(v) { return { high: 'danger', medium: 'warning', low: 'info' }[v] || 'info' },
    openDialog() { this.dialogVisible = true },
    resetForm() {
      this.form = { announcementId: undefined, title: '', announcementType: 'notice', importance: 'medium', content: '' }
      if (this.$refs.annForm) this.$refs.annForm.clearValidate()
    },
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
    editRow(row) { this.form = { ...row }; this.dialogVisible = true },
    async handleSave() {
      this.$refs.annForm.validate(async (valid) => {
        if (!valid) return
        try {
          const res = this.form.announcementId
            ? await request.put('/announcement/update', this.form)
            : await request.post('/announcement/add', this.form)
          if (res.code === 200) { this.$message.success(this.form.announcementId ? '更新成功' : '发布成功'); this.dialogVisible = false; this.fetchData() }
          else this.$message.error(res.msg || '操作失败')
        } catch (e) { this.$message.error('网络异常') }
      })
    },
    async deleteRow(id) {
      this.$confirm('确定删除?', '提示', { type: 'warning' }).then(async () => {
        try {
          const res = await request.delete(`/announcement/${id}`)
          if (res.code === 200) { this.$message.success('删除成功'); this.fetchData() }
          else this.$message.error(res.msg || '删除失败')
        } catch (e) { this.$message.error('网络异常') }
      }).catch(() => {})
    }
  }
}
</script>
