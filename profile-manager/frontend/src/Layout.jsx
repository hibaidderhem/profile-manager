import { NavLink, Outlet, useNavigate } from "react-router-dom";
import { useAuth } from "./auth.jsx";

export default function Layout() {
  const { user, logout, can, hasRole } = useAuth();
  const navigate = useNavigate();
  const name = [user.profile?.firstName, user.profile?.lastName].filter(Boolean).join(" ") || user.username;

  return (
    <div className="shell">
      <aside className="side">
        <div className="brand">Keyring</div>
        <nav>
          <NavLink to="/" end>My profile</NavLink>
          {can("USER_READ") && <NavLink to="/users">Users</NavLink>}
          {can("USER_READ") && <NavLink to="/directory">Directory</NavLink>}
          {hasRole("ADMIN") && <NavLink to="/roles">Roles and rights</NavLink>}
        </nav>
        <div className="who">
          <strong>{name}</strong>
          <span>{user.roles.join(", ")}</span>
          <button className="ghost" onClick={() => { logout(); navigate("/login"); }}>Sign out</button>
        </div>
      </aside>
      <main className="main"><Outlet /></main>
    </div>
  );
}
