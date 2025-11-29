import { defineStore } from 'pinia';

export const useUserStore = defineStore('user', {
  state: () => ({
    userInfo: JSON.parse(localStorage.getItem('userInfo')) || null,
    token: localStorage.getItem('token') || '',
  }),
  
  getters: {
    isLoggedIn: (state) => !!state.token,
    userType: (state) => state.userInfo?.userType || '',
    userId: (state) => state.userInfo?.id || null,
  },
  
  actions: {
    setUserInfo(userInfo) {
      this.userInfo = userInfo;
      localStorage.setItem('userInfo', JSON.stringify(userInfo));
    },
    
    setToken(token) {
      this.token = token;
      localStorage.setItem('token', token);
    },
    
    logout() {
      this.userInfo = null;
      this.token = '';
      localStorage.removeItem('userInfo');
      localStorage.removeItem('token');
    },
  },
});