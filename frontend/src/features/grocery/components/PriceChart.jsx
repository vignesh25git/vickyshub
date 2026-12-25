const COLORS = ["#2f6fed", "#16a34a", "#e07b10", "#7c3aed", "#db2777", "#0891b2", "#ca8a04", "#dc2626", "#4f46e5", "#0d9488"];

function money(n) {
  return "₹" + Number(n).toLocaleString("en-IN", { minimumFractionDigits: 2, maximumFractionDigits: 2 });
}

function shortFmt(n) {
  const value = Number(n);
  if (value >= 1000) return "₹" + Math.round(value / 100) / 10 + "k";
  return "₹" + Math.round(value);
}

export function colorFor(name, names) {
  const index = Math.max(0, names.indexOf(name));
  return COLORS[index % COLORS.length];
}

export default function PriceChart({ series, minW = 760 }) {
  const pts = series.flatMap((s) => s.points.map((p) => ({ ...p, name: s.name, color: s.color })));
  if (!pts.length) {
    return <p className="empty">Add a few purchases to see a graph.</p>;
  }
  const multi = series.length > 1;
  const bw = 40;
  const gap = 6;
  const groupGap = 34;
  const pad = { l: 64, r: 20, t: 30, b: multi ? 120 : 46 };
  const H = multi ? 440 : 340;
  const base = H - pad.b;
  const dates = [...new Set(pts.map((p) => p.date))].sort();
  let cursor = pad.l + 16;
  const groups = dates.map((d) => {
    const g = pts.filter((p) => p.date === d);
    const w = g.length * bw + (g.length - 1) * gap;
    const grp = { d, g, w, x0: cursor };
    cursor += w + groupGap;
    return grp;
  });
  const W = Math.max(minW, cursor - groupGap + 16 + pad.r);
  const maxY = (Math.max(...pts.map((p) => Number(p.price))) || 1) * 1.12;
  const y = (v) => pad.t + (1 - v / maxY) * (base - pad.t);

  return (
    <div className="chart-wrap">
      <svg viewBox={`0 0 ${W} ${H}`} role="img" style={{ width: `${W}px`, height: `${H}px`, maxWidth: "none", margin: "0 auto" }}>
        {[0, 1, 2, 3, 4].map((i) => {
          const v = (maxY * i) / 4;
          const yy = y(v);
          return (
            <g key={i}>
              <line x1={pad.l} y1={yy} x2={W - pad.r} y2={yy} stroke="currentColor" opacity=".12" />
              <text x={pad.l - 8} y={yy + 4} textAnchor="end" fontSize="11" fill="currentColor" opacity=".6">{shortFmt(Math.round(v))}</text>
            </g>
          );
        })}
        {groups.map((grp) => (
          <g key={grp.d}>
            {grp.g.map((p, i) => {
              const x = grp.x0 + i * (bw + gap);
              const top = y(Number(p.price));
              const cx = x + bw / 2;
              const label = p.name.length > 16 ? p.name.slice(0, 15) + "…" : p.name;
              return (
                <g key={`${p.name}-${i}`}>
                  <rect x={x} y={top} width={bw} height={Math.max(1, base - top)} rx="4" fill={p.color} opacity={p.hl === false ? 0.4 : 1}>
                    <title>{`${p.name} · ${p.date} · ${money(p.price)}`}</title>
                  </rect>
                  <text x={cx} y={top - 6} textAnchor="middle" fontSize="11" fontWeight="700" fill="currentColor">{shortFmt(p.price)}</text>
                  {multi && (
                    <text x={cx} y={base + 14} textAnchor="end" fontSize="11" fill="currentColor" opacity=".75" transform={`rotate(-45 ${cx} ${base + 14})`}>{label}</text>
                  )}
                </g>
              );
            })}
            <text x={grp.x0 + grp.w / 2} y={multi ? H - 10 : base + 24} textAnchor="middle" fontSize="12" fontWeight="600" fill="currentColor" opacity=".8">
              {new Date(grp.d + "T00:00:00").toLocaleDateString("en-IN", { day: "numeric", month: "short" })}
            </text>
          </g>
        ))}
        <line x1={pad.l} y1={base} x2={W - pad.r} y2={base} stroke="currentColor" opacity=".3" />
      </svg>
    </div>
  );
}
