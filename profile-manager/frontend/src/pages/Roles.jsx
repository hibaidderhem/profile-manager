import { useEffect, useState } from "react";
import { api } from "../api.js";

export default function Roles() {
  const [roles, setRoles] = useState([]);
  const [perms, setPerms] = useState([]);
  const [form, setForm] = useState({ name: "", description: "", permissions: [] });
  const [error, setError] = useState("");

  const load = () => api.roles().then(setRoles).catch((e) => setError(e.message));

  useEffect(() => {
    load();
    api.permissions().then(setPerms).catch((e) => setError(e.message));
  }, []);

  const toggle = (p) =>
    setForm({ ...form, permissions: form.permissions.includes(p) ? form.permissions.filter((x) => x !== p) : [...form.permissions, p] });

  const create = async (e) => {
    e.preventDefault();
    setError("");
    try {
      await api.createRole(form);
      setForm({ name: "", description: "", permissions: [] });
      load();
    } catch (err) { setError(err.message); }
  };

  const remove = async (r) => {
    if (!window.confirm(`Delete role ${r.name}?`)) return;
    setError("");
    try { await api.deleteRole(r.id); load(); } catch (err) { setError(err.message); }
  };

  return (
    <>
      <h1>Roles and rights</h1>
      <p className="sub">Which rights each role carries. Managed through the REST service /api/roles.</p>
      {error && <p className="error" role="alert">{error}</p>}

      <form className="panel" onSubmit={create}>
        <h3>New role</h3>
        <div className="row">
          <label>Name<input value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} required /></label>
          <label>Description<input value={form.description} onChange={(e) => setForm({ ...form, description: e.target.value })} /></label>
        </div>
        <p className="label">Rights</p>
        <div className="chips">
          {perms.map((p) => (
            <label key={p} className={"chip pick" + (form.permissions.includes(p) ? " active" : "")}>
              <input type="checkbox" checked={form.permissions.includes(p)} onChange={() => toggle(p)} />{p}
            </label>
          ))}
        </div>
        <button>Create role</button>
      </form>

      <div className="cards">
        {roles.map((r) => (
          <article className="panel" key={r.id}>
            <h3>{r.name}</h3>
            <p className="muted">{r.description}</p>
            <div className="chips">{r.permissions.map((p) => <span className="chip" key={p}>{p}</span>)}</div>
            {!["ADMIN", "MANAGER", "USER"].includes(r.name) && <button className="small danger" onClick={() => remove(r)}>Delete role</button>}
          </article>
        ))}
      </div>
    </>
  );
}
