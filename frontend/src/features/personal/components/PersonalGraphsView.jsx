import { money, monthLabel } from "../personalFormat";
import { BarChart, HBars } from "./PersonalCharts";

export default function PersonalGraphsView({ graphs, month, cat, onMonth, onCat, currency }) {
  const monthly = (graphs?.monthly || []).map((row) => ({
    label: monthLabel(row.month),
    short: monthLabel(row.month),
    value: Number(row.value) || 0,
    alt: row.selected,
  }));
  const daily = (graphs?.daily || []).map((row) => ({ label: `Day ${row.day}`, short: String(row.day), value: Number(row.value) || 0 }));
  const yearTotal = Number(graphs?.yearTotal) || 0;
  return (
    <section className="view active">
      <div className="page-header"><div><h1>Expense Graph</h1><p>Bars by month, category, day, and payment mode</p></div></div>
      <div className="filters">
        <input type="month" value={month} onChange={(e) => onMonth(e.target.value)} />
        <select value={cat} onChange={(e) => onCat(e.target.value)}>
          <option value="">All categories</option>
          {(graphs?.categories || []).map((row) => <option key={row.label} value={row.label}>{row.label}</option>)}
        </select>
      </div>
      <div className="grid grid-3" style={{ marginBottom: 16 }}>
        <div className="card stat-card"><div className="label">Selected month</div><div className="value">{money(graphs?.monthTotal, currency)}</div><div className="sub">{graphs?.monthCount || 0} expenses · {monthLabel(month)}</div></div>
        <div className="card stat-card"><div className="label">Last 12 months</div><div className="value">{money(yearTotal, currency)}</div><div className="sub">{money(graphs?.yearAverage, currency)} avg / month</div></div>
        <div className="card stat-card"><div className="label">Peak day</div><div className="value">{Number(graphs?.peakValue) ? money(graphs.peakValue, currency) : "—"}</div><div className="sub">{Number(graphs?.peakValue) ? "Day " + graphs.peakDay : "No spend yet"}</div></div>
      </div>
      <div className="card chart-card" style={{ marginBottom: 16 }}>
        <h3>Daily spend</h3>
        <p className="chart-sub">{monthLabel(month)}</p>
        {(graphs?.monthCount || 0) ? <BarChart items={daily} currency={currency} /> : <div className="empty">No daily spend this month</div>}
      </div>
      <div className="grid grid-2">
        <div className="card chart-card">
          <h3>By category</h3>
          <p className="chart-sub">{monthLabel(month)} · click a bar to filter payment mode</p>
          <HBars items={graphs?.categories || []} total={Number(graphs?.monthTotal) || 0} currency={currency} clickable activeLabel={cat} onClick={(label) => onCat(cat === label ? "" : label)} />
        </div>
        <div className="card chart-card">
          <h3>By payment mode</h3>
          <p className="chart-sub">{cat ? `${cat} · ${monthLabel(month)}` : `${monthLabel(month)} · all categories`}</p>
          {(graphs?.paymentModes || []).length ? <HBars items={graphs.paymentModes} total={(graphs.paymentModes || []).reduce((sum, row) => sum + (Number(row.value) || 0), 0)} currency={currency} /> : <div className="empty">{cat ? `No payment mode data for ${cat}` : "No payment mode data this month"}</div>}
        </div>
      </div>
      <div className="card chart-card" style={{ marginTop: 16 }}>
        <h3>Monthly spend</h3>
        <p className="chart-sub">Last 12 months</p>
        {monthly.some((row) => row.value) ? <BarChart items={monthly} currency={currency} /> : <div className="empty">Add expenses to see monthly bars</div>}
      </div>
    </section>
  );
}
