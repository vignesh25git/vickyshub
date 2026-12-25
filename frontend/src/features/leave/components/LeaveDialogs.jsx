import { leaveApi } from "../api/leaveApi";
import { readJsonFile } from "../leaveFormat";
import LeaveDayModal from "./LeaveDayModal";
import LeavePlanModal from "./LeavePlanModal";
import LeaveActualModal from "./LeaveActualModal";
import LeaveHolidayModal from "./LeaveHolidayModal";
import LeaveSettingsModal from "./LeaveSettingsModal";

export default function LeaveDialogs(props) {
  const {
    day, dayNotes, setDayNotes, setDay,
    planDraft, planPreview, planWarning, setPlanDraft, setPlanWarning,
    actualDraft, actualWarning, setActualDraft, setActualWarning,
    holidayDraft, setHolidayDraft,
    settingsSection, settingsMode, settingsDraft, setSettingsDraft, setSettingsSection,
    document, setCalendarYear, saveIfReady, backupRef, holidayImportRef,
    setHolidayDraftFromDay, setPlanDraftFromDay, setActualDraftFromDay,
  } = props;
  return (
    <>
      <LeaveDayModal
        day={day}
        notes={dayNotes}
        onNotes={setDayNotes}
        onClose={() => setDay(null)}
        onHoliday={() => { setHolidayDraftFromDay(day.date); setDay(null); }}
        onPlan={() => { setPlanDraftFromDay(day.date); setDay(null); }}
        onApply={() => { setActualDraftFromDay(day.date); setDay(null); }}
        onSaveNotes={() => saveIfReady(async () => { await leaveApi.saveNote(day.date, dayNotes); setDay(null); })}
        onRemove={() => {
          if (!window.confirm(`Remove entries for ${day.date}?`)) return;
          saveIfReady(async () => {
            if (day.actual) await leaveApi.deleteActual(day.actual.id);
            if (day.planned) await leaveApi.deletePlanned(day.planned.id);
            if (day.holidayRecord) await leaveApi.deleteHoliday(day.holidayRecord.id);
            setDay(null);
          });
        }}
      />
      <LeavePlanModal
        draft={planDraft}
        preview={planPreview}
        warning={planWarning}
        onChange={setPlanDraft}
        onClose={() => setPlanDraft(null)}
        onTaken={() => saveIfReady(async () => { await leaveApi.markTaken(planDraft.id); setPlanDraft(null); })}
        onNotTaken={() => saveIfReady(async () => { await leaveApi.markNotTaken(planDraft.id); setPlanDraft(null); })}
        onSave={async (event) => {
          event.preventDefault();
          const result = await leaveApi.validatePlanned(planDraft, planDraft.id);
          if (!result.ok) { setPlanWarning(result.errors.join(" ")); return; }
          if (result.warnings?.length && !window.confirm(`${result.warnings.join("\n")}\n\nSave planned leave anyway?`)) return;
          const wantTaken = planDraft.status === "Taken";
          const payload = { ...planDraft, status: wantTaken ? "Approved" : planDraft.status };
          await saveIfReady(async () => {
            const saved = planDraft.id ? await leaveApi.updatePlanned(planDraft.id, payload) : await leaveApi.createPlanned(payload);
            if (wantTaken) await leaveApi.markTaken(saved.id);
            setPlanDraft(null);
          });
        }}
      />
      <LeaveActualModal
        draft={actualDraft}
        warning={actualWarning}
        onChange={setActualDraft}
        onClose={() => setActualDraft(null)}
        onSave={async (event) => {
          event.preventDefault();
          const result = await leaveApi.validateActual(actualDraft, actualDraft.id);
          if (!result.ok) { setActualWarning(result.errors.join(" ")); return; }
          if (result.warnings?.length && !window.confirm(`${result.warnings.join("\n")}\n\nApply leave anyway?`)) return;
          await saveIfReady(async () => {
            if (actualDraft.id) await leaveApi.updateActual(actualDraft.id, actualDraft);
            else await leaveApi.createActual(actualDraft);
            setActualDraft(null);
          });
        }}
      />
      <LeaveHolidayModal
        draft={holidayDraft}
        onChange={setHolidayDraft}
        onClose={() => setHolidayDraft(null)}
        onSave={(event) => {
          event.preventDefault();
          saveIfReady(async () => {
            if (holidayDraft.id) await leaveApi.updateHoliday(holidayDraft.id, holidayDraft);
            else await leaveApi.createHoliday(holidayDraft);
            setHolidayDraft(null);
          });
        }}
      />
      <LeaveSettingsModal
        section={settingsSection}
        mode={settingsMode}
        settings={settingsDraft}
        onChange={setSettingsDraft}
        onClose={() => setSettingsSection(null)}
        onSave={() => saveIfReady(async () => {
          const next = { ...settingsDraft };
          if (document.settings.year < next.year && next.carryForward) {
            const rolled = await leaveApi.yearEndEl(document.settings.year);
            if (window.confirm(`Moving from ${document.settings.year} → ${next.year}.\n\nUnused EL from ${document.settings.year}: ${rolled} day(s).\nSet this as EL carry forward for ${next.year}?`)) {
              next.openingBalances = { ...next.openingBalances, elCarry: rolled, elYear: 0, asOf: `${next.year}-01-01` };
              next.elBroughtForward = rolled;
            }
          }
          await leaveApi.saveSettings(next);
          setCalendarYear(next.year);
          setSettingsSection(null);
        })}
      />
      <input ref={backupRef} type="file" accept="application/json,.json" hidden onChange={async (event) => {
        const file = event.target.files?.[0];
        event.target.value = "";
        if (!file) return;
        const data = await readJsonFile(file);
        if (!window.confirm("This replaces your current leave data.")) return;
        await saveIfReady(() => leaveApi.backup(data));
      }} />
      <input ref={holidayImportRef} type="file" accept="application/json,.json" hidden onChange={async (event) => {
        const file = event.target.files?.[0];
        event.target.value = "";
        if (!file) return;
        const json = await readJsonFile(file);
        const holidays = Array.isArray(json) ? json : json.holidays || [];
        const mode = window.prompt('Type "merge" or "replace".', "merge");
        if (!mode) return;
        await saveIfReady(() => leaveApi.importHolidays({ mode: mode.trim().toLowerCase(), holidays }));
      }} />
    </>
  );
}
