<template>
  <div>
    <el-card v-loading="loading">
      <div slot="header">
        <span>{{ isMember ? '我的活动申请' : '活动申请管理' }}</span>
        <el-button type="primary" size="mini" style="float:right" @click="openDialog">提交申请</el-button>
      </div>
      <el-empty v-if="tableData.length === 0 && !loading" :description="isMember ? '暂无申请记录' : '暂无活动申请'"></el-empty>
      <el-table v-else :data="tableData" stripe>
        <el-table-column prop="activityName" label="活动名称"></el-table-column>
        <el-table-column prop="title" label="标题"></el-table-column>
        <el-table-column prop="memberName" label="申请人" width="100"></el-table-column>
        <el-table-column prop="applyTime" label="申请时间" width="180"></el-table-column>
        <el-table-column label="操作" width="80">
          <template slot-scope="scope">
            <el-button type="text" style="color:#F56C6C" @click="handleDelete(scope.row.applicationId)">删除</el-button>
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
    <el-dialog title="提交活动申请" :visible.sync="dialogVisible" width="50%" @close="resetForm">
      <el-form :model="form" :rules="rules" ref="applyForm" label-width="80px">
        <el-form-item label="活动名称" prop="activityName"><el-input v-model="form.activityName"></el-input></el-form-item>
        <el-form-item label="标题" prop="title"><el-input v-model="form.title"></el-input></el-form-item>
        <el-form-item label="内容" prop="content"><el-input type="textarea" v-model="form.content" :rows="4"></el-input></el-form-item>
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
      form: { activityName: '', title: '', content: '' },
      current: 1, size: 10, total: 0,
      rules: {
        activityName: [{ required: true, message: '请输入活动名称', trigger: 'blur' }],
        title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
        content: [{ required: true, message: '请输入内容', trigger: 'blur' }]
      }
    }
  },
  computed: {
    isMember() {
      const info = JSON.parse(localStorage.getItem('userInfo') || '{}')
      return info.role === 'member'
    },
    apiUrl() {
      return this.isMember ? '/activity/my' : '/activity/admin'
    }
  },
  mounted() { this.fetchData() },
  methods: {
    openDialog() { this.dialogVisible = true },
    resetForm() {
      this.form = { activityName: '', title: '', content: '' }
      if (this.$refs.applyForm) this.$refs.applyForm.clearValidate()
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
      this.$refs.applyForm.validate(async (valid) => {
        if (!valid) return
        this.submitting = true
        try {
          const res = await request.post('/activity/add', this.form)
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
    async handleDelete(id) {
      this.$confirm('确定删除此申请？', '提示', { type: 'warning' }).then(async () => {
        try {
          const res = await request.delete(`/activity/${id}`)
          if (res.code === 200) { this.$message.success('已删除'); this.fetchData() }
          else this.$message.error(res.msg || '删除失败')
        } catch (e) {
          this.$message.error('网络异常')
        }
      }).catch(() => {})
    }
  }
}
</script>
