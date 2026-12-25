import { formatDate } from "../healthFormat";

export default function HealthAlertsView({ alerts, onRestock }) {
  if (!alerts || !alerts.length) {
    return <div className="tab-panel active"><div className="empty-state"><i className="bi bi-check-circle-fill" style={{ fontSize: 48, color: "var(--green)" }}></i><p>All stocks are sufficient!</p></div></div>;
  }
  return (
    <div className="tab-panel active">
      {alerts.map((item) => (
        <div className={"alert-card " + item.status} key={item.id}>
          <div className="alert-card-body">
            <div className={"alert-icon " + item.status}><i className={"bi " + (item.status === "out" ? "bi-x-octagon-fill" : "bi-exclamation-triangle-fill")}></i></div>
            <div className="alert-info">
              <div className="alert-med-name">{item.med}</div>
              <div className="alert-stats">
                <span className="alert-stat">Current: <strong>{item.qty}</strong></span>
                <span className="alert-stat">Minimum: <strong>{item.minQty}</strong></span>
                {item.expiry ? <span className="alert-stat">Expiry: <strong>{formatDate(item.expiry)}</strong></span> : null}
              </div>
            </div>
            <span className={"stock-chip " + item.status}>{item.status === "out" ? "Out of Stock" : "Low Stock"}</span>
            <button className="btn-primary-custom" onClick={() => onRestock(item)}><i className="bi bi-plus-lg"></i> Restock</button>
          </div>
        </div>
      ))}
    </div>
  );
}
