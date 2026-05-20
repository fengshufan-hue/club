<template>
  <el-container style="height:100vh">
    <el-aside width="220px" style="background:#304156">
      <div class="logo">社团活动管理</div>
      <el-menu :default-active="activeMenu" router background-color="#304156" text-color="#bfcbd9" active-text-color="#409EFF">
        <!-- Common: Announcement -->
        <el-menu-item index="/home/announcement">
          <i class="el-icon-bell"></i><span>公告查看</span>
        </el-menu-item>

        <!-- Member menus -->
        <template v-if="role === 'member'">
          <el-menu-item index="/home/activityApply"><i class="el-icon-edit"></i><span>活动申请</span></el-menu-item>
          <el-menu-item index="/home/venueApproval"><i class="el-icon-location"></i><span>场地审批</span></el-menu-item>
          <el-menu-item index="/home/registration"><i class="el-icon-user"></i><span>活动报名</span></el-menu-item>
          <el-menu-item index="/home/attendanceView"><i class="el-icon-date"></i><span>考勤查看</span></el-menu-item>
          <el-menu-item index="/home/clubMemberView"><i class="el-icon-office-building"></i><span>社团信息</span></el-menu-item>
          <el-menu-item index="/home/budgetView"><i class="el-icon-money"></i><span>经费查看</span></el-menu-item>
        </template>

        <!-- Club Admin menus -->
        <template v-if="role === 'clubAdmin'">
          <el-menu-item index="/home/activityApply"><i class="el-icon-edit"></i><span>活动申请管理</span></el-menu-item>
          <el-menu-item index="/home/activityResult"><i class="el-icon-document"></i><span>活动结果管理</span></el-menu-item>
          <el-menu-item index="/home/venueApproval"><i class="el-icon-location"></i><span>场地审批</span></el-menu-item>
          <el-menu-item index="/home/registrationManage"><i class="el-icon-user"></i><span>活动报名管理</span></el-menu-item>
          <el-menu-item index="/home/attendanceRecord"><i class="el-icon-date"></i><span>考勤管理</span></el-menu-item>
          <el-menu-item index="/home/budgetManage"><i class="el-icon-money"></i><span>经费管理</span></el-menu-item>
          <el-menu-item index="/home/announcementManage"><i class="el-icon-bell"></i><span>公告管理</span></el-menu-item>
        </template>

        <!-- Advisor menus -->
        <template v-if="role === 'advisor'">
          <el-menu-item index="/home/clubMemberManage"><i class="el-icon-office-building"></i><span>社团成员管理</span></el-menu-item>
          <el-menu-item index="/home/venueApproval"><i class="el-icon-location"></i><span>场地审批</span></el-menu-item>
          <el-menu-item index="/home/attendanceView"><i class="el-icon-date"></i><span>考勤查看</span></el-menu-item>
        </template>

        <!-- Admin menus -->
        <template v-if="role === 'admin'">
          <el-menu-item index="/home/memberManage"><i class="el-icon-user-solid"></i><span>成员管理</span></el-menu-item>
          <el-menu-item index="/home/clubAdminManage"><i class="el-icon-s-custom"></i><span>社团管理员管理</span></el-menu-item>
          <el-menu-item index="/home/advisorManage"><i class="el-icon-s-check"></i><span>指导老师管理</span></el-menu-item>
          <el-menu-item index="/home/clubTypeManage"><i class="el-icon-menu"></i><span>社团类型管理</span></el-menu-item>
          <el-menu-item index="/home/clubInfoManage"><i class="el-icon-office-building"></i><span>社团信息管理</span></el-menu-item>
          <el-menu-item index="/home/announcementManage"><i class="el-icon-bell"></i><span>公告管理</span></el-menu-item>
        </template>

        <el-menu-item index="/home/userInfo"><i class="el-icon-setting"></i><span>个人信息</span></el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header style="background:#fff;display:flex;align-items:center;justify-content:space-between;box-shadow:0 1px 4px rgba(0,0,0,.08)">
        <span style="font-size:18px;font-weight:bold">高校社团活动管理系统</span>
        <div style="display:flex;align-items:center;gap:8px">
          <span v-if="clubName" class="club-badge">{{ clubName }}</span>
          <span>{{ userName }}</span>
          <el-button type="text" @click="handleLogout">退出登录</el-button>
        </div>
      </el-header>
      <el-main style="background:#f0f2f5">
        <router-view></router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script>
import { logout } from '@/api/login'

export default {
  name: 'Home',
  data() {
    return {}
  },
  computed: {
    role() {
      const info = JSON.parse(localStorage.getItem('userInfo') || '{}')
      return info.role || ''
    },
    activeMenu() { return this.$route.path },
    userName() {
      const info = JSON.parse(localStorage.getItem('userInfo') || '{}')
      const user = info.user || {}
      return user.memberName || user.adminName || user.advisorName || user.admin_name || ''
    },
    clubName() {
      return JSON.parse(localStorage.getItem('userInfo') || '{}').clubName || ''
    }
  },
  methods: {
    async handleLogout() {
      try {
        await logout()
      } catch (e) {
        console.error('Logout API failed', e)
      } finally {
        localStorage.removeItem('userInfo')
        this.$router.push('/login')
      }
    }
  }
}
</script>

<style scoped>
.logo {
  height: 60px;
  line-height: 60px;
  text-align: center;
  color: #fff;
  font-size: 16px;
  font-weight: bold;
  background: #263445;
}
.club-badge {
  display: inline-block;
  padding: 2px 10px;
  background: #e6f7ff;
  color: #1890ff;
  border: 1px solid #91d5ff;
  border-radius: 4px;
  font-size: 13px;
  margin-right: 12px;
}
</style>
