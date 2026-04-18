import { createRouter, createWebHistory } from 'vue-router';

const routes = [
  {
    path: '/',
    redirect: '/login',
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue'),
  },
  {
    path: '/student',
    name: 'StudentLayout',
    component: () => import('../views/student/StudentLayout.vue'),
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
      }
    ],
  },
  {
    path: '/admin',
    name: 'AdminLayout',
    component: () => import('../views/admin/AdminLayout.vue'),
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
        meta: { title: '自习室管理' }
      },
      {
        path: 'seat-management',
        name: 'SeatManagement',
        component: () => import('../views/admin/SeatManagement.vue'),
        meta: { title: '座位管理' }
      },
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('../views/admin/Dashboard.vue'),
        meta: { title: '数据统计' }
      },
      {
        path: 'announcements',
        name: 'Announcements',
        component: () => import('../views/admin/Announcements.vue'),
        meta: { title: '公告管理' }
      },
      {
        path: 'violations',
        name: 'Violations',
        component: () => import('../views/admin/Violations.vue'),
        meta: { title: '违约管理' }
      },
      {
        path: 'points-mall',
        name: 'PointsMallManagement',
        component: () => import('../views/admin/PointsMallManagement.vue'),
        meta: { title: '积分商城管理' }
      }
    ],
  },
];

const router = createRouter({
  history: createWebHistory(),
  routes,
});

export default router;
