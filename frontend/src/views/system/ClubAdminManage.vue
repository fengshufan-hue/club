<template>
  <div>
    <el-card v-loading="loading">
      <div slot="header"><span>社团管理员管理</span>
        <el-button type="primary" size="mini" style="float:right" @click="openDialog">添加管理员</el-button>
      </div>
      <el-empty v-if="tableData.length === 0 && !loading" description="暂无社团管理员"></el-empty>
      <el-table v-else :data="tableData" stripe>
        <el-table-column prop="adminId" label="账号" width="120"></el-table-column>
        <el-table-column prop="adminName" label="姓名" width="100"></el-table-column>
        <el-table-column prop="phoneNum" label="手机" width="130"></el-table-column>
        <el-table-column prop="email" label="邮箱"></el-table-column>
        <el-table-column label="操作" width="100">
          <template slot-scope="s">
            <el-button type="text" style="color:red" @click="deleteRow(s.row.adminId)">删除</el-button>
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
    <el-dialog title="添加管理员" :visible.sync="dialogVisible" width="50%" @close="resetForm">
      <el-form :model="form" :rules="rules" ref="clubAdminForm" label-width="80px">
        <el-form-item label="账号" prop="adminId"><el-input v-model="form.adminId"></el-input></el-form-item>
        <el-form-item label="密码" prop="password"><el-input v-model="form.password" type="password"></el-input></el-form-item>
        <el-form-item label="姓名" prop="adminName"><el-input v-model="form.adminName"></el-input></el-form-item>
        <el-form-item label="类型ID" prop="clubTypeId"><el-input-number v-model="form.clubTypeId"></el-input-number></el-form-item>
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
      form: { adminId: '', password: '123456', adminName: '', clubTypeId: 1 },
      current: 1, size: 10, total: 0,
      rules: {
        adminId: [{ required: true, message: '请输入账号', trigger: 'blur' }],
        password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
        adminName: [{ required: true, message: '请输入姓名', trigger: 'blur' }]
      }
    }
  },
  mounted() { this.fetchData() },
  methods: {
    openDialog() { this.dialogVisible = true },
    resetForm() {
      this.form = { adminId: '', password: '123456', adminName: '', clubTypeId: 1 }
      if (this.$refs.clubAdminForm) this.$refs.clubAdminForm.clearValidate()
    },
    async fetchData() {
      this.loading = true
      try {
        const res = await request.get('/user/clubAdmins', { params: { current: this.current, size: this.size } })
        if (res.code === 200) { this.tableData = res.data.records || []; this.total = res.data.total || 0 }
      } catch (e) { console.error(e) }
      finally { this.loading = false }
    },
    async handleSave() {
      this.$refs.clubAdminForm.validate(async (valid) => {
        if (!valid) return
        try {
          const res = await request.post('/user/addClubAdmin', this.form)
          if (res.code === 200) { this.$message.success('添加成功'); this.dialogVisible = false; this.fetchData() }
          else this.$message.error(res.msg || '添加失败')
        } catch (e) { this.$message.error('网络异常') }
      })
    },
    async deleteRow(id) {
      this.$confirm('确定删除?', '提示', { type: 'warning' }).then(async () => {
        try {
          const res = await request.delete(`/user/clubAdmin/${id}`)
          if (res.code === 200) { this.$message.success('删除成功'); this.fetchData() }
          else this.$message.error(res.msg || '删除失败')
        } catch (e) { this.$message.error('网络异常') }
      }).catch(() => {})
    },
    handlePageChange(page) { this.current = page; this.fetchData() },
    handleSizeChange(size) { this.size = size; this.current = 1; this.fetchData() }
  }
}
</script>
