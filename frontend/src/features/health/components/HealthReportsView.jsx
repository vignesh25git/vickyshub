import { formatDate, openPrint } from "../healthFormat";

function table(headers, rows) {
  return `<table><thead><tr>${headers.map((h) => `<th>${h}</th>`).join("")}</tr></thead><tbody>${rows}</tbody></table>`;
}

export default function HealthReportsView({ reports, onToast }) {
  const items = [
    { icon: "📋", title: "Medicine History", desc: "All medicines with dosage details", run: showMeds },
    { icon: "🏥", title: "Visit History", desc: "All doctor visits with vitals", run: showVisits },
    { icon: "📦", title: "Inventory Report", desc: "Stock levels and expiry dates", run: showInv },
    { icon: "⚠️", title: "Low Stock Report", desc: "Medicines needing restock", run: showLow },
    { icon: "🖨️", title: "Print Full Summary", desc: "Complete health summary", run: printAll },
    { icon: "❤️‍🩹", title: "Vitals Report", desc: "BP · Sugar · SpO2 · Temp · Pulse history with stats", run: showVitals },
  ];

  function showMeds() {
    if (!reports?.medicines?.length) { onToast("No medicines."); return; }
    openPrint("Medicine History", table(["Medicine", "Strength", "Type", "Frequency", "Morning", "Afternoon", "Night", "Timing", "Start", "End", "Status", "By"], reports.medicines.map((x) => `<tr><td>${x.name}</td><td>${x.strength || ""}</td><td>${x.type || ""}</td><td>${x.frequency || "daily"}</td><td>${x.morning || ""}</td><td>${x.afternoon || ""}</td><td>${x.night || ""}</td><td>${x.timing || ""}</td><td>${formatDate(x.start)}</td><td>${formatDate(x.end)}</td><td>${x.status || ""}</td><td>${x.prescribedBy || ""}</td></tr>`).join("")));
  }
  function showVisits() {
    if (!reports?.visits?.length) { onToast("No visits."); return; }
    openPrint("Visit History", table(["Date", "Doctor", "Hospital", "Reason", "BP", "Sugar", "Weight", "SpO2", "Diagnosis", "Next Review"], reports.visits.map((x) => `<tr><td>${formatDate(x.date)}</td><td>${x.doctor}</td><td>${x.hospital}</td><td>${x.reason}</td><td>${x.bp || ""}</td><td>${x.sugar || ""}</td><td>${x.weight || ""}</td><td>${x.o2 || ""}</td><td>${x.diagnosis || ""}</td><td>${formatDate(x.nextReview)}</td></tr>`).join("")));
  }
  function showInv() {
    if (!reports?.inventory?.length) { onToast("No inventory."); return; }
    openPrint("Inventory Report", table(["Medicine", "Qty", "Min Qty", "Expiry", "Purchase", "Runs Out On", "Status"], reports.inventory.map((x) => `<tr><td>${x.med}</td><td>${x.qty}</td><td>${x.minQty}</td><td>${formatDate(x.expiry)}</td><td>${formatDate(x.purchase)}</td><td>${x.runOutDate === "out" ? "Out of stock" : x.runOutDate ? formatDate(x.runOutDate) : "—"}</td><td>${x.status === "ok" ? "Sufficient" : x.status === "low" ? "Low Stock" : "Out of Stock"}</td></tr>`).join("")));
  }
  function showLow() {
    if (!reports?.lowStock?.length) { onToast("All stocks fine!"); return; }
    openPrint("Low Stock Report", table(["Medicine", "Qty", "Min Qty", "Status", "Expiry"], reports.lowStock.map((x) => `<tr><td>${x.med}</td><td>${x.qty}</td><td>${x.minQty}</td><td>${x.status === "out" ? "OUT OF STOCK" : "LOW STOCK"}</td><td>${formatDate(x.expiry)}</td></tr>`).join("")));
  }
  function showVitals() {
    if (!reports?.vitals?.length) { onToast("No vitals recorded yet."); return; }
    const mark = (s) => s === "ok" ? " ✓" : s === "warn" ? " ⚠" : s === "high" ? " ✗" : "";
    const rows = reports.vitals.map((r) => `<tr><td>${formatDate(r.date)}</td><td>${r.time || "—"}</td><td>${r.bp || "—"}${mark(r.bpStatus)}</td><td>${r.sugar || "—"}${mark(r.sugarStatus)}</td><td>${r.spo2 || "—"}${mark(r.spo2Status)}</td><td>${r.temp || "—"}${mark(r.tempStatus)}</td><td>${r.pulse || "—"}${mark(r.pulseStatus)}</td><td>${r.comment || ""}</td></tr>`).join("");
    const stats = (reports.vitalStats || []).map((s) => `<tr><td><b>${s.label}</b></td><td>${s.count}</td><td>${s.latest} ${s.unit}</td><td>${s.min} ${s.unit}</td><td>${s.max} ${s.unit}</td><td>${s.avg} ${s.unit}</td></tr>`).join("");
    openPrint("Vitals History Report", table(["Date", "Time", "BP (mmHg)", "Sugar (mg/dL)", "SpO2 (%)", "Temp (°F)", "Pulse (bpm)", "Comments"], rows) + "<br><h3>Summary Statistics</h3>" + table(["Vital", "Count", "Latest", "Min", "Max", "Avg"], stats));
  }
  function printAll() {
    if (!reports) return;
    const html = `<p>Visits: <b>${reports.visitCount}</b> | Active Medicines: <b>${reports.activeMedicineCount}</b> | Today: <b>${reports.todayCompletionPct}%</b></p><hr><h3>Recent Visits</h3>`
      + table(["Date", "Doctor", "Hospital", "Reason", "Diagnosis"], (reports.recentVisits || []).map((x) => `<tr><td>${formatDate(x.date)}</td><td>${x.doctor}</td><td>${x.hospital}</td><td>${x.reason}</td><td>${x.diagnosis || ""}</td></tr>`).join(""))
      + "<hr><h3>Active Medicines</h3>"
      + table(["Medicine", "Strength", "Frequency", "Morning", "Afternoon", "Night", "Timing"], (reports.activeMedicines || []).map((x) => `<tr><td>${x.name}</td><td>${x.strength || ""}</td><td>${x.frequency || "daily"}</td><td>${x.morning || ""}</td><td>${x.afternoon || ""}</td><td>${x.night || ""}</td><td>${x.timing || ""}</td></tr>`).join(""))
      + "<hr><h3>Inventory</h3>"
      + table(["Medicine", "Qty", "Min", "Status"], (reports.inventory || []).map((x) => `<tr><td>${x.med}</td><td>${x.qty}</td><td>${x.minQty}</td><td>${x.status === "ok" ? "OK" : x.status === "low" ? "LOW" : "OUT"}</td></tr>`).join(""))
      + "<hr><h3>Recent Vitals (Last 20)</h3>"
      + table(["Date", "Time", "BP", "Sugar", "SpO2", "Temp", "Pulse", "Comments"], (reports.recentVitals || []).map((r) => `<tr><td>${formatDate(r.date)}</td><td>${r.time || ""}</td><td>${r.bp || "—"}</td><td>${r.sugar || "—"}</td><td>${r.spo2 || "—"}</td><td>${r.temp || "—"}</td><td>${r.pulse || "—"}</td><td>${r.comment || ""}</td></tr>`).join(""));
    openPrint("Mother's Health Summary", html);
  }

  return (
    <div className="tab-panel active">
      <div className="row g-3">
        {items.map((item) => (
          <div className="col-md-4 col-sm-6" key={item.title}>
            <div className="report-card" onClick={item.run}>
              <div className="report-card-icon">{item.icon}</div>
              <div className="report-card-title">{item.title}</div>
              <div className="report-card-desc">{item.desc}</div>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}
