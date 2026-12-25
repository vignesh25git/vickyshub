import { useMemo, useState } from "react";
import { formatDate } from "../healthFormat";

export default function HealthVisitsView({ cards, onAdd, onEdit, onDelete, onDetail }) {
  const [search, setSearch] = useState("");
  const [sort, setSort] = useState("desc");
  const [page, setPage] = useState(1);
  const [open, setOpen] = useState({});
  const filtered = useMemo(() => {
    const q = search.toLowerCase();
    return (cards || [])
      .filter((card) => {
        const v = card.visit;
        return !q || [v.doctor, v.hospital, v.reason, v.diagnosis, v.symptoms].some((f) => (f || "").toLowerCase().includes(q));
      })
      .sort((a, b) => sort === "desc" ? String(b.visit.date).localeCompare(a.visit.date) : String(a.visit.date).localeCompare(b.visit.date));
  }, [cards, search, sort]);
  const pages = Math.max(1, Math.ceil(filtered.length / 8));
  const slice = filtered.slice((page - 1) * 8, page * 8);
  return (
    <div className="tab-panel active">
      <div className="toolbar mb-3">
        <div className="search-wrap"><i className="bi bi-search"></i><input type="text" className="search-input" placeholder="Search visits..." value={search} onChange={(e) => { setSearch(e.target.value); setPage(1); }} /></div>
        <div className="toolbar-right">
          <select className="form-select form-select-sm" value={sort} onChange={(e) => setSort(e.target.value)} style={{ width: "auto" }}>
            <option value="desc">Latest First</option><option value="asc">Oldest First</option>
          </select>
          <button className="btn-primary-custom" onClick={onAdd}><i className="bi bi-plus-lg"></i> Add Visit</button>
        </div>
      </div>
      {!slice.length ? <div className="empty-state"><i className="bi bi-clipboard2-x"></i><p>{search ? "No results found." : "No visits recorded yet."}</p></div> : slice.map((card) => {
        const v = card.visit;
        return (
          <div className="visit-card" key={v.id}>
            <div className="visit-card-header" onClick={() => setOpen((prev) => ({ ...prev, [v.id]: !prev[v.id] }))}>
              <div className="visit-date-badge"><div className="day">{card.day}</div><div className="mon">{card.month}</div></div>
              <div className="visit-card-meta">
                <div className="visit-doctor"><i className="bi bi-person-badge me-1"></i>{v.doctor}{v.spec ? <small className="text-muted fs-12"> · {v.spec}</small> : null}</div>
                <div className="visit-hospital"><i className="bi bi-hospital me-1"></i>{v.hospital}{v.time ? " · " + v.time : ""}</div>
                <div className="visit-reason"><i className="bi bi-clipboard2 me-1"></i>{v.reason}</div>
              </div>
              <div className="d-flex flex-column align-items-end gap-1 ms-auto">
                {card.reviewLabel ? <span className={"review-badge " + card.reviewClass}><i className="bi bi-calendar-check"></i> {formatDate(v.nextReview)} ({card.reviewLabel})</span> : null}
              </div>
              <div className="d-flex gap-1 align-items-center ms-2">
                <button className="btn-icon" onClick={(e) => { e.stopPropagation(); onEdit(v); }} title="Edit"><i className="bi bi-pencil"></i></button>
                <button className="btn-icon danger" onClick={(e) => { e.stopPropagation(); onDelete(v.id); }} title="Delete"><i className="bi bi-trash"></i></button>
                <button className="btn-icon" onClick={(e) => { e.stopPropagation(); onDetail(v); }} title="Detail"><i className="bi bi-arrows-fullscreen"></i></button>
                <i className={"bi bi-chevron-down collapse-icon text-muted" + (open[v.id] ? "" : " collapsed")}></i>
              </div>
            </div>
            {open[v.id] ? (
              <div className="visit-card-body">
                <div className="vitals-row">
                  {v.bp ? <span className="vital-chip"><i className="bi bi-heart-pulse"></i> BP: {v.bp}</span> : null}
                  {v.sugar ? <span className="vital-chip"><i className="bi bi-droplet"></i> Sugar: {v.sugar}</span> : null}
                  {v.weight ? <span className="vital-chip"><i className="bi bi-person"></i> {v.weight}kg</span> : null}
                  {v.temp ? <span className="vital-chip"><i className="bi bi-thermometer"></i> {v.temp}°F</span> : null}
                  {v.o2 ? <span className="vital-chip"><i className="bi bi-lungs"></i> SpO2: {v.o2}%</span> : null}
                </div>
                <div className="detail-grid">
                  {v.diagnosis ? <div className="detail-item"><div className="detail-label">Diagnosis</div><div className="detail-value">{v.diagnosis}</div></div> : null}
                  {v.symptoms ? <div className="detail-item"><div className="detail-label">Symptoms</div><div className="detail-value">{v.symptoms}</div></div> : null}
                  {v.notes ? <div className="detail-item" style={{ gridColumn: "1/-1" }}><div className="detail-label">Doctor Notes</div><div className="detail-value">{v.notes}</div></div> : null}
                </div>
              </div>
            ) : null}
          </div>
        );
      })}
      {pages > 1 ? (
        <div className="d-flex justify-content-center mt-3">
          <ul className="pagination pagination-sm">
            <li className={"page-item" + (page === 1 ? " disabled" : "")}><a className="page-link" href="#" onClick={(e) => { e.preventDefault(); setPage(page - 1); }}>&laquo;</a></li>
            {Array.from({ length: pages }, (_, i) => i + 1).map((n) => (
              <li key={n} className={"page-item" + (n === page ? " active" : "")}><a className="page-link" href="#" onClick={(e) => { e.preventDefault(); setPage(n); }}>{n}</a></li>
            ))}
            <li className={"page-item" + (page === pages ? " disabled" : "")}><a className="page-link" href="#" onClick={(e) => { e.preventDefault(); setPage(page + 1); }}>&raquo;</a></li>
          </ul>
        </div>
      ) : null}
    </div>
  );
}
