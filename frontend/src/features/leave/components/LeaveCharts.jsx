import { useEffect, useRef } from "react";

function themeColor(root, name, fallback) {
  if (!root) return fallback;
  const value = getComputedStyle(root).getPropertyValue(name).trim();
  return value || fallback;
}

function pie(canvas, slices) {
  const ctx = canvas.getContext("2d");
  const w = canvas.width;
  const h = canvas.height;
  ctx.clearRect(0, 0, w, h);
  const total = slices.reduce((sum, slice) => sum + slice.value, 0) || 1;
  let angle = -Math.PI / 2;
  const cx = w / 2;
  const cy = h / 2 - 10;
  const radius = Math.min(w, h) / 2 - 28;
  slices.forEach((slice) => {
    const next = angle + (slice.value / total) * Math.PI * 2;
    ctx.beginPath();
    ctx.moveTo(cx, cy);
    ctx.arc(cx, cy, radius, angle, next);
    ctx.closePath();
    ctx.fillStyle = slice.color;
    ctx.fill();
    angle = next;
  });
}

function bars(canvas, labels, series) {
  const ctx = canvas.getContext("2d");
  const w = canvas.width;
  const h = canvas.height;
  ctx.clearRect(0, 0, w, h);
  const max = Math.max(1, ...series.flatMap((item) => item.values));
  const left = 28;
  const bottom = 28;
  const top = 16;
  const group = (w - left - 8) / labels.length;
  const barW = Math.max(4, (group - 8) / series.length);
  labels.forEach((label, index) => {
    series.forEach((item, seriesIndex) => {
      const value = item.values[index] || 0;
      const height = ((h - bottom - top) * value) / max;
      ctx.fillStyle = item.color;
      ctx.fillRect(left + index * group + seriesIndex * barW, h - bottom - height, barW - 1, height);
    });
    ctx.fillStyle = "#5b6f7c";
    ctx.font = "10px sans-serif";
    ctx.fillText(label, left + index * group, h - 10);
  });
}

export default function LeaveCharts({ board, root }) {
  const pieRef = useRef(null);
  const compareRef = useRef(null);
  const barRef = useRef(null);
  useEffect(() => {
    if (!board) return;
    const cl = themeColor(root, "--cl", "#0f766e");
    const el = themeColor(root, "--el", "#1d4e89");
    const planned = themeColor(root, "--planned", "#2563eb");
    const actual = themeColor(root, "--actual", "#7c3aed");
    const labels = ["Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"];
    if (pieRef.current) {
      pie(pieRef.current, [
        { label: "CL", value: board.balances.CL.used, color: cl },
        { label: "EL", value: board.balances.EL.used, color: el },
        { label: "SL", value: board.balances.SL.used, color: "#eab308" },
      ]);
    }
    if (compareRef.current) {
      bars(compareRef.current, labels, [
        { color: planned, values: board.plannedByMonth },
        { color: actual, values: board.actualByMonth },
      ]);
    }
    if (barRef.current) {
      bars(barRef.current, labels, [
        { color: cl, values: board.monthly.map((row) => row.CL) },
        { color: el, values: board.monthly.map((row) => row.EL) },
        { color: "#eab308", values: board.monthly.map((row) => row.SL) },
      ]);
    }
  }, [board, root]);
  return (
    <div className="card-grid charts-grid">
      <article className="card chart-card">
        <header className="card-header"><h2>Leave Usage</h2></header>
        <canvas ref={pieRef} width="320" height="240" aria-label="Pie chart of leave usage" />
      </article>
      <article className="card chart-card">
        <header className="card-header"><h2>Planned vs Actual</h2></header>
        <canvas ref={compareRef} width="400" height="240" aria-label="Planned versus actual leave days by month" />
      </article>
      <article className="card chart-card chart-wide">
        <header className="card-header"><h2>Monthly Leave Days</h2></header>
        <canvas ref={barRef} width="720" height="300" aria-label="Monthly leave days bar chart" />
      </article>
    </div>
  );
}
