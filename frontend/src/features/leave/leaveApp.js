/* LeavePlanner UI logic, moved from the old HTML page. */
export function startLeaveApp(root) {
  if (!root || root.dataset.ready === "1") {
    return () => {};
  }
  root.dataset.ready = "1";
/**
     * LeavePlanner — Application Core (Step 4)
     * Modules: Utils · Storage · Calc (stubs) · UI · App
     * Later steps extend Calc, Dashboard, Calendar, Reports, Import/Export.
     */
    (() => {
      'use strict';

      let saveChain = Promise.resolve();
      let dataLoaded = false;

      function leaveRoot() {
        return document.querySelector('.leave-app') || document.documentElement;
      }

      function showLoadError(message) {
        const banner = document.getElementById('leave-load-error');
        if (!banner) return;
        banner.hidden = !message;
        banner.textContent = message || '';
      }

      /* =========================================================
         Default JSON seed (empty — enter your own data)
         ========================================================= */
      const DefaultData = {
        settings: {
          year: new Date().getFullYear(),
          clAllocation: 5,
          elAccrual: 1.5,
          slAccrual: 0.5,
          slMax: 18,
          carryForward: true,
          elBroughtForward: 0,
          weekends: [0, 6],
          theme: 'light',
          colors: {
            holiday: '#15803d',
            planned: '#2563eb',
            actual: '#7c3aed'
          },
          /** Mid-year manual balances — accruals apply after asOf (CL/EL) or slAsOf (SL) */
          openingBalances: {
            asOf: `${new Date().getFullYear()}-${String(new Date().getMonth() + 1).padStart(2, '0')}-01`,
            clAvailable: 0,
            elCarry: 0,
            elYear: 0,
            slAvailable: 0,
            slAsOf: `${new Date().getFullYear()}-${String(new Date().getMonth() + 1).padStart(2, '0')}-${String(new Date().getDate()).padStart(2, '0')}`
          }
        },
        holidays: [],
        plannedLeaves: [],
        actualLeaves: [],
        dayNotes: {}
      };

      /* =========================================================
         Utils
         ========================================================= */
      const Utils = {
        uid(prefix = 'id') {
          return `${prefix}_${Date.now().toString(36)}_${Math.random().toString(36).slice(2, 8)}`;
        },

        clamp(n, min, max) {
          return Math.min(max, Math.max(min, n));
        },

        roundHalf(n) {
          return Math.round(n * 2) / 2;
        },

        toISODate(date) {
          const d = date instanceof Date ? date : new Date(date);
          const y = d.getFullYear();
          const m = String(d.getMonth() + 1).padStart(2, '0');
          const day = String(d.getDate()).padStart(2, '0');
          return `${y}-${m}-${day}`;
        },

        parseDate(iso) {
          const [y, m, d] = String(iso).split('-').map(Number);
          return new Date(y, m - 1, d);
        },

        todayISO() {
          return Utils.toISODate(new Date());
        },

        formatDisplayDate(iso) {
          if (!iso) return '—';
          const d = Utils.parseDate(iso);
          return d.toLocaleDateString(undefined, {
            weekday: 'short',
            year: 'numeric',
            month: 'short',
            day: 'numeric'
          });
        },

        formatShortDate(iso) {
          if (!iso) return '—';
          const d = Utils.parseDate(iso);
          return d.toLocaleDateString(undefined, { month: 'short', day: 'numeric' });
        },

        daysBetweenInclusive(startISO, endISO) {
          const start = Utils.parseDate(startISO);
          const end = Utils.parseDate(endISO);
          if (end < start) return 0;
          const ms = end - start;
          return Math.floor(ms / 86400000) + 1;
        },

        eachDate(startISO, endISO, fn) {
          const start = Utils.parseDate(startISO);
          const end = Utils.parseDate(endISO);
          const cursor = new Date(start);
          while (cursor <= end) {
            fn(Utils.toISODate(cursor), new Date(cursor));
            cursor.setDate(cursor.getDate() + 1);
          }
        },

        deepClone(obj) {
          return JSON.parse(JSON.stringify(obj));
        },

        downloadJSON(filename, data) {
          const blob = new Blob([JSON.stringify(data, null, 2)], { type: 'application/json' });
          const url = URL.createObjectURL(blob);
          const a = document.createElement('a');
          a.href = url;
          a.download = filename;
          document.body.appendChild(a);
          a.click();
          a.remove();
          URL.revokeObjectURL(url);
        },

        readJSONFile(file) {
          return new Promise((resolve, reject) => {
            const reader = new FileReader();
            reader.onload = () => {
              try {
                resolve(JSON.parse(reader.result));
              } catch (err) {
                reject(new Error('Invalid JSON file.'));
              }
            };
            reader.onerror = () => reject(new Error('Could not read file.'));
            reader.readAsText(file);
          });
        },

        escapeHTML(str) {
          return String(str)
            .replace(/&/g, '&amp;')
            .replace(/</g, '&lt;')
            .replace(/>/g, '&gt;')
            .replace(/"/g, '&quot;')
            .replace(/'/g, '&#39;');
        }
      };

      /* =========================================================
         Storage — Local Storage persistence
         ========================================================= */
      async function api(path, options = {}) {
        const method = String(options.method || 'GET').toUpperCase();
        if (method !== 'GET') assertCanSave();
        const res = await fetch(path, {
          credentials: 'include',
          headers: { 'Content-Type': 'application/json', ...(options.headers || {}) },
          ...options
        });
        if (res.status === 401) {
          location.href = '/login';
          throw new Error('Please sign in');
        }
        if (res.status === 204) return null;
        const text = await res.text();
        const data = text ? JSON.parse(text) : null;
        if (!res.ok) throw new Error((data && data.message) || 'Request failed');
        return data;
      }

      function assertCanSave() {
        if (!dataLoaded) {
          throw new Error('Leave data did not load. Saving is turned off until a successful reload.');
        }
      }

      const Storage = {
        async load() {
          const me = await fetch('/api/auth/me', { credentials: 'include' });
          if (!me.ok) {
            location.href = '/login';
            return Utils.deepClone(DefaultData);
          }
          try {
            const dash = await api('/api/leave/dashboard');
            App.state.computed = dash;
            dataLoaded = true;
            App.state.loaded = true;
            showLoadError('');
            return Storage.normalize(dash.document || dash);
          } catch (err) {
            if (String(err.message || '').includes('sign in')) return Utils.deepClone(DefaultData);
            dataLoaded = false;
            App.state.loaded = false;
            showLoadError(err.message || 'Leave data could not be loaded. Saving is turned off.');
            throw err;
          }
        },

        save() {
          return Storage.reload();
        },

        async reload() {
          assertCanSave();
          const dash = await api('/api/leave/dashboard');
          App.state.computed = dash;
          App.state.data = Storage.normalize(dash.document || dash);
          return App.state.data;
        },

        async reset() {
          assertCanSave();
          await api('/api/leave/reset', { method: 'POST' });
          return Storage.reload();
        },

        isEmpty(data) {
          const notes = data && data.dayNotes ? Object.keys(data.dayNotes) : [];
          return !(data?.holidays || []).length
            && !(data?.plannedLeaves || []).length
            && !(data?.actualLeaves || []).length
            && !notes.length;
        },

        /** Merge unknown/partial data with defaults for schema safety. */
        normalize(input) {
          const base = Utils.deepClone(DefaultData);
          if (!input || typeof input !== 'object') return base;

          const settings = { ...base.settings, ...(input.settings || {}) };
          settings.colors = { ...base.settings.colors, ...(input.settings?.colors || {}) };
          // Migrate old default red holiday color → green
          const oldHolidayReds = ['#c0392b', '#e74c3c', '#f87171', '#C0392B', '#E74C3C', '#F87171'];
          if (oldHolidayReds.includes(settings.colors.holiday)) {
            settings.colors.holiday = base.settings.colors.holiday;
          }
          settings.weekends = Array.isArray(input.settings?.weekends)
            ? input.settings.weekends.map(Number)
            : base.settings.weekends;
          settings.carryForward = settings.carryForward === true || settings.carryForward === 'true';
          settings.year = Number(settings.year) || base.settings.year;
          settings.openingBalances = {
            ...base.settings.openingBalances,
            ...(input.settings?.openingBalances || {})
          };
          settings.openingBalances.clAvailable = Number(settings.openingBalances.clAvailable) || 0;
          settings.openingBalances.elCarry = Number(settings.openingBalances.elCarry) || 0;
          settings.openingBalances.elYear = Number(settings.openingBalances.elYear) || 0;
          settings.openingBalances.slAvailable = Number(settings.openingBalances.slAvailable) || 0;
          if (!settings.openingBalances.asOf) {
            settings.openingBalances.asOf = base.settings.openingBalances.asOf;
          }
          if (!settings.openingBalances.slAsOf) {
            settings.openingBalances.slAsOf =
              settings.openingBalances.asOf || base.settings.openingBalances.slAsOf;
          }
          // Keep legacy field in sync for year-roll helpers
          settings.elBroughtForward = settings.openingBalances.elCarry;

          return {
            settings,
            holidays: Array.isArray(input.holidays) ? input.holidays : [],
            plannedLeaves: Array.isArray(input.plannedLeaves) ? input.plannedLeaves : [],
            actualLeaves: Array.isArray(input.actualLeaves) ? input.actualLeaves : [],
            dayNotes: input.dayNotes && typeof input.dayNotes === 'object' ? input.dayNotes : {}
          };
        },

        exportAll(data) {
          return {
            app: 'LeavePlanner',
            version: 1,
            exportedAt: new Date().toISOString(),
            ...Utils.deepClone(data)
          };
        },

        exportHolidays(holidays) {
          return {
            app: 'LeavePlanner',
            type: 'holidays',
            version: 1,
            exportedAt: new Date().toISOString(),
            holidays: Utils.deepClone(holidays || [])
          };
        },

        getBackupInfo() {
          return null;
        },

        /**
         * Accept full app export, backup wrapper, or raw data object.
         */
        parseIncoming(json) {
          if (!json || typeof json !== 'object') {
            throw new Error('File does not contain a JSON object.');
          }

          // Backup wrapper: { backedUpAt, data }
          if (json.data && (json.data.settings || json.data.holidays || json.data.plannedLeaves)) {
            return Storage.normalize(json.data);
          }

          // Full export or raw app data
          if (json.settings || json.holidays || json.plannedLeaves || json.actualLeaves) {
            return Storage.normalize(json);
          }

          throw new Error('Unrecognized LeavePlanner file. Expected settings/holidays/leaves.');
        },

        /**
         * Accept holidays array or { holidays: [...] } export.
         * Returns normalized holiday records.
         */
        parseHolidaysIncoming(json) {
          let list = null;
          if (Array.isArray(json)) list = json;
          else if (json && Array.isArray(json.holidays)) list = json.holidays;
          else throw new Error('Holiday file must be an array or { holidays: [...] }.');

          return list
            .filter((h) => h && h.date && h.name)
            .map((h) => ({
              id: h.id || Utils.uid('hol'),
              name: String(h.name).trim(),
              date: String(h.date).trim(),
              type: h.type || 'National Holiday'
            }));
        },

        summarize(data) {
          return {
            holidays: (data.holidays || []).length,
            planned: (data.plannedLeaves || []).length,
            actual: (data.actualLeaves || []).length,
            year: data.settings?.year
          };
        }
      };

      /* =========================================================
         Calc — leave policy math, validation, forecasts
         ========================================================= */
      const Calc = {
        isWeekend(date, weekends) {
          return (weekends || [0, 6]).includes(date.getDay());
        },

        isHoliday(iso, holidays) {
          return (holidays || []).some((h) => h.date === iso);
        },

        isNonWorkingDay(iso, data) {
          const date = Utils.parseDate(iso);
          return Calc.isWeekend(date, data.settings.weekends) || Calc.isHoliday(iso, data.holidays);
        },

        leaveDays(record, data) {
          if (!record) return 0;
          if (record.halfDay) return 0.5;
          if (record.startDate && record.endDate && data) {
            return Calc.analyzeDateRange(record.startDate, record.endDate, data, false).working;
          }
          return 1;
        },

        /** Credit months on the 1st of each month up to asOf (inclusive of asOf's month if day >= 1). */
        monthsElapsed(year, asOf = new Date()) {
          if (asOf.getFullYear() < year) return 0;
          if (asOf.getFullYear() > year) return 12;
          return asOf.getMonth() + 1;
        },

        getYearLeaves(actualLeaves, year) {
          return (actualLeaves || [])
            .filter((l) => l.date && l.date.startsWith(String(year)))
            .sort((a, b) => a.date.localeCompare(b.date));
        },

        /**
         * Simulate SL month-by-month so accrual pauses at max balance
         * and resumes after usage frees capacity.
         */
        simulateSickLeave(data, asOf = new Date()) {
          const { settings, actualLeaves } = data;
          const year = settings.year;
          const months = Calc.monthsElapsed(year, asOf);
          const accrual = Number(settings.slAccrual) || 0;
          const slMax = Number(settings.slMax) || 18;
          const yearLeaves = Calc.getYearLeaves(actualLeaves, year).filter((l) => l.type === 'SL');

          let balance = 0;
          let earned = 0;
          let used = 0;

          for (let m = 1; m <= months; m += 1) {
            if (balance < slMax - 1e-9) {
              const credit = Math.min(accrual, Utils.roundHalf(slMax - balance));
              balance = Utils.roundHalf(balance + credit);
              earned = Utils.roundHalf(earned + credit);
            }

            const monthPrefix = `${year}-${String(m).padStart(2, '0')}`;
            yearLeaves
              .filter((l) => l.date.startsWith(monthPrefix))
              .forEach((l) => {
                const days = l.halfDay ? 0.5 : 1;
                used = Utils.roundHalf(used + days);
                balance = Utils.roundHalf(balance - days);
              });
          }

          return {
            earned: Utils.roundHalf(earned),
            used: Utils.roundHalf(used),
            available: Utils.roundHalf(Math.max(0, balance)),
            max: slMax,
            capped: balance >= slMax - 1e-9
          };
        },

        /** Count month-start accruals strictly after asOfDate, up to untilDate, within year. */
        monthsAccruedAfter(asOfDate, untilDate, year) {
          let count = 0;
          let cursor = new Date(asOfDate.getFullYear(), asOfDate.getMonth() + 1, 1);
          const end = untilDate instanceof Date ? untilDate : new Date(untilDate);
          while (cursor <= end && cursor.getFullYear() === year) {
            count += 1;
            cursor = new Date(cursor.getFullYear(), cursor.getMonth() + 1, 1);
          }
          return count;
        },

        getUsedAfter(data, year, asOfISO, excludeId = null) {
          const used = { CL: 0, EL: 0, SL: 0 };
          (data.actualLeaves || []).forEach((l) => {
            if (!l.date || !l.date.startsWith(String(year))) return;
            // Opening snapshot already includes history up to asOf — unless created from a Taken plan
            if (l.date <= asOfISO && !l.fromPlanId) return;
            if (excludeId && l.id === excludeId) return;
            if (used[l.type] === undefined) return;
            used[l.type] = Utils.roundHalf(used[l.type] + (l.halfDay ? 0.5 : 1));
          });
          return used;
        },

        /** All actual leave days taken in the year by type (CL / EL / SL). */
        getTakenByType(data, year) {
          if (App.state.computed?.taken && year === data.settings.year) return App.state.computed.taken;
          const taken = { CL: 0, EL: 0, SL: 0 };
          (data.actualLeaves || []).forEach((l) => {
            if (!l.date || !l.date.startsWith(String(year))) return;
            if (taken[l.type] === undefined) return;
            taken[l.type] = Utils.roundHalf(taken[l.type] + (l.halfDay ? 0.5 : 1));
          });
          return {
            ...taken,
            total: Utils.roundHalf(taken.CL + taken.EL + taken.SL)
          };
        },

        isActivePlan(plan) {
          return plan && !['Cancelled', 'Taken', 'Not Taken'].includes(plan.status || 'Planned');
        },

        /**
         * Active planned leave from the start of the current month onward.
         * EL carry "after plans" applies FIFO (carry used first).
         */
        getPlanningSnapshot(data, fromISO = null) {
          if (!fromISO && App.state.computed?.planning) return App.state.computed.planning;
          const today = Utils.todayISO();
          const start = fromISO || `${today.slice(0, 7)}-01`;
          const balances = Calc.getBalances(data);
          let planCount = 0;
          let plannedDays = 0;
          let plannedEL = 0;
          let plannedCL = 0;
          let plannedSL = 0;

          (data.plannedLeaves || []).forEach((p) => {
            if (!Calc.isActivePlan(p)) return;
            if (!p.endDate || p.endDate < start) return;
            const analysis = Calc.analyzeDateRange(p.startDate, p.endDate, data, p.halfDay);
            let days = 0;
            if (p.halfDay && analysis.chargeable === 0.5) {
              if (p.startDate >= start) days = 0.5;
            } else {
              days = (analysis.workingDates || []).filter((iso) => iso >= start).length;
            }
            if (days <= 0) return;
            planCount += 1;
            plannedDays = Utils.roundHalf(plannedDays + days);
            if (p.type === 'EL') plannedEL = Utils.roundHalf(plannedEL + days);
            if (p.type === 'CL') plannedCL = Utils.roundHalf(plannedCL + days);
            if (p.type === 'SL') plannedSL = Utils.roundHalf(plannedSL + days);
          });

          const carryNow = balances.EL.carryRemaining;
          const currentNow = balances.EL.currentRemaining;
          const fromCarry = Utils.roundHalf(Math.min(plannedEL, carryNow));
          const fromCurrent = Utils.roundHalf(Math.max(0, plannedEL - fromCarry));
          const carryAfter = Utils.roundHalf(Math.max(0, carryNow - fromCarry));
          const currentAfter = Utils.roundHalf(Math.max(0, currentNow - fromCurrent));
          const elAfter = Utils.roundHalf(carryAfter + currentAfter);

          return {
            from: start,
            planCount,
            plannedDays,
            plannedEL,
            plannedCL,
            plannedSL,
            elCarryRemaining: carryNow,
            elCarryAfterPlans: carryAfter,
            currentYearEL: currentAfter,
            elAvailable: balances.EL.available,
            elAvailableAfterPlans: elAfter
          };
        },

        /**
         * Core balances using manual opening balances + monthly accrual after asOf.
         * EL: +elAccrual (default 1.5) on the 1st of every month after asOf.
         * Usage after asOf deducts; EL usage is FIFO (carry first).
         */
        getBalances(data, asOf = new Date(), options = {}) {
          if (App.state.computed?.balances && asOf instanceof Date && !options.excludeActualId
              && Utils.toISODate(asOf) === Utils.todayISO()) {
            return App.state.computed.balances;
          }
          const { settings } = data;
          const year = settings.year;
          const opening = settings.openingBalances || {
            asOf: `${year}-01-01`,
            clAvailable: settings.clAllocation || 0,
            elCarry: settings.elBroughtForward || 0,
            elYear: 0,
            slAvailable: 0,
            slAsOf: `${year}-01-01`
          };

          const asOfISO = opening.asOf || `${year}-01-01`;
          const asOfDate = Utils.parseDate(asOfISO);
          const until = asOf instanceof Date ? asOf : new Date(asOf);
          const monthsAfter = Calc.monthsAccruedAfter(asOfDate, until, year);
          const used = Calc.getUsedAfter(data, year, asOfISO, options.excludeActualId || null);

          const carryEnabled = settings.carryForward === true || settings.carryForward === 'true';
          const broughtForward = carryEnabled ? (Number(opening.elCarry) || 0) : 0;
          const elAccrual = Number(settings.elAccrual) || 0;
          const openingElYear = Number(opening.elYear) || 0;
          const accruedEL = Utils.roundHalf(monthsAfter * elAccrual);
          const currentYearEarned = Utils.roundHalf(openingElYear + accruedEL);
          const totalEarnedEL = Utils.roundHalf(broughtForward + currentYearEarned);

          const elUsed = used.EL;
          const usedFromCarry = Utils.roundHalf(Math.min(elUsed, broughtForward));
          const usedFromCurrent = Utils.roundHalf(Math.max(0, elUsed - usedFromCarry));
          const carryRemaining = Utils.roundHalf(Math.max(0, broughtForward - usedFromCarry));
          const currentRemaining = Utils.roundHalf(Math.max(0, currentYearEarned - usedFromCurrent));
          const elAvailable = Utils.roundHalf(carryRemaining + currentRemaining);

          const clStarting = Number(opening.clAvailable) || 0;
          const clAvailable = Utils.roundHalf(Math.max(0, clStarting - used.CL));

          // SL: own as-of snapshot (office balance). Only leaves AFTER slAsOf deduct.
          // Past Taken days are assumed already included in slAvailable — no double-count.
          // Monthly slAccrual auto-adds on each month-start after slAsOf while under max.
          const slMax = Number(settings.slMax) || 18;
          const slAccrual = Number(settings.slAccrual) || 0;
          const slAsOfISO = opening.slAsOf || asOfISO;
          const slAsOfDate = Utils.parseDate(slAsOfISO) || asOfDate;
          let slBalance = Number(opening.slAvailable) || 0;
          let slEarned = slBalance;
          let slUsed = 0;
          const untilISO = Utils.toISODate(until);

          const slLeaves = (data.actualLeaves || [])
            .filter((l) => l.type === 'SL' && l.date && l.date.startsWith(String(year)))
            .filter((l) => l.date > slAsOfISO)
            .filter((l) => !options.excludeActualId || l.id !== options.excludeActualId)
            .sort((a, b) => a.date.localeCompare(b.date));

          const deductSl = (leave) => {
            const days = leave.halfDay ? 0.5 : 1;
            slUsed = Utils.roundHalf(slUsed + days);
            slBalance = Utils.roundHalf(slBalance - days);
          };

          // Remainder of SL as-of month (after the as-of day) — no accrual yet
          const slAsOfMonthPrefix = `${slAsOfDate.getFullYear()}-${String(slAsOfDate.getMonth() + 1).padStart(2, '0')}`;
          slLeaves
            .filter((l) => l.date.startsWith(slAsOfMonthPrefix) && l.date > slAsOfISO && l.date <= untilISO)
            .forEach(deductSl);

          // Later months: accrue on the 1st (if under max), then apply that month's leaves
          let slCursor = new Date(slAsOfDate.getFullYear(), slAsOfDate.getMonth() + 1, 1);
          while (slCursor.getFullYear() === year && slCursor <= until) {
            if (slBalance < slMax - 1e-9) {
              const credit = Math.min(slAccrual, Utils.roundHalf(slMax - slBalance));
              slBalance = Utils.roundHalf(slBalance + credit);
              slEarned = Utils.roundHalf(slEarned + credit);
            }
            const monthPrefix = `${slCursor.getFullYear()}-${String(slCursor.getMonth() + 1).padStart(2, '0')}`;
            slLeaves
              .filter((l) => l.date.startsWith(monthPrefix) && l.date <= untilISO)
              .forEach(deductSl);
            slCursor = new Date(slCursor.getFullYear(), slCursor.getMonth() + 1, 1);
          }

          const slAvailable = Utils.roundHalf(Math.max(0, Math.min(slMax, slBalance)));
          // Earned never displays above max — monthly top-ups after usage don't raise the ceiling
          const slEarnedReported = Utils.roundHalf(Math.min(slMax, slEarned));

          // All SL days recorded this year (for display) — may already be inside the office snapshot
          const slTakenYtd = Utils.roundHalf(
            (data.actualLeaves || [])
              .filter((l) => l.type === 'SL' && l.date && l.date.startsWith(String(year)))
              .reduce((sum, l) => sum + (l.halfDay ? 0.5 : 1), 0)
          );

          const totalEarned = Utils.roundHalf(clStarting + totalEarnedEL + slEarnedReported);
          const totalUsed = Utils.roundHalf(used.CL + elUsed + slUsed);
          const totalAvailable = Utils.roundHalf(clAvailable + elAvailable + slAvailable);
          const utilization = totalEarned > 0
            ? Utils.roundHalf((totalUsed / totalEarned) * 100)
            : 0;

          return {
            asOf: Utils.toISODate(until),
            openingAsOf: asOfISO,
            monthsAccrued: monthsAfter,
            accruedEL,
            CL: { total: clStarting, used: used.CL, available: clAvailable },
            EL: {
              broughtForward: Utils.roundHalf(broughtForward),
              currentYearEarned,
              openingYear: openingElYear,
              accrued: accruedEL,
              earned: totalEarnedEL,
              used: elUsed,
              usedFromCarry,
              usedFromCurrent,
              carryRemaining,
              currentRemaining,
              available: elAvailable,
              carryForwardEnabled: carryEnabled
            },
            SL: {
              earned: slEarnedReported,
              used: slUsed,
              takenYtd: slTakenYtd,
              available: slAvailable,
              max: slMax,
              capped: slAvailable >= slMax - 1e-9,
              opening: Number(opening.slAvailable) || 0,
              asOf: slAsOfISO
            },
            total: {
              available: totalAvailable,
              used: totalUsed,
              earned: totalEarned,
              utilization
            }
          };
        },

        /**
         * Unused EL at year end — becomes next year's carry-forward when enabled.
         * total earned (carry + current year) − used = available to roll.
         */
        yearEndELCarry(data, fromYear) {
          if (App.state.computed && fromYear === data.settings.year) return App.state.computed.yearEndElCarry;
          const temp = {
            ...data,
            settings: { ...data.settings, year: fromYear }
          };
          const asOf = new Date(fromYear, 11, 31);
          const bal = Calc.getBalances(temp, asOf);
          return bal.EL.available;
        },

        /** Apply year change: roll unused EL into elBroughtForward when advancing year. */
        applyYearChange(data, newYear) {
          const prevYear = data.settings.year;
          const next = { ...data.settings, year: newYear };
          if (
            newYear > prevYear &&
            (data.settings.carryForward === true || data.settings.carryForward === 'true')
          ) {
            next.elBroughtForward = Calc.yearEndELCarry(data, prevYear);
          }
          return next;
        },

        analyzeDateRange(startISO, endISO, data, halfDay = false) {
          const weekends = data.settings.weekends || [0, 6];
          const holidayNames = [];
          let calendarDays = 0;
          let weekendOverlap = 0;
          let holidayOverlap = 0;
          let working = 0;
          const workingDates = [];
          const allDates = [];

          if (!startISO || !endISO || endISO < startISO) {
            return {
              total: 0,
              calendarDays: 0,
              working: 0,
              weekendOverlap: 0,
              holidayOverlap: 0,
              workingDates: [],
              allDates: [],
              holidayNames: [],
              chargeable: 0
            };
          }

          Utils.eachDate(startISO, endISO, (iso, date) => {
            calendarDays += 1;
            allDates.push(iso);
            const weekend = Calc.isWeekend(date, weekends);
            const holiday = Calc.isHoliday(iso, data.holidays);
            if (weekend) weekendOverlap += 1;
            if (holiday) {
              holidayOverlap += 1;
              const h = data.holidays.find((x) => x.date === iso);
              if (h) holidayNames.push(h.name);
            }
            if (!weekend && !holiday) {
              working += 1;
              workingDates.push(iso);
            }
          });

          let chargeable = working;
          let total = calendarDays;

          if (halfDay) {
            if (startISO !== endISO) {
              // Half-day only applies to single-day leave
              chargeable = working;
            } else if (working === 1) {
              chargeable = 0.5;
              total = 0.5;
            } else {
              chargeable = 0;
              total = 0.5;
            }
          }

          return {
            total,
            calendarDays,
            working: chargeable,
            weekendOverlap,
            holidayOverlap,
            workingDates,
            allDates,
            holidayNames,
            chargeable
          };
        },

        rangesOverlap(aStart, aEnd, bStart, bEnd) {
          return aStart <= bEnd && bStart <= aEnd;
        },

        findOverlappingPlanned(data, startDate, endDate, excludeId = null) {
          return (data.plannedLeaves || []).filter((p) => {
            if (excludeId && p.id === excludeId) return false;
            if (!Calc.isActivePlan(p)) return false;
            return Calc.rangesOverlap(startDate, endDate, p.startDate, p.endDate);
          });
        },

        findOverlappingActual(data, startDate, endDate, excludeId = null) {
          return (data.actualLeaves || []).filter((l) => {
            if (excludeId && l.id === excludeId) return false;
            return l.date >= startDate && l.date <= endDate;
          });
        },

        predictBalanceAfter(data, type, chargeableDays, asOf = new Date(), excludeActualId = null) {
          const balances = Calc.getBalances(data, asOf, { excludeActualId });
          const available = balances[type]?.available ?? 0;
          return {
            before: available,
            after: Utils.roundHalf(available - chargeableDays),
            chargeableDays,
            balances
          };
        },

        /**
         * Month-by-month future balance forecast for reports / dashboard.
         * Includes remaining accrual and optional planned deductions.
         */
        forecastBalances(data, monthsAhead = 6, asOf = new Date()) {
          if (App.state.computed?.forecast && Utils.toISODate(asOf) === Utils.todayISO()) {
            return App.state.computed.forecast.slice(0, monthsAhead + 1);
          }
          const points = [];
          const start = new Date(asOf.getFullYear(), asOf.getMonth(), 1);

          for (let i = 0; i <= monthsAhead; i += 1) {
            const pointDate = new Date(start.getFullYear(), start.getMonth() + i, 1);
            // Use end of month for accrual visibility, or today for current month
            let asOfPoint;
            if (i === 0) {
              asOfPoint = asOf;
            } else {
              asOfPoint = new Date(pointDate.getFullYear(), pointDate.getMonth() + 1, 0);
            }

            const balances = Calc.getBalances(data, asOfPoint);
            let elAvail = balances.EL.available;
            let clAvail = balances.CL.available;
            let slAvail = balances.SL.available;

            // Subtract non-cancelled planned leaves up to this point
            (data.plannedLeaves || [])
              .filter((p) => Calc.isActivePlan(p) && p.startDate <= Utils.toISODate(asOfPoint))
              .forEach((p) => {
                const analysis = Calc.analyzeDateRange(p.startDate, p.endDate, data, p.halfDay);
                if (p.type === 'CL') clAvail = Utils.roundHalf(clAvail - analysis.working);
                if (p.type === 'EL') elAvail = Utils.roundHalf(elAvail - analysis.working);
                if (p.type === 'SL') slAvail = Utils.roundHalf(slAvail - analysis.working);
              });

            points.push({
              label: pointDate.toLocaleDateString(undefined, { month: 'short', year: '2-digit' }),
              year: pointDate.getFullYear(),
              month: pointDate.getMonth() + 1,
              CL: Math.max(0, clAvail),
              EL: Math.max(0, elAvail),
              SL: Math.max(0, slAvail),
              total: Math.max(0, Utils.roundHalf(clAvail + elAvail + slAvail)),
              accrued: {
                EL: balances.EL.earned,
                SL: balances.SL.earned
              }
            });
          }

          return points;
        },

        /** Validate applying an actual leave. */
        validateActualLeave(data, draft) {
          const errors = [];
          const warnings = [];

          if (!draft.date) errors.push('Date is required.');
          if (!['CL', 'EL', 'SL'].includes(draft.type)) errors.push('Invalid leave type.');

          if (draft.date) {
            const year = data.settings.year;
            if (!draft.date.startsWith(String(year))) {
              warnings.push(`Date is outside settings year ${year}.`);
            }

            if (Calc.isNonWorkingDay(draft.date, data)) {
              const kind = Calc.isHoliday(draft.date, data.holidays) ? 'a public holiday' : 'a weekend';
              warnings.push(`Selected date is ${kind}.`);
            }

            const sameDay = Calc.findOverlappingActual(data, draft.date, draft.date, draft.id);
            if (sameDay.length) {
              errors.push('An actual leave already exists on this date.');
            }
          }

          const cost = draft.halfDay ? 0.5 : 1;
          const prediction = Calc.predictBalanceAfter(
            data,
            draft.type,
            cost,
            draft.date ? Utils.parseDate(draft.date) : new Date(),
            draft.id || null
          );

          if (prediction.after < -1e-9) {
            errors.push(`Insufficient ${draft.type} balance (available ${prediction.before}, need ${cost}).`);
          }

          if (draft.type === 'SL') {
            const slMax = Number(data.settings.slMax) || 18;
            const bal = prediction.balances.SL;
            if (bal.available > slMax) {
              errors.push(`Sick leave cannot exceed maximum of ${slMax} days.`);
            }
          }

          return { ok: errors.length === 0, errors, warnings, prediction, cost };
        },

        /** Validate a planned leave range. */
        validatePlannedLeave(data, draft) {
          const errors = [];
          const warnings = [];

          if (!draft.startDate || !draft.endDate) errors.push('Start and end dates are required.');
          if (draft.startDate && draft.endDate && draft.endDate < draft.startDate) {
            errors.push('End date cannot be before start date.');
          }
          if (draft.halfDay && draft.startDate && draft.endDate && draft.startDate !== draft.endDate) {
            errors.push('Half day applies only when start and end are the same date.');
          }

          const analysis = draft.startDate && draft.endDate && draft.endDate >= draft.startDate
            ? Calc.analyzeDateRange(draft.startDate, draft.endDate, data, draft.halfDay)
            : Calc.analyzeDateRange('', '', data, false);

          if (analysis.chargeable <= 0 && draft.startDate && draft.endDate && draft.endDate >= draft.startDate) {
            warnings.push('No working days in this range (all weekends/holidays).');
          }

          if (analysis.holidayOverlap > 0) {
            warnings.push(
              `Overlaps ${analysis.holidayOverlap} holiday(s)` +
              (analysis.holidayNames.length ? `: ${analysis.holidayNames.join(', ')}` : '.')
            );
          }

          const plannedHits = Calc.findOverlappingPlanned(data, draft.startDate, draft.endDate, draft.id);
          if (plannedHits.length) {
            errors.push(`Overlaps ${plannedHits.length} existing planned leave(s).`);
          }

          const actualHits = Calc.findOverlappingActual(data, draft.startDate, draft.endDate);
          if (actualHits.length) {
            warnings.push(`Overlaps ${actualHits.length} recorded actual leave day(s).`);
          }

          const prediction = Calc.predictBalanceAfter(data, draft.type, analysis.chargeable);
          if (draft.status !== 'Cancelled' && draft.status !== 'Taken' && draft.status !== 'Not Taken' && prediction.after < -1e-9) {
            warnings.push(
              `Exceeds available ${draft.type} balance (available ${prediction.before}, need ${analysis.chargeable}).`
            );
          }

          return { ok: errors.length === 0, errors, warnings, analysis, prediction };
        }
      };

      /* =========================================================
         Charts — pure Canvas (no libraries)
         ========================================================= */
      const Charts = {
        clear(canvas) {
          const ctx = canvas.getContext('2d');
          const dpr = window.devicePixelRatio || 1;
          const rect = canvas.getBoundingClientRect();
          const cssW = rect.width || canvas.width;
          const cssH = rect.height || canvas.height;
          canvas.width = Math.floor(cssW * dpr);
          canvas.height = Math.floor(cssH * dpr);
          ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
          ctx.clearRect(0, 0, cssW, cssH);
          return { ctx, w: cssW, h: cssH };
        },

        themeColor(varName, fallback) {
          const v = getComputedStyle(leaveRoot()).getPropertyValue(varName).trim();
          return v || fallback;
        },

        pie(canvas, slices) {
          const { ctx, w, h } = Charts.clear(canvas);
          const total = slices.reduce((s, x) => s + x.value, 0);
          const cx = w * 0.38;
          const cy = h / 2;
          const r = Math.min(w, h) * 0.32;
          const text = Charts.themeColor('--text', '#15252f');
          const muted = Charts.themeColor('--text-muted', '#5b6f7c');

          if (total <= 0) {
            ctx.fillStyle = muted;
            ctx.font = '14px sans-serif';
            ctx.textAlign = 'center';
            ctx.fillText('No leave usage yet', w / 2, h / 2);
            return;
          }

          let start = -Math.PI / 2;
          slices.forEach((slice) => {
            if (slice.value <= 0) return;
            const angle = (slice.value / total) * Math.PI * 2;
            ctx.beginPath();
            ctx.moveTo(cx, cy);
            ctx.arc(cx, cy, r, start, start + angle);
            ctx.closePath();
            ctx.fillStyle = slice.color;
            ctx.fill();
            start += angle;
          });

          // Donut hole
          ctx.beginPath();
          ctx.arc(cx, cy, r * 0.52, 0, Math.PI * 2);
          ctx.fillStyle = Charts.themeColor('--surface', '#fff');
          ctx.fill();

          ctx.fillStyle = text;
          ctx.font = '700 16px Gill Sans, Segoe UI, sans-serif';
          ctx.textAlign = 'center';
          ctx.fillText(String(total), cx, cy - 2);
          ctx.fillStyle = muted;
          ctx.font = '11px sans-serif';
          ctx.fillText('days used', cx, cy + 14);

          // Legend
          let ly = 28;
          slices.forEach((slice) => {
            ctx.fillStyle = slice.color;
            ctx.fillRect(w * 0.68, ly, 12, 12);
            ctx.fillStyle = text;
            ctx.font = '12px sans-serif';
            ctx.textAlign = 'left';
            const pct = total ? Math.round((slice.value / total) * 100) : 0;
            ctx.fillText(`${slice.label}: ${slice.value} (${pct}%)`, w * 0.68 + 18, ly + 10);
            ly += 24;
          });
        },

        bar(canvas, labels, series, options = {}) {
          const { ctx, w, h } = Charts.clear(canvas);
          const pad = { t: 36, r: 16, b: 40, l: 40 };
          const plotW = w - pad.l - pad.r;
          const plotH = h - pad.t - pad.b;
          const text = Charts.themeColor('--text', '#15252f');
          const muted = Charts.themeColor('--text-muted', '#5b6f7c');
          const border = Charts.themeColor('--border', '#d3e0e8');
          const showGroupTotal = options.showGroupTotal !== false;

          const maxVal = Math.max(1, ...series.flatMap((s) => s.values));
          const groupCount = labels.length;
          const groupW = plotW / Math.max(groupCount, 1);
          const barCount = series.length;
          const barW = Math.min(22, (groupW * 0.78) / Math.max(barCount, 1));

          // Axes
          ctx.strokeStyle = border;
          ctx.beginPath();
          ctx.moveTo(pad.l, pad.t);
          ctx.lineTo(pad.l, pad.t + plotH);
          ctx.lineTo(pad.l + plotW, pad.t + plotH);
          ctx.stroke();

          // Y ticks (days)
          ctx.fillStyle = muted;
          ctx.font = '10px sans-serif';
          ctx.textAlign = 'right';
          for (let i = 0; i <= 4; i += 1) {
            const val = (maxVal * i) / 4;
            const y = pad.t + plotH - (plotH * i) / 4;
            ctx.fillText(String(Math.round(val * 10) / 10), pad.l - 6, y + 3);
            ctx.strokeStyle = border;
            ctx.globalAlpha = 0.4;
            ctx.beginPath();
            ctx.moveTo(pad.l, y);
            ctx.lineTo(pad.l + plotW, y);
            ctx.stroke();
            ctx.globalAlpha = 1;
          }

          labels.forEach((label, i) => {
            const gx = pad.l + i * groupW + groupW / 2;
            let monthTotal = 0;
            series.forEach((s, si) => {
              const val = s.values[i] || 0;
              monthTotal += val;
              const bh = (val / maxVal) * plotH;
              const x = gx - (barCount * barW) / 2 + si * barW;
              const y = pad.t + plotH - bh;
              ctx.fillStyle = s.color;
              ctx.fillRect(x, y, Math.max(barW - 2, 1), Math.max(bh, val > 0 ? 2 : 0));

              // Day count above each bar
              if (val > 0) {
                ctx.fillStyle = text;
                ctx.font = '700 10px Gill Sans, Segoe UI, sans-serif';
                ctx.textAlign = 'center';
                ctx.fillText(String(val), x + (barW - 2) / 2, y - 4);
              }
            });

            // Month total above the group when there is usage
            if (showGroupTotal && monthTotal > 0) {
              ctx.fillStyle = text;
              ctx.font = '700 11px Gill Sans, Segoe UI, sans-serif';
              ctx.textAlign = 'center';
              ctx.fillText(String(Math.round(monthTotal * 10) / 10), gx, pad.t - 10);
            }

            ctx.fillStyle = muted;
            ctx.font = '10px sans-serif';
            ctx.textAlign = 'center';
            ctx.fillText(label, gx, h - 14);
          });

          // Legend
          let lx = pad.l;
          series.forEach((s) => {
            ctx.fillStyle = s.color;
            ctx.fillRect(lx, 6, 10, 10);
            ctx.fillStyle = text;
            ctx.font = '11px sans-serif';
            ctx.textAlign = 'left';
            ctx.fillText(s.label, lx + 14, 15);
            lx += ctx.measureText(s.label).width + 30;
          });

          ctx.fillStyle = muted;
          ctx.font = '10px sans-serif';
          ctx.textAlign = 'right';
          ctx.fillText('days', w - pad.r, 15);
        },

        line(canvas, labels, series) {
          const { ctx, w, h } = Charts.clear(canvas);
          const pad = { t: 24, r: 16, b: 36, l: 40 };
          const plotW = w - pad.l - pad.r;
          const plotH = h - pad.t - pad.b;
          const text = Charts.themeColor('--text', '#15252f');
          const muted = Charts.themeColor('--text-muted', '#5b6f7c');
          const border = Charts.themeColor('--border', '#d3e0e8');
          const maxVal = Math.max(1, ...series.flatMap((s) => s.values));
          const n = labels.length;
          const stepX = n > 1 ? plotW / (n - 1) : plotW;

          ctx.strokeStyle = border;
          ctx.beginPath();
          ctx.moveTo(pad.l, pad.t);
          ctx.lineTo(pad.l, pad.t + plotH);
          ctx.lineTo(pad.l + plotW, pad.t + plotH);
          ctx.stroke();

          ctx.fillStyle = muted;
          ctx.font = '10px sans-serif';
          ctx.textAlign = 'right';
          for (let i = 0; i <= 4; i += 1) {
            const val = (maxVal * i) / 4;
            const y = pad.t + plotH - (plotH * i) / 4;
            ctx.fillText(String(Math.round(val * 10) / 10), pad.l - 6, y + 3);
            ctx.globalAlpha = 0.35;
            ctx.beginPath();
            ctx.moveTo(pad.l, y);
            ctx.lineTo(pad.l + plotW, y);
            ctx.stroke();
            ctx.globalAlpha = 1;
          }

          series.forEach((s) => {
            ctx.beginPath();
            ctx.strokeStyle = s.color;
            ctx.lineWidth = 2.5;
            s.values.forEach((val, i) => {
              const x = pad.l + i * stepX;
              const y = pad.t + plotH - (val / maxVal) * plotH;
              if (i === 0) ctx.moveTo(x, y);
              else ctx.lineTo(x, y);
            });
            ctx.stroke();

            s.values.forEach((val, i) => {
              const x = pad.l + i * stepX;
              const y = pad.t + plotH - (val / maxVal) * plotH;
              ctx.beginPath();
              ctx.fillStyle = s.color;
              ctx.arc(x, y, 3.5, 0, Math.PI * 2);
              ctx.fill();
            });
          });

          labels.forEach((label, i) => {
            const x = pad.l + i * stepX;
            ctx.fillStyle = muted;
            ctx.font = '10px sans-serif';
            ctx.textAlign = 'center';
            ctx.fillText(label, x, h - 12);
          });

          let lx = pad.l;
          series.forEach((s) => {
            ctx.fillStyle = s.color;
            ctx.fillRect(lx, 6, 10, 10);
            ctx.fillStyle = text;
            ctx.font = '11px sans-serif';
            ctx.textAlign = 'left';
            ctx.fillText(s.label, lx + 14, 15);
            lx += ctx.measureText(s.label).width + 30;
          });
        }
      };

      /* =========================================================
         UI helpers
         ========================================================= */
      const UI = {
        showToast(message, type = 'success', ms = 2800) {
          const region = document.getElementById('toast-region');
          if (!region) return;
          const el = document.createElement('div');
          el.className = `toast ${type}`;
          el.textContent = message;
          region.appendChild(el);
          setTimeout(() => {
            el.style.opacity = '0';
            el.style.transform = 'translateY(8px)';
            el.style.transition = 'opacity 200ms, transform 200ms';
            setTimeout(() => el.remove(), 220);
          }, ms);
        },

        openModal(id) {
          const modal = document.getElementById(id);
          if (!modal) return;
          modal.hidden = false;
          const focusable = modal.querySelector('input, select, textarea, button:not([data-close])');
          if (focusable) focusable.focus();
          document.body.style.overflow = 'hidden';
        },

        closeModal(id) {
          if (id === 'modal-settings') UI.returnSettingsFieldsToStore();
          const modal = document.getElementById(id);
          if (!modal) return;
          modal.hidden = true;
          if (![...document.querySelectorAll('.modal')].some((m) => !m.hidden)) {
            document.body.style.overflow = '';
          }
        },

        closeAllModals() {
          UI.returnSettingsFieldsToStore();
          document.querySelectorAll('.modal').forEach((m) => {
            m.hidden = true;
          });
          document.body.style.overflow = '';
        },

        setTheme(theme) {
          let resolved = theme;
          if (theme === 'system') {
            resolved = window.matchMedia('(prefers-color-scheme: dark)').matches ? 'dark' : 'light';
          }
          leaveRoot().setAttribute('data-theme', resolved === 'dark' ? 'dark' : 'light');
        },

        applyColors(colors = {}) {
          const root = leaveRoot();
          if (colors.holiday) root.style.setProperty('--holiday', colors.holiday);
          if (colors.planned) root.style.setProperty('--planned', colors.planned);
          if (colors.actual) root.style.setProperty('--actual', colors.actual);
        },

        switchView(viewName) {
          document.querySelectorAll('.view').forEach((view) => {
            const active = view.dataset.view === viewName;
            view.hidden = !active;
            view.classList.toggle('view-active', active);
          });

          document.querySelectorAll('.nav-link').forEach((btn) => {
            btn.classList.toggle('active', btn.dataset.view === viewName);
          });

          const nav = document.getElementById('main-nav');
          const toggle = document.getElementById('btn-nav-toggle');
          if (nav) nav.classList.remove('open');
          if (toggle) toggle.setAttribute('aria-expanded', 'false');

          App.state.currentView = viewName;
          App.renderCurrentView();
        },

        setText(id, value) {
          const el = document.getElementById(id);
          if (el) el.textContent = value;
        },

        fillSettingsForm(settings) {
          document.getElementById('setting-year').value = settings.year;
          document.getElementById('setting-cl').value = settings.clAllocation;
          document.getElementById('setting-el-accrual').value = settings.elAccrual;
          document.getElementById('setting-sl-accrual').value = settings.slAccrual;
          document.getElementById('setting-sl-max').value = settings.slMax;
          document.getElementById('setting-carry-forward').value = String(settings.carryForward);
          document.getElementById('setting-theme').value = settings.theme || 'light';
          document.getElementById('setting-color-holiday').value = settings.colors.holiday;
          document.getElementById('setting-color-planned').value = settings.colors.planned;
          document.getElementById('setting-color-actual').value = settings.colors.actual;

          const ob = settings.openingBalances || {};
          const setVal = (id, val) => {
            const el = document.getElementById(id);
            if (el) el.value = val ?? 0;
          };
          setVal('setting-opening-asof', ob.asOf || '');
          setVal('setting-opening-cl', ob.clAvailable);
          setVal('setting-opening-el-carry', ob.elCarry);
          setVal('setting-opening-el-year', ob.elYear);
          setVal('setting-opening-sl', ob.slAvailable);
          setVal('setting-opening-sl-asof', ob.slAsOf || ob.asOf || Utils.todayISO());

          const rateEl = document.getElementById('opening-el-rate');
          if (rateEl) rateEl.textContent = String(settings.elAccrual ?? 1.5);
          const slRateHint = document.getElementById('sl-accrual-hint-rate');
          if (slRateHint) slRateHint.textContent = String(settings.slAccrual ?? 0.5);

          document.querySelectorAll('input[name="weekend"]').forEach((cb) => {
            cb.checked = settings.weekends.map(String).includes(cb.value);
          });

          UI.returnSettingsFieldsToStore();
        },

        returnSettingsFieldsToStore() {
          const store = document.getElementById('settings-fields-store');
          const body = document.getElementById('modal-settings-body');
          const modal = document.getElementById('modal-settings');
          if (!body || !store) return;
          [...body.querySelectorAll('.settings-fields-block')].forEach((block) => {
            block.querySelectorAll('input, select, textarea').forEach((el) => {
              el.disabled = false;
              el.removeAttribute('readonly');
            });
            store.appendChild(block);
          });
          modal?.classList.remove('modal-settings-view-only');
          App.state.settingsSectionId = null;
          App.state.settingsSectionMode = null;
        },

        openSettingsSectionModal(sectionId, mode = 'view') {
          if (sectionId === 'data') return;
          const store = document.getElementById('settings-fields-store');
          const body = document.getElementById('modal-settings-body');
          const modal = document.getElementById('modal-settings');
          const block = document.getElementById(`settings-fields-${sectionId}`);
          if (!store || !body || !block) return;

          UI.returnSettingsFieldsToStore();

          App.state.settingsSectionId = sectionId;
          App.state.settingsSectionMode = mode;

          body.appendChild(block);
          const title = block.getAttribute('data-title') || 'Settings';
          UI.setText('modal-settings-title', mode === 'edit' ? `Edit · ${title}` : `View · ${title}`);

          const isView = mode === 'view';
          modal?.classList.toggle('modal-settings-view-only', isView);

          block.querySelectorAll('input, select, textarea').forEach((el) => {
            if (isView) {
              el.disabled = true;
              el.setAttribute('readonly', 'readonly');
            } else {
              el.disabled = false;
              el.removeAttribute('readonly');
            }
          });

          const saveBtn = document.getElementById('btn-settings-section-save');
          if (saveBtn) saveBtn.hidden = isView;

          UI.openModal('modal-settings');
        },

        closeSettingsSectionModal() {
          UI.closeModal('modal-settings');
        },

        readSettingsForm() {
          const weekends = [...document.querySelectorAll('input[name="weekend"]:checked')]
            .map((cb) => Number(cb.value));

          const openingBalances = {
            asOf: document.getElementById('setting-opening-asof').value,
            clAvailable: Number(document.getElementById('setting-opening-cl').value) || 0,
            elCarry: Number(document.getElementById('setting-opening-el-carry').value) || 0,
            elYear: Number(document.getElementById('setting-opening-el-year').value) || 0,
            slAvailable: Number(document.getElementById('setting-opening-sl').value) || 0,
            slAsOf: document.getElementById('setting-opening-sl-asof').value
              || document.getElementById('setting-opening-asof').value
          };

          return {
            year: Number(document.getElementById('setting-year').value),
            clAllocation: Number(document.getElementById('setting-cl').value),
            elAccrual: Number(document.getElementById('setting-el-accrual').value),
            slAccrual: Number(document.getElementById('setting-sl-accrual').value),
            slMax: Number(document.getElementById('setting-sl-max').value),
            carryForward: document.getElementById('setting-carry-forward').value === 'true',
            elBroughtForward: openingBalances.elCarry,
            openingBalances,
            weekends: weekends.length ? weekends : [0, 6],
            theme: document.getElementById('setting-theme').value,
            colors: {
              holiday: document.getElementById('setting-color-holiday').value,
              planned: document.getElementById('setting-color-planned').value,
              actual: document.getElementById('setting-color-actual').value
            }
          };
        }
      };

      /* =========================================================
         App — state, render hooks, events
         ========================================================= */
      const App = {
        state: {
          data: null,
          currentView: 'dashboard',
          calendarYear: new Date().getFullYear(),
          computed: null,
          calendarMonthMode: 'fromCurrent',
          selectedDate: null,
          activeReport: 'monthly',
          actualTypeFilter: 'all',
          planStatusFilter: 'all',
          planTypeFilter: 'all',
          settingsSectionId: null,
          settingsSectionMode: null
        },

        async init() {
          try {
            App.state.data = await Storage.load();
          } catch (err) {
            App.state.data = Utils.deepClone(DefaultData);
            App.bindEvents();
            UI.switchView('dashboard');
            UI.showToast(err.message || 'Leave data could not be loaded. Saving is turned off.', 'error');
            return;
          }
          App.state.calendarYear = App.state.data.settings.year;

          UI.setTheme(App.state.data.settings.theme);
          UI.applyColors(App.state.data.settings.colors);
          UI.fillSettingsForm(App.state.data.settings);

          App.bindEvents();
          App.updateBackupStatus();
          UI.switchView('dashboard');
          UI.showToast('LeavePlanner ready — data auto-saves for this login.', 'success');
        },

        async persist() {
          assertCanSave();
          await Storage.reload();
          App.updateBackupStatus();
        },

        renderCurrentView() {
          const view = App.state.currentView;
          if (view === 'dashboard') App.renderDashboard();
          if (view === 'balances') App.renderBalances();
          if (view === 'calendar') App.renderCalendar();
          if (view === 'planning') App.renderPlanning();
          if (view === 'actual') App.renderActual();
          if (view === 'holidays') App.renderHolidays();
          if (view === 'reports') App.renderReports();
          if (view === 'settings') {
            UI.fillSettingsForm(App.state.data.settings);
            App.updateBackupStatus();
          }
        },

        renderDashboard() {
          const data = App.state.data;
          const { settings } = data;
          const balances = Calc.getBalances(data);
          const today = Utils.todayISO();
          const now = new Date();

          UI.setText('chip-current-year', `Year ${settings.year}`);
          UI.setText('chip-dash-asof', `As of ${balances.openingAsOf || '—'}`);
          const todayStatus = Calc.isHoliday(today, data.holidays)
            ? 'Holiday'
            : Calc.isWeekend(Utils.parseDate(today), settings.weekends)
              ? 'Weekend'
              : data.actualLeaves.some((l) => l.date === today)
                ? 'On leave'
                : 'Working day';
          UI.setText('chip-today-status', `Today: ${todayStatus}`);

          UI.setText('cl-total', balances.CL.total);
          UI.setText('cl-used', balances.CL.used);
          UI.setText('cl-available', balances.CL.available);

          UI.setText('el-carry', balances.EL.carryRemaining);
          UI.setText('el-year', balances.EL.currentYearEarned);
          UI.setText('el-used', balances.EL.used);
          UI.setText('el-available', balances.EL.available);
          UI.setText('el-year-label', `${settings.year} year`);

          UI.setText('sl-earned', balances.SL.max);
          UI.setText('sl-used', balances.SL.takenYtd);
          UI.setText('sl-available', balances.SL.available);

          const taken = Calc.getTakenByType(data, settings.year);
          UI.setText('taken-cl', taken.CL);
          UI.setText('taken-el', taken.EL);
          UI.setText('taken-sl', taken.SL);
          UI.setText('taken-total', taken.total);

          App.renderPlanningSnapshot();
          App.renderWeekSummaries(data, today);
          App.renderMonthSummary(data, now);
          App.renderHolidayCountdown(data, today);
          App.renderUpcomingPlanned(data, today);
          App.renderUpcomingHolidays(data, today);
        },

        /** Dashboard + Planning live counters for plans from this month. */
        renderPlanningSnapshot() {
          const snap = Calc.getPlanningSnapshot(App.state.data);
          UI.setText('dash-plan-el', snap.plannedEL);
          UI.setText('dash-el-carry-after', snap.elCarryAfterPlans);
          UI.setText('dash-el-year', snap.currentYearEL);
          UI.setText('plan-chip-el', `Planned EL: ${snap.plannedEL}`);
          UI.setText('plan-chip-carry-after', `Carry left: ${snap.elCarryAfterPlans}`);
          UI.setText('plan-chip-year', `Current year left: ${snap.currentYearEL}`);
        },

        /** Line-by-line balances: Leave Name | Current Balance | Expiry Date */
        renderBalances() {
          const data = App.state.data;
          const { settings } = data;
          const balances = Calc.getBalances(data);
          const year = settings.year;
          const yearEnd = `${year}-12-31`;
          const nextYearEnd = `${year + 1}-12-31`;
          const yearEndDisplay = Utils.formatDisplayDate(yearEnd);
          const nextYearEndDisplay = Utils.formatDisplayDate(nextYearEnd);

          UI.setText('chip-bal-year', `Year ${year}`);
          UI.setText('chip-bal-asof', `As of ${balances.openingAsOf || '—'}`);

          const rows = [
            {
              name: 'Casual Leave (CL)',
              balance: balances.CL.available,
              expiry: yearEndDisplay,
              detail: `Starting ${balances.CL.total} − used since as-of ${balances.CL.used}`
            },
            {
              name: 'Earned Leave — Carry Forward',
              balance: balances.EL.carryRemaining,
              expiry: yearEndDisplay,
              detail: `Entered carry ${balances.EL.broughtForward} − used from carry ${balances.EL.usedFromCarry}`
            },
            {
              name: 'Earned Leave — Current Year',
              balance: balances.EL.currentRemaining,
              expiry: nextYearEndDisplay,
              detail: `Opening year ${balances.EL.openingYear} + accrued ${balances.EL.accrued} − used from year ${balances.EL.usedFromCurrent}`
            },
            {
              name: 'Earned Leave — Total Available',
              balance: balances.EL.available,
              expiry: '',
              detail: `Carry remaining ${balances.EL.carryRemaining} + year remaining ${balances.EL.currentRemaining}`
            },
            {
              name: 'Sick Leave (SL)',
              balance: balances.SL.available,
              expiry: 'No expiry',
              detail: `Office snapshot ${balances.SL.opening} as of ${balances.SL.asOf} · used after as-of ${balances.SL.used} · max ${balances.SL.max}`
            },
            {
              name: 'Total Available',
              balance: balances.total.available,
              expiry: '',
              detail: `CL ${balances.CL.available} + EL ${balances.EL.available} + SL ${balances.SL.available}`,
              total: true
            }
          ];

          const body = document.getElementById('balances-list-body');
          if (body) {
            body.innerHTML = rows.map((r) => `
              <tr class="${r.total ? 'balance-total-row' : ''}">
                <td>
                  <strong>${Utils.escapeHTML(r.name)}</strong>
                  <div class="meta">${Utils.escapeHTML(r.detail)}</div>
                </td>
                <td>${r.balance}</td>
                <td>${Utils.escapeHTML(r.expiry)}</td>
              </tr>
            `).join('');
          }

          const hint = document.getElementById('balances-list-hint');
          if (hint) {
            hint.textContent = `CL/EL use as-of ${balances.openingAsOf}; SL uses as-of ${balances.SL.asOf}. Monthly accrual is automatic after each as-of date. Edit values in Settings.`;
          }
        },

        renderMonthSummary(data, now = new Date()) {
          const el = document.getElementById('month-summary');
          if (!el) return;
          const y = now.getFullYear();
          const m = now.getMonth() + 1;
          const prefix = `${y}-${String(m).padStart(2, '0')}`;
          const monthLeaves = data.actualLeaves.filter((l) => l.date.startsWith(prefix));
          const byType = { CL: 0, EL: 0, SL: 0 };
          monthLeaves.forEach((l) => {
            byType[l.type] = Utils.roundHalf((byType[l.type] || 0) + (l.halfDay ? 0.5 : 1));
          });
          const planned = data.plannedLeaves.filter(
            (p) => Calc.isActivePlan(p) && p.startDate.startsWith(prefix)
          );
          const holidays = data.holidays.filter((h) => h.date.startsWith(prefix));
          const monthName = now.toLocaleDateString(undefined, { month: 'long', year: 'numeric' });
          const totalUsed = Utils.roundHalf(byType.CL + byType.EL + byType.SL);

          if (!monthLeaves.length && !planned.length && !holidays.length) {
            el.innerHTML = `<p class="empty-hint">No leave activity in ${Utils.escapeHTML(monthName)}.</p>`;
            return;
          }

          el.innerHTML = `
            <p><strong>${Utils.escapeHTML(monthName)}</strong></p>
            <ul class="list-compact">
              <li><span>Actual leave used</span><span class="meta">${totalUsed} day(s)</span></li>
              <li><span>CL / EL / SL</span><span class="meta">${byType.CL} / ${byType.EL} / ${byType.SL}</span></li>
              <li><span>Planned starting this month</span><span class="meta">${planned.length}</span></li>
              <li><span>Holidays</span><span class="meta">${holidays.length}</span></li>
            </ul>`;
        },

        /** Monday–Sunday bounds; weekOffset 0 = this week, 1 = next week. */
        getWeekRange(refISO, weekOffset = 0) {
          const ref = Utils.parseDate(refISO) || new Date();
          const day = ref.getDay();
          const mondayOffset = day === 0 ? -6 : 1 - day;
          const monday = new Date(ref.getFullYear(), ref.getMonth(), ref.getDate() + mondayOffset + weekOffset * 7);
          const sunday = new Date(monday.getFullYear(), monday.getMonth(), monday.getDate() + 6);
          return {
            start: Utils.toISODate(monday),
            end: Utils.toISODate(sunday)
          };
        },

        overlapsWeek(startISO, endISO, weekStart, weekEnd) {
          return startISO <= weekEnd && endISO >= weekStart;
        },

        renderWeekSummaries(data, today) {
          App.renderOneWeekSummary('this-week', data, today, 0, 'this week');
          App.renderOneWeekSummary('next-week', data, today, 1, 'next week');
        },

        renderOneWeekSummary(prefix, data, today, weekOffset, emptyLabel) {
          const range = App.getWeekRange(today, weekOffset);
          UI.setText(
            `${prefix}-range`,
            `${Utils.formatShortDate(range.start)} – ${Utils.formatShortDate(range.end)}`
          );
          const host = document.getElementById(`${prefix}-summary`);
          if (!host) return;

          const plans = (data.plannedLeaves || [])
            .filter((p) => {
              if (['Cancelled', 'Not Taken'].includes(p.status || '')) return false;
              return App.overlapsWeek(p.startDate, p.endDate, range.start, range.end);
            })
            .sort((a, b) => a.startDate.localeCompare(b.startDate));

          const holidays = (data.holidays || [])
            .filter((h) => h.date >= range.start && h.date <= range.end)
            .sort((a, b) => a.date.localeCompare(b.date));

          if (!plans.length && !holidays.length) {
            host.innerHTML = `<p class="empty-hint">Nothing planned ${Utils.escapeHTML(emptyLabel)}.</p>`;
            return;
          }

          let html = '';
          html += '<p class="week-section-label">Planned leave</p>';
          if (!plans.length) {
            html += '<p class="empty-hint">No planned leave.</p>';
          } else {
            html += `<ul class="list-compact">${plans.map((p) => {
              const analysis = Calc.analyzeDateRange(p.startDate, p.endDate, data, p.halfDay);
              const inWeekDays = (analysis.workingDates || []).filter(
                (iso) => iso >= range.start && iso <= range.end
              ).length;
              const days = p.halfDay && analysis.chargeable === 0.5 ? 0.5 : inWeekDays || analysis.working;
              return `<li>
                <span><strong>${Utils.escapeHTML(p.type)}</strong> · ${Utils.escapeHTML(Utils.formatShortDate(p.startDate))}
                  ${p.startDate !== p.endDate ? `– ${Utils.escapeHTML(Utils.formatShortDate(p.endDate))}` : ''}
                  <br><span class="meta">${Utils.escapeHTML(p.reason || p.status || 'Planned')} · ${days} day(s)</span>
                </span>
                <span class="meta">${Utils.escapeHTML(p.status || 'Planned')}</span>
              </li>`;
            }).join('')}</ul>`;
          }

          html += '<p class="week-section-label">Holidays</p>';
          if (!holidays.length) {
            html += '<p class="empty-hint">No holidays.</p>';
          } else {
            html += `<ul class="list-compact">${holidays.map((h) => `
              <li>
                <span><strong>${Utils.escapeHTML(h.name)}</strong><br><span class="meta">${Utils.escapeHTML(h.type || 'Holiday')}</span></span>
                <span class="meta">${Utils.escapeHTML(Utils.formatShortDate(h.date))}</span>
              </li>
            `).join('')}</ul>`;
          }

          host.innerHTML = html;
        },

        renderUpcomingPlanned(data, today) {
          const el = document.getElementById('upcoming-planned');
          if (!el) return;
          const upcoming = data.plannedLeaves
            .filter((p) => Calc.isActivePlan(p) && p.endDate >= today)
            .sort((a, b) => a.startDate.localeCompare(b.startDate))
            .slice(0, 5);

          if (!upcoming.length) {
            el.innerHTML = '<li class="empty-hint">No upcoming planned leaves.</li>';
            return;
          }

          el.innerHTML = upcoming.map((p) => {
            const analysis = Calc.analyzeDateRange(p.startDate, p.endDate, data, p.halfDay);
            return `<li>
              <span><strong>${Utils.escapeHTML(p.type)}</strong> · ${Utils.escapeHTML(Utils.formatShortDate(p.startDate))}
                ${p.startDate !== p.endDate ? `– ${Utils.escapeHTML(Utils.formatShortDate(p.endDate))}` : ''}
                <br><span class="meta">${Utils.escapeHTML(p.reason || p.status)} · ${analysis.working} working day(s)</span>
              </span>
              <span class="meta">${Utils.escapeHTML(p.status)}</span>
            </li>`;
          }).join('');
        },

        renderUpcomingHolidays(data, today) {
          const el = document.getElementById('upcoming-holidays');
          if (!el) return;
          const upcoming = data.holidays
            .filter((h) => h.date >= today)
            .sort((a, b) => a.date.localeCompare(b.date))
            .slice(0, 5);

          if (!upcoming.length) {
            el.innerHTML = '<li class="empty-hint">No upcoming holidays.</li>';
            return;
          }

          el.innerHTML = upcoming.map((h) => {
            const days = Utils.daysBetweenInclusive(today, h.date) - 1;
            return `<li>
              <span><strong>${Utils.escapeHTML(h.name)}</strong><br><span class="meta">${Utils.escapeHTML(h.type)}</span></span>
              <span class="meta">${Utils.escapeHTML(Utils.formatShortDate(h.date))}${days === 0 ? ' · Today' : ` · in ${days}d`}</span>
            </li>`;
          }).join('');
        },

        renderHolidayCountdown(data, today) {
          const el = document.getElementById('holiday-countdown');
          if (!el) return;
          const next = data.holidays
            .filter((h) => h.date >= today)
            .sort((a, b) => a.date.localeCompare(b.date))[0];

          if (!next) {
            el.innerHTML = '<p class="empty-hint">No holidays scheduled.</p>';
            return;
          }

          const days = Utils.daysBetweenInclusive(today, next.date) - 1;
          el.innerHTML = `
            <div class="countdown-value">${days === 0 ? 'Today' : days}</div>
            <p class="countdown-label">${days === 0 ? '' : 'day(s) until '}<strong>${Utils.escapeHTML(next.name)}</strong>
              · ${Utils.escapeHTML(Utils.formatDisplayDate(next.date))}</p>`;
        },

        renderBalanceForecast(data) {
          const el = document.getElementById('balance-forecast');
          if (!el) return;
          const points = Calc.forecastBalances(data, 5);
          if (!points.length) {
            el.innerHTML = '<p class="empty-hint">Forecast will appear here.</p>';
            return;
          }

          el.innerHTML = `
            <ul class="list-compact">
              ${points.map((p) => `
                <li>
                  <span>${Utils.escapeHTML(p.label)}</span>
                  <span class="meta">CL ${p.CL} · EL ${p.EL} · SL ${p.SL} · Σ ${p.total}</span>
                </li>
              `).join('')}
            </ul>
            <p class="card-hint">Includes future EL/SL accrual and subtracts active planned leaves.</p>`;
        },

        /**
         * Suggest bridge leaves / long weekends near holidays & Fridays/Mondays.
         */
        renderLeaveSuggestions(data, today) {
          const el = document.getElementById('leave-suggestions');
          if (!el) return;
          const weekends = data.settings.weekends || [0, 6];
          const suggestions = [];
          const horizonEnd = Utils.toISODate(new Date(Utils.parseDate(today).getTime() + 120 * 86400000));

          data.holidays
            .filter((h) => h.date >= today && h.date <= horizonEnd)
            .forEach((h) => {
              const d = Utils.parseDate(h.date);
              const dow = d.getDay();

              // Holiday on Thursday → suggest Friday
              if (dow === 4) {
                const fri = Utils.toISODate(new Date(d.getFullYear(), d.getMonth(), d.getDate() + 1));
                if (!Calc.isNonWorkingDay(fri, data)) {
                  suggestions.push({
                    date: fri,
                    text: `Take leave on Friday ${Utils.formatShortDate(fri)} after ${h.name} for a 4-day weekend.`
                  });
                }
              }
              // Holiday on Tuesday → suggest Monday
              if (dow === 2) {
                const mon = Utils.toISODate(new Date(d.getFullYear(), d.getMonth(), d.getDate() - 1));
                if (mon >= today && !Calc.isNonWorkingDay(mon, data)) {
                  suggestions.push({
                    date: mon,
                    text: `Take leave on Monday ${Utils.formatShortDate(mon)} before ${h.name} for a 4-day weekend.`
                  });
                }
              }
              // Holiday on Wednesday → soft bridge hint
              if (dow === 3) {
                suggestions.push({
                  date: h.date,
                  text: `${h.name} falls mid-week — consider bridging Mon–Tue or Thu–Fri for a longer break.`
                });
              }
            });

          // Nearby Fridays that create long weekends without a holiday
          for (let i = 0; i < 45 && suggestions.length < 8; i += 1) {
            const cursor = new Date(Utils.parseDate(today).getTime() + i * 86400000);
            const iso = Utils.toISODate(cursor);
            if (cursor.getDay() !== 5) continue;
            if (Calc.isNonWorkingDay(iso, data)) continue;
            const already = suggestions.some((s) => s.date === iso);
            if (already) continue;
            if (!weekends.includes(6) || !weekends.includes(0)) continue;
            suggestions.push({
              date: iso,
              text: `If you take leave on Friday ${Utils.formatShortDate(iso)}, you get a 3-day weekend.`
            });
          }

          const unique = [];
          const seen = new Set();
          suggestions
            .sort((a, b) => a.date.localeCompare(b.date))
            .forEach((s) => {
              if (seen.has(s.text)) return;
              seen.add(s.text);
              unique.push(s);
            });

          const top = unique.slice(0, 6);
          if (!top.length) {
            el.innerHTML = '<li class="empty-hint">No suggestions right now.</li>';
            return;
          }

          el.innerHTML = top.map((s) => `<li><span>${Utils.escapeHTML(s.text)}</span></li>`).join('');
        },

        renderCalendar() {
          const year = App.state.calendarYear;
          const data = App.state.data;
          const mode = App.state.calendarMonthMode || 'fromCurrent';
          UI.setText('cal-year-label', String(year));
          const host = document.getElementById('year-calendar');
          if (!host) return;

          document.querySelectorAll('#cal-month-mode [data-cal-mode]').forEach((btn) => {
            btn.classList.toggle('active', btn.getAttribute('data-cal-mode') === mode);
          });

          const indexes = App.buildCalendarIndexes(data, year);
          const monthNames = [
            'January', 'February', 'March', 'April', 'May', 'June',
            'July', 'August', 'September', 'October', 'November', 'December'
          ];
          const dowLabels = ['Su', 'Mo', 'Tu', 'We', 'Th', 'Fr', 'Sa'];
          const today = Utils.todayISO();
          const now = new Date();
          let startMonth = 0;
          if (mode === 'fromCurrent' && year === now.getFullYear()) {
            startMonth = now.getMonth();
          }

          host.innerHTML = monthNames.slice(startMonth).map((name, offset) => {
            const monthIndex = startMonth + offset;
            const first = new Date(year, monthIndex, 1);
            const daysInMonth = new Date(year, monthIndex + 1, 0).getDate();
            const startPad = first.getDay(); // 0 = Sunday

            let cells = dowLabels.map((d) => `<div class="dow">${d}</div>`).join('');
            for (let i = 0; i < startPad; i += 1) {
              cells += '<button type="button" class="day-cell empty" tabindex="-1" disabled></button>';
            }

            for (let day = 1; day <= daysInMonth; day += 1) {
              const iso = `${year}-${String(monthIndex + 1).padStart(2, '0')}-${String(day).padStart(2, '0')}`;
              const meta = App.getDayMeta(iso, data, indexes);
              const classes = ['day-cell'];
              if (meta.weekend) classes.push('weekend');
              if (meta.holiday) classes.push('holiday');
              if (meta.planned) classes.push('planned');
              if (meta.actual) classes.push('actual');
              const leaveType = meta.actual?.type || meta.planned?.type;
              if (leaveType === 'SL') classes.push('leave-sl');
              if (iso === today) classes.push('today');

              const titleParts = [Utils.formatDisplayDate(iso)];
              if (meta.holiday) titleParts.push(`Holiday: ${meta.holidayName}`);
              if (meta.actual) titleParts.push(`Actual: ${meta.actual.type}${meta.actual.halfDay ? ' (half)' : ''}`);
              if (meta.planned) titleParts.push(`Planned: ${meta.planned.type} (${meta.planned.status})`);
              if (meta.notes) titleParts.push(`Note: ${meta.notes}`);

              cells += `<button type="button" class="${classes.join(' ')}" data-date="${iso}" title="${Utils.escapeHTML(titleParts.join(' · '))}" aria-label="${Utils.escapeHTML(titleParts.join(', '))}">${day}</button>`;
            }

            return `<article class="month-card" aria-label="${name} ${year}">
              <h3>${name}</h3>
              <div class="month-grid">${cells}</div>
            </article>`;
          }).join('');

          // Bind once via delegation on host
          if (!host.dataset.bound) {
            host.dataset.bound = '1';
            host.addEventListener('click', (e) => {
              const btn = e.target.closest('.day-cell[data-date]');
              if (!btn) return;
              App.openDayModal(btn.dataset.date);
            });
          }
        },

        buildCalendarIndexes(data, year) {
          const yearPrefix = String(year);
          const holidays = {};
          data.holidays.forEach((h) => {
            if (h.date.startsWith(yearPrefix)) holidays[h.date] = h;
          });

          const actuals = {};
          data.actualLeaves.forEach((l) => {
            if (l.date.startsWith(yearPrefix)) actuals[l.date] = l;
          });

          const plannedByDate = {};
          data.plannedLeaves
            .filter((p) => Calc.isActivePlan(p))
            .forEach((p) => {
              if (p.endDate < `${year}-01-01` || p.startDate > `${year}-12-31`) return;
              Utils.eachDate(p.startDate, p.endDate, (iso) => {
                if (!iso.startsWith(yearPrefix)) return;
                if (!plannedByDate[iso]) plannedByDate[iso] = p;
              });
            });

          const weekends = data.settings.weekends || [0, 6];
          const bridgeDates = new Set();
          const longWeekendDates = new Set();

          // Scan year for long weekends (3+ consecutive non-working days)
          let streak = [];
          const markStreak = () => {
            if (streak.length >= 3) {
              streak.forEach((d) => longWeekendDates.add(d));
            }
            streak = [];
          };

          for (let m = 0; m < 12; m += 1) {
            const dim = new Date(year, m + 1, 0).getDate();
            for (let d = 1; d <= dim; d += 1) {
              const iso = `${year}-${String(m + 1).padStart(2, '0')}-${String(d).padStart(2, '0')}`;
              const date = Utils.parseDate(iso);
              const nonWorking = Calc.isWeekend(date, weekends) || Boolean(holidays[iso]);
              if (nonWorking) streak.push(iso);
              else markStreak();
            }
          }
          markStreak();

          // Bridge candidates: working days adjacent to a holiday
          Object.keys(holidays).forEach((hIso) => {
            const hDate = Utils.parseDate(hIso);
            [-1, 1].forEach((offset) => {
              const adj = new Date(hDate.getFullYear(), hDate.getMonth(), hDate.getDate() + offset);
              if (adj.getFullYear() !== year) return;
              const adjIso = Utils.toISODate(adj);
              const adjDate = Utils.parseDate(adjIso);
              const isNonWork = Calc.isWeekend(adjDate, weekends) || Boolean(holidays[adjIso]);
              if (!isNonWork) bridgeDates.add(adjIso);
            });
          });

          return { holidays, actuals, plannedByDate, bridgeDates, longWeekendDates, weekends };
        },

        getDayMeta(iso, data, indexes) {
          const idx = indexes || App.buildCalendarIndexes(data, Utils.parseDate(iso).getFullYear());
          const date = Utils.parseDate(iso);
          const holiday = idx.holidays[iso] || null;
          const actual = idx.actuals[iso] || null;
          const planned = idx.plannedByDate[iso] || null;
          const weekend = Calc.isWeekend(date, idx.weekends);
          const bridge = idx.bridgeDates.has(iso) || idx.longWeekendDates.has(iso);
          const notes = data.dayNotes?.[iso] || '';

          return {
            iso,
            weekend,
            holiday: Boolean(holiday),
            holidayName: holiday?.name || '',
            holidayRecord: holiday,
            actual,
            planned,
            bridge,
            longWeekend: idx.longWeekendDates.has(iso),
            notes
          };
        },

        openDayModal(iso) {
          App.state.selectedDate = iso;
          const meta = App.getDayMeta(iso, App.state.data);
          UI.setText('modal-day-date', Utils.formatDisplayDate(iso));

          const bits = [];
          if (meta.holiday) bits.push(`Holiday: ${meta.holidayName}`);
          if (meta.weekend) bits.push('Weekend');
          if (meta.actual) {
            bits.push(`Actual leave: ${meta.actual.type}${meta.actual.halfDay ? ' (half day)' : ''}${meta.actual.reason ? ` — ${meta.actual.reason}` : ''}`);
          }
          if (meta.planned) {
            bits.push(`Planned: ${meta.planned.type} (${meta.planned.status})`);
          }
          if (!bits.length) bits.push('Working day');

          UI.setText('modal-day-meta', bits.join(' · '));
          document.getElementById('modal-day-notes').value = meta.notes;

          const removeBtn = document.getElementById('modal-btn-remove');
          if (removeBtn) {
            removeBtn.disabled = !(meta.actual || meta.planned || meta.holiday);
            removeBtn.title = meta.actual || meta.planned || meta.holiday
              ? 'Remove leave or holiday on this day'
              : 'Nothing to remove';
          }

          UI.openModal('modal-day');
        },

        async saveDayNotes() {
          const iso = App.state.selectedDate;
          if (!iso) return;
          const notes = document.getElementById('modal-day-notes').value.trim();
          await api('/api/leave/notes/' + iso, { method: 'PUT', body: JSON.stringify({ note: notes }) });
          await App.persist();
        },

        async removeDayEntries() {
          const iso = App.state.selectedDate;
          if (!iso) return;
          const data = App.state.data;
          const meta = App.getDayMeta(iso, data);
          const actions = [];

          if (meta.actual) actions.push('actual leave');
          if (meta.planned) actions.push('planned leave covering this day');
          if (meta.holiday) actions.push('holiday');

          if (!actions.length) {
            UI.showToast('Nothing to remove on this day.', 'warning');
            return;
          }

          const ok = window.confirm(`Remove ${actions.join(' and ')} for ${Utils.formatDisplayDate(iso)}?`);
          if (!ok) return;

          if (meta.actual) {
            await api('/api/leave/actual/' + meta.actual.id, { method: 'DELETE' });
          }
          if (meta.planned) {
            await api('/api/leave/planned/' + meta.planned.id, { method: 'DELETE' });
          }
          if (meta.holiday) {
            await api('/api/leave/holidays/' + meta.holidayRecord.id, { method: 'DELETE' });
          }

          await App.persist();
          UI.closeModal('modal-day');
          UI.showToast('Removed day entries.', 'success');
          App.renderCurrentView();
        },

        renderPlanning() {
          App.renderPlanningSnapshot();
          const body = document.getElementById('planned-leaves-body');
          if (!body) return;
          let rows = [...App.state.data.plannedLeaves];
          const statusFilter = App.state.planStatusFilter || 'all';
          const typeFilter = App.state.planTypeFilter || 'all';
          const search = (document.getElementById('plan-search')?.value || '').trim().toLowerCase();
          if (statusFilter !== 'all') rows = rows.filter((p) => (p.status || 'Planned') === statusFilter);
          if (typeFilter !== 'all') rows = rows.filter((p) => p.type === typeFilter);
          if (search) {
            rows = rows.filter((p) =>
              `${p.reason || ''} ${p.type} ${p.status}`.toLowerCase().includes(search)
            );
          }

          document.querySelectorAll('#plan-filter-status [data-plan-status]').forEach((btn) => {
            btn.classList.toggle('active', btn.getAttribute('data-plan-status') === statusFilter);
          });
          document.querySelectorAll('#plan-filter-type [data-plan-type]').forEach((btn) => {
            btn.classList.toggle('active', btn.getAttribute('data-plan-type') === typeFilter);
          });

          let totalWorking = 0;
          let totalCL = 0;
          let totalEL = 0;
          let totalSL = 0;

          if (!rows.length) {
            body.innerHTML = '<tr class="empty-row"><td colspan="10">No planned leaves yet.</td></tr>';
          } else {
            body.innerHTML = rows.map((p) => {
              const analysis = Calc.analyzeDateRange(p.startDate, p.endDate, App.state.data, p.halfDay);
              const status = p.status || 'Planned';
              const chargeable = analysis.chargeable;
              if (status !== 'Cancelled') {
                totalWorking = Utils.roundHalf(totalWorking + chargeable);
                if (p.type === 'CL') totalCL = Utils.roundHalf(totalCL + chargeable);
                if (p.type === 'EL') totalEL = Utils.roundHalf(totalEL + chargeable);
                if (p.type === 'SL') totalSL = Utils.roundHalf(totalSL + chargeable);
              }
              const asOfLeave = Utils.parseDate(p.endDate) || new Date();
              const balThen = Calc.getBalances(App.state.data, asOfLeave);
              const availThen = balThen[p.type]?.available ?? 0;
              let balanceCell = '—';
              if (status === 'Taken') {
                balanceCell = `${p.type}: ${availThen}`;
              } else if (status !== 'Cancelled') {
                balanceCell = `${p.type}: ${Utils.roundHalf(availThen - analysis.chargeable)}`;
              }
              const takeToggle = status === 'Cancelled'
                ? ''
                : status === 'Taken'
                  ? `<button type="button" class="btn btn-sm btn-secondary" data-untake-plan="${Utils.escapeHTML(p.id)}">Not Taken</button>`
                  : `<button type="button" class="btn btn-sm btn-primary" data-take-plan="${Utils.escapeHTML(p.id)}">Taken</button>`;
              const editIcon = `<svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true"><path d="M12 20h9"/><path d="M16.5 3.5a2.1 2.1 0 0 1 3 3L7 19l-4 1 1-4L16.5 3.5z"/></svg>`;
              const deleteIcon = `<svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true"><polyline points="3 6 5 6 21 6"/><path d="M19 6l-1 14a2 2 0 0 1-2 2H8a2 2 0 0 1-2-2L5 6"/><path d="M10 11v6"/><path d="M14 11v6"/><path d="M9 6V4a1 1 0 0 1 1-1h4a1 1 0 0 1 1 1v2"/></svg>`;

              return `
              <tr>
                <td>${Utils.escapeHTML(p.startDate)}</td>
                <td>${Utils.escapeHTML(p.endDate)}</td>
                <td>${Utils.escapeHTML(p.type)}</td>
                <td>${analysis.total}</td>
                <td>${analysis.working}</td>
                <td>${analysis.holidayOverlap}</td>
                <td>${analysis.weekendOverlap}</td>
                <td>${balanceCell}</td>
                <td>${Utils.escapeHTML(status)}</td>
                <td class="actions action-cell">
                  ${takeToggle}
                  <button type="button" class="btn btn-sm btn-icon-action" data-edit-plan="${Utils.escapeHTML(p.id)}" title="Edit" aria-label="Edit">${editIcon}</button>
                  <button type="button" class="btn btn-sm btn-icon-action btn-icon-danger" data-delete-plan="${Utils.escapeHTML(p.id)}" title="Delete" aria-label="Delete">${deleteIcon}</button>
                </td>
              </tr>`;
            }).join('');
          }

          UI.setText('plan-total-count', rows.length);
          UI.setText('plan-total-working', totalWorking);
          UI.setText('plan-total-cl', totalCL);
          UI.setText('plan-total-el', totalEL);
          UI.setText('plan-total-sl', totalSL);
        },

        /**
         * Mark planned leave as Taken — creates actual leave days and reduces available balance.
         * No confirmation dialog (instant toggle).
         */
        async markPlanTaken(planId) {
          const plan = App.state.data.plannedLeaves.find((p) => p.id === planId);
          if (!plan) return;
          if (plan.status === 'Taken') return;
          try {
            await api('/api/leave/planned/' + planId + '/taken', { method: 'POST' });
            await App.persist();
            App.renderCurrentView();
            UI.showToast(`Taken — ${plan.days || ''} ${plan.type} day(s) deducted.`, 'success');
          } catch (err) {
            UI.showToast(err.message || 'Could not mark taken', 'error');
          }
        },

        /** Mark Not Taken — removes linked actual leaves and restores balance. No confirmation. */
        async markPlanNotTaken(planId) {
          const plan = App.state.data.plannedLeaves.find((p) => p.id === planId);
          if (!plan) return;
          await api('/api/leave/planned/' + planId + '/not-taken', { method: 'POST' });
          await App.persist();
          App.renderCurrentView();
          UI.showToast('Marked Not Taken. Balance restored.', 'success');
        },

        renderActual() {
          const body = document.getElementById('actual-leaves-body');
          if (!body) return;
          const typeFilter = App.state.actualTypeFilter || 'all';
          const search = (document.getElementById('actual-search')?.value || '').trim().toLowerCase();
          let rows = [...App.state.data.actualLeaves].sort((a, b) => (b.date || '').localeCompare(a.date || ''));
          if (typeFilter !== 'all') rows = rows.filter((l) => l.type === typeFilter);
          if (search) {
            rows = rows.filter((l) =>
              `${l.reason || ''} ${l.type} ${l.date || ''}`.toLowerCase().includes(search)
            );
          }

          document.querySelectorAll('#actual-filter-type [data-actual-type]').forEach((btn) => {
            btn.classList.toggle('active', btn.getAttribute('data-actual-type') === typeFilter);
          });

          let totalDays = 0;
          let totalCL = 0;
          let totalEL = 0;
          let totalSL = 0;
          rows.forEach((l) => {
            const days = l.halfDay ? 0.5 : 1;
            totalDays = Utils.roundHalf(totalDays + days);
            if (l.type === 'CL') totalCL = Utils.roundHalf(totalCL + days);
            if (l.type === 'EL') totalEL = Utils.roundHalf(totalEL + days);
            if (l.type === 'SL') totalSL = Utils.roundHalf(totalSL + days);
          });

          if (!rows.length) {
            body.innerHTML = '<tr class="empty-row"><td colspan="6">No actual leaves match this filter.</td></tr>';
          } else {
            body.innerHTML = rows.map((l) => `
              <tr>
                <td>${Utils.escapeHTML(l.date)}</td>
                <td>${Utils.escapeHTML(l.type)}</td>
                <td>${l.halfDay ? 'Yes' : 'No'}</td>
                <td>${l.halfDay ? 0.5 : 1}</td>
                <td>${Utils.escapeHTML(l.reason || '')}</td>
                <td class="actions">
                  <button type="button" class="btn btn-sm btn-secondary" data-edit-actual="${Utils.escapeHTML(l.id)}">Edit</button>
                  <button type="button" class="btn btn-sm btn-danger" data-delete-actual="${Utils.escapeHTML(l.id)}">Delete</button>
                </td>
              </tr>
            `).join('');
          }

          UI.setText('actual-total-count', rows.length);
          UI.setText('actual-total-days', totalDays);
          UI.setText('actual-total-cl', totalCL);
          UI.setText('actual-total-el', totalEL);
          UI.setText('actual-total-sl', totalSL);
        },

        renderHolidays() {
          const body = document.getElementById('holidays-body');
          if (!body) return;
          const rows = [...App.state.data.holidays].sort((a, b) => a.date.localeCompare(b.date));
          if (!rows.length) {
            body.innerHTML = '<tr class="empty-row"><td colspan="4">No holidays added.</td></tr>';
            return;
          }
          body.innerHTML = rows.map((h) => `
            <tr>
              <td>${Utils.escapeHTML(h.date)}</td>
              <td>${Utils.escapeHTML(h.name)}</td>
              <td>${Utils.escapeHTML(h.type)}</td>
              <td class="actions">
                <button type="button" class="btn btn-sm btn-secondary" data-edit-holiday="${Utils.escapeHTML(h.id)}">Edit</button>
                <button type="button" class="btn btn-sm btn-danger" data-delete-holiday="${Utils.escapeHTML(h.id)}">Delete</button>
              </td>
            </tr>
          `).join('');
        },

        renderReports() {
          const data = App.state.data;
          const year = data.settings.year;
          const report = App.state.activeReport || 'monthly';

          App.drawReportCharts(data, year);
          App.renderReportPanel(data, year, report);
        },

        getMonthlyUsage(data, year) {
          const months = Array.from({ length: 12 }, () => ({ CL: 0, EL: 0, SL: 0 }));
          data.actualLeaves
            .filter((l) => l.date && l.date.startsWith(String(year)))
            .forEach((l) => {
              const m = Number(l.date.slice(5, 7)) - 1;
              if (m < 0 || m > 11) return;
              const days = l.halfDay ? 0.5 : 1;
              if (months[m][l.type] !== undefined) {
                months[m][l.type] = Utils.roundHalf(months[m][l.type] + days);
              }
            });
          return months;
        },

        /** Monthly planned working days vs actual leave days (for charts). */
        getMonthlyPlannedVsActual(data, year) {
          const planned = Array.from({ length: 12 }, () => 0);
          const actual = Array.from({ length: 12 }, () => 0);
          const yearPrefix = String(year);

          (data.plannedLeaves || []).forEach((p) => {
            if (['Cancelled', 'Not Taken'].includes(p.status || '')) return;
            const analysis = Calc.analyzeDateRange(p.startDate, p.endDate, data, p.halfDay);
            if (p.halfDay && analysis.chargeable === 0.5 && p.startDate.startsWith(yearPrefix)) {
              const m = Number(p.startDate.slice(5, 7)) - 1;
              if (m >= 0 && m <= 11) planned[m] = Utils.roundHalf(planned[m] + 0.5);
              return;
            }
            (analysis.workingDates || []).forEach((iso) => {
              if (!iso.startsWith(yearPrefix)) return;
              const m = Number(iso.slice(5, 7)) - 1;
              if (m >= 0 && m <= 11) planned[m] = Utils.roundHalf(planned[m] + 1);
            });
          });

          (data.actualLeaves || []).forEach((l) => {
            if (!l.date || !l.date.startsWith(yearPrefix)) return;
            const m = Number(l.date.slice(5, 7)) - 1;
            if (m < 0 || m > 11) return;
            actual[m] = Utils.roundHalf(actual[m] + (l.halfDay ? 0.5 : 1));
          });

          return { planned, actual };
        },

        getBalanceTrend(data, year) {
          const points = [];
          for (let m = 0; m < 12; m += 1) {
            const asOf = new Date(year, m + 1, 0); // end of month
            if (asOf > new Date() && year === new Date().getFullYear() && m > new Date().getMonth()) {
              // Still include remaining months for accrual projection within year
            }
            const bal = Calc.getBalances(data, asOf);
            points.push({
              label: asOf.toLocaleDateString(undefined, { month: 'short' }),
              CL: bal.CL.available,
              EL: bal.EL.available,
              SL: bal.SL.available,
              total: bal.total.available,
              earnedEL: bal.EL.earned,
              earnedSL: bal.SL.earned
            });
          }
          return points;
        },

        drawReportCharts(data, year) {
          const bal = Calc.getBalances(data);
          const pieCanvas = document.getElementById('chart-pie');
          const plannedActualCanvas = document.getElementById('chart-planned-actual');
          const barCanvas = document.getElementById('chart-bar');

          const clColor = Charts.themeColor('--cl', '#0f766e');
          const elColor = Charts.themeColor('--el', '#1d4e89');
          const slColor = '#eab308';
          const plannedColor = Charts.themeColor('--planned', '#2563eb');
          const actualColor = Charts.themeColor('--actual', '#7c3aed');

          if (pieCanvas) {
            Charts.pie(pieCanvas, [
              { label: 'CL', value: bal.CL.used, color: clColor },
              { label: 'EL', value: bal.EL.used, color: elColor },
              { label: 'SL', value: bal.SL.used, color: slColor }
            ]);
          }

          const labels = ['Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun', 'Jul', 'Aug', 'Sep', 'Oct', 'Nov', 'Dec'];
          const compare = App.getMonthlyPlannedVsActual(data, year);
          if (plannedActualCanvas) {
            Charts.bar(plannedActualCanvas, labels, [
              { label: 'Planned', color: plannedColor, values: compare.planned },
              { label: 'Actual', color: actualColor, values: compare.actual }
            ], { showGroupTotal: false });
          }

          const monthly = App.getMonthlyUsage(data, year);
          if (barCanvas) {
            Charts.bar(barCanvas, labels, [
              { label: 'CL', color: clColor, values: monthly.map((m) => m.CL) },
              { label: 'EL', color: elColor, values: monthly.map((m) => m.EL) },
              { label: 'SL', color: slColor, values: monthly.map((m) => m.SL) }
            ]);
          }
        },

        renderReportPanel(data, year, report) {
          const titles = {
            monthly: 'Monthly Leave Report',
            yearly: 'Yearly Summary',
            usage: 'Leave Usage by Type',
            'planned-vs-actual': 'Planned vs Actual',
            holidays: 'Holiday Summary',
            trend: 'Balance Trend',
            forecast: 'Future Balance Forecast'
          };

          UI.setText('report-panel-title', titles[report] || 'Report');
          const body = document.getElementById('report-panel-body');
          if (!body) return;

          if (report === 'monthly') body.innerHTML = App.htmlMonthlyReport(data, year);
          else if (report === 'yearly') body.innerHTML = App.htmlYearlySummary(data, year);
          else if (report === 'usage') body.innerHTML = App.htmlUsageByType(data, year);
          else if (report === 'planned-vs-actual') body.innerHTML = App.htmlPlannedVsActual(data, year);
          else if (report === 'holidays') body.innerHTML = App.htmlHolidaySummary(data, year);
          else if (report === 'trend') body.innerHTML = App.htmlBalanceTrend(data, year);
          else if (report === 'forecast') body.innerHTML = App.htmlForecastReport(data);
          else body.innerHTML = '<p class="empty-hint">Select a report tab.</p>';
        },

        htmlMonthlyReport(data, year) {
          const monthly = App.getMonthlyUsage(data, year);
          const labels = ['Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun', 'Jul', 'Aug', 'Sep', 'Oct', 'Nov', 'Dec'];
          const rows = monthly.map((m, i) => {
            const total = Utils.roundHalf(m.CL + m.EL + m.SL);
            return `<tr>
              <td>${labels[i]}</td>
              <td>${m.CL}</td><td>${m.EL}</td><td>${m.SL}</td><td><strong>${total}</strong></td>
            </tr>`;
          }).join('');
          return `
            <p class="help-text">Actual leave usage by month for ${year}.</p>
            <table>
              <thead><tr><th>Month</th><th>CL</th><th>EL</th><th>SL</th><th>Total</th></tr></thead>
              <tbody>${rows}</tbody>
            </table>`;
        },

        htmlYearlySummary(data, year) {
          const bal = Calc.getBalances(data);
          const planned = data.plannedLeaves.filter(
            (p) => Calc.isActivePlan(p) && p.startDate.startsWith(String(year))
          );
          const holidays = data.holidays.filter((h) => h.date.startsWith(String(year)));
          return `
            <table>
              <tbody>
                <tr><th>Year</th><td>${year}</td></tr>
                <tr><th>CL available / used / total</th><td>${bal.CL.available} / ${bal.CL.used} / ${bal.CL.total}</td></tr>
                <tr><th>EL carry + this year = earned</th><td>${bal.EL.broughtForward} + ${bal.EL.currentYearEarned} = ${bal.EL.earned}</td></tr>
                <tr><th>EL used (from carry / from year)</th><td>${bal.EL.used} (${bal.EL.usedFromCarry} / ${bal.EL.usedFromCurrent})</td></tr>
                <tr><th>EL available</th><td>${bal.EL.available}</td></tr>
                <tr><th>SL earned / used / available / max</th><td>${bal.SL.earned} / ${bal.SL.used} / ${bal.SL.available} / ${bal.SL.max}</td></tr>
                <tr><th>Total available</th><td><strong>${bal.total.available}</strong></td></tr>
                <tr><th>Utilization</th><td>${bal.total.utilization}%</td></tr>
                <tr><th>Planned leaves (active)</th><td>${planned.length}</td></tr>
                <tr><th>Holidays</th><td>${holidays.length}</td></tr>
                <tr><th>Months accrued</th><td>${bal.monthsAccrued}</td></tr>
              </tbody>
            </table>`;
        },

        htmlUsageByType(data, year) {
          const bal = Calc.getBalances(data);
          const total = bal.total.used || 1;
          const rows = [
            { type: 'CL', used: bal.CL.used, available: bal.CL.available, pool: bal.CL.total },
            { type: 'EL', used: bal.EL.used, available: bal.EL.available, pool: bal.EL.earned },
            { type: 'SL', used: bal.SL.used, available: bal.SL.available, pool: bal.SL.earned }
          ];
          return `
            <table>
              <thead><tr><th>Type</th><th>Used</th><th>Available</th><th>Pool</th><th>% of usage</th></tr></thead>
              <tbody>
                ${rows.map((r) => `<tr>
                  <td>${r.type}</td>
                  <td>${r.used}</td>
                  <td>${r.available}</td>
                  <td>${r.pool}</td>
                  <td>${Math.round((r.used / total) * 100)}%</td>
                </tr>`).join('')}
              </tbody>
            </table>`;
        },

        htmlPlannedVsActual(data, year) {
          const planned = data.plannedLeaves.filter(
            (p) => p.startDate.startsWith(String(year)) || p.endDate.startsWith(String(year))
          );
          let plannedWorking = 0;
          let plannedCancelled = 0;
          planned.forEach((p) => {
            const a = Calc.analyzeDateRange(p.startDate, p.endDate, data, p.halfDay);
            if (p.status === 'Cancelled') plannedCancelled += a.working;
            else plannedWorking += a.working;
          });

          const actual = data.actualLeaves
            .filter((l) => l.date.startsWith(String(year)))
            .reduce((s, l) => s + (l.halfDay ? 0.5 : 1), 0);

          // Overlap: planned dates that also have actual leave
          let matched = 0;
          planned
            .filter((p) => Calc.isActivePlan(p))
            .forEach((p) => {
              Utils.eachDate(p.startDate, p.endDate, (iso) => {
                if (data.actualLeaves.some((l) => l.date === iso)) matched += 1;
              });
            });

          return `
            <table>
              <tbody>
                <tr><th>Planned working days (active)</th><td>${Utils.roundHalf(plannedWorking)}</td></tr>
                <tr><th>Planned working days (cancelled)</th><td>${Utils.roundHalf(plannedCancelled)}</td></tr>
                <tr><th>Actual leave days</th><td>${Utils.roundHalf(actual)}</td></tr>
                <tr><th>Calendar days where planned ∩ actual</th><td>${matched}</td></tr>
                <tr><th>Variance (actual − planned active)</th><td>${Utils.roundHalf(actual - plannedWorking)}</td></tr>
              </tbody>
            </table>
            <p class="card-hint">Positive variance means more leave was taken than planned.</p>`;
        },

        htmlHolidaySummary(data, year) {
          const holidays = data.holidays
            .filter((h) => h.date.startsWith(String(year)))
            .sort((a, b) => a.date.localeCompare(b.date));
          const byType = {};
          holidays.forEach((h) => {
            byType[h.type] = (byType[h.type] || 0) + 1;
          });

          if (!holidays.length) {
            return '<p class="empty-hint">No holidays for this year.</p>';
          }

          return `
            <p class="help-text">${holidays.length} holiday(s) in ${year}.</p>
            <table>
              <thead><tr><th>Type</th><th>Count</th></tr></thead>
              <tbody>
                ${Object.entries(byType).map(([t, c]) => `<tr><td>${Utils.escapeHTML(t)}</td><td>${c}</td></tr>`).join('')}
              </tbody>
            </table>
            <table class="report-stack">
              <thead><tr><th>Date</th><th>Name</th><th>Type</th></tr></thead>
              <tbody>
                ${holidays.map((h) => `<tr>
                  <td>${Utils.escapeHTML(h.date)}</td>
                  <td>${Utils.escapeHTML(h.name)}</td>
                  <td>${Utils.escapeHTML(h.type)}</td>
                </tr>`).join('')}
              </tbody>
            </table>`;
        },

        htmlBalanceTrend(data, year) {
          const trend = App.getBalanceTrend(data, year);
          return `
            <p class="help-text">Available balances at each month-end (${year}). EL/SL include accrual through that month.</p>
            <table>
              <thead><tr><th>Month</th><th>CL</th><th>EL</th><th>SL</th><th>Total</th><th>EL earned</th><th>SL earned</th></tr></thead>
              <tbody>
                ${trend.map((p) => `<tr>
                  <td>${p.label}</td>
                  <td>${p.CL}</td><td>${p.EL}</td><td>${p.SL}</td>
                  <td><strong>${p.total}</strong></td>
                  <td>${p.earnedEL}</td><td>${p.earnedSL}</td>
                </tr>`).join('')}
              </tbody>
            </table>`;
        },

        htmlForecastReport(data) {
          const points = Calc.forecastBalances(data, 8);
          return `
            <p class="help-text">Forward-looking balances including future accrual and active planned leaves.</p>
            <table>
              <thead><tr><th>Month</th><th>CL</th><th>EL</th><th>SL</th><th>Total</th></tr></thead>
              <tbody>
                ${points.map((p) => `<tr>
                  <td>${Utils.escapeHTML(p.label)}</td>
                  <td>${p.CL}</td><td>${p.EL}</td><td>${p.SL}</td>
                  <td><strong>${p.total}</strong></td>
                </tr>`).join('')}
              </tbody>
            </table>`;
        },

        /* ---- Forms with full Calc validation ---- */

        async savePlannedLeave(event) {
          event.preventDefault();
          const id = document.getElementById('plan-id').value;
          const draft = {
            id,
            startDate: document.getElementById('plan-start').value,
            endDate: document.getElementById('plan-end').value,
            type: document.getElementById('plan-type').value,
            status: document.getElementById('plan-status').value,
            halfDay: document.getElementById('plan-half-day').checked,
            reason: document.getElementById('plan-reason').value.trim()
          };

          const query = id ? ('?id=' + encodeURIComponent(id)) : '';
          const result = await api('/api/leave/planned/validate' + query, { method: 'POST', body: JSON.stringify(draft) });
          const warnEl = document.getElementById('plan-warning');

          if (!result.ok) {
            warnEl.hidden = false;
            warnEl.textContent = result.errors.join(' ');
            UI.showToast(result.errors[0], 'error');
            return;
          }

          if (result.warnings.length) {
            const proceed = window.confirm(`${result.warnings.join('\n')}\n\nSave planned leave anyway?`);
            if (!proceed) {
              warnEl.hidden = false;
              warnEl.textContent = result.warnings.join(' ');
              return;
            }
          }

          const previous = id ? App.state.data.plannedLeaves.find((p) => p.id === id) : null;
          const wantTaken = draft.status === 'Taken';
          if (wantTaken) draft.status = previous?.status === 'Taken' ? 'Taken' : 'Approved';

          const saved = id
            ? await api('/api/leave/planned/' + id, { method: 'PUT', body: JSON.stringify(draft) })
            : await api('/api/leave/planned', { method: 'POST', body: JSON.stringify(draft) });

          await App.persist();
          UI.closeModal('modal-plan');

          if (wantTaken && previous?.status !== 'Taken') {
            await App.markPlanTaken(saved.id);
            return;
          }

          UI.showToast('Planned leave saved.', 'success');
          App.renderCurrentView();
        },

        async saveActualLeave(event) {
          event.preventDefault();
          const id = document.getElementById('actual-id').value;
          const draft = {
            id,
            date: document.getElementById('actual-date').value,
            type: document.getElementById('actual-type').value,
            halfDay: document.getElementById('actual-half-day').checked,
            reason: document.getElementById('actual-reason').value.trim()
          };

          const query = id ? ('?id=' + encodeURIComponent(id)) : '';
          const result = await api('/api/leave/actual/validate' + query, { method: 'POST', body: JSON.stringify(draft) });
          const warnEl = document.getElementById('actual-warning');

          if (!result.ok) {
            warnEl.hidden = false;
            warnEl.textContent = result.errors.join(' ');
            UI.showToast(result.errors[0], 'error');
            return;
          }

          if (result.warnings.length) {
            const proceed = window.confirm(`${result.warnings.join('\n')}\n\nApply leave anyway?`);
            if (!proceed) {
              warnEl.hidden = false;
              warnEl.textContent = result.warnings.join(' ');
              return;
            }
          }

          if (id) await api('/api/leave/actual/' + id, { method: 'PUT', body: JSON.stringify(draft) });
          else await api('/api/leave/actual', { method: 'POST', body: JSON.stringify(draft) });

          await App.persist();
          UI.closeModal('modal-actual');
          UI.showToast('Leave recorded and balance updated.', 'success');
          App.renderCurrentView();
        },

        async saveHoliday(event) {
          event.preventDefault();
          const id = document.getElementById('holiday-id').value;
          const name = document.getElementById('holiday-name').value.trim();
          const date = document.getElementById('holiday-date').value;
          const type = document.getElementById('holiday-type').value;

          if (!name || !date) {
            UI.showToast('Holiday name and date are required.', 'error');
            return;
          }

          const record = { name, date, type };
          try {
            if (id) await api('/api/leave/holidays/' + id, { method: 'PUT', body: JSON.stringify(record) });
            else await api('/api/leave/holidays', { method: 'POST', body: JSON.stringify(record) });
          } catch (err) {
            UI.showToast(err.message || 'Could not save holiday', 'error');
            return;
          }

          await App.persist();
          UI.closeModal('modal-holiday');
          UI.showToast('Holiday saved.', 'success');
          App.renderCurrentView();
        },

        async saveSettings(event) {
          if (event && event.preventDefault) event.preventDefault();
          if (App.state.settingsSectionMode === 'view') return;
          // Ensure fields are readable (not disabled) before reading the form
          const body = document.getElementById('modal-settings-body');
          body?.querySelectorAll('input, select, textarea').forEach((el) => {
            el.disabled = false;
            el.removeAttribute('readonly');
          });
          const next = UI.readSettingsForm();
          if (!next.year || next.clAllocation < 0 || next.slMax < 0) {
            UI.showToast('Please check settings values.', 'error');
            return;
          }
          if (!next.openingBalances?.asOf) {
            UI.showToast('Please set opening “As of” date.', 'error');
            return;
          }

          const prevYear = App.state.data.settings.year;
          if (next.year > prevYear && next.carryForward) {
            const rolled = Calc.yearEndELCarry(App.state.data, prevYear);
            const useRoll = window.confirm(
              `Moving from ${prevYear} → ${next.year}.\n\n` +
              `Unused EL from ${prevYear}: ${rolled} day(s).\n` +
              `Set this as EL carry forward for ${next.year}?\n\n` +
              `(Cancel keeps your entered carry-forward: ${next.openingBalances.elCarry})`
            );
            if (useRoll) {
              next.openingBalances.elCarry = rolled;
              next.elBroughtForward = rolled;
              next.openingBalances.elYear = 0;
              next.openingBalances.asOf = `${next.year}-01-01`;
            }
          }

          await api('/api/leave/settings', { method: 'PUT', body: JSON.stringify(next) });
          await App.persist();
          App.state.calendarYear = next.year;
          UI.setTheme(next.theme);
          UI.applyColors(next.colors);
          UI.fillSettingsForm(App.state.data.settings);
          UI.showToast('Settings saved.', 'success');
          App.renderCurrentView();
        },

        openPlanModal(prefill = {}) {
          document.getElementById('form-plan').reset();
          document.getElementById('plan-id').value = prefill.id || '';
          document.getElementById('plan-start').value = prefill.startDate || prefill.date || '';
          document.getElementById('plan-end').value = prefill.endDate || prefill.date || '';
          document.getElementById('plan-type').value = prefill.type || 'CL';
          document.getElementById('plan-status').value = prefill.status || 'Planned';
          document.getElementById('plan-half-day').checked = Boolean(prefill.halfDay);
          document.getElementById('plan-reason').value = prefill.reason || '';
          document.getElementById('modal-plan-title').textContent = prefill.id ? 'Edit Planned Leave' : 'Plan Leave';
          document.getElementById('plan-warning').hidden = true;

          const takeBtn = document.getElementById('modal-plan-taken');
          const notTakeBtn = document.getElementById('modal-plan-not-taken');
          const isEdit = Boolean(prefill.id);
          const status = prefill.status || 'Planned';
          if (takeBtn) {
            takeBtn.hidden = !isEdit || status === 'Taken' || status === 'Cancelled';
          }
          if (notTakeBtn) {
            notTakeBtn.hidden = !isEdit || status === 'Not Taken' || status === 'Cancelled';
            // When already Taken, label stays "Mark Not Taken"; when Planned, also allow Not Taken
            if (status === 'Taken') notTakeBtn.hidden = false;
          }

          App.updatePlanPreview();
          UI.openModal('modal-plan');
        },

        openActualModal(prefill = {}) {
          document.getElementById('form-actual').reset();
          document.getElementById('actual-id').value = prefill.id || '';
          document.getElementById('actual-date').value = prefill.date || Utils.todayISO();
          document.getElementById('actual-type').value = prefill.type || 'CL';
          document.getElementById('actual-half-day').checked = Boolean(prefill.halfDay);
          document.getElementById('actual-reason').value = prefill.reason || '';
          document.getElementById('modal-actual-title').textContent = prefill.id ? 'Edit Leave' : 'Apply Leave';
          document.getElementById('actual-warning').hidden = true;
          App.updateActualPreview();
          UI.openModal('modal-actual');
        },

        openHolidayModal(prefill = {}) {
          document.getElementById('form-holiday').reset();
          document.getElementById('holiday-id').value = prefill.id || '';
          document.getElementById('holiday-name').value = prefill.name || '';
          document.getElementById('holiday-date').value = prefill.date || '';
          document.getElementById('holiday-type').value = prefill.type || 'National Holiday';
          document.getElementById('modal-holiday-title').textContent = prefill.id ? 'Edit Holiday' : 'Add Holiday';
          UI.openModal('modal-holiday');
        },

        updatePlanPreview() {
          const draft = {
            id: document.getElementById('plan-id').value || null,
            startDate: document.getElementById('plan-start').value,
            endDate: document.getElementById('plan-end').value,
            type: document.getElementById('plan-type').value,
            status: document.getElementById('plan-status').value,
            halfDay: document.getElementById('plan-half-day').checked
          };

          const warn = document.getElementById('plan-warning');

          if (!draft.startDate || !draft.endDate || draft.endDate < draft.startDate) {
            UI.setText('plan-preview-days', '0');
            UI.setText('plan-preview-working', '0');
            UI.setText('plan-preview-holidays', '0');
            UI.setText('plan-preview-weekends', '0');
            UI.setText('plan-preview-balance', '—');
            warn.hidden = true;
            return;
          }

          const result = Calc.validatePlannedLeave(App.state.data, draft);
          const { analysis, prediction } = result;

          UI.setText('plan-preview-days', analysis.total);
          UI.setText('plan-preview-working', analysis.working);
          UI.setText('plan-preview-holidays', analysis.holidayOverlap);
          UI.setText('plan-preview-weekends', analysis.weekendOverlap);
          UI.setText('plan-preview-balance', `${draft.type}: ${prediction.after}`);

          const messages = [...result.errors, ...result.warnings];
          if (messages.length) {
            warn.hidden = false;
            warn.textContent = messages.join(' ');
          } else {
            warn.hidden = true;
          }
        },

        updateActualPreview() {
          const draft = {
            id: document.getElementById('actual-id').value || null,
            date: document.getElementById('actual-date').value,
            type: document.getElementById('actual-type').value,
            halfDay: document.getElementById('actual-half-day').checked
          };
          const warn = document.getElementById('actual-warning');
          if (!draft.date) {
            warn.hidden = true;
            return;
          }
          const result = Calc.validateActualLeave(App.state.data, draft);
          const messages = [...result.errors, ...result.warnings];
          if (messages.length) {
            warn.hidden = false;
            warn.textContent = messages.join(' ');
          } else {
            warn.hidden = true;
          }
        },

        /* ---- Data import / export / backup (Step 10) ---- */

        updateBackupStatus() {
          const btn = document.getElementById('btn-load-backup');
          if (btn) btn.hidden = !Storage.isEmpty(App.state.data);
        },

        async applyLoadedData(data, message) {
          await api('/api/leave/backup', { method: 'POST', body: JSON.stringify(data) });
          await App.persist();
          App.state.calendarYear = App.state.data.settings.year;
          UI.setTheme(App.state.data.settings.theme);
          UI.applyColors(App.state.data.settings.colors);
          UI.fillSettingsForm(App.state.data.settings);
          App.updateBackupStatus();
          App.renderCurrentView();
          UI.showToast(message, 'success');
        },

        async importFullFile(file) {
          const json = await Utils.readJSONFile(file);
          const data = Storage.parseIncoming(json);
          const s = Storage.summarize(data);
          const ok = window.confirm(
            `Import LeavePlanner data?\n\n` +
            `Year: ${s.year}\n` +
            `Holidays: ${s.holidays}\n` +
            `Planned leaves: ${s.planned}\n` +
            `Actual leaves: ${s.actual}\n\n` +
            `This replaces your current data.`
          );
          if (!ok) return;
          await App.applyLoadedData(data, 'Data imported successfully.');
        },

        async restoreFromFile(file) {
          const json = await Utils.readJSONFile(file);
          const data = Storage.parseIncoming(json);
          const s = Storage.summarize(data);
          const ok = window.confirm(
            `Restore from file?\n\nYear ${s.year} · ${s.holidays} holidays · ${s.planned} planned · ${s.actual} actual\n\nReplaces current data.`
          );
          if (!ok) return;
          await App.applyLoadedData(data, 'Restored from file.');
        },

        async importHolidaysFile(file) {
          const json = await Utils.readJSONFile(file);
          const incoming = Storage.parseHolidaysIncoming(json);
          if (!incoming.length) {
            UI.showToast('No valid holidays found in file.', 'warning');
            return;
          }

          const proceed = window.confirm(`Import ${incoming.length} holiday(s)?`);
          if (!proceed) return;

          const modeRaw = window.prompt(
            'How should holidays be imported?\n\nType "merge" (skip duplicate dates) or "replace" (overwrite all).',
            'merge'
          );
          if (modeRaw === null) return;
          const mode = modeRaw.trim().toLowerCase();

          if (mode === 'merge' || mode === 'replace') {
            const before = App.state.data.holidays.length;
            await api('/api/leave/holidays/import', {
              method: 'POST',
              body: JSON.stringify({ mode, holidays: incoming })
            });
            await App.persist();
            App.renderCurrentView();
            if (mode === 'merge') {
              const added = Math.max(0, App.state.data.holidays.length - before);
              UI.showToast(`Merged holidays — added ${added}, skipped duplicates.`, 'success');
            } else {
              UI.showToast(`Replaced holidays — ${incoming.length} loaded.`, 'success');
            }
          } else {
            UI.showToast('Import cancelled — type "merge" or "replace".', 'warning');
          }
        },

        async resetAllData() {
          const ok = window.confirm(
            'Reset all leave data to the built-in sample defaults?\n\n' +
            'This cannot be undone.'
          );
          if (!ok) return;
          App.state.data = await Storage.reset();
          App.state.calendarYear = App.state.data.settings.year;
          UI.setTheme(App.state.data.settings.theme);
          UI.applyColors(App.state.data.settings.colors);
          UI.fillSettingsForm(App.state.data.settings);
          App.updateBackupStatus();
          App.renderCurrentView();
          UI.showToast('Data reset to defaults.', 'warning');
        },

        bindEvents() {
          // Navigation
          document.querySelectorAll('.nav-link').forEach((btn) => {
            btn.addEventListener('click', () => UI.switchView(btn.dataset.view));
          });

          document.getElementById('btn-nav-toggle')?.addEventListener('click', () => {
            const nav = document.getElementById('main-nav');
            const toggle = document.getElementById('btn-nav-toggle');
            const open = nav.classList.toggle('open');
            toggle.setAttribute('aria-expanded', String(open));
          });

          // Theme quick toggle
          document.getElementById('btn-theme-toggle')?.addEventListener('click', async () => {
            const current = leaveRoot().getAttribute('data-theme') === 'dark' ? 'dark' : 'light';
            const next = current === 'dark' ? 'light' : 'dark';
            if (!dataLoaded) {
              UI.setTheme(next);
              return;
            }
            const settings = { ...App.state.data.settings, theme: next };
            await api('/api/leave/settings', { method: 'PUT', body: JSON.stringify(settings) });
            await App.persist();
            UI.setTheme(next);
            const themeSelect = document.getElementById('setting-theme');
            if (themeSelect) themeSelect.value = next;
          });

          // Quick add / create buttons
          document.getElementById('btn-quick-add')?.addEventListener('click', () => App.openActualModal());
          document.getElementById('btn-new-planned')?.addEventListener('click', () => App.openPlanModal());
          document.getElementById('btn-new-actual')?.addEventListener('click', () => App.openActualModal());
          document.getElementById('btn-new-holiday')?.addEventListener('click', () => App.openHolidayModal());

          // Calendar year controls
          document.getElementById('btn-cal-prev-year')?.addEventListener('click', () => {
            App.state.calendarYear -= 1;
            App.renderCalendar();
          });
          document.getElementById('btn-cal-next-year')?.addEventListener('click', () => {
            App.state.calendarYear += 1;
            App.renderCalendar();
          });
          document.getElementById('btn-cal-today')?.addEventListener('click', () => {
            App.state.calendarYear = new Date().getFullYear();
            App.state.calendarMonthMode = 'fromCurrent';
            App.renderCalendar();
          });
          document.getElementById('cal-month-mode')?.addEventListener('click', (e) => {
            const btn = e.target.closest('[data-cal-mode]');
            if (!btn) return;
            App.state.calendarMonthMode = btn.getAttribute('data-cal-mode') || 'fromCurrent';
            App.renderCalendar();
          });

          // Day popup actions
          document.getElementById('modal-btn-holiday')?.addEventListener('click', () => {
            App.saveDayNotes();
            const iso = App.state.selectedDate;
            UI.closeModal('modal-day');
            App.openHolidayModal({ date: iso });
          });

          document.getElementById('modal-btn-plan')?.addEventListener('click', () => {
            App.saveDayNotes();
            const iso = App.state.selectedDate;
            UI.closeModal('modal-day');
            App.openPlanModal({ startDate: iso, endDate: iso });
          });

          document.getElementById('modal-btn-apply')?.addEventListener('click', () => {
            App.saveDayNotes();
            const iso = App.state.selectedDate;
            UI.closeModal('modal-day');
            App.openActualModal({ date: iso });
          });

          document.getElementById('modal-btn-remove')?.addEventListener('click', () => {
            App.removeDayEntries();
          });

          document.getElementById('modal-day-notes')?.addEventListener('change', () => {
            App.saveDayNotes();
          });

          // Save notes when closing day modal via backdrop/close
          document.querySelectorAll('[data-close="modal-day"]').forEach((el) => {
            el.addEventListener('click', () => App.saveDayNotes());
          });

          // Modal close
          document.querySelectorAll('[data-close]').forEach((el) => {
            el.addEventListener('click', () => UI.closeModal(el.getAttribute('data-close')));
          });

          document.addEventListener('keydown', (e) => {
            if (e.key === 'Escape') {
              const dayModal = document.getElementById('modal-day');
              if (dayModal && !dayModal.hidden) App.saveDayNotes();
              UI.closeAllModals();
            }
          });

          // Forms
          document.getElementById('form-plan')?.addEventListener('submit', (e) => App.savePlannedLeave(e));
          document.getElementById('form-actual')?.addEventListener('submit', (e) => App.saveActualLeave(e));
          document.getElementById('form-holiday')?.addEventListener('submit', (e) => App.saveHoliday(e));
          document.getElementById('settings-form')?.addEventListener('submit', (e) => {
            e.preventDefault();
            App.saveSettings();
          });

          document.getElementById('settings-rows')?.addEventListener('click', (e) => {
            const viewBtn = e.target.closest('[data-settings-view]');
            const editBtn = e.target.closest('[data-settings-edit]');
            if (viewBtn) {
              UI.openSettingsSectionModal(viewBtn.getAttribute('data-settings-view'), 'view');
              return;
            }
            if (editBtn) {
              UI.openSettingsSectionModal(editBtn.getAttribute('data-settings-edit'), 'edit');
            }
          });

          document.getElementById('btn-settings-section-save')?.addEventListener('click', () => {
            if (App.state.settingsSectionMode !== 'edit') return;
            App.saveSettings();
            UI.closeModal('modal-settings');
          });

          document.getElementById('btn-goto-settings-balances')?.addEventListener('click', () => {
            UI.switchView('settings');
            setTimeout(() => UI.openSettingsSectionModal('clel', 'edit'), 0);
          });

          ['plan-start', 'plan-end', 'plan-half-day', 'plan-type', 'plan-status'].forEach((id) => {
            document.getElementById(id)?.addEventListener('input', () => App.updatePlanPreview());
            document.getElementById(id)?.addEventListener('change', () => App.updatePlanPreview());
          });

          ['actual-date', 'actual-type', 'actual-half-day'].forEach((id) => {
            document.getElementById(id)?.addEventListener('input', () => App.updateActualPreview());
            document.getElementById(id)?.addEventListener('change', () => App.updateActualPreview());
          });

          // Report tabs (content in Step 9)
          document.querySelectorAll('.reports-tabs .tab').forEach((tab) => {
            tab.addEventListener('click', () => {
              document.querySelectorAll('.reports-tabs .tab').forEach((t) => {
                t.classList.toggle('active', t === tab);
                t.setAttribute('aria-selected', String(t === tab));
              });
              App.state.activeReport = tab.dataset.report;
              App.renderReports();
            });
          });

          // Table edit / delete / Taken toggle (in Reason column)
          document.getElementById('planned-leaves-body')?.addEventListener('click', async (e) => {
            const editId = e.target.closest('[data-edit-plan]')?.dataset.editPlan;
            const deleteId = e.target.closest('[data-delete-plan]')?.dataset.deletePlan;
            const takeId = e.target.closest('[data-take-plan]')?.dataset.takePlan;
            const untakeId = e.target.closest('[data-untake-plan]')?.dataset.untakePlan;

            if (takeId) {
              App.markPlanTaken(takeId);
              return;
            }
            if (untakeId) {
              App.markPlanNotTaken(untakeId);
              return;
            }
            if (editId) {
              const row = App.state.data.plannedLeaves.find((p) => p.id === editId);
              if (row) App.openPlanModal(row);
              return;
            }
            if (deleteId) {
              const row = App.state.data.plannedLeaves.find((p) => p.id === deleteId);
              if (!row) return;
              const linked = App.state.data.actualLeaves.filter((l) => l.fromPlanId === deleteId).length;
              const ok = window.confirm(
                `Delete planned leave ${row.startDate} → ${row.endDate}?` +
                (linked ? `\nAlso removes ${linked} linked Taken leave day(s).` : '')
              );
              if (!ok) return;
              await api('/api/leave/planned/' + deleteId, { method: 'DELETE' });
              await App.persist();
              App.renderCurrentView();
              UI.showToast('Planned leave deleted.', 'success');
            }
          });

          document.getElementById('modal-plan-taken')?.addEventListener('click', () => {
            const id = document.getElementById('plan-id').value;
            if (!id) return;
            UI.closeModal('modal-plan');
            App.markPlanTaken(id);
          });

          document.getElementById('modal-plan-not-taken')?.addEventListener('click', () => {
            const id = document.getElementById('plan-id').value;
            if (!id) return;
            UI.closeModal('modal-plan');
            App.markPlanNotTaken(id);
          });

          document.getElementById('plan-search')?.addEventListener('input', () => App.renderPlanning());
          document.getElementById('plan-filter-status')?.addEventListener('click', (e) => {
            const btn = e.target.closest('[data-plan-status]');
            if (!btn) return;
            App.state.planStatusFilter = btn.getAttribute('data-plan-status') || 'all';
            App.renderPlanning();
          });
          document.getElementById('plan-filter-type')?.addEventListener('click', (e) => {
            const btn = e.target.closest('[data-plan-type]');
            if (!btn) return;
            App.state.planTypeFilter = btn.getAttribute('data-plan-type') || 'all';
            App.renderPlanning();
          });

          document.getElementById('actual-search')?.addEventListener('input', () => App.renderActual());
          document.getElementById('actual-filter-type')?.addEventListener('click', (e) => {
            const btn = e.target.closest('[data-actual-type]');
            if (!btn) return;
            App.state.actualTypeFilter = btn.getAttribute('data-actual-type') || 'all';
            App.renderActual();
          });

          document.getElementById('actual-leaves-body')?.addEventListener('click', async (e) => {
            const editId = e.target.closest('[data-edit-actual]')?.dataset.editActual;
            const deleteId = e.target.closest('[data-delete-actual]')?.dataset.deleteActual;
            if (editId) {
              const row = App.state.data.actualLeaves.find((l) => l.id === editId);
              if (row) App.openActualModal(row);
              return;
            }
            if (deleteId) {
              const row = App.state.data.actualLeaves.find((l) => l.id === deleteId);
              if (!row) return;
              const ok = window.confirm(`Delete ${row.type} leave on ${row.date}? Balance will be restored.`);
              if (!ok) return;
              await api('/api/leave/actual/' + deleteId, { method: 'DELETE' });
              await App.persist();
              App.renderCurrentView();
              UI.showToast('Leave deleted. Balance updated.', 'success');
            }
          });

          document.getElementById('holidays-body')?.addEventListener('click', async (e) => {
            const editId = e.target.closest('[data-edit-holiday]')?.dataset.editHoliday;
            const deleteId = e.target.closest('[data-delete-holiday]')?.dataset.deleteHoliday;
            if (editId) {
              const row = App.state.data.holidays.find((h) => h.id === editId);
              if (row) App.openHolidayModal(row);
              return;
            }
            if (deleteId) {
              const row = App.state.data.holidays.find((h) => h.id === deleteId);
              if (!row) return;
              const ok = window.confirm(`Delete holiday "${row.name}" on ${row.date}?`);
              if (!ok) return;
              await api('/api/leave/holidays/' + deleteId, { method: 'DELETE' });
              await App.persist();
              App.renderCurrentView();
              UI.showToast('Holiday deleted.', 'success');
            }
          });

          document.getElementById('btn-back-hub')?.addEventListener('click', () => {
            location.href = '/';
          });
          document.getElementById('btn-load-backup')?.addEventListener('click', () => {
            document.getElementById('import-file-input').click();
          });
          document.getElementById('btn-reset-data')?.addEventListener('click', () => App.resetAllData());

          document.getElementById('import-file-input')?.addEventListener('change', async (e) => {
            const file = e.target.files?.[0];
            e.target.value = '';
            if (!file) return;
            try {
              await App.importFullFile(file);
            } catch (err) {
              UI.showToast(err.message || 'Import failed.', 'error');
            }
          });

          document.getElementById('btn-import-holidays')?.addEventListener('click', () => {
            document.getElementById('import-holidays-input').click();
          });

          document.getElementById('import-holidays-input')?.addEventListener('change', async (e) => {
            const file = e.target.files?.[0];
            e.target.value = '';
            if (!file) return;
            try {
              await App.importHolidaysFile(file);
            } catch (err) {
              UI.showToast(err.message || 'Holiday import failed.', 'error');
            }
          });

          // Live theme/color preview from settings
          document.getElementById('setting-theme')?.addEventListener('change', (e) => {
            UI.setTheme(e.target.value);
          });

          ['setting-color-holiday', 'setting-color-planned', 'setting-color-actual'].forEach((id) => {
            document.getElementById(id)?.addEventListener('input', () => {
              UI.applyColors({
                holiday: document.getElementById('setting-color-holiday').value,
                planned: document.getElementById('setting-color-planned').value,
                actual: document.getElementById('setting-color-actual').value
              });
            });
          });
        }
      };

      // Expose for debugging in console (optional)
      window.LeavePlanner = { App, Storage, Calc, Utils, UI, Charts };

      App.init();
    })();

  return () => {
    root.dataset.ready = "";
  };
}
