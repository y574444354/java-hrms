import { createRouter, createWebHistory } from 'vue-router'

import { useSession } from '../stores/session'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/login',
      name: 'login',
      component: () => import('../views/Login.vue'),
      meta: { public: true },
    },
    {
      path: '/',
      component: () => import('../layouts/DefaultLayout.vue'),
      redirect: '/staff',
      children: [
        { path: 'staff', name: 'staff', component: () => import('../views/StaffList.vue') },
        { path: 'departments', name: 'departments', component: () => import('../views/DepartmentList.vue') },
        { path: 'ranks', name: 'ranks', component: () => import('../views/RankList.vue') },
        { path: 'notifications', name: 'notifications', component: () => import('../views/NotificationList.vue') },
        { path: 'recruitments', name: 'recruitments', component: () => import('../views/RecruitmentList.vue') },
        { path: 'candidates', name: 'candidates', component: () => import('../views/CandidateList.vue') },
        { path: 'salaries', name: 'salaries', component: () => import('../views/SalaryList.vue') },
        { path: 'salary-records', name: 'salary-records', component: () => import('../views/SalaryRecordList.vue') },
        { path: 'examples', name: 'examples', component: () => import('../views/ExampleList.vue') },
        { path: 'authorities', name: 'authorities', component: () => import('../views/AuthorityList.vue') },
        { path: 'attendance-records', name: 'attendance-records', component: () => import('../views/AttendanceRecordList.vue') },
        {
          path: 'attendance',
          name: 'attendance',
          component: () => import('../views/AttendanceApprove.vue'),
        },
        { path: 'passwords', name: 'passwords', component: () => import('../views/PasswordList.vue') },
        { path: 'exams/:id/take', name: 'exam-take', component: () => import('../views/ExamTake.vue') },
        { path: 'exam-history', name: 'exam-history', component: () => import('../views/ExamHistory.vue') },
        { path: 'messages', name: 'messages', component: () => import('../views/MessageCenter.vue') },
        // scaffold:routes
      ],
    },
    { path: '/:pathMatch(.*)*', name: 'not-found', component: () => import('../views/NotFound.vue') },
  ],
})

router.beforeEach((to) => {
  const session = useSession()
  if (!to.meta.public && !session.loggedIn) {
    return { name: 'login', query: { redirect: to.fullPath } }
  }
  if (to.name === 'login' && session.loggedIn) {
    return { path: '/staff' }
  }
  return true
})

window.addEventListener('hrms:unauthorized', () => {
  const session = useSession()
  session.refresh()
  if (!session.loggedIn && router.currentRoute.value.name !== 'login') {
    router.push({ name: 'login' })
  }
})

export default router
