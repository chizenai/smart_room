import { defineStore } from 'pinia';

export const useUserStore = defineStore('user', {
  state: () => ({
    userInfo: JSON.parse(localStorage.getItem('userInfo')) || null,
    token: localStorage.getItem('token') || '',
    permissions: JSON.parse(localStorage.getItem('permissions')) || [],
    menus: JSON.parse(localStorage.getItem('menus')) || [],
    roles: JSON.parse(localStorage.getItem('roles')) || [],
  }),
  
  getters: {
    isLoggedIn: (state) => !!state.token,
    userType: (state) => state.userInfo?.userType || '',
    userId: (state) => state.userInfo?.id || null,
    isSuperAdmin: (state) => {
      return state.roles.some(role => role.roleCode === 'SUPER_ADMIN');
    },
    hasPermission: (state) => {
      return (permissionCode) => {
        if (state.roles.some(role => role.roleCode === 'SUPER_ADMIN')) {
          return true;
        }
        return state.permissions.includes(permissionCode);
      };
    },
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
    
    setPermissions(permissions) {
      this.permissions = permissions;
      localStorage.setItem('permissions', JSON.stringify(permissions));
    },
    
    setMenus(menus) {
      this.menus = menus;
      localStorage.setItem('menus', JSON.stringify(menus));
    },
    
    setRoles(roles) {
      this.roles = roles;
      localStorage.setItem('roles', JSON.stringify(roles));
    },
    
    setPermissionData(data) {
      if (data.roles) this.setRoles(data.roles);
      if (data.permissions) this.setPermissions(data.permissions);
      if (data.menus) this.setMenus(data.menus);
    },
    
    logout() {
      this.userInfo = null;
      this.token = '';
      this.permissions = [];
      this.menus = [];
      this.roles = [];
      localStorage.removeItem('userInfo');
      localStorage.removeItem('token');
      localStorage.removeItem('permissions');
      localStorage.removeItem('menus');
      localStorage.removeItem('roles');
    },
  },
});