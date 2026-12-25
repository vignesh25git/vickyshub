import LeaveCharts from "./LeaveCharts";

const TABS = [
  ["monthly", "Monthly Report"],
  ["yearly", "Yearly Summary"],
  ["usage", "Usage by Type"],
  ["planned-vs-actual", "Planned vs Actual"],
  ["holidays", "Holiday Summary"],
  ["trend", "Balance Trend"],
  ["forecast", "Future Forecast"],
];

const TITLES = {
  monthly: "Monthly Leave Report",
  yearly: "Yearly Summary",
  usage: "Leave Usage by Type",
  "planned-vs-actual": "Planned vs Actual",
  holidays: "Holiday Summary",
  trend: "Balance Trend",
  forecast: "Future Balance Forecast",
};

const MONTHS = ["Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"];

export default function LeaveReportsView({ board, tab, onTab, root }) {
  if (!board) return null;
  return (
    <section className="view view-active" aria-labelledby="reports-title">
      <div className="view-header">
        <div>
          <h1 id="reports-title">Reports & Charts</h1>
          <p className="view-subtitle">Usage insights, trends, and future balance forecast</p>
        </div>
      </div>
      <div className="reports-tabs" role="tablist" aria-label="Report sections">
        {TABS.map(([id, label]) => (
          <button key={id} type="button" className={"tab" + (tab === id ? " active" : "")} role="tab" aria-selected={tab === id} onClick={() => onTab(id)}>
            {label}
          </button>
        ))}
      </div>
      <LeaveCharts board={board} root={root} />
      <article className="card report-panel">
        <header className="card-header"><h2>{TITLES[tab] || "Report"}</h2></header>
        <div className="report-body">{panel(board, tab)}</div>
      </article>
    </section>
  );
}

function panel(board, tab) {
  if (tab === "monthly") {
    return (
      <>
        <p className="help-text">Actual leave usage by month for {board.year}.</p>
        <table>
          <thead><tr><th>Month</th><th>CL</th><th>EL</th><th>SL</th><th>Total</th></tr></thead>
          <tbody>
            {board.monthly.map((row, index) => (
              <tr key={row.month}>
                <td>{MONTHS[index]}</td>
                <td>{row.CL}</td><td>{row.EL}</td><td>{row.SL}</td>
                <td><strong>{row.CL + row.EL + row.SL}</strong></td>
              </tr>
            ))}
          </tbody>
        </table>
      </>
    );
  }
  if (tab === "yearly") {
    const bal = board.balances;
    return (
      <table>
        <tbody>
          <tr><th>Year</th><td>{board.year}</td></tr>
          <tr><th>CL available / used / total</th><td>{bal.CL.available} / {bal.CL.used} / {bal.CL.total}</td></tr>
          <tr><th>EL carry + this year = earned</th><td>{bal.EL.broughtForward} + {bal.EL.currentYearEarned} = {bal.EL.earned}</td></tr>
          <tr><th>EL used (from carry / from year)</th><td>{bal.EL.used} ({bal.EL.usedFromCarry} / {bal.EL.usedFromCurrent})</td></tr>
          <tr><th>EL available</th><td>{bal.EL.available}</td></tr>
          <tr><th>SL earned / used / available / max</th><td>{bal.SL.earned} / {bal.SL.used} / {bal.SL.available} / {bal.SL.max}</td></tr>
          <tr><th>Total available</th><td><strong>{bal.total.available}</strong></td></tr>
          <tr><th>Utilization</th><td>{bal.total.utilization}%</td></tr>
          <tr><th>Planned leaves (active)</th><td>{board.yearly.activePlans}</td></tr>
          <tr><th>Holidays</th><td>{board.yearly.holidays}</td></tr>
          <tr><th>Months accrued</th><td>{board.yearly.monthsAccrued}</td></tr>
        </tbody>
      </table>
    );
  }
  if (tab === "usage") {
    return (
      <table>
        <thead><tr><th>Type</th><th>Used</th><th>Available</th><th>Pool</th><th>% of usage</th></tr></thead>
        <tbody>
          {board.usage.map((row) => (
            <tr key={row.type}>
              <td>{row.type}</td><td>{row.used}</td><td>{row.available}</td><td>{row.pool}</td><td>{row.percent}%</td>
            </tr>
          ))}
        </tbody>
      </table>
    );
  }
  if (tab === "planned-vs-actual") {
    const row = board.plannedVsActual;
    return (
      <>
        <table>
          <tbody>
            <tr><th>Planned working days (active)</th><td>{row.plannedWorking}</td></tr>
            <tr><th>Planned working days (cancelled)</th><td>{row.plannedCancelled}</td></tr>
            <tr><th>Actual leave days</th><td>{row.actualDays}</td></tr>
            <tr><th>Calendar days where planned ∩ actual</th><td>{row.matched}</td></tr>
            <tr><th>Variance (actual − planned active)</th><td>{row.variance}</td></tr>
          </tbody>
        </table>
        <p className="card-hint">Positive variance means more leave was taken than planned.</p>
      </>
    );
  }
  if (tab === "holidays") {
    if (!board.holidays.count) return <p className="empty-hint">No holidays for this year.</p>;
    return (
      <>
        <p className="help-text">{board.holidays.count} holiday(s) in {board.year}.</p>
        <table>
          <thead><tr><th>Type</th><th>Count</th></tr></thead>
          <tbody>
            {Object.entries(board.holidays.byType).map(([type, count]) => (
              <tr key={type}><td>{type}</td><td>{count}</td></tr>
            ))}
          </tbody>
        </table>
        <table className="report-stack">
          <thead><tr><th>Date</th><th>Name</th><th>Type</th></tr></thead>
          <tbody>
            {board.holidays.holidays.map((holiday) => (
              <tr key={holiday.id}><td>{holiday.date}</td><td>{holiday.name}</td><td>{holiday.type}</td></tr>
            ))}
          </tbody>
        </table>
      </>
    );
  }
  if (tab === "trend") {
    return (
      <>
        <p className="help-text">Available balances at each month-end ({board.year}). EL/SL include accrual through that month.</p>
        <table>
          <thead><tr><th>Month</th><th>CL</th><th>EL</th><th>SL</th><th>Total</th><th>EL earned</th><th>SL earned</th></tr></thead>
          <tbody>
            {board.trend.map((point) => (
              <tr key={point.label}>
                <td>{point.label}</td>
                <td>{point.CL}</td><td>{point.EL}</td><td>{point.SL}</td>
                <td><strong>{point.total}</strong></td>
                <td>{point.earnedEL}</td><td>{point.earnedSL}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </>
    );
  }
  return (
    <>
      <p className="help-text">Forward-looking balances including future accrual and active planned leaves.</p>
      <table>
        <thead><tr><th>Month</th><th>CL</th><th>EL</th><th>SL</th><th>Total</th></tr></thead>
        <tbody>
          {board.forecast.map((point) => (
            <tr key={point.label}>
              <td>{point.label}</td>
              <td>{point.CL}</td><td>{point.EL}</td><td>{point.SL}</td>
              <td><strong>{point.total}</strong></td>
            </tr>
          ))}
        </tbody>
      </table>
    </>
  );
}
