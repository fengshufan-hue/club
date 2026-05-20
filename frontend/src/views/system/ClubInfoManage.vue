<template>
  <div>
    <el-card v-loading="loading">
      <div slot="header"><span>社团信息管理</span>
        <el-button type="primary" size="mini" style="float:right" @click="openDialog">添加社团</el-button>
      </div>
      <el-empty v-if="tableData.length === 0 && !loading" description="暂无社团信息"></el-empty>
      <el-table v-else :data="tableData" stripe>
        <el-table-column prop="clubId" label="社团编号" width="120"></el-table-column>
        <el-table-column prop="clubName" label="社团名称" width="150"></el-table-column>
        <el-table-column prop="maxCapacity" label="最大人数" width="100"></el-table-column>
        <el-table-column prop="currentCapacity" label="当前人数" width="100"></el-table-column>
        <el-table-column prop="description" label="描述"></el-table-column>
        <el-table-column label="操作" width="150">
          <template slot-scope="s">
            <el-button type="text" @click="editRow(s.row)">编辑</el-button>
            <el-button type="text" style="color:red" @click="deleteRow(s.row.clubId)">删除</el-button>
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
    <el-dialog :title="form.clubId?'编辑':'添加社团'" :visible.sync="dialogVisible" width="50%" @close="resetForm">
      <el-form :model="form" :rules="rules" ref="clubForm" label-width="80px">
        <el-form-item label="编号" prop="clubId"><el-input v-model="form.clubId" :disabled="!!form.clubId"></el-input></el-form-item>
        <el-form-item label="类型ID" prop="typeId"><el-input v-model="form.typeId"></el-input></el-form-item>
        <el-form-item label="名称" prop="clubName"><el-input v-model="form.clubName"></el-input></el-form-item>
        <el-form-item label="最大人数" prop="maxCapacity"><el-input-number v-model="form.maxCapacity" :min="0"></el-input-number></el-form-item>
        <el-form-item label="描述"><el-input type="textarea" v-model="form.description" :rows="3"></el-input></el-form-item>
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
      form: { clubId: '', typeId: '', clubName: '', maxCapacity: 50, description: '' },
      current: 1, size: 10, total: 0,
      rules: {
        clubId: [{ required: true, message: '请输入社团编号', trigger: 'blur' }],
        typeId: [{ required: true, message: '请输入类型ID', trigger: 'blur' }],
        clubName: [{ required: true, message: '请输入社团名称', trigger: 'blur' }],
        maxCapacity: [{ required: true, message: '请输入最大人数', trigger: 'blur' }]
      }
    }
  },
  mounted() { this.fetchData() },
  methods: {
    openDialog() { this.dialogVisible = true },
    resetForm() {
      this.form = { clubId: '', typeId: '', clubName: '', maxCapacity: 50, description: '' }
      if (this.$refs.clubForm) this.$refs.clubForm.clearValidate()
    },
    async fetchData() {
      this.loading = true
      try {
        const res = await request.get('/clubInfo/list', { params: { current: this.current, size: this.size } })
        if (res.code === 200) { this.tableData = res.data.records || []; this.total = res.data.total || 0 }
      } catch (e) { console.error(e) }
      finally { this.loading = false }
    },
    editRow(row) { this.form = { ...row }; this.dialogVisible = true },
    async handleSave() {
      this.$refs.clubForm.validate(async (valid) => {
        if (!valid) return
        try {
          const res = this.form.clubId
            ? await request.put(`/clubInfo/update`, this.form)
            : await request.post('/clubInfo/add', this.form)
          if (res.code === 200) { this.$message.success(this.form.clubId ? '更新成功' : '添加成功'); this.dialogVisible = false; this.fetchData() }
          else this.$message.error(res.msg || '操作失败')
        } catch (e) { this.$message.error('网络异常') }
      })
    },
    async deleteRow(id) {
      this.$confirm('确定删除?', '提示', { type: 'warning' }).then(async () => {
        try {
          const res = await request.delete(`/clubInfo/${id}`)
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
