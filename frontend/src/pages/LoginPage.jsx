import { useState } from "react";
import { api } from "../api";
import EnvBadge from "../EnvBadge";

export default function LoginPage({ onLogin, env }) {
  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");
  const [show, setShow] = useState(false);
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);

  async function onSubmit(event) {
    event.preventDefault();
    setBusy(true);
    setError("");
    try {
      const user = await api.login(username, password);
      onLogin(user);
    } catch (err) {
      setError(err.message);
    } finally {
      setBusy(false);
    }
  }

  return (
    <section className="login">
      <div className="login-inner">
        <div className="mark">
          <svg viewBox="0 0 24 24" fill="none" aria-hidden="true">
            <path d="M5 7h14M5 12h14M5 17h9" stroke="#fff" strokeWidth="2.2" strokeLinecap="round" />
          </svg>
        </div>
        <h1>Vickyshub</h1>
        <p className="tag">Personal Tracker Ecosystem</p>
        <EnvBadge env={env} />
        <form className="login-card" onSubmit={onSubmit}>
          <h2>Welcome Back</h2>
          <p className="sub">Sign in to open your trackers</p>
          {error && <p className="error">{error}</p>}
          <label htmlFor="user">Username</label>
          <div className="input-wrap">
            <span className="ico">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8"><circle cx="12" cy="8" r="3.2" /><path d="M5 19c1.4-3 4-4.5 7-4.5S17.6 16 19 19" /></svg>
            </span>
            <input id="user" value={username} onChange={(e) => setUsername(e.target.value)} autoComplete="username" required />
          </div>
          <label htmlFor="pass">Password</label>
          <div className="input-wrap">
            <span className="ico">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8"><rect x="5" y="11" width="14" height="9" rx="2" /><path d="M8 11V8a4 4 0 0 1 8 0v3" /></svg>
            </span>
            <input
              id="pass"
              type={show ? "text" : "password"}
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              autoComplete="current-password"
              required
            />
            <button className="eye" type="button" onClick={() => setShow((v) => !v)} aria-label="Show password">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8"><path d="M2.5 12S6 6.5 12 6.5 21.5 12 21.5 12 18 17.5 12 17.5 2.5 12 2.5 12z" /><circle cx="12" cy="12" r="2.4" /></svg>
            </button>
          </div>
          <div className="row-between">
            <label><input type="checkbox" defaultChecked /> Remember me</label>
            <button
              className="linkish"
              type="button"
              onClick={() => window.alert("Ask an admin to set a new password. No email is sent.")}
            >
              Forgot password?
            </button>
          </div>
          <button className="signin" type="submit" disabled={busy}>{busy ? "Signing in…" : "Sign in"}</button>
        </form>
      </div>
    </section>
  );
}
