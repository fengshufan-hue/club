<template>
  <div class="club-member-view">
    <el-card class="club-card" shadow="hover" v-loading="loading" v-if="info">
      <div slot="header" class="card-header">
        <i class="el-icon-office-building"></i>
        <span class="club-name">{{ info.clubName || info.clubId }}</span>
        <el-tag :type="roleTagType" size="medium" class="role-tag">{{ roleLabel }}</el-tag>
      </div>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="社团编号">
          <span class="mono">{{ info.clubId }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="社团名称">{{ info.clubName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="社团角色">
          <el-tag :type="roleTagType" size="small">{{ roleLabel }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="加入时间">{{ formattedJoinTime }}</el-descriptions-item>
      </el-descriptions>
    </el-card>
    <el-card v-else-if="!loading" shadow="hover">
      <el-empty description="暂无社团信息" :image-size="120"></el-empty>
      <div class="empty-tip">请联系管理员分配社团</div>
    </el-card>
  </div>
</template>

<script>
import request from '@/api/request'
import { Message } from 'element-ui'

const ROLE_MAP = {
  member: '成员',
  admin: '社长',
  vice_admin: '副社长',
  advisor: '指导老师'
}

export default {
  data() { return { info: null, loading: false } },
  computed: {
    roleLabel() {
      return ROLE_MAP[this.info?.roleInClub] || this.info?.roleInClub || '-'
    },
    roleTagType() {
      const map = { member: 'info', admin: 'danger', vice_admin: 'warning', advisor: 'success' }
      return map[this.info?.roleInClub] || 'info'
    },
    formattedJoinTime() {
      if (!this.info?.joinTime) return '-'
      return this.info.joinTime.replace('T', ' ').substring(0, 19)
    }
  },
  mounted() { this.fetchData() },
  methods: {
    async fetchData() {
      this.loading = true
      const origError = Message.error
      try {
        Message.error = () => {}
        const user = JSON.parse(localStorage.getItem('userInfo') || '{}')
        const userInfo = user.user || user
        const memberId = userInfo.memberId || ''
        if (!memberId) {
          this.info = null
          return
        }
        const res = await request.get(`/clubMgmt/member/${memberId}`)
        this.info = res.data || null
      } catch (e) {
        this.info = null
      } finally {
        Message.error = origError
        this.loading = false
      }
    }
  }
}
</script>

<style scoped>
.club-member-view {
  padding: 10px;
}
.club-card {
  max-width: 800px;
}
.card-header {
  display: flex;
  align-items: center;
  gap: 12px;
}
.card-header .el-icon-office-building {
  font-size: 20px;
  color: #409EFF;
}
.club-name {
  font-size: 18px;
  font-weight: 600;
  flex: 1;
}
.role-tag {
  margin-left: auto;
}
.mono {
  font-family: 'Courier New', monospace;
}
.empty-tip {
  text-align: center;
  color: #909399;
  font-size: 14px;
  margin-top: 10px;
}
</style>
