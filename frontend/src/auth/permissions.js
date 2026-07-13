export const routePermissions = {
  dashboard: {
    path: '/',
    allowedRoles: ['ADMIN', 'HR'],
  },
  employees: {
    path: '/employees',
    allowedRoles: ['ADMIN', 'HR'],
  },
  products: {
    path: '/products',
    allowedRoles: ['ADMIN', 'HR'],
  },
  orders: {
    path: '/orders',
    allowedRoles: ['ADMIN', 'HR', 'USER'],
  },
  ai: {
    path: '/ai',
    allowedRoles: ['ADMIN', 'HR'],
  },
};

export function hasMasterAccess(user) {
  return user?.role === 'ADMIN';
}

export function canAccess(user, allowedRoles = []) {
  if (!user) {
    return false;
  }
  if (hasMasterAccess(user)) {
    return true;
  }
  return allowedRoles.includes(user.role);
}

export function firstAllowedPath(user) {
  return Object.values(routePermissions).find((route) => canAccess(user, route.allowedRoles))?.path || '/login';
}
