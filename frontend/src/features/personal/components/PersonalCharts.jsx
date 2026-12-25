import { money } from "../personalFormat";

function compactMoney(n) {
  const v = Number(n) || 0;
  if (v >= 100000) return `${Math.round(v / 1000)}k`;
  if (v >= 1000) return `${(v / 1000).toFixed(v >= 10000 ? 0 : 1)}k`;
  return String(Math.round(v));
}

function niceMax(n) {
  if (n <= 0) return 1;
  const mag = 10 ** Math.floor(Math.log10(n));
  const nrm = n / mag;
  const nice = nrm <= 1 ? 1 : nrm <= 2 ? 2 : nrm <= 5 ? 5 : 10;
  return nice * mag;
}

export function BarChart({ items, currency }) {
  const width = 720;
  const height = 260;
  const padL = 48;
  const padR = 12;
  const padT = 16;
  const padB = 36;
  const max = niceMax(Math.max(0, ...items.map((item) => Number(item.value) || 0)));
  const innerW = width - padL - padR;
  const innerH = height - padT - padB;
  const gap = items.length > 20 ? 2 : items.length > 12 ? 4 : 8;
  const barW = items.length ? Math.max(4, (innerW - gap * (items.length + 1)) / items.length) : 0;
  return (
    <svg className="chart-svg" viewBox={`0 0 ${width} ${height}`} role="img">
      {[0, 1, 2, 3, 4].map((tick) => {
        const val = max * (1 - tick / 4);
        const y = padT + innerH * (tick / 4);
        return (
          <g key={tick}>
            <line className="chart-grid" x1={padL} y1={y} x2={width - padR} y2={y} />
            <text className="axis" x={padL - 8} y={y + 4} textAnchor="end">{compactMoney(val)}</text>
          </g>
        );
      })}
      {items.map((item, i) => {
        const value = Number(item.value) || 0;
        const h = max ? (value / max) * innerH : 0;
        const x = padL + gap + i * (barW + gap);
        const y = padT + innerH - h;
        const showLabel = items.length <= 14 || i % Math.ceil(items.length / 12) === 0 || i === items.length - 1;
        return (
          <g key={item.label + i}>
            <rect className={"bar" + (item.alt ? " alt" : "")} x={x} y={y} width={barW} height={Math.max(h, value ? 2 : 0)} rx="3">
              <title>{`${item.label}: ${money(value, currency)}`}</title>
            </rect>
            {showLabel ? <text className="axis" x={x + barW / 2} y={height - 12} textAnchor="middle">{item.short || item.label}</text> : null}
          </g>
        );
      })}
    </svg>
  );
}

export function HBars({ items, total, currency, clickable, activeLabel, onClick }) {
  const max = Math.max(1, ...items.map((item) => Number(item.value) || 0));
  if (!items.length) return <div className="empty">No data for this month</div>;
  return items.map((item) => {
    const value = Number(item.value) || 0;
    return (
      <div
        key={item.label}
        className={"hbar-row" + (clickable ? " clickable" : "") + (activeLabel === item.label ? " active" : "")}
        onClick={clickable ? () => onClick(item.label) : undefined}
        title={`${item.label}: ${money(value, currency)}${total ? ` · ${Math.round((value / total) * 100)}%` : ""}`}
      >
        <span>{item.label}</span>
        <div className="hbar-track"><div className="hbar-fill" style={{ width: `${Math.max(2, (value / max) * 100)}%` }} /></div>
        <span className="amount">{money(value, currency)}</span>
      </div>
    );
  });
}
