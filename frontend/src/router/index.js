import Vue from 'vue'
import VueRouter from 'vue-router'

Vue.use(VueRouter)

const routes = [
  { path: '/', redirect: '/login' },
  { path: '/login', name: 'Login', component: () => import('@/views/Login.vue') },
  {
    path: '/home',
    name: 'Home',
    component: () => import('@/views/Home.vue'),
    redirect: '/home/announcement',
    children: [
      { path: 'announcement', name: 'announcement', component: () => import('@/views/announcement/AnnouncementList.vue') },
      { path: 'announcementManage', name: 'announcementManage', component: () => import('@/views/announcement/AnnouncementManage.vue') },
      { path: 'activityApply', name: 'activityApply', component: () => import('@/views/activity/ActivityApplication.vue') },
      { path: 'activityResult', name: 'activityResult', component: () => import('@/views/activity/ActivityResult.vue') },
      { path: 'venueApproval', name: 'venueApproval', component: () => import('@/views/venueApproval/VenueApproval.vue') },
      { path: 'registration', name: 'registration', component: () => import('@/views/registration/ActivityRegistration.vue') },
      { path: 'registrationManage', name: 'registrationManage', component: () => import('@/views/registration/ActivityRegistrationManage.vue') },
      { path: 'attendanceRecord', name: 'attendanceRecord', component: () => import('@/views/attendance/AttendanceRecord.vue') },
      { path: 'attendanceView', name: 'attendanceView', component: () => import('@/views/attendance/AttendanceView.vue') },
      { path: 'clubMemberManage', name: 'clubMemberManage', component: () => import('@/views/clubMgmt/ClubMemberManage.vue') },
      { path: 'clubMemberView', name: 'clubMemberView', component: () => import('@/views/clubMgmt/ClubMemberView.vue') },
      { path: 'budgetView', name: 'budgetView', component: () => import('@/views/budget/BudgetView.vue') },
      { path: 'budgetManage', name: 'budgetManage', component: () => import('@/views/budget/BudgetManage.vue') },
      { path: 'userInfo', name: 'userInfo', component: () => import('@/views/UserInfo.vue') },
      { path: 'memberManage', name: 'memberManage', component: () => import('@/views/system/ClubMemberManage.vue') },
      { path: 'clubAdminManage', name: 'clubAdminManage', component: () => import('@/views/system/ClubAdminManage.vue') },
      { path: 'advisorManage', name: 'advisorManage', component: () => import('@/views/system/AdvisorManage.vue') },
      { path: 'clubTypeManage', name: 'clubTypeManage', component: () => import('@/views/system/ClubTypeManage.vue') },
      { path: 'clubInfoManage', name: 'clubInfoManage', component: () => import('@/views/system/ClubInfoManage.vue') }
    ]
  }
]

const router = new VueRouter({
  mode: 'hash',
  routes
})

// Navigation guard for authentication and role-based access
const PUBLIC_PATHS = ['/login']

// Role-to-paths mapping: which roles can access which paths
const ROLE_ACCESS = {
  member: ['activityApply', 'venueApproval', 'registration', 'clubMemberView', 'budgetView', 'attendanceView', 'announcement', 'userInfo'],
  clubAdmin: ['activityApply', 'activityResult', 'registrationManage', 'attendanceRecord', 'venueApproval', 'clubMemberManage', 'budgetManage', 'announcement', 'announcementManage', 'budgetView', 'attendanceView', 'userInfo'],
  advisor: ['clubMemberManage', 'clubMemberView', 'venueApproval', 'attendanceView', 'announcement', 'userInfo'],
  admin: ['memberManage', 'clubAdminManage', 'advisorManage', 'clubTypeManage', 'clubInfoManage', 'announcement', 'announcementManage', 'userInfo']
}

router.beforeEach((to, from, next) => {
  // Allow public routes
  if (PUBLIC_PATHS.includes(to.path)) {
    next()
    return
  }

  // Check authentication
  const userInfo = localStorage.getItem('userInfo')
  if (!userInfo) {
    next({ path: '/login', query: { redirect: to.fullPath } })
    return
  }

  try {
    const { role } = JSON.parse(userInfo)
    const allowedPaths = ROLE_ACCESS[role] || []

    // If the target route is not in the allowed paths for this role, redirect
    if (to.name && !allowedPaths.includes(to.name) && to.name !== 'Home') {
      // Redirect to the first allowed path for this role
      const defaultPath = allowedPaths[0] || 'announcement'
      next({ path: '/home/' + defaultPath })
      return
    }

    next()
  } catch (e) {
    // Invalid user info, redirect to login
    localStorage.removeItem('userInfo')
    next({ path: '/login' })
  }
})

export default router
