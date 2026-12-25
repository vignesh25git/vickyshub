import { useEffect, useRef, useState } from "react";
import EnvBadge from "../../../EnvBadge";
import { leaveApi } from "../api/leaveApi";
import LeaveHeader from "../components/LeaveHeader";
import LeaveDashboardView from "../components/LeaveDashboardView";
import LeaveBalancesView from "../components/LeaveBalancesView";
import LeaveCalendarView from "../components/LeaveCalendarView";
import LeavePlanningView from "../components/LeavePlanningView";
import LeaveActualView from "../components/LeaveActualView";
import LeaveHolidaysView from "../components/LeaveHolidaysView";
import LeaveReportsView from "../components/LeaveReportsView";
import LeaveSettingsView from "../components/LeaveSettingsView";
import LeaveDialogs from "../components/LeaveDialogs";
import { applyLeaveColors, applyLeaveTheme, downloadJson } from "../leaveFormat";
import "../leave.css";
import "../leave-layout.css";
import "../leave-views.css";
import "../leave-forms.css";
import "../leave-calendar.css";
import "../leave-phone.css";

export default function LeavePage({ env }) {
  const rootRef = useRef(null);
  const backupRef = useRef(null);
  const holidayImportRef = useRef(null);
  const [view, setView] = useState("dashboard");
  const [menuOpen, setMenuOpen] = useState(false);
  const [error, setError] = useState("");
  const [loaded, setLoaded] = useState(false);
  const [toast, setToast] = useState("");
  const [document, setDocument] = useState(null);
  const [overview, setOverview] = useState(null);
  const [balancesList, setBalancesList] = useState(null);
  const [calendar, setCalendar] = useState(null);
  const [calendarYear, setCalendarYear] = useState(new Date().getFullYear());
  const [calendarMode, setCalendarMode] = useState("fromCurrent");
  const [planning, setPlanning] = useState(null);
  const [planStatus, setPlanStatus] = useState("all");
  const [planType, setPlanType] = useState("all");
  const [planSearch, setPlanSearch] = useState("");
  const [actuals, setActuals] = useState(null);
  const [actualType, setActualType] = useState("all");
  const [actualSearch, setActualSearch] = useState("");
  const [holidaySearch, setHolidaySearch] = useState("");
  const [holidayType, setHolidayType] = useState("all");
  const [reports, setReports] = useState(null);
  const [reportTab, setReportTab] = useState("monthly");
  const [day, setDay] = useState(null);
  const [dayNotes, setDayNotes] = useState("");
  const [planDraft, setPlanDraft] = useState(null);
  const [planPreview, setPlanPreview] = useState(null);
  const [planWarning, setPlanWarning] = useState("");
  const [actualDraft, setActualDraft] = useState(null);
  const [actualWarning, setActualWarning] = useState("");
  const [holidayDraft, setHolidayDraft] = useState(null);
  const [settingsSection, setSettingsSection] = useState(null);
  const [settingsMode, setSettingsMode] = useState("view");
  const [settingsDraft, setSettingsDraft] = useState(null);

  const canSave = loaded && !error;

  function showToast(message) {
    setToast(message);
    setTimeout(() => setToast(""), 1800);
  }

  async function reload() {
    const nextDoc = await leaveApi.document();
    setDocument(nextDoc);
    setOverview(await leaveApi.overview());
    setBalancesList(await leaveApi.balancesList());
    setCalendar(await leaveApi.calendar(calendarYear));
    setPlanning(await leaveApi.planningBoard({ status: planStatus, type: planType, search: planSearch }));
    setActuals(await leaveApi.actualBoard({ type: actualType, search: actualSearch }));
    setReports(await leaveApi.reportBoard(nextDoc.settings.year));
    applyLeaveTheme(rootRef.current, nextDoc.settings.theme);
    applyLeaveColors(rootRef.current, nextDoc.settings.colors);
    setLoaded(true);
    setError("");
  }

  useEffect(() => {
    reload().catch((err) => {
      setLoaded(false);
      setError(err.message || "Could not load leave data.");
    });
  }, []);

  useEffect(() => {
    if (!loaded) return;
    leaveApi.calendar(calendarYear).then(setCalendar).catch((err) => setError(err.message));
  }, [calendarYear, loaded]);

  useEffect(() => {
    if (!loaded) return;
    leaveApi.planningBoard({ status: planStatus, type: planType, search: planSearch }).then(setPlanning).catch((err) => setError(err.message));
  }, [planStatus, planType, planSearch, loaded]);

  useEffect(() => {
    if (!loaded) return;
    leaveApi.actualBoard({ type: actualType, search: actualSearch }).then(setActuals).catch((err) => setError(err.message));
  }, [actualType, actualSearch, loaded]);

  useEffect(() => {
    if (!planDraft || !planDraft.startDate || !planDraft.endDate) {
      setPlanPreview(null);
      return;
    }
    leaveApi.validatePlanned(planDraft, planDraft.id).then((result) => {
      setPlanPreview(result);
      setPlanWarning([...(result.errors || []), ...(result.warnings || [])].join(" "));
    }).catch((err) => setPlanWarning(err.message));
  }, [planDraft]);

  useEffect(() => {
    if (!actualDraft || !actualDraft.date) {
      setActualWarning("");
      return;
    }
    leaveApi.validateActual(actualDraft, actualDraft.id).then((result) => {
      setActualWarning([...(result.errors || []), ...(result.warnings || [])].join(" "));
    }).catch((err) => setActualWarning(err.message));
  }, [actualDraft]);

  async function saveIfReady(work) {
    if (!canSave) {
      showToast("Leave data is not loaded. Nothing was saved.");
      return;
    }
    try {
      await work();
      await reload();
    } catch (err) {
      showToast(err.message || "Could not save");
    }
  }

  async function toggleTheme() {
    const current = rootRef.current?.getAttribute("data-theme") === "dark" ? "dark" : "light";
    const next = current === "dark" ? "light" : "dark";
    applyLeaveTheme(rootRef.current, next);
    if (!canSave || !document) return;
    await saveIfReady(() => leaveApi.saveSettings({ ...document.settings, theme: next }));
  }

  async function openDay(date) {
    const next = await leaveApi.day(date);
    setDay(next);
    setDayNotes(next.notes || "");
  }

  return (
    <div className="leave-app" ref={rootRef} data-theme="light">
      <div className="leave-env"><EnvBadge env={env} /></div>
      {error ? <div className="leave-load-error">{error} Nothing will be saved until leave data loads.</div> : null}
      <a className="skip-link" href="#main-content">Skip to content</a>
      <LeaveHeader
        view={view}
        menuOpen={menuOpen}
        onView={(next) => { setView(next); setMenuOpen(false); }}
        onToggleMenu={() => setMenuOpen((open) => !open)}
        onTheme={toggleTheme}
        onQuickAdd={() => setActualDraft({ date: overview?.today || "", type: "CL", halfDay: false, reason: "" })}
      />
      <main id="main-content" className="app-main">
        {view === "dashboard" ? <LeaveDashboardView overview={overview} settings={document?.settings} /> : null}
        {view === "balances" ? <LeaveBalancesView list={balancesList} onEdit={() => setView("settings")} /> : null}
        {view === "calendar" ? (
          <LeaveCalendarView
            calendar={calendar}
            year={calendarYear}
            mode={calendarMode}
            today={overview?.today}
            onPrev={() => setCalendarYear((year) => year - 1)}
            onNext={() => setCalendarYear((year) => year + 1)}
            onToday={() => setCalendarYear(new Date().getFullYear())}
            onMode={setCalendarMode}
            onDay={openDay}
          />
        ) : null}
        {view === "planning" ? (
          <LeavePlanningView
            board={planning}
            status={planStatus}
            type={planType}
            search={planSearch}
            onStatus={setPlanStatus}
            onType={setPlanType}
            onSearch={setPlanSearch}
            onNew={() => setPlanDraft({ startDate: "", endDate: "", type: "CL", status: "Planned", halfDay: false, reason: "" })}
            onEdit={(plan) => setPlanDraft({ ...plan, reason: plan.reason || "" })}
            onDelete={(id) => saveIfReady(() => leaveApi.deletePlanned(id))}
            onTaken={(id) => saveIfReady(() => leaveApi.markTaken(id))}
            onNotTaken={(id) => saveIfReady(() => leaveApi.markNotTaken(id))}
          />
        ) : null}
        {view === "actual" ? (
          <LeaveActualView
            board={actuals}
            type={actualType}
            search={actualSearch}
            onType={setActualType}
            onSearch={setActualSearch}
            onNew={() => setActualDraft({ date: overview?.today || "", type: "CL", halfDay: false, reason: "" })}
            onEdit={(leave) => setActualDraft({ ...leave, reason: leave.reason || "" })}
            onDelete={(id) => saveIfReady(() => leaveApi.deleteActual(id))}
          />
        ) : null}
        {view === "holidays" ? (
          <LeaveHolidaysView
            holidays={document?.holidays}
            search={holidaySearch}
            type={holidayType}
            onSearch={setHolidaySearch}
            onType={setHolidayType}
            onImport={() => holidayImportRef.current?.click()}
            onNew={() => setHolidayDraft({ name: "", date: "", type: "National Holiday" })}
            onEdit={setHolidayDraft}
            onDelete={(id) => saveIfReady(() => leaveApi.deleteHoliday(id))}
          />
        ) : null}
        {view === "reports" ? <LeaveReportsView board={reports} tab={reportTab} onTab={setReportTab} root={rootRef.current} /> : null}
        {view === "settings" ? (
          <LeaveSettingsView
            empty={document?.empty}
            onView={(section) => { setSettingsSection(section); setSettingsMode("view"); setSettingsDraft(document.settings); }}
            onEdit={(section) => { setSettingsSection(section); setSettingsMode("edit"); setSettingsDraft(document.settings); }}
            onLoadBackup={() => backupRef.current?.click()}
            onExport={async () => downloadJson("leave-export.json", await leaveApi.export())}
            onReset={() => {
              if (!window.confirm("Reset all leave data to the built-in sample defaults?\n\nThis cannot be undone.")) return;
              saveIfReady(() => leaveApi.reset());
            }}
          />
        ) : null}
      </main>
      <LeaveDialogs
        day={day}
        dayNotes={dayNotes}
        setDayNotes={setDayNotes}
        setDay={setDay}
        planDraft={planDraft}
        planPreview={planPreview}
        planWarning={planWarning}
        setPlanDraft={setPlanDraft}
        setPlanWarning={setPlanWarning}
        actualDraft={actualDraft}
        actualWarning={actualWarning}
        setActualDraft={setActualDraft}
        setActualWarning={setActualWarning}
        holidayDraft={holidayDraft}
        setHolidayDraft={setHolidayDraft}
        settingsSection={settingsSection}
        settingsMode={settingsMode}
        settingsDraft={settingsDraft}
        setSettingsDraft={setSettingsDraft}
        setSettingsSection={setSettingsSection}
        document={document}
        setCalendarYear={setCalendarYear}
        saveIfReady={saveIfReady}
        backupRef={backupRef}
        holidayImportRef={holidayImportRef}
        setHolidayDraftFromDay={(date) => setHolidayDraft({ name: "", date, type: "Festival" })}
        setPlanDraftFromDay={(date) => setPlanDraft({ startDate: date, endDate: date, type: "CL", status: "Planned", halfDay: false, reason: "" })}
        setActualDraftFromDay={(date) => setActualDraft({ date, type: "CL", halfDay: false, reason: "" })}
      />
      {toast ? <div className="toast-region" aria-live="polite"><div className="toast">{toast}</div></div> : null}
      <footer className="app-footer"><p>LeavePlanner — saved for the signed-in person.</p></footer>
    </div>
  );
}
