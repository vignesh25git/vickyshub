import { useMemo, useState } from "react";
import { doseUnit, formatDate, medTypeIcon } from "../healthFormat";

export default function HealthMedicinesView({ medicines, onAdd, onEdit, onDelete, onDuplicate }) {
  const [tab, setTab] = useState("active");
  const [search, setSearch] = useState("");
  const activeCount = (medicines || []).filter((m) => m.status === "active").length;
  const stoppedCount = (medicines || []).filter((m) => m.status === "stopped").length;
  const list = useMemo(() => {
    const q = search.toLowerCase();
    return (medicines || [])
      .filter((m) => m.status === tab)
      .filter((m) => !q || [m.name, m.purpose, m.prescribedBy, m.strength, m.type].some((f) => (f || "").toLowerCase().includes(q)));
  }, [medicines, tab, search]);
  return (
    <div className="tab-panel active">
      <div className="toolbar mb-3">
        <div className="search-wrap"><i className="bi bi-search"></i><input type="text" className="search-input" placeholder="Search medicines..." value={search} onChange={(e) => setSearch(e.target.value)} /></div>
        <div className="toolbar-right">
          <button className="btn-primary-custom" onClick={onAdd}><i className="bi bi-plus-lg"></i> Add Medicine</button>
        </div>
      </div>
      <div className="med-tabs">
        <button type="button" className={"med-tab" + (tab === "active" ? " active" : "")} onClick={() => setTab("active")}><i className="bi bi-check-circle-fill"></i> Active <span className="med-tab-count">{activeCount}</span></button>
        <button type="button" className={"med-tab stopped" + (tab === "stopped" ? " active" : "")} onClick={() => setTab("stopped")}><i className="bi bi-pause-circle-fill"></i> Stopped <span className="med-tab-count">{stoppedCount}</span></button>
      </div>
      {!list.length ? <div className="empty-state"><i className="bi bi-capsule-pill"></i><p>{search ? "No matches." : tab === "stopped" ? "No stopped medicines." : "No active medicines yet."}</p></div> : list.map((m) => {
        const unit = doseUnit(m.type).unit;
        const dose = (val) => val ? (/^[-+]?[0-9]*\.?[0-9]+$/.test(val) ? val + " " + unit : val) : "";
        return (
          <div className={"med-card " + m.status} key={m.id}>
            <div className="med-card-body">
              <div className="med-type-icon"><i className={"bi " + medTypeIcon(m.type)}></i></div>
              <div className="med-info">
                <div className="med-name">{m.name} <span className="text-muted fs-12">{m.strength || ""}</span></div>
                <div className="med-strength">{m.type || ""}{m.purpose ? " · " + m.purpose : ""}{m.prescribedBy ? " · Dr. " + m.prescribedBy : ""}</div>
                <div className="med-dose-chips mt-1">
                  {m.morning ? <span className="dose-chip morning"><i className="bi bi-sunrise"></i> Morning: {dose(m.morning)}</span> : null}
                  {m.afternoon ? <span className="dose-chip afternoon"><i className="bi bi-sun"></i> Afternoon: {dose(m.afternoon)}</span> : null}
                  {m.night ? <span className="dose-chip night"><i className="bi bi-moon-stars"></i> Night: {dose(m.night)}</span> : null}
                  {m.timing ? <span className="dose-chip timing"><i className="bi bi-clock"></i> {m.timing}</span> : null}
                  {m.frequency === "alternate" ? <span className="dose-chip alt"><i className="bi bi-arrow-repeat"></i> Alternate Days</span> : null}
                  {m.frequency === "asneeded" ? <span className="dose-chip" style={{ background: "var(--amber-light)", color: "var(--amber)" }}><i className="bi bi-question-circle"></i> As Needed</span> : null}
                  {!m.morning && !m.afternoon && !m.night && !m.timing ? <span className="text-muted fs-12">No dosage set</span> : null}
                </div>
                <div className="mt-1">
                  {m.start ? <span className="fs-12 text-muted"><i className="bi bi-calendar2"></i> {formatDate(m.start)}{m.end ? " → " + formatDate(m.end) : ""}</span> : null}
                  {m.remarks ? <span className="fs-12 text-muted ms-2"><i className="bi bi-chat-text"></i> {m.remarks}</span> : null}
                </div>
              </div>
              <div className="d-flex flex-column align-items-end gap-2">
                <span className={"status-badge " + m.status}>{m.status ? m.status.charAt(0).toUpperCase() + m.status.slice(1) : ""}</span>
                <div className="d-flex gap-1">
                  <button className="btn-icon" onClick={() => onEdit(m)} title="Edit"><i className="bi bi-pencil"></i></button>
                  <button className="btn-icon success" onClick={() => onDuplicate(m)} title="Duplicate"><i className="bi bi-copy"></i></button>
                  <button className="btn-icon danger" onClick={() => onDelete(m.id)} title="Delete"><i className="bi bi-trash"></i></button>
                </div>
              </div>
            </div>
          </div>
        );
      })}
    </div>
  );
}
