<template>
  <div class="login-container">
    <div class="login-wrapper">
      <el-card class="login-card">
        <div slot="header" class="login-header">
          <h2>高校社团活动管理系统</h2>
        </div>
        <el-form :model="form" :rules="rules" ref="loginForm" label-width="80px">
          <el-form-item label="账号" prop="username">
            <el-input v-model="form.username" placeholder="请输入账号"></el-input>
          </el-form-item>
          <el-form-item label="密码" prop="password">
            <el-input v-model="form.password" type="password" placeholder="请输入密码" @keyup.enter.native="handleLogin"></el-input>
          </el-form-item>
          <el-form-item label="身份" prop="role">
            <el-select v-model="form.role" placeholder="请选择身份" style="width:100%">
              <el-option label="社团成员" value="member"></el-option>
              <el-option label="社团管理员" value="clubAdmin"></el-option>
              <el-option label="指导老师" value="advisor"></el-option>
              <el-option label="系统管理员" value="admin"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleLogin" style="width:100%">登 录</el-button>
          </el-form-item>
        </el-form>
      </el-card>
      <el-card class="accounts-card">
        <div slot="header" class="accounts-header">
          <h3>测试账号列表</h3>
          <span class="header-tip">点击账号可快速登录</span>
        </div>
        <div v-loading="loading" class="accounts-table">
          <div v-for="group in groupedAccounts" :key="group.role" class="account-group">
            <div class="group-title">
              <span :class="['group-badge', 'badge-' + group.role]">{{ group.roleName }}</span>
              <span class="group-count">({{ group.accounts.length }}个账号)</span>
            </div>
            <table class="account-detail-table">
              <thead>
                <tr>
                  <th>账号</th>
                  <th>密码</th>
                  <th>姓名</th>
                  <th v-if="group.role === 'member'">性别</th>
                  <th v-if="group.role === 'member'">年龄</th>
                  <th v-if="group.role === 'member'">社团</th>
                  <th v-if="group.role === 'clubAdmin'">社团类型</th>
                  <th v-if="group.role === 'advisor'">部门</th>
                  <th>手机号</th>
                  <th>邮箱</th>
                  <th>操作</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="(acc, i) in group.accounts" :key="i" @click="quickLogin(acc.role, acc.username, acc.password)">
                  <td class="col-username">{{ acc.username }}</td>
                  <td class="col-password">{{ acc.password }}</td>
                  <td>{{ acc.name }}</td>
                  <td v-if="group.role === 'member'">{{ acc.gender }}</td>
                  <td v-if="group.role === 'member'">{{ acc.age }}</td>
                  <td v-if="group.role === 'member'">{{ acc.clubName || '未分配' }}</td>
                  <td v-if="group.role === 'clubAdmin'">{{ acc.clubTypeName || '-' }}</td>
                  <td v-if="group.role === 'advisor'">{{ acc.department }}</td>
                  <td>{{ acc.phone }}</td>
                  <td>{{ acc.email }}</td>
                  <td><el-button type="text" size="mini">点击登录</el-button></td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script>
import { login, getTestAccounts } from '@/api/login'

export default {
  name: 'Login',
  data() {
    return {
      form: { username: '', password: '', role: '' },
      rules: {
        username: [{ required: true, message: '请输入账号', trigger: 'blur' }],
        password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
        role: [{ required: true, message: '请选择身份', trigger: 'change' }]
      },
      accounts: [],
      loading: false
    }
  },
  computed: {
    groupedAccounts() {
      const order = ['member', 'clubAdmin', 'advisor', 'admin']
      const result = []
      for (const role of order) {
        const group = this.accounts.filter(a => a.role === role)
        if (group.length > 0) {
          result.push({ role, roleName: group[0].roleName, accounts: group })
        }
      }
      return result
    }
  },
  mounted() {
    this.fetchAccounts()
  },
  methods: {
    handleLogin() {
      this.$refs.loginForm.validate(async (valid) => {
        if (!valid) return
        try {
          const res = await login(this.form)
          if (res.code === 200) {
            localStorage.setItem('userInfo', JSON.stringify({ role: res.data.role, user: res.data.user, clubName: res.data.clubName }))
            this.$message.success('登录成功')
            this.$router.push('/home')
          } else {
            this.$message.error(res.msg || '登录失败')
          }
        } catch (e) {
          this.$message.error('网络连接失败，请检查后端服务是否启动')
        }
      })
    },
    quickLogin(role, username, password) {
      this.form.username = username
      this.form.password = password || '123456'
      this.form.role = role
      this.handleLogin()
    },
    async fetchAccounts() {
      this.loading = true
      try {
        const res = await getTestAccounts()
        this.accounts = res.data || []
      } catch (e) {
        console.error(e)
      } finally {
        this.loading = false
      }
    }
  }
}
</script>

<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: flex-start;
  min-height: 100vh;
  padding: 40px 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}
.login-wrapper {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 20px;
  width: 100%;
  max-width: 1100px;
}
.login-card {
  width: 420px;
}
.login-header {
  text-align: center;
}
.accounts-card {
  width: 100%;
}
.accounts-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.accounts-header h3 {
  margin: 0;
  color: #303133;
}
.header-tip {
  font-size: 12px;
  color: #909399;
}
.accounts-table {
  min-height: 100px;
}
.account-group {
  margin-bottom: 24px;
}
.group-title {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
  font-size: 15px;
  font-weight: bold;
  color: #303133;
}
.group-badge {
  display: inline-block;
  padding: 2px 12px;
  border-radius: 4px;
  color: #fff;
  font-size: 13px;
}
.badge-member { background: #409eff; }
.badge-clubAdmin { background: #e6a23c; }
.badge-advisor { background: #67c23a; }
.badge-admin { background: #f56c6c; }
.group-count {
  font-size: 13px;
  font-weight: normal;
  color: #909399;
}
.account-detail-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 13px;
  background: #fff;
  border-radius: 4px;
  overflow: hidden;
  box-shadow: 0 1px 3px rgba(0,0,0,0.08);
}
.account-detail-table th {
  background: #f5f7fa;
  color: #606266;
  padding: 10px 12px;
  text-align: left;
  font-weight: 600;
  white-space: nowrap;
  border-bottom: 1px solid #ebeef5;
}
.account-detail-table td {
  padding: 8px 12px;
  border-bottom: 1px solid #ebeef5;
  color: #606266;
}
.account-detail-table tbody tr {
  cursor: pointer;
  transition: background 0.15s;
}
.account-detail-table tbody tr:hover {
  background: #ecf5ff;
}
.account-detail-table tbody tr:last-child td {
  border-bottom: none;
}
.col-username {
  font-weight: 600;
  color: #409eff;
}
.col-password {
  font-family: monospace;
  color: #e6a23c;
}
</style>
