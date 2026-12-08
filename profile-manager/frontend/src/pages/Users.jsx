import { useEffect, useState } from "react";
import { api, usersGql } from "../api.js";
import { useAuth } from "../auth.jsx";

const EMPTY = { username: "", email: "", password: "", firstName: "", lastName: "", roles: ["USER"] };

export default function Users() {
  const { can, user: me } = useAuth();
  const [users, setUsers] = useState([]);
  const [roleNames, setRoleNames] = useState(["ADMIN", "MANAGER", "USER"]);
  const [creating, setCreating] = useState(false);
  const [form, setForm] = useState(EMPTY);
  const [editing, setEditing] = useState(null); // { id, roles }
  const [error, setError] = useState("");

  const load = () => usersGql.list().then(setUsers).catch((e) => setError(e.message));

  useEffect(() => {
    load();
    api.roles().then((r) => setRoleNames(r.map((x) => x.name))).catch(() => {}); // admins only; keep defaults otherwise
  }, []);

  const run = async (fn) => {
    setError("");
    try { await fn(); await load(); } catch (e) { setError(e.message); }
  };

  const toggle = (list, v) => (list.includes(v) ? list.filter((x) => x !== v) : [...list, v]);

  const create = (e) => {
    e.preventDefault();
    run(async () => {
      await usersGql.create(form);
      setForm(EMPTY);
      setCreating(false);
    });
  };

  const RolePicker = ({ value, onChange }) => (
    <div className="chips">
      {roleNames.map((r) => (
        <label key={r} className={"chip pick" + (value.includes(r) ? " active" : "")}>
          <input type="checkbox" checked={value.includes(r)} onChange={() => onChange(toggle(value, r))} />
          {r}
        </label>
      ))}
    </div>
  );

  return (
    <>
      <div className="head">
        <div>
          <h1>Users</h1>
          <p className="sub">{users.length} accounts. Managed through GraphQL.</p>
        </div>
        {can("USER_WRITE") && <button onClick={() => setCreating(!creating)}>{creating ? "Cancel" : "New user"}</button>}
      </div>

      {error && <p className="error" role="alert">{error}</p>}

      {creating && (
        <form className="panel" onSubmit={create}>
          <h3>New user</h3>
          <div className="row">
            <label>First name<input value={form.firstName} onChange={(e) => setForm({ ...form, firstName: e.target.value })} /></label>
            <label>Last name<input value={form.lastName} onChange={(e) => setForm({ ...form, lastName: e.target.value })} /></label>
          </div>
          <div className="row">
            <label>Username<input value={form.username} onChange={(e) => setForm({ ...form, username: e.target.value })} required /></label>
            <label>Email<input type="email" value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} required /></label>
          </div>
          <label>Password<input type="password" value={form.password} onChange={(e) => setForm({ ...form, password: e.target.value })} required /></label>
          <p className="label">Roles</p>
          <RolePicker value={form.roles} onChange={(roles) => setForm({ ...form, roles })} />
          <button>Create user</button>
        </form>
      )}

      <div className="table-wrap">
        <table className="table">
          <thead>
            <tr><th>User</th><th>Email</th><th>Roles</th><th>Status</th><th></th></tr>
          </thead>
          <tbody>
            {users.map((u) => (
              <tr key={u.id}>
                <td>
                  <strong>{u.username}</strong>
                  <div className="muted">{[u.profile?.firstName, u.profile?.lastName].filter(Boolean).join(" ")}</div>
                </td>
                <td>{u.email}</td>
                <td>
                  {editing?.id === u.id ? (
                    <>
                      <RolePicker value={editing.roles} onChange={(roles) => setEditing({ ...editing, roles })} />
                      <button className="small" onClick={() => run(async () => { await usersGql.assignRoles(u.id, editing.roles); setEditing(null); })}>Save roles</button>
                      <button className="small ghost" onClick={() => setEditing(null)}>Cancel</button>
                    </>
                  ) : (
                    <div className="chips">{u.roles.map((r) => <span className="chip role" key={r.name}>{r.name}</span>)}</div>
                  )}
                </td>
                <td><span className={"dot " + (u.enabled ? "on" : "off")}>{u.enabled ? "Active" : "Disabled"}</span></td>
                <td className="actions">
                  {can("USER_WRITE") && editing?.id !== u.id && (
                    <>
                      <button className="small ghost" onClick={() => setEditing({ id: u.id, roles: u.roles.map((r) => r.name) })}>Edit roles</button>
                      {u.username !== me.username && (
                        <button className="small ghost" onClick={() => run(() => usersGql.setEnabled(u.id, !u.enabled))}>
                          {u.enabled ? "Disable" : "Enable"}
                        </button>
                      )}
                    </>
                  )}
                  {can("USER_DELETE") && u.username !== me.username && (
                    <button className="small danger" onClick={() => window.confirm(`Delete ${u.username}?`) && run(() => usersGql.remove(u.id))}>Delete</button>
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </>
  );
}
