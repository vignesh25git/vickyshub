import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";

const trackers = [
  { id: "personal", name: "Personal Tracker", line: "Goals, habits, tasks and daily life.", c: "c1", href: "/personal/index.html" },
  { id: "health", name: "Mother's Health Tracker", line: "Doctor visits, medicines, tests and inventory.", c: "c2", href: "/health/index.html" },
  { id: "tax", name: "Tax Tracker", line: "Income, expenses, tax planning and filings.", c: "c3", href: "/tax/index.html" },
  { id: "grocery", name: "Grocery Tracker", line: "Grocery list, inventory and spending.", c: "c4", href: "/grocery/index.html" },
  { id: "leave", name: "Leave Planner", line: "Leaves, holidays and work planning.", c: "c5", href: "/leave/index.html" },
];

function todayISO() {
  return new Date().toISOString().slice(0, 10);
}

function monthKey(date = new Date()) {
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, "0")}`;
}

async function readJson(path) {
  const response = await fetch(path, { credentials: "include" });
  if (!response.ok) return {};
  return response.json();
}

function niceDate(iso) {
  if (!iso) return "";
  return new Date(`${iso}T00:00:00`).toLocaleDateString("en-GB", { day: "numeric", month: "short", year: "numeric" });
}

function overviewFrom(leave, health, grocery, tax, scope) {
  const today = todayISO();
  const month = monthKey();
  const planned = (leave.plannedLeaves || []).filter((item) => item && item.startDate >= today);
  const scoped = scope === "month" ? planned.filter((item) => String(item.startDate).startsWith(month)) : planned;
  const next = scoped.slice().sort((a, b) => a.startDate.localeCompare(b.startDate))[0];
  const inventory = health?.keys?.["mht-inventory"] || [];
  const low = inventory.filter((item) => Number(item.qty) <= Number(item.minQty || 0)).length;
  const items = new Set((grocery.purchases || []).map((item) => String(item.item || "").toLowerCase()).filter(Boolean)).size;
  const fy = tax.fy ? `FY ${String(tax.fy).replace("-", "–")}` : "Not started";
  return {
    upcoming: scoped.length,
    nextLeave: next ? `Next: ${niceDate(next.startDate)}` : "None planned",
    low,
    items,
    fy,
  };
}

function TrackerIcon({ id }) {
  if (id === "personal") {
    return <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8"><circle cx="12" cy="12" r="8" /><circle cx="12" cy="12" r="3" /><path d="M12 4v2M12 18v2" /></svg>;
  }
  if (id === "health") {
    return <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8"><path d="M12 20s-7-4.4-7-9.2A3.8 3.8 0 0 1 12 8a3.8 3.8 0 0 1 7 2.8C19 15.6 12 20 12 20z" /><path d="M8.5 12h2l1-2 1.5 4 1-2H16" /></svg>;
  }
  if (id === "tax") {
    return <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8"><ellipse cx="12" cy="7" rx="6" ry="2.4" /><path d="M6 7v4c0 1.3 2.7 2.4 6 2.4s6-1.1 6-2.4V7M6 11v4c0 1.3 2.7 2.4 6 2.4s6-1.1 6-2.4v-4" /></svg>;
  }
  if (id === "grocery") {
    return <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8"><path d="M6 7h15l-1.5 8.5H8L6 7zM6 7 5 4H3" /><circle cx="9" cy="19" r="1.2" /><circle cx="17" cy="19" r="1.2" /></svg>;
  }
  return <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8"><rect x="4" y="6" width="16" height="14" rx="2" /><path d="M8 4v4M16 4v4M4 10h16" /></svg>;
}

export default function HomePage({ user, title }) {
  const navigate = useNavigate();
  const [scope, setScope] = useState("month");
  const [raw, setRaw] = useState(null);
  const overview = raw ? overviewFrom(raw.leave, raw.health, raw.grocery, raw.tax, scope) : null;

  useEffect(() => {
    if (title) return undefined;
    let live = true;
    Promise.all([
      readJson("/api/leave"),
      readJson("/api/mothers-health"),
      readJson("/api/grocery"),
      readJson("/api/tax"),
    ]).then(([leave, health, grocery, tax]) => {
      if (live) setRaw({ leave, health, grocery, tax });
    }).catch(() => {
      if (live) setRaw({ leave: {}, health: {}, grocery: {}, tax: {} });
    });
    return () => { live = false; };
  }, [title]);

  function openTracker(tracker) {
    window.location.href = tracker.href;
  }

  return (
    <section className={title ? "plain-page" : "home-page"}>
      {!title && (
        <div className="hello">
          <h2>Welcome back, <em>{user.fullName}</em> <span aria-hidden="true">👋</span></h2>
          <p>Your personal hub to manage life, health, money, groceries and leaves — all in one place.</p>
        </div>
      )}
      {title && (
        <div className="pagehead">
          <div>
            <h2>{title}</h2>
            <p>Open a tracker. Each login keeps its own records.</p>
          </div>
        </div>
      )}
      <div className="cards">
        {trackers.map((tracker) => (
          <button key={tracker.id} className={`tcard ${tracker.c}`} type="button" onClick={() => openTracker(tracker)}>
            <span className="glyph"><TrackerIcon id={tracker.id} /></span>
            <h3>{tracker.name}</h3>
            <p>{tracker.line}</p>
            <span className="go">→</span>
          </button>
        ))}
      </div>
      {!title && (
        <div className="panels">
          <div className="panel">
            <div className="panel-h">
              <h3>Quick Overview</h3>
              <select value={scope} onChange={(e) => setScope(e.target.value)} aria-label="Overview period">
                <option value="month">This Month</option>
                <option value="all">All upcoming</option>
              </select>
            </div>
            <div className="ov-grid">
              <div className="ov ov-blue">
                <span className="ov-ico">📅</span>
                <div><small>Upcoming Leave</small><b>{overview ? overview.upcoming : "…"}</b><em>{overview ? overview.nextLeave : ""}</em></div>
              </div>
              <div className="ov ov-pink">
                <span className="ov-ico">💊</span>
                <div><small>Medicines Low</small><b>{overview ? overview.low : "…"}</b><em>Refill soon</em></div>
              </div>
              <div className="ov ov-green">
                <span className="ov-ico">🛒</span>
                <div><small>Grocery Items</small><b>{overview ? overview.items : "…"}</b><em>In your list</em></div>
              </div>
              <div className="ov ov-purple">
                <span className="ov-ico">📄</span>
                <div><small>Tax Year</small><b>{overview ? overview.fy : "…"}</b><em>Active</em></div>
              </div>
            </div>
          </div>
          <div className="panel">
            <div className="panel-h">
              <h3>Quick Actions</h3>
            </div>
            <div className="qa-grid">
              <button type="button" onClick={() => { window.location.href = "/health/index.html"; }}><span>💊</span>Add Medicine</button>
              <button type="button" onClick={() => { window.location.href = "/grocery/index.html"; }}><span>🛒</span>Add Grocery Item</button>
              <button type="button" onClick={() => { window.location.href = "/personal/index.html"; }}><span>🪙</span>Add Expense</button>
              <button type="button" onClick={() => { window.location.href = "/leave/index.html"; }}><span>📅</span>Plan Leave</button>
              {user.role === "ADMIN" && (
                <button type="button" onClick={() => navigate("/users")}><span>👤</span>Add User</button>
              )}
            </div>
          </div>
        </div>
      )}
    </section>
  );
}
