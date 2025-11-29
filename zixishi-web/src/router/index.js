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
      }
    ],
  },
];

const router = createRouter({
  history: createWebHistory(),
  routes,
});

export default router;
