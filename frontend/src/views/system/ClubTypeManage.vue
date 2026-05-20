<template>
  <div>
    <el-card v-loading="loading">
      <div slot="header"><span>社团类型管理</span>
        <el-button type="primary" size="mini" style="float:right" @click="openDialog">添加类型</el-button>
      </div>
      <el-empty v-if="tableData.length === 0 && !loading" description="暂无社团类型"></el-empty>
      <el-table v-else :data="tableData" stripe>
        <el-table-column prop="typeName" label="类型名称"></el-table-column>
        <el-table-column prop="typeDetail" label="备注"></el-table-column>
        <el-table-column label="操作" width="150">
          <template slot-scope="s">
            <el-button type="text" @click="editRow(s.row)">编辑</el-button>
            <el-button type="text" style="color:red" @click="deleteRow(s.row.typeId)">删除</el-button>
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
    <el-dialog :title="form.typeId?'编辑':'添加类型'" :visible.sync="dialogVisible" width="50%" @close="resetForm">
      <el-form :model="form" :rules="rules" ref="typeForm" label-width="80px">
        <el-form-item label="名称" prop="typeName"><el-input v-model="form.typeName"></el-input></el-form-item>
        <el-form-item label="备注"><el-input v-model="form.typeDetail"></el-input></el-form-item>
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
      form: { typeId: undefined, typeName: '', typeDetail: '' },
      current: 1, size: 10, total: 0,
      rules: {
        typeName: [{ required: true, message: '请输入类型名称', trigger: 'blur' }]
      }
    }
  },
  mounted() { this.fetchData() },
  methods: {
    openDialog() { this.dialogVisible = true },
    resetForm() {
      this.form = { typeId: undefined, typeName: '', typeDetail: '' }
      if (this.$refs.typeForm) this.$refs.typeForm.clearValidate()
    },
    async fetchData() {
      this.loading = true
      try {
        const res = await request.get('/clubType/list', { params: { current: this.current, size: this.size } })
        if (res.code === 200) { this.tableData = res.data.records || []; this.total = res.data.total || 0 }
      } catch (e) { console.error(e) }
      finally { this.loading = false }
    },
    editRow(row) { this.form = { ...row }; this.dialogVisible = true },
    async handleSave() {
      this.$refs.typeForm.validate(async (valid) => {
        if (!valid) return
        try {
          const res = this.form.typeId
            ? await request.put(`/clubType/update`, this.form)
            : await request.post('/clubType/add', this.form)
          if (res.code === 200) { this.$message.success(this.form.typeId ? '更新成功' : '添加成功'); this.dialogVisible = false; this.fetchData() }
          else this.$message.error(res.msg || '操作失败')
        } catch (e) { this.$message.error('网络异常') }
      })
    },
    async deleteRow(id) {
      this.$confirm('确定删除?', '提示', { type: 'warning' }).then(async () => {
        try {
          const res = await request.delete(`/clubType/${id}`)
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
