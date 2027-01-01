import { Navigate, Outlet } from "react-router";

import { useAuth } from "../context/authContext";

import { getDashboardPath } from "../utils/authUtils";

export default function ProtectedRoute({ allowedRoles = [] }) {
  const { isAuthenticated, role } = useAuth();

  if (!isAuthenticated) {
    return <Navigate to="/login" replace />;
  }

  if (allowedRoles.length > 0 && !allowedRoles.includes(role)) {
    return <Navigate to={getDashboardPath(role)} replace />;
  }

  return <Outlet />;
}
