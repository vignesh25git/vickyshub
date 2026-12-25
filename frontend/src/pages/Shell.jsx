import { useEffect, useMemo, useState } from "react";
import { NavLink, Outlet, useLocation, useNavigate } from "react-router-dom";
import { api } from "../api";
import EnvBadge from "../EnvBadge";

function Icon({ children }) {
  return (
    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" aria-hidden="true">
      {children}
    </svg>
  );
}

const destinations = [
  { label: "Home", to: "/" },
  { label: "My Trackers", to: "/trackers" },
  { label: "Personal Tracker", href: "/personal/index.html" },
  { label: "Mother's Health Tracker", href: "/health/index.html" },
  { label: "Tax Tracker", href: "/tax/index.html" },
  { label: "Grocery Tracker", href: "/grocery/index.html" },
  { label: "Leave Planner", href: "/leave/index.html" },
  { label: "Reports", to: "/reports" },
  { label: "Settings", to: "/settings" },
  { label: "Backup & Restore", to: "/backup" },
  { label: "About", to: "/about" },
];

export default function Shell({ user, env, onLogout }) {
  const [open, setOpen] = useState(false);
  const [trackersOpen, setTrackersOpen] = useState(false);
  const [query, setQuery] = useState("");
  const [notesOpen, setNotesOpen] = useState(false);
  const [userOpen, setUserOpen] = useState(false);
  const [notes, setNotes] = useState([]);
  const navigate = useNavigate();
  const location = useLocation();
  const home = location.pathname === "/";

  useEffect(() => {
    let live = true;
    Promise.all([
      fetch("/api/leave", { credentials: "include" }).then((res) => (res.ok ? res.json() : {})),
      fetch("/api/mothers-health", { credentials: "include" }).then((res) => (res.ok ? res.json() : {})),
    ]).then(([leave, health]) => {
      if (!live) return;
      const today = new Date().toISOString().slice(0, 10);
      const upcoming = (leave.plannedLeaves || []).filter((item) => item && item.startDate >= today);
      const low = (health?.keys?.["mht-inventory"] || []).filter((item) => Number(item.qty) <= Number(item.minQty || 0));
      const next = [];
      if (upcoming.length) next.push(`${upcoming.length} upcoming leave${upcoming.length === 1 ? "" : "s"}`);
      if (low.length) next.push(`${low.length} medicine${low.length === 1 ? "" : "s"} low`);
      setNotes(next);
    }).catch(() => {});
    return () => { live = false; };
  }, []);

  const matches = useMemo(() => {
    const q = query.trim().toLowerCase();
    if (!q) return [];
    const list = [...destinations];
    if (user.role === "ADMIN") list.push({ label: "User Management", to: "/users" });
    return list.filter((item) => item.label.toLowerCase().includes(q)).slice(0, 6);
  }, [query, user.role]);

  function go(item) {
    setQuery("");
    setOpen(false);
    if (item.href) window.location.href = item.href;
    else navigate(item.to);
  }

  async function signOut() {
    await api.logout().catch(() => {});
    onLogout();
  }

  return (
    <section className={`shell ${home ? "home-shell" : ""}`}>
      <div className={`scrim ${open ? "show" : ""}`} onClick={() => setOpen(false)} />
      <aside className={open ? "open" : ""}>
        <div className="brand">
          <div className="logo" aria-hidden="true">
            <span /><span /><span />
          </div>
          <div>
            <strong>Vickyshub</strong>
            <small>Personal Tracker Hub</small>
          </div>
        </div>
        <nav className="nav">
          <NavLink to="/" end className={({ isActive }) => (isActive ? "on" : "")} onClick={() => setOpen(false)}>
            <Icon><path d="M4 11.5 12 5l8 6.5V20a1 1 0 0 1-1 1h-5v-6H10v6H5a1 1 0 0 1-1-1z" strokeLinecap="round" strokeLinejoin="round" /></Icon>
            Home
          </NavLink>
          <button type="button" className={location.pathname.startsWith("/trackers") ? "on" : ""} onClick={() => setTrackersOpen((v) => !v)}>
            <Icon><path d="M4 5h7v7H4zM13 5h7v7h-7zM4 14h7v7H4zM13 14h7v7h-7z" strokeLinecap="round" strokeLinejoin="round" /></Icon>
            My Trackers
            <span className={`chev ${trackersOpen ? "up" : ""}`}>⌄</span>
          </button>
          {trackersOpen && (
            <div className="subnav">
              <a href="/personal/index.html">Personal Tracker</a>
              <a href="/health/index.html">Mother's Health</a>
              <a href="/tax/index.html">Tax Tracker</a>
              <a href="/grocery/index.html">Grocery Tracker</a>
              <a href="/leave/index.html">Leave Planner</a>
            </div>
          )}
          <NavLink to="/reports" className={({ isActive }) => (isActive ? "on" : "")} onClick={() => setOpen(false)}>
            <Icon><path d="M5 19V9M12 19V5M19 19v-7" strokeLinecap="round" /></Icon>
            Reports
          </NavLink>
          {user.role === "ADMIN" && (
            <NavLink to="/users" className={({ isActive }) => (isActive ? "on" : "")} onClick={() => setOpen(false)}>
              <Icon><path d="M16 19v-1a4 4 0 0 0-4-4H7a4 4 0 0 0-4 4v1M9.5 11a3.5 3.5 0 1 0 0-7 3.5 3.5 0 0 0 0 7zM20 19v-1a3.5 3.5 0 0 0-2.2-3.2M16.5 4.2a3.5 3.5 0 0 1 0 6.6" strokeLinecap="round" strokeLinejoin="round" /></Icon>
              User Management <span className="badge">Admin</span>
            </NavLink>
          )}
          <NavLink to="/settings" className={({ isActive }) => (isActive ? "on" : "")} onClick={() => setOpen(false)}>
            <Icon><circle cx="12" cy="12" r="3" /><path d="M12 3.5v2.2M12 18.3v2.2M4.8 6.5l1.6 1.6M17.6 15.9l1.6 1.6M3.5 12h2.2M18.3 12h2.2M4.8 17.5l1.6-1.6M17.6 8.1l1.6-1.6" strokeLinecap="round" /></Icon>
            Settings
          </NavLink>
          <NavLink to="/backup" className={({ isActive }) => (isActive ? "on" : "")} onClick={() => setOpen(false)}>
            <Icon><ellipse cx="12" cy="6.5" rx="7" ry="2.5" /><path d="M5 6.5v5c0 1.4 3.1 2.5 7 2.5s7-1.1 7-2.5v-5M5 11.5v5c0 1.4 3.1 2.5 7 2.5s7-1.1 7-2.5v-5" strokeLinecap="round" /></Icon>
            Backup &amp; Restore
          </NavLink>
          <NavLink to="/about" className={({ isActive }) => (isActive ? "on" : "")} onClick={() => setOpen(false)}>
            <Icon><circle cx="12" cy="12" r="8.5" /><path d="M12 11v5M12 8h.01" strokeLinecap="round" /></Icon>
            About
          </NavLink>
        </nav>
        <div className="side-art" />
        <div className="side-foot">v1.0.0</div>
      </aside>
      <div className="workspace">
        <header className="topbar">
          <button className="menu-btn" type="button" onClick={() => setOpen(true)}>Menu</button>
          <div className="search-wrap">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" aria-hidden="true"><circle cx="11" cy="11" r="6.5" /><path d="M16 16l4 4" strokeLinecap="round" /></svg>
            <input
              value={query}
              onChange={(e) => setQuery(e.target.value)}
              placeholder="Search in Vickyshub..."
              aria-label="Search in Vickyshub"
            />
            {matches.length > 0 && (
              <div className="search-menu">
                {matches.map((item) => (
                  <button key={item.label} type="button" onClick={() => go(item)}>{item.label}</button>
                ))}
              </div>
            )}
          </div>
          <div className="topbar-right">
            <EnvBadge env={env} />
            <div className="note-wrap">
              <button className="icon-btn" type="button" aria-label="Notifications" onClick={() => { setNotesOpen((v) => !v); setUserOpen(false); }}>
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8"><path d="M6 16V11a6 6 0 1 1 12 0v5l1.5 2H4.5L6 16z" strokeLinejoin="round" /><path d="M10 19a2 2 0 0 0 4 0" /></svg>
                {notes.length > 0 && <span className="dot" />}
              </button>
              {notesOpen && (
                <div className="pop">
                  {notes.length ? notes.map((note) => <p key={note}>{note}</p>) : <p>No new alerts</p>}
                </div>
              )}
            </div>
            <div className="user-wrap">
              <button className="userchip" type="button" onClick={() => { setUserOpen((v) => !v); setNotesOpen(false); }}>
                <div className="avatar">{(user.fullName || user.username).slice(0, 1).toUpperCase()}</div>
                <div>
                  <strong>{user.fullName}</strong>
                  <span>{user.role === "ADMIN" ? "Admin" : "User"}</span>
                </div>
                <span className="chev">⌄</span>
              </button>
              {userOpen && (
                <div className="pop user-pop">
                  <button type="button" onClick={signOut}>Sign out</button>
                </div>
              )}
            </div>
          </div>
        </header>
        <main>
          <Outlet />
        </main>
      </div>
    </section>
  );
}
