import { useEffect, useRef, useState } from "react";
import EnvBadge from "../../../EnvBadge";
import { healthApi } from "../api/healthApi";
import HealthSidebar from "../components/HealthSidebar";
import HealthDashboardView from "../components/HealthDashboardView";
import HealthVisitsView from "../components/HealthVisitsView";
import HealthMedicinesView from "../components/HealthMedicinesView";
import HealthScheduleView from "../components/HealthScheduleView";
import HealthInventoryView from "../components/HealthInventoryView";
import HealthAlertsView from "../components/HealthAlertsView";
import HealthVitalsView from "../components/HealthVitalsView";
import HealthReportsView from "../components/HealthReportsView";
import HealthDialogs from "../components/HealthDialogs";
import { addDays, downloadJson, todayIso } from "../healthFormat";
import "../health.css";
import "../health-views.css";

const TITLES = {
  dashboard: "Dashboard",
  visits: "Doctor Visit History",
  medicines: "Medicine Management",
  schedule: "Daily Medicine Schedule",
  inventory: "Medicine Inventory",
  alerts: "Low Stock Alerts",
  reports: "Reports",
  vitals: "Vitals Tracker — BP · Sugar · SpO2 · Temp",
};

function ensureStylesheet(href) {
  if (document.querySelector(`link[data-health-asset="${href}"]`)) return;
  const link = document.createElement("link");
  link.rel = "stylesheet";
  link.href = href;
  link.dataset.healthAsset = href;
  document.head.appendChild(link);
}

