import { Navigate, useLocation } from 'react-router-dom';
import { useAuth } from '../auth/AuthContext.jsx';
import { canAccess, firstAllowedPath } from '../auth/permissions.js';

export default function ProtectedRoute({ allowedRoles, children }) {
  const { isAuthenticated, user } = useAuth();
  const location = useLocation();
  if (!isAuthenticated) {
    return <Navigate to="/login" state={{ from: location }} replace />;
  }
  if (allowedRoles?.length && !canAccess(user, allowedRoles)) {
    return <Navigate to={firstAllowedPath(user)} replace />;
  }
  return children;
}
