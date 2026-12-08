import { useEffect, useState } from "react";
import { api } from "../api.js";
import { useAuth } from "../auth.jsx";

export default function MyProfile() {
  const { user, setUser } = useAuth();
  const [form, setForm] = useState(null);
  const [msg, setMsg] = useState({ type: "", text: "" });

  useEffect(() => {
    api.myProfile().then(setForm).catch((e) => setMsg({ type: "error", text: e.message }));
  }, []);

  const set = (k) => (e) => setForm({ ...form, [k]: e.target.value });

  const save = async (e) => {
    e.preventDefault();
    try {
      const p = await api.updateMyProfile(form);
      setForm(p);
      setUser({ ...user, profile: p });
      setMsg({ type: "ok", text: "Profile saved." });
    } catch (err) {
      setMsg({ type: "error", text: err.message });
    }
  };

  return (
    <>
      <h1>My profile</h1>
      <p className="sub">Signed in as <strong>{user.username}</strong> ({user.email})</p>

      <div className="panel">
        <h3>Your rights</h3>
        <div className="chips">
          {user.roles.map((r) => <span className="chip role" key={r}>{r}</span>)}
          {user.permissions.map((p) => <span className="chip" key={p}>{p}</span>)}
        </div>
      </div>

      {form && (
        <form className="panel" onSubmit={save}>
          <h3>Personal information</h3>
          <div className="row">
            <label>First name<input value={form.firstName || ""} onChange={set("firstName")} /></label>
            <label>Last name<input value={form.lastName || ""} onChange={set("lastName")} /></label>
          </div>
          <div className="row">
            <label>Phone<input value={form.phone || ""} onChange={set("phone")} /></label>
            <label>Address<input value={form.address || ""} onChange={set("address")} /></label>
          </div>
          <label>Bio<textarea rows="3" maxLength="500" value={form.bio || ""} onChange={set("bio")} /></label>
          {msg.text && <p className={msg.type === "ok" ? "success" : "error"} role="status">{msg.text}</p>}
          <button>Save profile</button>
        </form>
      )}
    </>
  );
}
