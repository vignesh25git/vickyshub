export default function HealthSidebar({
  view,
  onView,
  clock,
  theme,
  onTheme,
  empty,
  onBackup,
  menuOpen,
  alertCount,
}) {
  const items = [
    ["dashboard", "bi-grid-1x2-fill", "Dashboard"],
    ["visits", "bi-clipboard2-pulse-fill", "Doctor Visits"],
    ["medicines", "bi-capsule-pill", "Medicines"],
    ["schedule", "bi-calendar2-check-fill", "Daily Schedule"],
    ["inventory", "bi-box-seam-fill", "Inventory"],
    ["alerts", "bi-bell-fill", "Low Stock Alerts"],
    ["vitals", "bi-activity", "Vitals Tracker"],
    ["reports", "bi-file-earmark-bar-graph-fill", "Reports"],
  ];
  return (
    <aside className={"sidebar" + (menuOpen ? " open" : "")}>
      <div className="sidebar-brand">
        <div className="brand-icon"><i className="bi bi-heart-pulse-fill"></i></div>
        <div className="brand-text">
          <div className="brand-title">Mother's</div>
          <div className="brand-sub">Health Tracker</div>
        </div>
      </div>
      <div className="sidebar-datetime">
        <div className="sidebar-date">{clock.date}</div>
        <div className="sidebar-time">{clock.time}</div>
      </div>
      <nav className="sidebar-nav">
        {items.map(([id, icon, label]) => (
          <a key={id} className={"nav-item" + (view === id ? " active" : "")} onClick={() => onView(id)}>
            <i className={"bi " + icon}></i><span>{label}</span>
            {id === "alerts" && alertCount > 0 ? <span className="badge-dot"></span> : null}
          </a>
        ))}
      </nav>
      <div className="sidebar-footer">
        <button className="sidebar-btn" onClick={() => { window.location.href = "/"; }}><i className="bi bi-house-door-fill"></i><span>Back to Vickyshub</span></button>
        <button className="sidebar-btn" onClick={onTheme}>
          <i className={theme === "dark" ? "bi bi-sun-fill" : "bi bi-moon-stars-fill"}></i>
          <span>{theme === "dark" ? "Light Mode" : "Dark Mode"}</span>
        </button>
        {empty ? <button className="sidebar-btn" onClick={onBackup}><i className="bi bi-upload"></i> Load old backup</button> : null}
      </div>
    </aside>
  );
}
