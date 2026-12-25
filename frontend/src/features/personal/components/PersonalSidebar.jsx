const ITEMS = [
  ["dashboard", "Dashboard", <><rect x="3" y="3" width="7" height="7" rx="1" /><rect x="14" y="3" width="7" height="7" rx="1" /><rect x="3" y="14" width="7" height="7" rx="1" /><rect x="14" y="14" width="7" height="7" rx="1" /></>],
  ["todos", "Todo", <><path d="M9 11l3 3L22 4" /><path d="M21 12v7a2 2 0 01-2 2H5a2 2 0 01-2-2V5a2 2 0 012-2h11" /></>],
  ["tax", "Tax", <><path d="M14 2H6a2 2 0 00-2 2v16a2 2 0 002 2h12a2 2 0 002-2V8z" /><path d="M14 2v6h6M8 13h8M8 17h5" /></>],
  ["utilities", "Utility bills", <path d="M13 2L3 14h8l-1 8 10-12h-8l1-8z" />],
  ["subs", "Subscriptions", <><rect x="2" y="5" width="20" height="14" rx="2" /><path d="M2 10h20" /></>],
  ["expenses", "Expenses", <><path d="M3 3v18h18" /><path d="M7 14l4-4 3 3 5-6" /></>],
  ["budget", "Budget Plan", <><path d="M4 19V5M4 19h16M8 17V9M12 17V7M16 17v-4" /></>],
  ["graphs", "Expense Graph", <><path d="M4 20V10M10 20V4M16 20v-8M22 20H2" /></>],
  ["purchases", "Purchases", <><path d="M6 6h15l-1.5 9h-12z" /><path d="M6 6L5 3H2" /><circle cx="9" cy="20" r="1.5" /><circle cx="18" cy="20" r="1.5" /></>],
  ["documents", "Insurance & Docs", <><path d="M12 2l8 4v6c0 5-3.5 8.5-8 10-4.5-1.5-8-5-8-10V6z" /><path d="M9 12l2 2 4-4" /></>],
  ["rentals", "Rentals", <><path d="M3 10.5L12 3l9 7.5" /><path d="M5 9.5V21h5v-6h4v6h5V9.5" /></>],
  ["cards", "Credit Cards", <><rect x="2" y="5" width="20" height="14" rx="2" /><path d="M2 10h20M6 15h4" /></>],
  ["reminders", "Reminders", <><path d="M18 8A6 6 0 106 8c0 7-3 9-3 9h18s-3-2-3-9" /><path d="M13.7 21a2 2 0 01-3.4 0" /></>],
  ["dues", "Dues", <><path d="M12 1v22M17 5H9.5a3.5 3.5 0 000 7h5a3.5 3.5 0 010 7H6" /></>],
  ["settings", "Settings", <><circle cx="12" cy="12" r="3" /><path d="M19.4 15a1.65 1.65 0 00.33 1.82l.06.06a2 2 0 11-2.83 2.83l-.06-.06a1.65 1.65 0 00-1.82-.33 1.65 1.65 0 00-1 1.51V21a2 2 0 01-4 0v-.09A1.65 1.65 0 009 19.4a1.65 1.65 0 00-1.82.33l-.06.06a2 2 0 11-2.83-2.83l.06-.06A1.65 1.65 0 004.6 15a1.65 1.65 0 00-1.51-1H3a2 2 0 010-4h.09A1.65 1.65 0 004.6 9a1.65 1.65 0 00-.33-1.82l-.06-.06a2 2 0 112.83-2.83l.06.06A1.65 1.65 0 009 4.6a1.65 1.65 0 001-1.51V3a2 2 0 014 0v.09a1.65 1.65 0 001 1.51 1.65 1.65 0 001.82-.33l.06-.06a2 2 0 112.83 2.83l-.06.06A1.65 1.65 0 0019.4 9a1.65 1.65 0 001.51 1H21a2 2 0 010 4h-.09a1.65 1.65 0 00-1.51 1z" /></>],
];

function badge(view, badges) {
  if (!badges) return null;
  if (view === "todos" && badges.todos) return <span className="count-badge show">{badges.todos}</span>;
  if (view === "tax" && badges.tax) return <span className="badge-dot show" />;
  if (view === "utilities" && badges.utilities) return <span className={"count-badge show" + (badges.utilitiesHot ? " hot" : "")}>{badges.utilities}</span>;
  if (view === "subs" && badges.subs) return <span className={"count-badge show" + (badges.subsHot ? " hot" : "")}>{badges.subs}</span>;
  if (view === "budget" && badges.budget) return <span className="badge-dot show" />;
  if (view === "documents") return null;
  if (view === "rentals" && badges.rentals) return <span className="badge-dot show" />;
  if (view === "cards" && badges.cards) return <span className={"count-badge show" + (badges.cardsHot ? " hot" : "")}>{badges.cards}</span>;
  if (view === "reminders" && badges.reminders) return <span className="badge-dot show" />;
  if (view === "dues" && badges.dues) return <span className="count-badge show">{badges.dues}</span>;
  return null;
}

export default function PersonalSidebar({ view, onView, clock, theme, onTheme, empty, onBackup, menuOpen, badges }) {
  return (
    <>
      <button className="menu-toggle" aria-label="Menu" onClick={() => onView(view, true)}>
        <svg width="22" height="22" fill="none" stroke="currentColor" strokeWidth="2"><path d="M4 7h14M4 12h14M4 17h14" /></svg>
      </button>
      <aside className={"sidebar" + (menuOpen ? " open" : "")}>
        <div className="brand"><h2>My Persona</h2><p>Personal tracker</p></div>
        <div className="sidebar-date">{clock.date || "—"}</div>
        <div className="sidebar-clock">{clock.time || "—"}</div>
        <nav className="nav">
          {ITEMS.map(([id, label, icon]) => (
            <button key={id} className={"nav-item" + (view === id ? " active" : "")} onClick={() => onView(id)}>
              <svg fill="none" stroke="currentColor" strokeWidth="1.8" viewBox="0 0 24 24">{icon}</svg>
              {label}
              {badge(id, badges)}
            </button>
          ))}
        </nav>
        <div className="sidebar-footer">
          <button className="side-btn" onClick={() => { window.location.href = "/"; }}>Back to Vickyshub</button>
          <button className="side-btn" onClick={onTheme}>
            {theme === "dark" ? "Light Mode" : "Dark Mode"}
          </button>
          {empty ? <button className="side-btn" onClick={onBackup}>Load old backup</button> : null}
        </div>
      </aside>
    </>
  );
}
