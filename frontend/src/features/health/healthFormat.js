export function formatDate(iso) {
  if (!iso) return "—";
  const [y, m, d] = String(iso).split("-").map(Number);
  return new Date(y, m - 1, d).toLocaleDateString("en-IN", { day: "2-digit", month: "short", year: "numeric" });
}

export function formatLongDate(iso) {
  if (!iso) return "";
  const [y, m, d] = String(iso).split("-").map(Number);
  return new Date(y, m - 1, d).toLocaleDateString("en-IN", { weekday: "long", day: "numeric", month: "long", year: "numeric" });
}

export function todayIso() {
  const d = new Date();
  return d.getFullYear() + "-" + String(d.getMonth() + 1).padStart(2, "0") + "-" + String(d.getDate()).padStart(2, "0");
}

export function addDays(iso, n) {
  const [y, m, d] = String(iso).split("-").map(Number);
  const dt = new Date(y, m - 1, d + n);
  return dt.getFullYear() + "-" + String(dt.getMonth() + 1).padStart(2, "0") + "-" + String(dt.getDate()).padStart(2, "0");
}

export function medTypeIcon(type) {
  return {
    Tablet: "bi-capsule",
    Capsule: "bi-capsule",
    Syrup: "bi-droplet-fill",
    Injection: "bi-thermometer",
    Inhaler: "bi-wind",
    Nebulizer: "bi-cloud-fill",
    Drops: "bi-droplet",
    "Test Strip": "bi-eyedropper",
    Other: "bi-box",
  }[type] || "bi-capsule-pill";
}

export function doseUnit(type) {
  return {
    Tablet: { unit: "tab", placeholder: "e.g. 1", hint: "Enter number of tablets" },
    Capsule: { unit: "cap", placeholder: "e.g. 1", hint: "Enter number of capsules" },
    Syrup: { unit: "ml", placeholder: "e.g. 5", hint: "Enter dose in ml" },
    Drops: { unit: "drops", placeholder: "e.g. 2", hint: "Enter number of drops" },
    Injection: { unit: "units", placeholder: "e.g. 10", hint: "Enter dose in units" },
    Inhaler: { unit: "puffs", placeholder: "e.g. 2", hint: "Enter number of puffs" },
    Nebulizer: { unit: "ml", placeholder: "e.g. 2.5", hint: "Enter dose in ml" },
    "Test Strip": { unit: "strip", placeholder: "e.g. 1", hint: "As needed — log each use from Occasional schedule" },
    Other: { unit: "pc", placeholder: "e.g. 1", hint: "Enter quantity used each time" },
  }[type] || { unit: "dose", placeholder: "e.g. 1", hint: "Enter dose" };
}

export function statusColor(status) {
  return { ok: "var(--green)", warn: "var(--amber)", high: "var(--red)" }[status] || "var(--text-muted)";
}

export function statusIcon(status) {
  return { ok: "bi-check-circle-fill", warn: "bi-exclamation-triangle-fill", high: "bi-x-octagon-fill" }[status] || "";
}

export function downloadJson(filename, data) {
  const blob = new Blob([JSON.stringify(data, null, 2)], { type: "application/json" });
  const url = URL.createObjectURL(blob);
  const a = document.createElement("a");
  a.href = url;
  a.download = filename;
  document.body.appendChild(a);
  a.click();
  a.remove();
  URL.revokeObjectURL(url);
}

export function openPrint(title, body) {
  const w = window.open("", "_blank");
  if (!w) return;
  w.document.write(`<!DOCTYPE html><html><head><title>${title}</title><link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet"><style>body{padding:24px;font-size:13px}table{width:100%;border-collapse:collapse}th,td{padding:8px 12px;border:1px solid #ddd;text-align:left}th{background:#e8f1fb;font-weight:600}h2{color:#0f4f93}@media print{button{display:none}}</style></head><body><h2>${title}</h2><p style="color:#666;font-size:12px">Generated: ${new Date().toLocaleString("en-IN")}</p><hr>${body}<br><button onclick="window.print()" class="btn btn-primary btn-sm mt-2">Print</button></body></html>`);
  w.document.close();
}
