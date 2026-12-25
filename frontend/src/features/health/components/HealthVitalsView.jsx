import { useMemo, useState } from "react";
import { formatDate, statusColor, statusIcon } from "../healthFormat";

const CHARTS = [
  { field: "bp", short: "BP", icon: "bi-heart-pulse", color: "#e04444" },
  { field: "sugar", short: "Sugar", icon: "bi-droplet", color: "#e07b10" },
  { field: "spo2", short: "SpO2", icon: "bi-lungs", color: "#1a6fc4" },
  { field: "temp", short: "Temp", icon: "bi-thermometer", color: "#6c4bb4" },
  { field: "pulse", short: "Pulse", icon: "bi-heart-fill", color: "#c0396b" },
];

export default function HealthVitalsView({ board, onAdd, onEdit, onDelete }) {
  const [search, setSearch] = useState("");
  const [filter, setFilter] = useState("all");
  const [page, setPage] = useState(1);
  const [chartTab, setChartTab] = useState("bp");
  const readings = board?.readings || [];
  const list = useMemo(() => {
    const q = search.toLowerCase();
    return readings.filter((row) => filter === "all" || row[filter]).filter((row) => !q || [row.date, row.time, row.bp, row.sugar, row.spo2, row.temp, row.pulse, row.comment].some((v) => (v || "").toLowerCase().includes(q)));
  }, [readings, search, filter]);
  const pages = Math.max(1, Math.ceil(list.length / 15));
  const slice = list.slice((page - 1) * 15, page * 15);
  const chart = (board?.charts || []).find((item) => item.field === chartTab) || (board?.charts || [])[0];
  const active = CHARTS.find((item) => item.field === chartTab) || CHARTS[0];
  return (
    <div className="tab-panel active">
      <div className="vitals-summary-bar">
        {(board?.summary || []).map((item) => (
          <div className={"vital-stat-card " + item.field} key={item.field}>
            <div className="vital-stat-label">{item.field === "bp" ? "Blood Pressure" : item.field === "sugar" ? "Blood Sugar" : item.field === "spo2" ? "SpO2" : item.field === "temp" ? "Temperature" : "Pulse Rate"}</div>
            <div className="vital-stat-val">{item.value || "—"}</div>
            <div className="vital-stat-unit">{item.value ? <>{item.unit} <span style={{ color: statusColor(item.status), fontSize: 11 }}>{item.status === "ok" ? "✓ Normal" : item.status === "warn" ? "⚠ Borderline" : item.status === "high" ? "✗ High" : ""}</span></> : ""}</div>
            <div className="vital-stat-time">{item.value ? "Last: " + formatDate(item.date) + " " + item.time : ""}</div>
          </div>
        ))}
      </div>
      <div className="vchart-panel">
        <div className="vchart-tabs">
          {CHARTS.map((item) => (
            <button type="button" key={item.field} className={"vchart-tab" + (chartTab === item.field ? " active" : "")} onClick={() => setChartTab(item.field)}>
              <span className="vtab-dot" style={{ background: item.color }}></span><i className={"bi " + item.icon}></i>{item.short}
            </button>
          ))}
        </div>
        {!chart || !chart.points.length ? <div className="vchart-empty"><i className={"bi " + active.icon} style={{ fontSize: 28, display: "block", marginBottom: 8, opacity: 0.4 }}></i>No {active.short} readings yet</div> : (
          <div className="vchart-wrap">
            <div className="vchart-title"><span>{chart.label}</span><span className="vchart-meta">Last {chart.points.length} readings</span></div>
            <div className="vchart-bars">
              {chart.points.map((point) => (
                <div className="vchart-col" key={point.date + point.value}>
                  <div className="vchart-bval">{point.value}</div>
                  <div className="vchart-bar" style={{ height: point.height + "px", background: active.color, opacity: 0.8 }}></div>
                  <div className="vchart-blabel">{point.label}</div>
                </div>
              ))}
            </div>
          </div>
        )}
      </div>
      <div className="toolbar mb-3">
        <div className="search-wrap"><i className="bi bi-search"></i><input type="text" className="search-input" placeholder="Search by date, comments..." value={search} onChange={(e) => { setSearch(e.target.value); setPage(1); }} /></div>
        <div className="toolbar-right">
          <select className="form-select form-select-sm" value={filter} onChange={(e) => setFilter(e.target.value)} style={{ width: "auto" }}>
            <option value="all">All Readings</option>
            <option value="bp">BP Only</option>
            <option value="sugar">Sugar Only</option>
            <option value="spo2">SpO2 Only</option>
            <option value="temp">Temp Only</option>
            <option value="pulse">Pulse Only</option>
          </select>
          <button className="btn-primary-custom" onClick={onAdd}><i className="bi bi-plus-lg"></i> Add Reading</button>
        </div>
      </div>
      {!slice.length ? <div className="empty-state"><i className="bi bi-activity"></i><p>{search ? "No matching records." : "No readings yet. Click \"Add Reading\" to start."}</p></div> : slice.map((row) => (
        <div className="vlog-card" key={row.id}>
          <div className="vlog-card-body">
            <div className="vlog-date-badge"><div className="vday">{row.date ? row.date.slice(8, 10) : "—"}</div><div className="vmon">{row.date ? row.date.slice(5, 7) : "—"}</div></div>
            <div style={{ flex: 1, minWidth: 0 }}>
              <div className="vlog-readings">
                {[["bp", row.bp, "mmHg", row.bpStatus, "bi-heart-pulse"], ["sugar", row.sugar, "mg/dL", row.sugarStatus, "bi-droplet"], ["spo2", row.spo2, "%", row.spo2Status, "bi-lungs"], ["temp", row.temp, "°F", row.tempStatus, "bi-thermometer"], ["pulse", row.pulse, "bpm", row.pulseStatus, "bi-heart-fill"]].filter((item) => item[1]).map(([cls, val, unit, status, icon]) => (
                  <span className={"vlog-chip " + cls} key={cls} style={status && status !== "ok" ? { background: statusColor(status) + "22", border: "1px solid " + statusColor(status) + "44" } : undefined}>
                    <i className={"bi " + icon} style={{ color: statusColor(status) }}></i> <strong>{val}</strong> {unit} {statusIcon(status) ? <i className={"bi " + statusIcon(status)} style={{ color: statusColor(status), fontSize: 10 }}></i> : null}
                  </span>
                ))}
              </div>
              {row.comment ? <div className="vlog-comment"><i className="bi bi-chat-text me-1"></i>{row.comment}</div> : null}
            </div>
            <div style={{ display: "flex", flexDirection: "column", alignItems: "flex-end", gap: 4 }}>
              <span className="vlog-time"><i className="bi bi-clock me-1"></i>{row.time || ""}</span>
              <div className="d-flex gap-1 mt-1">
                <button className="btn-icon" onClick={() => onEdit(row)} title="Edit"><i className="bi bi-pencil"></i></button>
                <button className="btn-icon danger" onClick={() => onDelete(row.id)} title="Delete"><i className="bi bi-trash"></i></button>
              </div>
            </div>
          </div>
        </div>
      ))}
      {pages > 1 ? (
        <div className="d-flex justify-content-center mt-3">
          <ul className="pagination pagination-sm">
            {Array.from({ length: pages }, (_, i) => i + 1).map((n) => (
              <li key={n} className={"page-item" + (n === page ? " active" : "")}><a className="page-link" href="#" onClick={(e) => { e.preventDefault(); setPage(n); }}>{n}</a></li>
            ))}
          </ul>
        </div>
      ) : null}
    </div>
  );
}
