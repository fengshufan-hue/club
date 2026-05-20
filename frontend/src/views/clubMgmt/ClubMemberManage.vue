<template>
  <div>
    <el-card v-loading="loading">
      <div slot="header">
        <span>社团成员管理</span>
        <el-button type="primary" size="mini" style="float:right" @click="openAssign">分配成员</el-button>
      </div>
      <el-empty v-if="tableData.length === 0 && !loading" description="暂无成员"></el-empty>
      <el-table v-else :data="tableData" stripe>
        <el-table-column prop="memberId" label="学号" width="120"></el-table-column>
        <el-table-column prop="memberName" label="姓名" width="100"></el-table-column>
        <el-table-column label="社团角色" width="100">
          <template slot-scope="scope">{{ roleLabel(scope.row.roleInClub) }}</template>
        </el-table-column>
        <el-table-column label="加入时间" width="180">
          <template slot-scope="scope">{{ formatTime(scope.row.joinTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="120">
          <template slot-scope="scope">
            <el-button type="text" style="color:#F56C6C" @click="handleRemove(scope.row)">移除</el-button>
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
    <el-dialog title="分配成员" :visible.sync="dialogVisible" width="40%" @close="resetForm">
      <el-form :model="form" :rules="rules" ref="assignForm" label-width="80px">
        <el-form-item label="学号" prop="memberId"><el-input v-model="form.memberId" placeholder="输入成员学号"></el-input></el-form-item>
        <el-form-item label="角色" prop="roleInClub">
          <el-select v-model="form.roleInClub" style="width:100%">
            <el-option label="成员" value="member"></el-option>
            <el-option label="副社长" value="vice_admin"></el-option>
            <el-option label="社长" value="admin"></el-option>
          </el-select>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="dialogVisible=false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import request from '@/api/request'

const ROLE_MAP = { member: '成员', admin: '社长', vice_admin: '副社长', advisor: '指导老师' }

export default {
  data() {
    return {
      tableData: [], dialogVisible: false, loading: false,
      form: { memberId: '', roleInClub: 'member' },
      current: 1, size: 10, total: 0,
      rules: {
        memberId: [{ required: true, message: '请输入学号', trigger: 'blur' }],
        roleInClub: [{ required: true, message: '请选择角色', trigger: 'change' }]
      }
    }
  },
  computed: {
    clubId() {
      const info = JSON.parse(localStorage.getItem('userInfo') || '{}')
      return (info.user || info).clubId || ''
    }
  },
  mounted() { this.fetchData() },
  methods: {
    roleLabel(r) { return ROLE_MAP[r] || r },
    formatTime(t) { return t ? t.replace('T', ' ').substring(0, 19) : '-' },
    openAssign() { this.dialogVisible = true },
    resetForm() {
      this.form = { memberId: '', roleInClub: 'member' }
      if (this.$refs.assignForm) this.$refs.assignForm.clearValidate()
    },
    async fetchData() {
      this.loading = true
      try {
        const res = await request.get('/clubMgmt/club/my', { params: { current: this.current, size: this.size } })
        if (res.code === 200) {
          this.tableData = res.data.records || []
          this.total = res.data.total || 0
        }
      } catch (e) { console.error(e) }
      finally { this.loading = false }
    },
    async handleSubmit() {
      this.$refs.assignForm.validate(async (valid) => {
        if (!valid) return
        try {
          this.form.clubId = this.clubId
          const res = await request.post('/clubMgmt/assign', this.form)
          if (res.code === 200) { this.$message.success('分配成功'); this.dialogVisible = false; this.fetchData() }
          else this.$message.error(res.msg || '分配失败')
        } catch (e) { this.$message.error('网络异常') }
      })
    },
    handleRemove(row) {
      this.$confirm(`确定移除成员 ${row.memberId}？`, '提示', { type: 'warning' }).then(async () => {
        try {
          const res = await request.delete(`/clubMgmt/${row.assignmentId}`)
          if (res.code === 200) { this.$message.success('已移除'); this.fetchData() }
          else this.$message.error(res.msg || '移除失败')
        } catch (e) { this.$message.error('网络异常') }
      }).catch(() => {})
    },
    handlePageChange(page) { this.current = page; this.fetchData() },
    handleSizeChange(size) { this.size = size; this.current = 1; this.fetchData() }
  }
}
</script>
