import { VIEWS } from "../taxFormat";

export default function TaxSidebar({ view, clock, theme, empty, menuOpen, onView, onTheme, onBackup }) {
  return (
    <>
      <button className="menu" aria-label="Menu" onClick={() => onView(view, true)}>Menu</button>
      <aside className={"sidebar" + (menuOpen ? " open" : "")}>
        <div className="brand">
          <div className="brand-icon">₹</div>
          <div><div className="brand-title">Tax Tracker</div><div className="brand-sub">Income tax</div></div>
        </div>
        <div className="side-clock"><div className="side-date">{clock.date}</div><div className="side-time">{clock.time}</div></div>
        <nav className="nav">
          {VIEWS.map(([id, label]) => (
            <button key={id} className={"nav-item" + (view === id ? " active" : "")} onClick={() => onView(id)}>{label}</button>
          ))}
        </nav>
        <div className="side-foot">
          <button className="side-btn" onClick={() => { window.location.href = "/"; }}>Back to Vickyshub</button>
          <button className="side-btn" onClick={onTheme}>{theme === "dark" ? "Light mode" : "Dark mode"}</button>
          {empty ? <button className="side-btn" onClick={onBackup}>Load old backup</button> : null}
        </div>
      </aside>
    </>
  );
}
