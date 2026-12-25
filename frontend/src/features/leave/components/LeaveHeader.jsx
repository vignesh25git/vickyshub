const VIEWS = [
  ["dashboard", "Dashboard"],
  ["balances", "Balances"],
  ["calendar", "Calendar"],
  ["planning", "Planning"],
  ["actual", "Actual Leaves"],
  ["holidays", "Holidays"],
  ["reports", "Reports"],
  ["settings", "Settings"],
];

export default function LeaveHeader({ view, menuOpen, onView, onToggleMenu, onTheme, onQuickAdd }) {
  return (
    <header className="app-header" id="app-header">
      <div className="header-inner">
        <div className="brand">
          <span className="brand-mark" aria-hidden="true">LP</span>
          <div className="brand-text">
            <span className="brand-name">LeavePlanner</span>
            <span className="brand-tagline">Leave Tracking & Planning</span>
          </div>
        </div>
        <nav className={"main-nav" + (menuOpen ? " open" : "")} id="main-nav" aria-label="Primary">
          {VIEWS.map(([id, label]) => (
            <button
              key={id}
              type="button"
              className={"nav-link" + (view === id ? " active" : "")}
              onClick={() => onView(id)}
            >
              {label}
            </button>
          ))}
        </nav>
        <div className="header-actions">
          <button type="button" className="btn btn-secondary btn-sm" onClick={() => { window.location.href = "/"; }}>
            Back to Vickyshub
          </button>
          <button type="button" className="btn btn-icon" title="Toggle theme" aria-label="Toggle dark mode" onClick={onTheme}>
            <span className="icon-sun" aria-hidden="true">☀</span>
            <span className="icon-moon" aria-hidden="true">☾</span>
          </button>
          <button type="button" className="btn btn-primary btn-sm" title="Quick add leave" onClick={onQuickAdd}>
            + Quick Add
          </button>
          <button
            type="button"
            className="btn btn-ghost btn-icon nav-toggle"
            aria-label="Open menu"
            aria-expanded={menuOpen}
            aria-controls="main-nav"
            onClick={onToggleMenu}
          >
            ☰
          </button>
        </div>
      </div>
    </header>
  );
}
