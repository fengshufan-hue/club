<template>
  <div>
    <el-card>
      <div slot="header">个人信息</div>
      <el-form :model="form" :rules="rules" ref="userForm" label-width="100px" style="max-width:500px">
        <el-form-item label="姓名" prop="name">
          <el-input v-model="form.name"></el-input>
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="form.phone"></el-input>
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="form.email"></el-input>
        </el-form-item>
        <el-form-item label="新密码" prop="password">
          <el-input v-model="form.password" type="password" placeholder="留空不修改密码"></el-input>
        </el-form-item>
        <el-form-item label="确认密码">
          <el-input v-model="confirmPwd" type="password" placeholder="再次输入新密码"></el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSave">保存修改</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script>
import { updateInfo, getUserInfo } from '@/api/login'

export default {
  name: 'UserInfo',
  data() {
    return {
      form: { name: '', phone: '', email: '', password: '' },
      confirmPwd: '',
      rules: {
        name: [{ required: true, message: '姓名不能为空', trigger: 'blur' }],
        password: [
          { min: 6, message: '密码至少6位', trigger: 'blur' }
        ]
      }
    }
  },
  async mounted() {
    // Try to fetch from backend API first for latest data
    try {
      const res = await getUserInfo()
      if (res.code === 200) {
        const data = res.data || {}
        const user = data.user || data
        this.form.name = user.memberName || user.adminName || user.advisorName || ''
        this.form.phone = user.phoneNum || ''
        this.form.email = user.email || ''
        // Save to localStorage for consistency
        localStorage.setItem('userInfo', JSON.stringify(data))
        return
      }
    } catch (e) {
      console.warn('Failed to fetch user info from API, using localStorage', e)
    }
    // Fallback to localStorage
    const data = JSON.parse(localStorage.getItem('userInfo') || '{}')
    const user = data.user || data
    this.form.name = user.memberName || user.adminName || user.advisorName || ''
    this.form.phone = user.phoneNum || ''
    this.form.email = user.email || ''
    this.form.password = ''
  },
  methods: {
    async handleSave() {
      if (this.form.password && this.form.password !== this.confirmPwd) {
        this.$message.error('两次输入的密码不一致');
        return
      }
      const data = JSON.parse(localStorage.getItem('userInfo') || '{}')
      const user = data.user || data
      const userId = user.memberId || user.adminId || user.advisorId || user.admin_id || ''
      this.$refs.userForm.validate(async (valid) => {
        if (!valid) return
        // Map form fields to backend-expected field names
        const payload = {
          userId,
          memberName: this.form.name,
          adminName: this.form.name,
          advisorName: this.form.name,
          phoneNum: this.form.phone,
          email: this.form.email
        }
        if (this.form.password) {
          payload.password = this.form.password
        }
        const res = await updateInfo(payload)
        if (res.code === 200) {
          this.$message.success('修改成功')
          this.form.password = ''
          this.confirmPwd = ''
          // Update localStorage with new values
          const data = JSON.parse(localStorage.getItem('userInfo') || '{}')
          if (data.user) {
            data.user.memberName = this.form.name
            data.user.phoneNum = this.form.phone
            data.user.email = this.form.email
            localStorage.setItem('userInfo', JSON.stringify(data))
          }
        } else {
          this.$message.error(res.msg || '修改失败')
        }
      })
    }
  }
}
</script>