export default function HealthPage({ env }) {
  const rootRef = useRef(null);
  const backupRef = useRef(null);
  const [view, setView] = useState("dashboard");
  const [menuOpen, setMenuOpen] = useState(false);
  const [theme, setTheme] = useState(localStorage.getItem("mht-theme") || "light");
  const [error, setError] = useState("");
  const [loaded, setLoaded] = useState(false);
  const [toast, setToast] = useState("");
  const [clock, setClock] = useState({ date: "", time: "" });
  const [overview, setOverview] = useState(null);
  const [visitCards, setVisitCards] = useState([]);
  const [medicines, setMedicines] = useState([]);
  const [inventory, setInventory] = useState([]);
  const [alerts, setAlerts] = useState([]);
  const [schedule, setSchedule] = useState(null);
  const [scheduleDate, setScheduleDate] = useState(todayIso());
  const [slot, setSlot] = useState("morning");
  const [invView, setInvView] = useState("stock");
  const [planStart, setPlanStart] = useState(addDays(todayIso(), 1));
  const [planDays, setPlanDays] = useState(30);
  const [planner, setPlanner] = useState(null);
  const [vitals, setVitals] = useState(null);
  const [reports, setReports] = useState(null);
  const [visitDraft, setVisitDraft] = useState(null);
  const [visitDetail, setVisitDetail] = useState(null);
  const [medDraft, setMedDraft] = useState(null);
  const [invDraft, setInvDraft] = useState(null);
  const [vitalDraft, setVitalDraft] = useState(null);
  const [confirm, setConfirm] = useState(null);

  function showToast(message) {
    setToast(message);
    setTimeout(() => setToast(""), 2200);
  }

  async function reload() {
    const [nextOverview, nextVisits, nextMeds, nextInv, nextAlerts, nextSchedule, nextPlanner, nextVitals, nextReports] = await Promise.all([
      healthApi.overview(),
      healthApi.visitBoard(),
      healthApi.medicines(),
      healthApi.inventory(),
      healthApi.alerts(),
      healthApi.scheduleBoard(scheduleDate),
      healthApi.planner(planStart, planDays),
      healthApi.vitalsBoard(),
      healthApi.reports(),
    ]);
    setOverview(nextOverview);
    setVisitCards(nextVisits);
    setMedicines(nextMeds);
    setInventory(nextInv);
    setAlerts(nextAlerts);
    setSchedule(nextSchedule);
    setPlanner(nextPlanner);
    setVitals(nextVitals);
    setReports(nextReports);
    setLoaded(true);
    setError("");
  }

  useEffect(() => {
    ensureStylesheet("https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css");
    ensureStylesheet("https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css");
    ensureStylesheet("https://fonts.googleapis.com/css2?family=Inter:wght@300;400;500;600;700&family=JetBrains+Mono:wght@400;500&display=swap");
    const tick = () => {
      const n = new Date();
      setClock({
        date: n.toLocaleDateString("en-IN", { weekday: "long", day: "numeric", month: "long", year: "numeric" }),
        time: n.toLocaleTimeString("en-IN", { hour: "2-digit", minute: "2-digit", second: "2-digit", hour12: true }),
      });
    };
    tick();
    const id = setInterval(tick, 1000);
    reload().catch((err) => {
      setLoaded(false);
      setError(err.message || "Could not load health data");
    });
    return () => clearInterval(id);
  }, []);

  useEffect(() => {
    if (!loaded) return;
    healthApi.scheduleBoard(scheduleDate).then(setSchedule).catch((err) => setError(err.message));
  }, [scheduleDate, loaded]);

  useEffect(() => {
    if (!loaded) return;
    healthApi.planner(planStart, planDays).then(setPlanner).catch((err) => setError(err.message));
  }, [planStart, planDays, loaded]);

  async function saveIfReady(work) {
    if (!loaded) {
      showToast("Health data did not load. Saving is turned off.");
      return;
    }
    try {
      await work();
      await reload();
    } catch (err) {
      showToast(err.message || "Could not save");
    }
  }

  function askDelete(message, work) {
    setConfirm({
      message,
      onYes: async () => {
        setConfirm(null);
        await saveIfReady(work);
      },
    });
  }

  function importBackup() {
    backupRef.current?.click();
  }

  return (
    <div className="health-app" ref={rootRef} data-theme={theme}>
      <div className="health-env"><EnvBadge env={env} /></div>
      <HealthSidebar view={view} onView={(next) => { setView(next); setMenuOpen(false); if (next === "schedule") { setScheduleDate(todayIso()); const h = new Date().getHours(); setSlot(h < 12 ? "morning" : h < 17 ? "afternoon" : "night"); } }} clock={clock} theme={theme} onTheme={() => { const next = theme === "dark" ? "light" : "dark"; setTheme(next); localStorage.setItem("mht-theme", next); }} empty={overview?.empty} onBackup={importBackup} menuOpen={menuOpen} alertCount={alerts.length} />
      {menuOpen ? <div className="sidebar-overlay show" onClick={() => setMenuOpen(false)}></div> : null}
      <div className="mobile-topbar d-lg-none">
        <button className="sidebar-toggle" onClick={() => setMenuOpen((open) => !open)}><i className="bi bi-list"></i></button>
        <span className="mobile-brand"><i className="bi bi-heart-pulse-fill"></i> Mother's Health</span>
        {alerts.length ? <span className="badge bg-danger rounded-pill">!</span> : null}
      </div>
      <main className="main-content">
        {error ? <div className="alert alert-danger">{error}</div> : null}
        <div className="page-header">
          <div><h1 className="page-title">{TITLES[view]}</h1><p className="page-sub">{clock.date}</p></div>
        </div>
        {view === "dashboard" ? <HealthDashboardView overview={overview} /> : null}
        {view === "visits" ? <HealthVisitsView cards={visitCards} onAdd={() => setVisitDraft({ date: todayIso() })} onEdit={setVisitDraft} onDelete={(id) => askDelete("Delete this visit? Cannot be undone.", () => healthApi.deleteVisit(id))} onDetail={setVisitDetail} /> : null}
        {view === "medicines" ? <HealthMedicinesView medicines={medicines} onAdd={() => setMedDraft({ type: "Tablet", timing: "After Food", frequency: "daily", status: "active", start: todayIso() })} onEdit={setMedDraft} onDelete={(id) => askDelete("Delete this medicine?", () => healthApi.deleteMedicine(id))} onDuplicate={(med) => saveIfReady(() => healthApi.createMedicine({ ...med, id: undefined, name: med.name + " (Copy)" }))} /> : null}
        {view === "schedule" ? <HealthScheduleView board={schedule} slot={slot} onSlot={setSlot} onPrev={() => setScheduleDate(addDays(scheduleDate, -1))} onNext={() => setScheduleDate(addDays(scheduleDate, 1))} onToday={() => { setScheduleDate(todayIso()); const h = new Date().getHours(); setSlot(h < 12 ? "morning" : h < 17 ? "afternoon" : "night"); }} onCheckAllDay={() => saveIfReady(() => healthApi.checkAllDay({ date: scheduleDate }))} onCheckAll={(nextSlot) => saveIfReady(() => healthApi.checkAll({ date: scheduleDate, slot: nextSlot }))} onToggle={(item) => saveIfReady(() => healthApi.toggleSchedule({ date: scheduleDate, medId: item.medId, slot: item.slot }))} onLog={(item) => saveIfReady(() => healthApi.logAsNeeded({ date: scheduleDate, medId: item.medId, slot: "asneeded" }))} onUndo={(item) => saveIfReady(() => healthApi.undoAsNeeded({ date: scheduleDate, medId: item.medId, slot: "asneeded" }))} /> : null}
        {view === "inventory" ? <HealthInventoryView inventory={inventory} planner={planner} view={invView} onView={setInvView} planStart={planStart} planDays={planDays} onPlanStart={setPlanStart} onPlanDays={setPlanDays} onAdd={() => setInvDraft({ minQty: 5 })} onEdit={setInvDraft} onDelete={(id) => askDelete("Delete stock record?", () => healthApi.deleteInventory(id))} onAdjust={(item, sign) => { const n = prompt(sign > 0 ? "Units to add?" : "Units to reduce?"); if (!n || isNaN(n) || Number(n) <= 0) return; saveIfReady(() => healthApi.adjustInventory(item.id, sign * Number(n))); }} /> : null}
        {view === "alerts" ? <HealthAlertsView alerts={alerts} onRestock={(item) => { const n = prompt("Units to add?"); if (!n || isNaN(n) || Number(n) <= 0) return; saveIfReady(() => healthApi.adjustInventory(item.id, Number(n))); }} /> : null}
        {view === "vitals" ? <HealthVitalsView board={vitals} onAdd={() => { const now = new Date(); setVitalDraft({ date: todayIso(), time: String(now.getHours()).padStart(2, "0") + ":" + String(now.getMinutes()).padStart(2, "0") }); }} onEdit={setVitalDraft} onDelete={(id) => askDelete("Delete this vital reading?", () => healthApi.deleteVital(id))} /> : null}
        {view === "reports" ? <HealthReportsView reports={reports} onToast={showToast} /> : null}
      </main>
      <HealthDialogs
        visitDraft={visitDraft} setVisitDraft={setVisitDraft}
        onSaveVisit={() => { if (!visitDraft.date || !visitDraft.hospital || !visitDraft.doctor || !visitDraft.reason) { showToast("Please fill required fields."); return; } saveIfReady(() => visitDraft.id ? healthApi.updateVisit(visitDraft.id, visitDraft) : healthApi.createVisit(visitDraft)).then(() => setVisitDraft(null)); }}
        visitDetail={visitDetail} setVisitDetail={setVisitDetail} onEditVisit={setVisitDraft}
        medDraft={medDraft} setMedDraft={setMedDraft}
        onSaveMed={() => { if (!medDraft.name) { showToast("Please fill required fields."); return; } saveIfReady(() => medDraft.id ? healthApi.updateMedicine(medDraft.id, medDraft) : healthApi.createMedicine(medDraft)).then(() => setMedDraft(null)); }}
        invDraft={invDraft} setInvDraft={setInvDraft} medicineNames={medicines.map((m) => m.name)}
        onSaveInv={() => { if (!invDraft.med || invDraft.qty === "" || invDraft.qty == null) { showToast("Please fill required fields."); return; } const payload = { ...invDraft, qty: Number(invDraft.qty), minQty: Number(invDraft.minQty || 5) }; saveIfReady(() => invDraft.id ? healthApi.updateInventory(invDraft.id, payload) : healthApi.createInventory(payload)).then(() => setInvDraft(null)); }}
        vitalDraft={vitalDraft} setVitalDraft={setVitalDraft}
        onSaveVital={() => { if (!vitalDraft.date || !vitalDraft.time) { showToast("Please fill date and time."); return; } if (!vitalDraft.bp && !vitalDraft.sugar && !vitalDraft.spo2 && !vitalDraft.temp && !vitalDraft.pulse) { showToast("Please enter at least one reading."); return; } saveIfReady(() => vitalDraft.id ? healthApi.updateVital(vitalDraft.id, vitalDraft) : healthApi.createVital(vitalDraft)).then(() => setVitalDraft(null)); }}
        confirm={confirm} setConfirm={setConfirm}
      />
      <input ref={backupRef} type="file" accept=".json" hidden onChange={(e) => {
        const file = e.target.files[0];
        if (!file) return;
        const reader = new FileReader();
        reader.onload = async () => {
          try {
            const data = JSON.parse(reader.result);
            if (!data["mht-medicines"] && !data["mht-visits"] && !(data.keys && (data.keys["mht-medicines"] || data.keys["mht-visits"]))) {
              showToast("Invalid backup file!");
              return;
            }
            if (!window.confirm("Replace ALL current data with backup?")) return;
            await healthApi.backup(data.keys ? data : { keys: data });
            showToast("Old backup loaded.");
            await reload();
          } catch {
            showToast("Could not read file.");
          }
        };
        reader.readAsText(file);
        e.target.value = "";
      }} />
      {toast ? <div className="toast-container position-fixed bottom-0 end-0 p-3" style={{ zIndex: 9999 }}><div className="toast toast-custom success show"><div className="p-3">{toast}</div></div></div> : null}
    </div>
  );
}
