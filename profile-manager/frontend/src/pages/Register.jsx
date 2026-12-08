import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { api } from "../api.js";
import { useAuth } from "../auth.jsx";

export default function Register() {
  const { login } = useAuth();
  const navigate = useNavigate();
  const [form, setForm] = useState({ firstName: "", lastName: "", username: "", email: "", password: "" });
  const [error, setError] = useState("");
  const set = (k) => (e) => setForm({ ...form, [k]: e.target.value });

  const submit = async (e) => {
    e.preventDefault();
    setError("");
    try {
      await api.register(form);
      await login(form.username, form.password);
      navigate("/");
    } catch (err) {
      setError(err.message);
    }
  };

  return (
    <div className="login single">
      <section className="login-form">
        <form onSubmit={submit}>
          <h2>Create your account</h2>
          <div className="row">
            <label>First name<input value={form.firstName} onChange={set("firstName")} /></label>
            <label>Last name<input value={form.lastName} onChange={set("lastName")} /></label>
          </div>
          <label>Username<input value={form.username} onChange={set("username")} required /></label>
          <label>Email<input type="email" value={form.email} onChange={set("email")} required /></label>
          <label>Password (6 characters minimum)<input type="password" value={form.password} onChange={set("password")} required /></label>
          {error && <p className="error" role="alert">{error}</p>}
          <button>Create account</button>
          <p className="hint">Already registered? <Link to="/login">Sign in</Link></p>
        </form>
      </section>
    </div>
  );
}
