import { createRouter, createWebHistory } from 'vue-router';
import { useUserStore } from '@/store/user';
import { ElMessage } from 'element-plus';

const routes = [
  {
    path: '/',
    redirect: '/login',
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/403',
    name: 'Forbidden',
    component: () => import('../views/Forbidden.vue'),
    meta: { title: '无权限访问' }
  },
  {
    path: '/student',
    name: 'StudentLayout',
    component: () => import('../views/student/StudentLayout.vue'),
    meta: { requiresAuth: true, userType: 'STUDENT' },
    children: [
      {
        path: '',
        name: 'StudentHome',
        redirect: '/student/room-list'
      },
      {
        path: 'room-list',
        name: 'RoomList',
        component: () => import('../views/student/RoomList.vue'),
        meta: { title: '自习室列表' }
      },
      {
        path: 'seat-map',
        name: 'SeatMap',
        component: () => import('../views/student/SeatMap.vue'),
        meta: { title: '座位图' }
      },
      {
        path: 'recommend-seats',
        name: 'RecommendSeats',
        component: () => import('../views/student/RecommendSeats.vue'),
        meta: { title: '智能推荐座位' }
      },
      {
        path: 'history-records',
        name: 'HistoryRecords',
        component: () => import('../views/student/HistoryRecords.vue'),
        meta: { title: '历史记录' }
      },
      {
        path: 'messages',
        name: 'MessageCenter',
        component: () => import('../views/student/MessageCenter.vue'),
        meta: { title: '消息中心' }
      },
      {
        path: 'study-stats',
        name: 'StudyStats',
        component: () => import('../views/student/StudyStats.vue'),
        meta: { title: '学习统计' }
      },
      {
        path: 'study-goals',
        name: 'StudyGoals',
        component: () => import('../views/student/StudyGoals.vue'),
        meta: { title: '学习目标' }
      },
      {
        path: 'study-ranking',
        name: 'StudyRanking',
        component: () => import('../views/student/StudyRanking.vue'),
        meta: { title: '学习排行榜' }
      },
      {
        path: 'favorites',
        name: 'Favorites',
        component: () => import('../views/student/Favorites.vue'),
        meta: { title: '我的收藏' }
      },
      {
        path: 'points-mall',
        name: 'PointsMall',
        component: () => import('../views/student/PointsMall.vue'),
        meta: { title: '积分商城' }
      },
      {
        path: 'points-history',
        name: 'PointsHistory',
        component: () => import('../views/student/PointsHistory.vue'),
        meta: { title: '积分明细' }
      },
      {
        path: 'points-ranking',
        name: 'PointsRanking',
        component: () => import('../views/student/PointsRanking.vue'),
        meta: { title: '积分排行榜' }
      },
      {
        path: 'study-groups',
        name: 'StudyGroups',
        component: () => import('../views/student/StudyGroups.vue'),
        meta: { title: '学习小组' }
      },
      {
        path: 'seat-share',
        name: 'SeatShare',
        component: () => import('../views/student/SeatShare.vue'),
        meta: { title: '座位分享' }
      },
      {
        path: 'study-posts',
        name: 'StudyPosts',
        component: () => import('../views/student/StudyPosts.vue'),
        meta: { title: '学习动态' }
      },
      {
        path: 'chat',
        name: 'Chat',
        component: () => import('../views/student/Chat.vue'),
        meta: { title: '消息聊天' }
      },
      {
        path: 'tasks',
        name: 'Tasks',
        component: () => import('../views/student/Tasks.vue'),
        meta: { title: '积分任务' }
      },
      {
        path: 'achievements',
        name: 'Achievements',
        component: () => import('../views/student/Achievements.vue'),
        meta: { title: '成就系统' }
      },
      {
        path: 'lottery',
        name: 'Lottery',
        component: () => import('../views/student/Lottery.vue'),
        meta: { title: '积分抽奖' }
      }
    ],
  },
  {
    path: '/admin',
    name: 'AdminLayout',
    component: () => import('../views/admin/AdminLayout.vue'),
    meta: { requiresAuth: true, userType: 'ADMIN' },
    children: [
      {
        path: '',
        name: 'AdminHome',
        redirect: '/admin/room-management'
      },
      {
        path: 'room-management',
        name: 'RoomManagement',
        component: () => import('../views/admin/RoomManagement.vue'),
        meta: { title: '自习室管理', permission: 'room:view' }
      },
      {
        path: 'seat-management',
        name: 'SeatManagement',
        component: () => import('../views/admin/SeatManagement.vue'),
        meta: { title: '座位管理', permission: 'seat:view' }
      },
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('../views/admin/Dashboard.vue'),
        meta: { title: '数据统计', permission: 'statistics:view' }
      },
      {
        path: 'announcements',
        name: 'Announcements',
        component: () => import('../views/admin/Announcements.vue'),
        meta: { title: '公告管理', permission: 'announcement:view' }
      },
      {
        path: 'violations',
        name: 'Violations',
        component: () => import('../views/admin/Violations.vue'),
        meta: { title: '违约管理', permission: 'violation:view' }
      },
      {
        path: 'points-mall',
        name: 'PointsMallManagement',
        component: () => import('../views/admin/PointsMallManagement.vue'),
        meta: { title: '积分商城管理', permission: 'points-mall:view' }
      },
      {
        path: 'admin-management',
        name: 'AdminManagement',
        component: () => import('../views/admin/AdminManagement.vue'),
        meta: { title: '账号管理', permission: 'admin:view' }
      },
      {
        path: 'role-management',
        name: 'RoleManagement',
        component: () => import('../views/admin/RoleManagement.vue'),
        meta: { title: '角色管理', permission: 'role:view' }
      },
      {
        path: 'operation-logs',
        name: 'OperationLogs',
        component: () => import('../views/admin/OperationLogs.vue'),
        meta: { title: '操作日志', permission: 'operation-log:view' }
      }
    ],
  },
];

const router = createRouter({
  history: createWebHistory(),
  routes,
});

router.beforeEach(async (to, from, next) => {
  const userStore = useUserStore();
  const title = to.meta?.title || '自习室预约系统';
  document.title = title;

  if (to.meta?.requiresAuth) {
    if (!userStore.isLoggedIn) {
      ElMessage.warning('请先登录');
      next({ path: '/login', query: { redirect: to.fullPath } });
      return;
    }

    if (to.meta?.userType && userStore.userType !== to.meta.userType) {
      ElMessage.error('您没有权限访问此页面');
      next('/403');
      return;
    }

    if (to.meta?.permission && !userStore.hasPermission(to.meta.permission)) {
      ElMessage.error('您没有权限访问此页面');
      next('/403');
      return;
    }
  }

  next();
});

export default router;
