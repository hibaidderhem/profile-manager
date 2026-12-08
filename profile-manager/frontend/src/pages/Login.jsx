import { useState } from "react";
import { Link, Navigate, useNavigate } from "react-router-dom";
import { useAuth } from "../auth.jsx";

const PERMS = ["Read users", "Write users", "Delete users", "Edit profile"];
const MATRIX = [
  ["Admin", [1, 1, 1, 1]],
  ["Manager", [1, 0, 0, 1]],
  ["User", [0, 0, 0, 1]],
];

export default function Login() {
  const { user, login } = useAuth();
  const navigate = useNavigate();
  const [form, setForm] = useState({ username: "", password: "" });
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);

  if (user) return <Navigate to="/" replace />;

  const submit = async (e) => {
    e.preventDefault();
    setError("");
    setBusy(true);
    try {
      await login(form.username, form.password);
      navigate("/");
    } catch (err) {
      setError(err.message);
    } finally {
      setBusy(false);
    }
  };

  return (
    <div className="login">
      <section className="login-art" aria-hidden="true">
        <h1>Each account opens only the doors it should.</h1>
        <table className="matrix">
          <thead>
            <tr><th></th>{PERMS.map((p) => <th key={p}>{p}</th>)}</tr>
          </thead>
          <tbody>
            {MATRIX.map(([role, cells]) => (
              <tr key={role}>
                <th>{role}</th>
                {cells.map((c, i) => <td key={i} className={c ? "on" : "off"}>{c ? "●" : "○"}</td>)}
              </tr>
            ))}
          </tbody>
        </table>
      </section>

      <section className="login-form">
        <form onSubmit={submit}>
          <h2>Sign in</h2>
          <label>Username
            <input value={form.username} onChange={(e) => setForm({ ...form, username: e.target.value })} autoFocus required />
          </label>
          <label>Password
            <input type="password" value={form.password} onChange={(e) => setForm({ ...form, password: e.target.value })} required />
          </label>
          {error && <p className="error" role="alert">{error}</p>}
          <button disabled={busy}>{busy ? "Signing in…" : "Sign in"}</button>
          <p className="hint">No account yet? <Link to="/register">Create one</Link></p>
          <p className="hint">Demo: admin / admin123 or user / user123</p>
        </form>
      </section>
    </div>
  );
}
