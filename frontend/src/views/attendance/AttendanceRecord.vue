<template>
  <div>
    <el-card v-loading="loading">
      <div slot="header">
        <span>考勤记录管理</span>
        <el-button type="primary" size="mini" style="float:right" @click="openDialog">添加记录</el-button>
      </div>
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
    <el-dialog title="添加考勤记录" :visible.sync="dialogVisible" width="50%" @close="resetForm">
      <el-form :model="form" :rules="rules" ref="attForm" label-width="80px">
        <el-form-item label="学号" prop="memberId"><el-input v-model="form.memberId"></el-input></el-form-item>
        <el-form-item label="姓名" prop="memberName"><el-input v-model="form.memberName"></el-input></el-form-item>
        <el-form-item label="活动名称" prop="activityName"><el-input v-model="form.activityName"></el-input></el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="form.status" style="width:100%">
            <el-option label="出勤" value="present"></el-option>
            <el-option label="缺勤" value="absent"></el-option>
            <el-option label="迟到" value="late"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="备注"><el-input type="textarea" v-model="form.remark" :rows="3"></el-input></el-form-item>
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
      form: { memberId: '', memberName: '', activityName: '', status: 'present', remark: '' },
      current: 1, size: 10, total: 0,
      rules: {
        memberId: [{ required: true, message: '请输入学号', trigger: 'blur' }],
        memberName: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
        activityName: [{ required: true, message: '请输入活动名称', trigger: 'blur' }],
        status: [{ required: true, message: '请选择状态', trigger: 'change' }]
      }
    }
  },
  mounted() { this.fetchData() },
  methods: {
    attLabel(s) { return { present: '出勤', absent: '缺勤', late: '迟到' }[s] || s },
    attTag(s) { return { present: 'success', absent: 'danger', late: 'warning' }[s] || 'info' },
    openDialog() { this.dialogVisible = true },
    resetForm() {
      this.form = { memberId: '', memberName: '', activityName: '', status: 'present', remark: '' }
      if (this.$refs.attForm) this.$refs.attForm.clearValidate()
    },
    async fetchData() {
      this.loading = true
      try {
        const res = await request.get('/attendance/advisor', { params: { current: this.current, size: this.size } })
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
      this.$refs.attForm.validate(async (valid) => {
        if (!valid) return
        try {
          const res = await request.post('/attendance/add', this.form)
          if (res.code === 200) { this.$message.success('添加成功'); this.dialogVisible = false; this.fetchData() }
          else this.$message.error(res.msg || '添加失败')
        } catch (e) { this.$message.error('网络异常') }
      })
    }
  }
}
</script>
