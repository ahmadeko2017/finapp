import { Navigate } from "react-router-dom";
import { useAuthStore } from "../store/authStore";

export default function ProtectedRoute({ children, roles }) {
  const { accessToken, role } = useAuthStore();
  const rbacEnabled = import.meta.env.VITE_RBAC_ENABLED === "true";

  if (!accessToken) return <Navigate to="/login" replace />;
  if (rbacEnabled && roles && !roles.includes(role)) {
    return <Navigate to="/" replace />;
  }
  return children;
}
