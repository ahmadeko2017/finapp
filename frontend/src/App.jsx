import { Routes, Route } from "react-router-dom";
import ProtectedRoute from "./routes/ProtectedRoute.jsx";
import Login from "./pages/Login.jsx";
import Register from "./pages/Register.jsx";
import MfaLogin from "./pages/MfaLogin.jsx";
import MfaLoginRecovery from "./pages/MfaLoginRecovery.jsx";
import MfaSetup from "./pages/MfaSetup.jsx";
import Dashboard from "./pages/Dashboard.jsx";
import Topup from "./pages/Topup.jsx";
import Transfer from "./pages/Transfer.jsx";
import Transactions from "./pages/Transactions.jsx";
import AdminUsers from "./pages/AdminUsers.jsx";
import AuditLogs from "./pages/AuditLogs.jsx";
import { useAuthStore } from "./store/authStore.js";

export default function App() {
  // hydrate Zustand store
  useAuthStore();

  return (
    <Routes>
      {/* Public */}
      <Route path="/login" element={<Login />} />
      <Route path="/register" element={<Register />} />
      <Route path="/mfa-login" element={<MfaLogin />} />
      <Route path="/mfa-login-recovery" element={<MfaLoginRecovery />} />

      {/* Protected */}
      <Route path="/" element={
        <ProtectedRoute>
          <Dashboard />
        </ProtectedRoute>
      } />
      <Route path="/topup" element={
        <ProtectedRoute>
          <Topup />
        </ProtectedRoute>
      } />
      <Route path="/transfer" element={
        <ProtectedRoute>
          <Transfer />
        </ProtectedRoute>
      } />
      <Route path="/transactions" element={
        <ProtectedRoute>
          <Transactions />
        </ProtectedRoute>
      } />
      <Route path="/mfa" element={
        <ProtectedRoute>
          <MfaSetup />
        </ProtectedRoute>
      } />

      <Route path="/admin/users" element={
        <ProtectedRoute roles={["ADMIN"]}>
          <AdminUsers />
        </ProtectedRoute>
      } />

      <Route path="/audit" element={
        <ProtectedRoute roles={["ADMIN","AUDITOR"]}>
          <AuditLogs />
        </ProtectedRoute>
      } />
    </Routes>
  );
}
