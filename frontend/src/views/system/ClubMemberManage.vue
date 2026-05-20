<template>
  <div>
    <el-card v-loading="loading">
      <div slot="header">
        <span>社团成员管理</span>
        <el-button type="primary" size="mini" style="float:right" @click="openDialog">添加成员</el-button>
      </div>
      <el-empty v-if="tableData.length === 0 && !loading" description="暂无成员"></el-empty>
      <el-table v-else :data="tableData" stripe>
        <el-table-column prop="memberId" label="学号" width="120"></el-table-column>
        <el-table-column prop="memberName" label="姓名" width="100"></el-table-column>
        <el-table-column prop="gender" label="性别" width="60">
          <template slot-scope="s">{{ s.row.gender?'男':'女' }}</template>
        </el-table-column>
        <el-table-column prop="phoneNum" label="手机号" width="130"></el-table-column>
        <el-table-column prop="email" label="邮箱"></el-table-column>
        <el-table-column label="操作" width="150">
          <template slot-scope="s">
            <el-button type="text" @click="editRow(s.row)">编辑</el-button>
            <el-button type="text" style="color:red" @click="deleteRow(s.row.memberId)">删除</el-button>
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
    <el-dialog :title="form.memberId?'编辑':'添加成员'" :visible.sync="dialogVisible" width="50%" @close="resetForm">
      <el-form :model="form" :rules="rules" ref="memberForm" label-width="90px">
        <el-form-item label="学号" prop="memberId"><el-input v-model="form.memberId" :disabled="!!form.memberId"></el-input></el-form-item>
        <el-form-item label="密码" prop="password"><el-input v-model="form.password" type="password"></el-input></el-form-item>
        <el-form-item label="姓名" prop="memberName"><el-input v-model="form.memberName"></el-input></el-form-item>
        <el-form-item label="年龄" prop="age"><el-input-number v-model="form.age" :min="10" :max="100"></el-input-number></el-form-item>
        <el-form-item label="性别"><el-switch v-model="form.gender" active-text="男" inactive-text="女"></el-switch></el-form-item>
        <el-form-item label="手机"><el-input v-model="form.phoneNum"></el-input></el-form-item>
        <el-form-item label="邮箱"><el-input v-model="form.email"></el-input></el-form-item>
        <el-form-item label="社团管理员" prop="clubAdminId"><el-input v-model="form.clubAdminId"></el-input></el-form-item>
        <el-form-item label="指导老师" prop="advisorId"><el-input v-model="form.advisorId"></el-input></el-form-item>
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
      form: { memberId: '', password: '123456', memberName: '', age: 18, gender: true, phoneNum: '', email: '', clubAdminId: '', advisorId: '', clubId: 'CLUB001' },
      current: 1, size: 10, total: 0,
      rules: {
        memberId: [{ required: true, message: '请输入学号', trigger: 'blur' }],
        memberName: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
        clubAdminId: [{ required: true, message: '请输入社团管理员ID', trigger: 'blur' }],
        advisorId: [{ required: true, message: '请输入指导老师ID', trigger: 'blur' }]
      }
    }
  },
  mounted() { this.fetchData() },
  methods: {
    openDialog() { this.dialogVisible = true },
    resetForm() {
      this.form = { memberId: '', password: '123456', memberName: '', age: 18, gender: true, phoneNum: '', email: '', clubAdminId: '', advisorId: '', clubId: 'CLUB001' }
      if (this.$refs.memberForm) this.$refs.memberForm.clearValidate()
    },
    async fetchData() {
      this.loading = true
      try {
        const res = await request.get('/user/members', { params: { current: this.current, size: this.size } })
        if (res.code === 200) { this.tableData = res.data.records || []; this.total = res.data.total || 0 }
      } catch (e) { console.error(e) }
      finally { this.loading = false }
    },
    editRow(row) { this.form = { ...row }; this.dialogVisible = true },
    async handleSave() {
      this.$refs.memberForm.validate(async (valid) => {
        if (!valid) return
        try {
          const res = this.form.memberId
            ? await request.put('/user/update', this.form)
            : await request.post('/user/add', this.form)
          if (res.code === 200) { this.$message.success(this.form.memberId ? '更新成功' : '添加成功'); this.dialogVisible = false; this.fetchData() }
          else this.$message.error(res.msg || '操作失败')
        } catch (e) { this.$message.error('网络异常') }
      })
    },
    async deleteRow(id) {
      this.$confirm('确定删除?', '提示', { type: 'warning' }).then(async () => {
        try {
          const res = await request.delete(`/user/member/${id}`)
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
