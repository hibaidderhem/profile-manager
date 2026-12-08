import { Navigate, Route, Routes } from "react-router-dom";
import { useAuth } from "./auth.jsx";
import Layout from "./Layout.jsx";
import Login from "./pages/Login.jsx";
import Register from "./pages/Register.jsx";
import MyProfile from "./pages/MyProfile.jsx";
import Users from "./pages/Users.jsx";
import Directory from "./pages/Directory.jsx";
import Roles from "./pages/Roles.jsx";

function Protected({ children, permission, role }) {
  const { user, loading, can, hasRole } = useAuth();
  if (loading) return <p className="center-note">Checking your session…</p>;
  if (!user) return <Navigate to="/login" replace />;
  if ((permission && !can(permission)) || (role && !hasRole(role))) {
    return <p className="center-note">Your account does not have access to this page.</p>;
  }
  return children;
}

export default function App() {
  return (
    <Routes>
      <Route path="/login" element={<Login />} />
      <Route path="/register" element={<Register />} />
      <Route element={<Protected><Layout /></Protected>}>
        <Route path="/" element={<MyProfile />} />
        <Route path="/users" element={<Protected permission="USER_READ"><Users /></Protected>} />
        <Route path="/directory" element={<Protected permission="USER_READ"><Directory /></Protected>} />
        <Route path="/roles" element={<Protected role="ADMIN"><Roles /></Protected>} />
      </Route>
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
}
