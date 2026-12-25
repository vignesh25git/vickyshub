import { formatDate } from "../healthFormat";

export default function HealthDashboardView({ overview }) {
  if (!overview) return null;
  const cards = [
    { icon: "bi-clipboard2-pulse-fill", color: "#1a6fc4", bg: "#e8f1fb", val: overview.visitCount, lbl: "Total Visits" },
    { icon: "bi-capsule-pill", color: "#1a9e5c", bg: "#e6f7ef", val: overview.activeMedicineCount, lbl: "Active Medicines" },
    { icon: "bi-calendar2-check-fill", color: "#6c4bb4", bg: "#f0ebfb", val: overview.todayDueCount, lbl: "Today's Medicines" },
    { icon: "bi-exclamation-triangle", color: "#e07b10", bg: "#fff3e0", val: overview.runningLowCount, lbl: "Running Low" },
    { icon: "bi-x-octagon-fill", color: "#d63a3a", bg: "#fdeaea", val: overview.outOfStockCount, lbl: "Out of Stock" },
    { icon: "bi-patch-check-fill", color: "#1a9e5c", bg: "#e6f7ef", val: overview.todayCompletionPct + "%", lbl: "Today's Completion" },
  ];
  const recent = overview.recentVisit;
  const upcoming = overview.upcomingReview;
  return (
    <div className="tab-panel active">
      <div className="row g-3 mb-4">
        {cards.map((card) => (
          <div className="col-xl-2 col-lg-4 col-sm-6" key={card.lbl}>
            <div className="dash-card">
              <div className="dash-card-icon" style={{ background: card.bg, color: card.color }}><i className={"bi " + card.icon}></i></div>
              <div className="dash-card-body"><div className="dash-card-val">{card.val}</div><div className="dash-card-lbl">{card.lbl}</div></div>
            </div>
          </div>
        ))}
      </div>
      <div className="row g-3">
        <div className="col-lg-6">
          <div className="card-panel">
            <div className="panel-header"><i className="bi bi-clock-history"></i> Recent Doctor Visit</div>
            {recent ? (
              <div className="panel-body">
                <div className="detail-grid">
                  <div className="detail-item"><div className="detail-label">Date</div><div className="detail-value">{formatDate(recent.date)}</div></div>
                  <div className="detail-item"><div className="detail-label">Doctor</div><div className="detail-value">{recent.doctor}</div></div>
                  <div className="detail-item"><div className="detail-label">Hospital</div><div className="detail-value">{recent.hospital}</div></div>
                  <div className="detail-item"><div className="detail-label">Reason</div><div className="detail-value">{recent.reason}</div></div>
                  {recent.diagnosis ? <div className="detail-item" style={{ gridColumn: "1/-1" }}><div className="detail-label">Diagnosis</div><div className="detail-value">{recent.diagnosis}</div></div> : null}
                  {upcoming ? (
                    <div className="detail-item" style={{ gridColumn: "1/-1" }}>
                      <div className="detail-label">Next Review</div>
                      <div className="detail-value"><span className={"review-badge" + (overview.upcomingDays <= 3 ? " soon" : "")}>{formatDate(upcoming.nextReview)} ({overview.upcomingDays} days)</span></div>
                    </div>
                  ) : null}
                </div>
              </div>
            ) : <div className="empty-state"><i className="bi bi-clipboard2-x"></i><p>No visits recorded yet</p></div>}
          </div>
        </div>
        <div className="col-lg-6">
          <div className="card-panel">
            <div className="panel-header"><i className="bi bi-exclamation-triangle-fill text-warning"></i> Low Stock Medicines</div>
            {overview.lowStock && overview.lowStock.length ? (
              <div className="panel-body">
                {overview.lowStock.map((item) => (
                  <div className="upcoming-review-item" key={item.id}>
                    <span className={"stock-chip " + item.status}>{item.status === "out" ? "Out" : "Low"}</span>
                    <span className="fw-600">{item.med}</span>
                    <span className="text-muted fs-12 ms-auto">Qty: {item.qty} / Min: {item.minQty}</span>
                  </div>
                ))}
              </div>
            ) : <div className="empty-state"><i className="bi bi-check-circle"></i><p>All stocks sufficient!</p></div>}
          </div>
        </div>
      </div>
    </div>
  );
}
