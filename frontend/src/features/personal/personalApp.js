/* Personal tracker UI logic, moved from the old HTML page. */
export function startPersonalApp(root) {
  if (!root || root.dataset.ready === "1") {
    return () => {};
  }
  root.dataset.ready = "1";
  (() => {

    const STORAGE_KEY = 'my-persona-tracker-v1';
    const EXPENSE_CATS = ['Food', 'Travel', 'Groceries', 'Bills', 'Tax', 'Health', 'Education', 'Shopping', 'Fuel', 'Entertainment', 'Other'];
    const EXPENSE_SUBCATS = {
      Food: ['Breakfast', 'Lunch', 'Dinner', 'Snacks', 'Coffee', 'Delivery', 'Restaurant'],
      Travel: ['Cab', 'Auto', 'Bus', 'Metro', 'Train', 'Flight', 'Parking', 'Toll'],
      Groceries: ['Vegetables', 'Fruits', 'Dairy', 'Household', 'Meat', 'Bakery'],
      Bills: ['Internet', 'Mobile', 'Electricity', 'Water', 'Gas', 'Rent', 'Maintenance'],
      Tax: ['Income tax', 'GST', 'Property tax', 'TDS', 'Other tax'],
      Health: ['Medicine', 'Doctor', 'Lab test', 'Insurance', 'Gym'],
      Education: ['Books', 'Course', 'Tuition', 'Supplies'],
      Shopping: ['Clothes', 'Electronics', 'Gifts', 'Online'],
      Fuel: ['Petrol', 'Diesel', 'CNG', 'EV charge'],
      Entertainment: ['Movies', 'Streaming', 'Games', 'Events'],
      Other: ['Misc', 'Transfer', 'ATM']
    };
    const TAX_TYPES = ['Income tax', 'Advance tax', 'GST', 'TDS', 'Property tax', 'Water tax', 'Professional tax', 'Other'];
    const TAX_HALVES = [
      { id: 'H1', label: '1st half · Apr – Sep' },
      { id: 'H2', label: '2nd half · Oct – Mar' }
    ];
    const TODO_KINDS = [
      { id: 'todo', label: 'Todo' },
      { id: 'buy', label: 'Buy list' }
    ];
    const SUB_CATS = ['Entertainment', 'Education'];
    const SUB_CYCLES = [
      { id: 'monthly', label: 'Monthly' },
      { id: 'bimonthly', label: 'Every 2 months' },
      { id: 'quarterly', label: 'Quarterly' },
      { id: 'yearly', label: 'Yearly' },
      { id: 'onetime', label: 'One-time' }
    ];
    const UTILITY_TYPES = ['Internet', 'Mobile', 'Electricity (EB)', 'Water', 'Gas', 'Other'];
    const DOC_TYPES = ['Bike Insurance', 'Car Insurance', 'Driving Licence', 'RC', 'PUC', 'Other'];
    const UTILITY_CYCLES = [
      { id: 'prepaid', label: 'Prepaid (custom days)' },
      { id: 'monthly', label: 'Monthly (calendar)' },
      { id: 'bimonthly', label: 'Every 2 months' },
      { id: 'quarterly', label: 'Quarterly' },
      { id: 'yearly', label: 'Yearly' }
    ];
    const PAYMENT_MODES = ['Cash', 'Card 1', 'Card 2', 'Amazon Pay'];
    const RENT_TIMINGS = [
      { id: 'upfront', label: 'Upfront', hint: 'Paid before the month (e.g. before 5th for that month)' },
      { id: 'after', label: 'After month', hint: 'Paid after the month ends (e.g. October for September)' }
    ];

    const defaultData = () => ({
      dues: [],
      taxes: [],
      utilities: [],
      subscriptions: [],
      expenses: [],
      purchases: [],
      rentals: [],
      rentPayments: [],
      subRenewalLog: [],
      creditCards: [],
      ccPayments: [],
      ccStmtReviews: [],
      documents: [],
      budgets: [],
      reminders: [],
      todos: [],
      settings: {
        darkMode: false,
        autoExport: true,
        lastAutoExport: null,
        currency: 'INR'
      }
    });

    let data = defaultData();
    let editingId = null;
    let modalType = null;
    let saveChain = Promise.resolve();
    let savedSnapshot = null;

    function mergeSaved(parsed) {
        const merged = { ...defaultData(), ...parsed, settings: { ...defaultData().settings, ...(parsed.settings || {}) } };
        ['dues', 'taxes', 'utilities', 'subscriptions', 'expenses', 'purchases', 'rentals', 'rentPayments', 'subRenewalLog', 'creditCards', 'ccPayments', 'ccStmtReviews', 'documents', 'budgets', 'reminders', 'todos'].forEach(k => {
          if (!Array.isArray(merged[k])) merged[k] = [];
        });
        (merged.creditCards || []).forEach(c => {
          if (c.gracePeriodDays == null || c.gracePeriodDays === '') c.gracePeriodDays = 18;
        });
        migrateSubRenewalLog(merged);
        ensureExpenseConfigLists(merged);
        ensureTaxFamilies(merged);
        return merged;
    }

    let personalLoaded = false;
    function showLoadError(message) {
      personalLoaded = false;
      const box = document.getElementById('loadError');
      if (!box) return;
      box.hidden = false;
      box.textContent = (message || 'Could not load personal data') + ' Saving is turned off until a successful reload.';
    }

    async function load() {
      try {
        const res = await fetch('/api/personal', { credentials: 'include' });
        if (res.status === 401) {
          location.href = '/login';
          return defaultData();
        }
        if (!res.ok) throw new Error('Could not load personal data');
        const parsed = await res.json();
        personalLoaded = true;
        if (!parsed || Object.keys(parsed).length === 0) {
          const empty = defaultData();
          savedSnapshot = JSON.parse(JSON.stringify(empty));
          return empty;
        }
        const merged = mergeSaved(parsed);
        savedSnapshot = JSON.parse(JSON.stringify(merged));
        return merged;
      } catch (err) {
        showLoadError(err.message || 'Could not load personal data');
        return defaultData();
      }
    }

    const TAB_API = {
      dashboard: '/api/personal/dashboard',
      todos: '/api/personal/todos',
      tax: '/api/personal/taxes',
      utilities: '/api/personal/utilities',
      subs: '/api/personal/subscriptions',
      expenses: '/api/personal/expenses',
      budget: '/api/personal/budget',
      graphs: '/api/personal/graphs',
      purchases: '/api/personal/purchases',
      documents: '/api/personal/documents',
      rentals: '/api/personal/rentals',
      cards: '/api/personal/cards',
      reminders: '/api/personal/reminders',
      dues: '/api/personal/dues',
      settings: '/api/personal/settings'
    };

    const TAB_KEY = {
      todos: 'todos',
      tax: 'taxes',
      utilities: 'utilities',
      subs: 'subscriptions',
      expenses: 'expenses',
      purchases: 'purchases',
      documents: 'documents',
      rentals: 'rentals',
      cards: 'creditCards',
      reminders: 'reminders',
      dues: 'dues'
    };

    async function loadTab(view) {
      const path = TAB_API[view];
      if (!path) return;
      try {
        const extra = (view === 'budget' || view === 'graphs')
          ? `?month=${encodeURIComponent((view === 'budget' ? document.getElementById('budgetMonth')?.value : document.getElementById('graphMonth')?.value) || currentMonth())}`
          : '';
        const res = await fetch(path + extra, { credentials: 'include' });
        if (res.status === 401) {
          location.href = '/login';
          return;
        }
        if (!res.ok) return;
        const payload = await res.json();
        if (view === 'dashboard') {
          data.dashboard = payload;
        } else if (view === 'settings') {
          data.settings = { ...data.settings, ...payload };
        } else if (view === 'budget') {
          data.budgetView = payload;
        } else if (view === 'graphs') {
          data.graphView = payload;
        } else if (TAB_KEY[view] && Array.isArray(payload)) {
          data[TAB_KEY[view]] = payload;
        }
      } catch {
        /* keep the last loaded records */
      }
    }

    function ensureExpenseConfigLists(d) {
      if (!Array.isArray(d.settings.categories)) {
        d.settings.categories = [...new Set([...EXPENSE_CATS, ...(d.expenses || []).map(e => e.category).filter(Boolean)])];
      }
      if (!d.settings.subcategories || typeof d.settings.subcategories !== 'object') {
        const subs = {};
        Object.keys(EXPENSE_SUBCATS).forEach(c => { subs[c] = [...EXPENSE_SUBCATS[c]]; });
        (d.expenses || []).forEach(e => {
          const c = e.category || 'Other';
          if (!subs[c]) subs[c] = [];
          if (e.subcategory && !subs[c].includes(e.subcategory)) subs[c].push(e.subcategory);
        });
        d.settings.subcategories = subs;
      }
      if (!Array.isArray(d.settings.paymentModes)) {
        d.settings.paymentModes = [...new Set([...PAYMENT_MODES, ...(d.expenses || []).map(e => e.paymentMode).filter(Boolean)])];
      }
    }

    function categoryList() {
      return data.settings.categories || EXPENSE_CATS;
    }

    function subcategoryList(cat) {
      return (data.settings.subcategories || {})[cat] || [];
    }

    function paymentModeList() {
      return data.settings.paymentModes || PAYMENT_MODES;
    }

    function addCategory(name) {
      const v = (name || '').trim();
      if (!v) return;
      if (!Array.isArray(data.settings.categories)) data.settings.categories = [];
      if (data.settings.categories.some(c => c.toLowerCase() === v.toLowerCase())) {
        toast('That category already exists');
        return;
      }
      data.settings.categories.push(v);
      if (!data.settings.subcategories[v]) data.settings.subcategories[v] = [];
      save();
      toast('Category added');
    }

    function deleteCategory(name) {
      const inUse = (data.expenses || []).some(e => e.category === name);
      if (inUse && !confirm(`"${name}" is used by existing expenses. They'll keep showing this category, but it won't be offered for new ones. Continue?`)) return;
      data.settings.categories = (data.settings.categories || []).filter(c => c !== name);
      save();
      toast('Category removed');
    }

    function addSubcategory(cat, name) {
      const v = (name || '').trim();
      if (!v || !cat) return;
      if (!data.settings.subcategories[cat]) data.settings.subcategories[cat] = [];
      if (data.settings.subcategories[cat].some(s => s.toLowerCase() === v.toLowerCase())) {
        toast('That subcategory already exists');
        return;
      }
      data.settings.subcategories[cat].push(v);
      save();
      toast('Subcategory added');
    }

    function deleteSubcategory(cat, name) {
      if (!data.settings.subcategories[cat]) return;
      const inUse = (data.expenses || []).some(e => e.category === cat && e.subcategory === name);
      if (inUse && !confirm(`"${name}" is used by existing expenses. They'll keep showing it, but it won't be offered for new ones. Continue?`)) return;
      data.settings.subcategories[cat] = data.settings.subcategories[cat].filter(s => s !== name);
      save();
      toast('Subcategory removed');
    }

    function addPaymentMode(name) {
      const v = (name || '').trim();
      if (!v) return;
      if (!Array.isArray(data.settings.paymentModes)) data.settings.paymentModes = [];
      if (data.settings.paymentModes.some(m => m.toLowerCase() === v.toLowerCase())) {
        toast('That payment mode already exists');
        return;
      }
      data.settings.paymentModes.push(v);
      save();
      toast('Payment mode added');
    }

    function deletePaymentMode(name) {
      const inUse = (data.expenses || []).some(e => e.paymentMode === name);
      if (inUse && !confirm(`"${name}" is used by existing expenses. They'll keep showing it, but it won't be offered for new ones. Continue?`)) return;
      data.settings.paymentModes = (data.settings.paymentModes || []).filter(m => m !== name);
      save();
      toast('Payment mode removed');
    }

    function linkOrphanTaxFamilies() {
      // Idempotent safety net: any tax entry missing a familyId gets matched to
      // an existing one sharing the same (type + account), or starts its own.
      // Safe to run on every save since it never touches an entry that already
      // has a familyId.
      (data.taxes || []).forEach(t => {
        if (t.familyId) return;
        const key = taxFamilyKey(t);
        const match = (data.taxes || []).find(x => x !== t && x.familyId && taxFamilyKey(x) === key);
        t.familyId = match ? match.familyId : t.id;
      });
    }

    const RECORD_PATHS = {
      dues: '/api/personal/dues',
      taxes: '/api/personal/taxes',
      utilities: '/api/personal/utilities',
      subscriptions: '/api/personal/subscriptions',
      expenses: '/api/personal/expenses',
      purchases: '/api/personal/purchases',
      documents: '/api/personal/documents',
      rentals: '/api/personal/rentals',
      rentPayments: '/api/personal/rent-payments',
      subRenewalLog: '/api/personal/subscription-renewals',
      creditCards: '/api/personal/cards',
      ccPayments: '/api/personal/card-payments',
      budgets: '/api/personal/budgets',
      reminders: '/api/personal/reminders',
      todos: '/api/personal/todos'
    };

    async function personalRequest(path, options) {
      const res = await fetch(path, {
        credentials: 'include',
        headers: { 'Content-Type': 'application/json', ...((options && options.headers) || {}) },
        ...(options || {})
      });
      if (res.status === 401) {
        location.href = '/login';
        throw new Error('Please sign in');
      }
      if (res.status === 204) return null;
      const text = await res.text();
      const payload = text ? JSON.parse(text) : null;
      if (!res.ok) throw new Error((payload && payload.message) || 'Could not save');
      return payload;
    }

    function snapshotSaved() {
      savedSnapshot = JSON.parse(JSON.stringify(data));
    }

    async function syncRecords(path, prev, next) {
      const before = new Map((prev || []).map(row => [row.id, row]));
      const after = new Map((next || []).map(row => [row.id, row]));
      for (const id of before.keys()) {
        if (!after.has(id)) await personalRequest(path + '/' + encodeURIComponent(id), { method: 'DELETE' });
      }
      for (const [id, row] of after.entries()) {
        if (!before.has(id)) await personalRequest(path, { method: 'POST', body: JSON.stringify(row) });
        else if (JSON.stringify(before.get(id)) !== JSON.stringify(row)) {
          await personalRequest(path + '/' + encodeURIComponent(id), { method: 'PUT', body: JSON.stringify(row) });
        }
      }
    }

    function reviewKey(row) {
      return [row.cardId, row.periodKey].join('|');
    }

    async function syncReviews(prev, next) {
      const before = new Map((prev || []).map(row => [reviewKey(row), row]));
      const after = new Map((next || []).map(row => [reviewKey(row), row]));
      for (const [key, row] of before.entries()) {
        if (!after.has(key)) {
          await personalRequest('/api/personal/card-reviews/' + encodeURIComponent(row.cardId) + '/' + encodeURIComponent(row.periodKey), { method: 'DELETE' });
        }
      }
      for (const [key, row] of after.entries()) {
        if (!before.has(key) || JSON.stringify(before.get(key)) !== JSON.stringify(row)) {
          await personalRequest('/api/personal/card-reviews', { method: 'POST', body: JSON.stringify(row) });
        }
      }
    }

    function save() {
      if (!personalLoaded) {
        toast('Personal data did not load. Saving is turned off.');
        return;
      }
      ensureUtilityFamilies();
      ensureSubFamilies();
      linkOrphanTaxFamilies();
      saveChain = saveChain.then(async () => {
        const prev = savedSnapshot || defaultData();
        for (const [key, path] of Object.entries(RECORD_PATHS)) {
          await syncRecords(path, prev[key], data[key]);
        }
        await syncReviews(prev.ccStmtReviews, data.ccStmtReviews);
        if (JSON.stringify(prev.settings) !== JSON.stringify(data.settings)) {
          await personalRequest('/api/personal/settings', { method: 'PUT', body: JSON.stringify(data.settings) });
        }
        data = mergeSaved(await personalRequest('/api/personal'));
        snapshotSaved();
        await loadTab('dashboard');
        render();
      }).catch(() => toast('Could not save'));
      render();
    }

    function uid() {
      return Date.now().toString(36) + Math.random().toString(36).slice(2, 7);
    }

    function indianFyStartYear(d = new Date()) {
      const y = d.getFullYear();
      return d.getMonth() >= 3 ? y : y - 1;
    }

    function currentTaxHalf(d = new Date()) {
      const m = d.getMonth();
      return (m >= 3 && m <= 8) ? 'H1' : 'H2';
    }

    function fyLabel(startYear) {
      const y = Number(startYear);
      if (!y) return '';
      return `FY ${y}–${String(y + 1).slice(-2)}`;
    }

    function fyOptions(includeYear) {
      const cur = indianFyStartYear();
      const years = [cur - 1, cur, cur + 1];
      const extra = Number(includeYear);
      if (extra > 1900 && extra < 2200 && !years.includes(extra)) years.push(extra);
      years.sort((a, b) => a - b);
      return years.map(y => ({ id: String(y), label: `${fyLabel(y)}  (Apr ${y} – Mar ${y + 1})` }));
    }

    function taxHalfLabel(half) {
      return TAX_HALVES.find(h => h.id === half)?.label || half || '';
    }

    function isHalfYearTax(type) {
      return type === 'Property tax' || type === 'Water tax';
    }

    function taxPeriodLabel(fyStart, half, type) {
      if (!fyStart) return '';
      if (isHalfYearTax(type) && half) return `${fyLabel(fyStart)} · ${taxHalfLabel(half)}`;
      return fyLabel(fyStart);
    }

    function taxHalfEnd(fyStart, half) {
      const y = Number(fyStart);
      if (!y) return '';
      if (half === 'H2') return `${y + 1}-03-31`;
      return `${y}-09-30`;
    }

    function todayKey() {
      const d = new Date();
      const y = d.getFullYear();
      const m = String(d.getMonth() + 1).padStart(2, '0');
      const day = String(d.getDate()).padStart(2, '0');
      return `${y}-${m}-${day}`;
    }

    function toast(msg) {
      const el = document.getElementById('toast');
      el.textContent = msg;
      el.classList.add('show');
      setTimeout(() => el.classList.remove('show'), 2200);
    }

    function esc(s) {
      return String(s ?? '').replace(/[&<>"']/g, c => ({
        '&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'
      }[c]));
    }

    function formatDate(d) {
      if (!d) return '—';
      const dt = new Date(d + (String(d).length === 10 ? 'T00:00:00' : ''));
      if (Number.isNaN(dt.getTime())) return '—';
      return dt.toLocaleDateString('en-IN', { day: '2-digit', month: 'short', year: 'numeric' });
    }

    function money(n) {
      const v = Number(n) || 0;
      return new Intl.NumberFormat('en-IN', {
        style: 'currency',
        currency: data.settings.currency || 'INR',
        maximumFractionDigits: 0
      }).format(v);
    }

    function daysUntil(dateStr) {
      if (!dateStr) return null;
      const a = new Date(todayKey() + 'T00:00:00');
      const b = new Date(dateStr + 'T00:00:00');
      return Math.round((b - a) / 86400000);
    }

    function dueLabel(dateStr) {
      const d = daysUntil(dateStr);
      if (d === null) return { text: 'No date', cls: 'muted' };
      if (d < 0) return { text: `${Math.abs(d)}d overdue`, cls: 'overdue' };
      if (d === 0) return { text: 'Due today', cls: 'overdue' };
      if (d <= 7) return { text: `In ${d}d`, cls: 'soon' };
      return { text: formatDate(dateStr), cls: '' };
    }

    function addMonths(dateStr, months) {
      const d = new Date(dateStr + 'T00:00:00');
      d.setMonth(d.getMonth() + months);
      return ymd(d);
    }

    function ymd(d) {
      const y = d.getFullYear();
      const m = String(d.getMonth() + 1).padStart(2, '0');
      const day = String(d.getDate()).padStart(2, '0');
      return `${y}-${m}-${day}`;
    }

    function addDays(dateStr, days) {
      const d = new Date(dateStr + 'T00:00:00');
      d.setDate(d.getDate() + days);
      return ymd(d);
    }

    function addYears(dateStr, years) {
      if (!dateStr) return '';
      const n = Number(years) || 0;
      if (n <= 0) return '';
      return addMonths(dateStr, Math.round(n * 12));
    }

    function deriveWarrantyYears(dateStr, untilStr) {
      if (!dateStr || !untilStr) return '';
      const a = new Date(dateStr + 'T00:00:00');
      const b = new Date(untilStr + 'T00:00:00');
      if (Number.isNaN(a.getTime()) || Number.isNaN(b.getTime())) return '';
      const months = (b.getFullYear() - a.getFullYear()) * 12 + (b.getMonth() - a.getMonth());
      if (months <= 0) return '';
      const years = Math.round((months / 12) * 2) / 2;
      return years > 0 ? years : '';
    }

    function nextFromCycle(fromDate, cycle, days) {
      if (!fromDate) return '';
      if (isOneTimeSub(cycle)) return '';
      if (isPrepaidCycle(cycle)) {
        const n = Number(days) || 0;
        if (!n) return '';
        // A prepaid pack's start day counts as day 1 of its validity, so a
        // 30-day pack starting today is valid through today + 29 days, not 30.
        return addDays(fromDate, n - 1);
      }
      return addMonths(fromDate, cycleMonths(cycle));
    }

    function isOneTimeSub(cycle) {
      return cycle === 'onetime' || cycle === 'one-time' || cycle === 'once';
    }

    function isPrepaidCycle(cycle) {
      return cycle === 'prepaid' || cycle === 'prepaid30';
    }

    function utilStart(u) {
      return u?.startDate || u?.lastPaid || '';
    }

    function utilFamilySiblings(u) {
      const fid = utilFamilyId(u);
      return (data.utilities || []).filter(x => x.id !== u.id && utilFamilyId(x) === fid);
    }

    function utilRoleInFamily(u) {
      // Order every cycle in this family by start date. The "current" cycle is
      // the earliest one that hasn't expired yet — even if a later cycle was
      // already renewed ahead of schedule, the old one stays active until its
      // own due date actually passes. Anything before the current cycle is a
      // past cycle that's been renewed; anything after it is queued up next.
      const ordered = utilFamilySiblings(u).concat([u])
        .sort((a, b) => (utilStart(a) || '').localeCompare(utilStart(b) || ''));
      if (ordered.length < 2) return 'current';
      const today = todayKey();
      // Stopped cycles have no expiry date but are NOT live, so they must never
      // be picked as the "current" cycle (that made a fresh renewal show "Upcoming").
      let currentIdx = ordered.findIndex(b => b.status !== 'stopped' && (!b.nextDue || b.nextDue >= today));
      if (currentIdx === -1) currentIdx = ordered.length - 1;
      const idx = ordered.findIndex(b => b.id === u.id);
      if (idx < currentIdx) return 'superseded';
      if (idx > currentIdx) return 'upcoming';
      return 'current';
    }

    function isSupersededUtil(u) {
      return utilRoleInFamily(u) === 'superseded';
    }

    function isCurrentUtil(u) {
      return u && u.status !== 'paused' && u.status !== 'ended' && u.status !== 'stopped' && !isSupersededUtil(u);
    }

    function utilPayStatus(u) {
      if (u.status === 'paused') return { key: 'paused', label: 'Paused', pill: 'pill-muted', due: false };
      if (u.status === 'stopped') return { key: 'stopped', label: 'Stopped', pill: 'pill-muted', due: false };
      if (u.status === 'ended') return { key: 'ended', label: 'Past recharge', pill: 'pill-muted', due: false };
      const role = utilRoleInFamily(u);
      if (role === 'superseded') return { key: 'renewed', label: 'Renewed', pill: 'pill-muted', due: false };
      if (role === 'upcoming') return { key: 'upcoming', label: 'Upcoming', pill: 'pill-muted', due: false };
      const left = daysUntil(u.nextDue);
      if (left === null) return { key: 'unpaid', label: 'Active · unpaid', pill: 'pill-warn', due: true };
      if (left < 0) return { key: 'overdue', label: 'Expired', pill: 'pill-low', due: true };
      if (left === 0) return { key: 'due', label: 'Expires today', pill: 'pill-warn', due: true };
      if (left === 1) return { key: 'soon', label: 'Expires tomorrow', pill: 'pill-warn', due: true };
      return { key: 'paid', label: 'Active now', pill: 'pill-ok', due: false };
    }

    function utilDays(u) {
      const n = Number(u?.validityDays);
      if (n > 0) return n;
      if (u?.cycle === 'prepaid30') return 30;
      return 0;
    }

    function cycleLabel(cycle, days) {
      if (isPrepaidCycle(cycle)) {
        const n = Number(days) || 0;
        return n ? `Prepaid ${n} days` : 'Prepaid';
      }
      const all = [...SUB_CYCLES, ...UTILITY_CYCLES];
      return all.find(c => c.id === cycle)?.label || cycle || 'monthly';
    }

    function cycleMonths(cycle) {
      if (isOneTimeSub(cycle)) return 0;
      if (cycle === 'yearly') return 12;
      if (cycle === 'quarterly') return 3;
      if (cycle === 'bimonthly') return 2;
      return 1;
    }

    function dateInput(id, value, extra = '') {
      return `<div class="date-field">
        <input id="${id}" type="date" value="${esc(value || '')}" ${extra} />
        <button type="button" class="cal-btn" tabindex="-1" onclick="openDatePicker('${id}')" aria-label="Open calendar">
          <svg fill="none" stroke="currentColor" stroke-width="1.8" viewBox="0 0 24 24"><rect x="3" y="5" width="18" height="16" rx="2"/><path d="M3 10h18M8 3v4M16 3v4"/></svg>
        </button>
      </div>`;
    }

    function openDatePicker(id) {
      const el = document.getElementById(id);
      if (!el) return;
      try { el.showPicker(); } catch { el.focus(); }
    }

    function val(id) {
      return document.getElementById(id)?.value?.trim() ?? '';
    }

    function num(id) {
      const n = parseFloat(document.getElementById(id)?.value);
      return Number.isFinite(n) ? n : 0;
    }

    function updateClock() {
      const now = new Date();
      document.getElementById('sideDate').textContent = now.toLocaleDateString('en-GB', {
        weekday: 'long', day: 'numeric', month: 'long', year: 'numeric'
      });
      document.getElementById('sideClock').textContent = now.toLocaleTimeString('en-US', {
        hour: '2-digit', minute: '2-digit', second: '2-digit', hour12: true
      }).toLowerCase();
      updateAutoStatus();
    }

    function applyTheme() {
      const root = document.querySelector('.personal-app') || document.documentElement;
      root.setAttribute('data-theme', data.settings.darkMode ? 'dark' : 'light');
      document.getElementById('themeBtn').innerHTML = data.settings.darkMode
        ? `<svg fill="none" stroke="currentColor" stroke-width="1.8" viewBox="0 0 24 24"><circle cx="12" cy="12" r="4"/><path d="M12 2v2M12 20v2M4.9 4.9l1.4 1.4M17.7 17.7l1.4 1.4M2 12h2M20 12h2M4.9 19.1l1.4-1.4M17.7 6.3l1.4-1.4"/></svg> Light Mode`
        : `<svg fill="none" stroke="currentColor" stroke-width="1.8" viewBox="0 0 24 24"><path d="M21 14.5A8.5 8.5 0 119.5 3a7 7 0 0011.5 11.5z"/></svg> Dark Mode`;
    }

    document.querySelectorAll('.nav-item').forEach(btn => {
      btn.addEventListener('click', () => {
        document.querySelectorAll('.nav-item').forEach(b => b.classList.remove('active'));
        btn.classList.add('active');
        document.querySelectorAll('.view').forEach(v => v.classList.remove('active'));
        document.getElementById('view-' + btn.dataset.view).classList.add('active');
        loadTab(btn.dataset.view).then(() => render());
        if (btn.dataset.view === 'dashboard') setDashUpcoming(7);
        if (btn.dataset.view === 'todos') setTodoKind('today');
        if (btn.dataset.view === 'expenses') {
          document.getElementById('expenseMonth').value = currentMonth();
          render();
        }
        if (btn.dataset.view === 'utilities') {
          document.getElementById('utilFilter').value = 'current';
          render();
        }
        closeSidebar();
      });
    });

    document.getElementById('menuToggle').onclick = () => {
      document.getElementById('sidebar').classList.toggle('open');
      document.getElementById('overlay').classList.toggle('show');
    };
    document.getElementById('overlay').onclick = closeSidebar;
    function closeSidebar() {
      document.getElementById('sidebar').classList.remove('open');
      document.getElementById('overlay').classList.remove('show');
    }

    document.getElementById('themeBtn').onclick = () => {
      data.settings.darkMode = !data.settings.darkMode;
      save();
      applyTheme();
    };

    document.getElementById('backHubBtn').onclick = () => { location.href = '/'; };
    document.getElementById('loadBackupBtn').onclick = () => document.getElementById('importFile').click();
    document.getElementById('importFile').onchange = (e) => {
      const file = e.target.files[0];
      if (!file) return;
      const reader = new FileReader();
      reader.onload = () => {
        try {
          const imported = JSON.parse(reader.result);
          fetch('/api/personal/backup', {
            method: 'POST',
            credentials: 'include',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(imported)
          }).then(async res => {
            if (res.status === 401) location.href = '/login';
            else if (!res.ok) toast('Could not load backup');
            else {
              data = mergeSaved(await res.json());
              applyTheme();
              document.getElementById('loadBackupBtn').hidden = true;
              render();
              toast('Old backup loaded');
            }
          }).catch(() => toast('Could not load backup'));
        } catch {
          toast('Invalid file');
        }
      };
      reader.readAsText(file);
      e.target.value = '';
    };

    function updateAutoStatus() {
      const last = data.settings.lastAutoExport
        ? new Date(data.settings.lastAutoExport).toLocaleString('en-GB', {
            day: '2-digit', month: 'short', hour: '2-digit', minute: '2-digit', hour12: true
          })
        : 'Never';
      const now = new Date();
      const next = new Date(now);
      next.setHours(22, 0, 0, 0);
      if (now >= next) next.setDate(next.getDate() + 1);
      const ms = next - now;
      const h = Math.floor(ms / 3600000);
      const m = Math.floor((ms % 3600000) / 60000);
      document.getElementById('autoStatus').textContent = `Next: ${h}h ${m}m away | Last: ${last}`;
    }

    function checkAutoExport() {
      if (!data.settings.autoExport) return;
      const now = new Date();
      if (now.getHours() !== 22) return;
      const last = data.settings.lastAutoExport ? new Date(data.settings.lastAutoExport) : null;
      if (last && last.toDateString() === now.toDateString()) return;
      downloadExport(`my-persona-auto-${todayKey()}.json`);
      data.settings.lastAutoExport = now.toISOString();
      save();
      toast('Auto-exported at 10 PM');
    }

    function openDues() {
      return data.dues.filter(d => d.status !== 'paid');
    }

    function activeSubs() {
      return data.subscriptions.filter(s => isCurrentSub(s));
    }

    function utilFamilyId(u) {
      return u.familyId || u.id;
    }

    function utilFamilyKey(u) {
      return `${String(u.name || '').trim().toLowerCase()}|${u.type || ''}|${String(u.account || '').trim()}`;
    }

    function ensureUtilityFamilies() {
      const groups = {};
      (data.utilities || []).forEach(u => {
        const key = utilFamilyKey(u);
        if (!groups[key]) groups[key] = u.familyId || u.id;
        u.familyId = groups[key];
      });
    }

    function utilFamilyRows(id) {
      const u = (data.utilities || []).find(x => x.id === id);
      if (!u) return [];
      const fid = utilFamilyId(u);
      return (data.utilities || [])
        .filter(x => utilFamilyId(x) === fid)
        .sort((a, b) => (b.startDate || b.lastPaid || '').localeCompare(a.startDate || a.lastPaid || ''));
    }

    function isCurrentSub(s) {
      return s && s.status !== 'paused' && s.status !== 'ended' && s.status !== 'stopped';
    }

    function subFamilyId(s) {
      return s.familyId || s.id;
    }

    function subFamilyKey(s) {
      return `${String(s.name || '').trim().toLowerCase()}|${s.category || 'Entertainment'}`;
    }

    function ensureSubFamilies() {
      const groups = {};
      (data.subscriptions || []).forEach(s => {
        const key = subFamilyKey(s);
        if (!groups[key]) groups[key] = s.familyId || s.id;
        s.familyId = groups[key];
      });
    }

    function ensureSubFamily(s) {
      if (!s.familyId) s.familyId = s.id;
      return s.familyId;
    }

    function ensureUtilFamily(u) {
      if (!u.familyId) u.familyId = u.id;
      return u.familyId;
    }

    function logSubRenewal(s) {
      if (!Array.isArray(data.subRenewalLog)) data.subRenewalLog = [];
      const fid = ensureSubFamily(s);
      data.subRenewalLog.unshift({
        id: uid(),
        familyId: fid,
        subId: s.id,
        amount: s.amount,
        cycle: s.cycle,
        startDate: s.startDate,
        lastPaid: s.lastPaid,
        nextDue: s.nextDue,
        loggedOn: todayKey()
      });
    }

    function subRenewalHistory(id) {
      const s = data.subscriptions.find(x => x.id === id);
      if (!s) return [];
      const fid = ensureSubFamily(s);
      return (data.subRenewalLog || [])
        .filter(x => x.familyId === fid)
        .sort((a, b) => (b.lastPaid || b.loggedOn || '').localeCompare(a.lastPaid || a.loggedOn || ''));
    }

    function subFamilyRows(id) {
      const s = data.subscriptions.find(x => x.id === id);
      if (!s) return [];
      const fid = subFamilyId(s);
      return data.subscriptions
        .filter(x => subFamilyId(x) === fid)
        .sort((a, b) => (b.startDate || b.lastPaid || '').localeCompare(a.startDate || a.lastPaid || ''));
    }

    function archiveUtilOnRenew(u) {
      const fid = ensureUtilFamily(u);
      const snap = JSON.parse(JSON.stringify(u));
      snap.id = uid();
      snap.familyId = fid;
      snap.status = 'ended';
      data.utilities.push(snap);
    }

    function archiveSubOnRenew(s) {
      const fid = ensureSubFamily(s);
      const snap = JSON.parse(JSON.stringify(s));
      snap.id = uid();
      snap.familyId = fid;
      snap.status = 'ended';
      data.subscriptions.push(snap);
    }

    function rentTimingLabel(timing) {
      return RENT_TIMINGS.find(t => t.id === timing)?.label || 'Upfront';
    }

    function prevMonth(ym) {
      const [y, m] = ym.split('-').map(Number);
      const d = new Date(y, m - 2, 1);
      return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}`;
    }

    function rentTargetMonth(r) {
      const ym = currentMonth();
      return (r.rentTiming || 'upfront') === 'after' ? prevMonth(ym) : ym;
    }

    function rentMonthStatus(r) {
      if (r.status === 'vacant') return { paid: true, label: '—', pill: 'pill-muted', month: '' };
      const month = rentTargetMonth(r);
      const paid = rentPaymentsFor(r.id).some(p => p.month === month);
      const timing = r.rentTiming || 'upfront';
      const monthLbl = monthLabel(month);
      if (paid) return { paid: true, label: `Received · ${monthLbl}`, pill: 'pill-ok', month };
      const hint = timing === 'after'
        ? `Pending · ${monthLbl} (paid after month)`
        : `Pending · ${monthLbl} (upfront)`;
      return { paid: false, label: hint, pill: 'pill-warn', month };
    }

    function dateFromDay(ym, day) {
      const [y, m] = ym.split('-').map(Number);
      const dim = new Date(y, m, 0).getDate();
      const d = Math.min(Math.max(1, Number(day) || 1), dim);
      return `${y}-${String(m).padStart(2, '0')}-${String(d).padStart(2, '0')}`;
    }

    function ccBillingSpansMonths(card) {
      const startDay = card.billingStartDay || 1;
      const endDay = card.billingEndDay || 1;
      const stmtDay = card.statementDay || endDay;
      if (startDay > endDay) return true;
      if (startDay === 1 && endDay >= 28) return false;
      if (startDay < endDay && endDay === stmtDay) return true;
      return false;
    }

    function ccBillingPeriodDates(card, periodKey) {
      const startDay = card.billingStartDay || 1;
      const endDay = card.billingEndDay || 1;
      const ym = periodKey || currentMonth();
      if (ccBillingSpansMonths(card)) {
        const [y, m] = ym.split('-').map(Number);
        const prev = new Date(y, m - 2, 1);
        const prevYm = `${prev.getFullYear()}-${String(prev.getMonth() + 1).padStart(2, '0')}`;
        return {
          start: dateFromDay(prevYm, startDay),
          end: dateFromDay(ym, endDay)
        };
      }
      return {
        start: dateFromDay(ym, startDay),
        end: dateFromDay(ym, endDay)
      };
    }

    function ccBillingLabel(card, periodKey) {
      const ym = periodKey || currentMonth();
      const { start, end } = ccBillingPeriodDates(card, ym);
      const s = new Date(start + 'T00:00:00');
      const e = new Date(end + 'T00:00:00');
      if (Number.isNaN(s.getTime()) || Number.isNaN(e.getTime())) return '—';
      const startStr = s.toLocaleDateString('en-US', { month: 'long', day: 'numeric' });
      if (s.getMonth() === e.getMonth() && s.getFullYear() === e.getFullYear()) {
        return `${startStr} – ${e.getDate()}`;
      }
      const endStr = `${e.toLocaleDateString('en-US', { month: 'short' })} ${e.getDate()}`;
      return `${startStr} – ${endStr}`;
    }

    function ccPaymentsFor(cardId) {
      return (data.ccPayments || []).filter(p => p.cardId === cardId)
        .sort((a, b) => (b.periodKey || '').localeCompare(a.periodKey || ''));
    }

    function ccIsPaid(cardId, periodKey) {
      return (data.ccPayments || []).some(p => p.cardId === cardId && p.periodKey === periodKey);
    }

    function ccPaymentRecord(cardId, periodKey) {
      return (data.ccPayments || []).find(p => p.cardId === cardId && p.periodKey === periodKey);
    }

    function markCcNoDue(cardId) {
      const c = (data.creditCards || []).find(x => x.id === cardId);
      if (!c) return;
      const cycle = ccOpenCycle(c);
      if (!Array.isArray(data.ccPayments)) data.ccPayments = [];
      const existing = ccPaymentRecord(c.id, cycle.periodKey);
      if (existing) {
        existing.noDue = true;
      } else {
        data.ccPayments.push({ id: uid(), cardId: c.id, periodKey: cycle.periodKey, paidOn: todayKey(), noDue: true });
      }
      save();
      toast('Marked no dues for this cycle');
    }

    function ccGraceDays(card) {
      const g = Number(card?.gracePeriodDays);
      return g > 0 ? g : 18;
    }

    function ccDueFromStatement(statementDate, card) {
      return addDays(statementDate, ccGraceDays(card));
    }

    function ccOpenCycle(card, ref = new Date()) {
      const y = ref.getFullYear();
      const m = ref.getMonth();
      for (let off = -2; off <= 3; off++) {
        const d = new Date(y, m + off, 1);
        const ym = `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}`;
        const stmt = dateFromDay(ym, card.statementDay || 1);
        const due = ccDueFromStatement(stmt, card);
        if (ccIsPaid(card.id, ym)) continue;
        if (daysUntil(due) !== null && daysUntil(due) >= -60) {
          return { periodKey: ym, statementDate: stmt, dueDate: due, billingLabel: ccBillingLabel(card, ym) };
        }
      }
      const d = new Date(y, m, 1);
      const ym = `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}`;
      const stmt = dateFromDay(ym, card.statementDay || 1);
      return {
        periodKey: ym,
        statementDate: stmt,
        dueDate: ccDueFromStatement(stmt, card),
        billingLabel: ccBillingLabel(card, ym)
      };
    }

    function migrateSubRenewalLog(d = data) {
      if (!Array.isArray(d.subRenewalLog)) d.subRenewalLog = [];
      (d.subscriptions || []).filter(s => s.status === 'ended').forEach(s => {
        const fid = s.familyId || s.id;
        const dup = d.subRenewalLog.some(x => x.familyId === fid && x.lastPaid === s.lastPaid && x.startDate === s.startDate);
        if (!dup) {
          d.subRenewalLog.push({
            id: uid(),
            familyId: fid,
            subId: s.id,
            amount: s.amount,
            cycle: s.cycle,
            startDate: s.startDate,
            lastPaid: s.lastPaid,
            nextDue: s.nextDue,
            loggedOn: s.lastPaid || todayKey()
          });
        }
      });
    }

    function budgetForMonth(ym) {
      return (data.budgets || []).filter(b => b.month === ym);
    }

    function budgetPlanned(ym, cat) {
      const row = budgetForMonth(ym).find(b => b.category === cat);
      return Number(row?.planned) || 0;
    }

    function budgetActual(ym, cat) {
      return expensesInMonth(ym)
        .filter(e => (e.category || 'Other') === cat)
        .reduce((s, e) => s + (Number(e.amount) || 0), 0);
    }

    function budgetCategories(ym) {
      const cats = new Set([...categoryList()]);
      expensesInMonth(ym).forEach(e => cats.add(e.category || 'Other'));
      budgetForMonth(ym).forEach(b => cats.add(b.category));
      return [...cats].sort();
    }

    function activeUtilities() {
      return (data.utilities || []).filter(u => u.status !== 'paused' && u.status !== 'ended' && u.status !== 'stopped' && !isSupersededUtil(u));
    }

    function openReminders() {
      return data.reminders.filter(r => !r.done);
    }

    function openTodos() {
      return (data.todos || []).filter(t => !t.done);
    }

    function monthKey(dateStr) {
      return (dateStr || '').slice(0, 7);
    }

    function currentMonth() {
      return todayKey().slice(0, 7);
    }

    function expensesInMonth(ym) {
      return data.expenses.filter(e => monthKey(e.date) === ym);
    }

    function expensePaymentMode(e) {
      return e.paymentMode || 'Unspecified';
    }

    function expensesByPaymentMode(list) {
      const by = {};
      list.forEach(e => {
        const k = expensePaymentMode(e);
        by[k] = (by[k] || 0) + (Number(e.amount) || 0);
      });
      const order = [...paymentModeList(), 'Unspecified'];
      return Object.entries(by)
        .sort((a, b) => {
          const ai = order.indexOf(a[0]);
          const bi = order.indexOf(b[0]);
          if (ai !== -1 && bi !== -1) return ai - bi;
          if (ai !== -1) return -1;
          if (bi !== -1) return 1;
          return b[1] - a[1];
        })
        .map(([label, value]) => ({ label, value }));
    }

    function expenseSubcatsFor(category) {
      const cat = category || 'Other';
      const suggested = subcategoryList(cat);
      const used = [...new Set(
        (data.expenses || [])
          .filter(e => (e.category || 'Other') === cat && e.subcategory)
          .map(e => e.subcategory)
      )];
      return [...new Set([...suggested, ...used])].sort((a, b) => a.localeCompare(b));
    }

    function daysInMonth(ym) {
      const [y, m] = ym.split('-').map(Number);
      return new Date(y, m, 0).getDate();
    }

    function dailyAvg(total, ym) {
      const denom = ym === currentMonth()
        ? Math.max(1, parseInt(todayKey().slice(8), 10))
        : daysInMonth(ym);
      return Math.round(total / denom);
    }

    let dashUpcomingDays = 7;
    let graphCatFocus = '';

    function setGraphCatFocus(cat) {
      graphCatFocus = cat || '';
      const sel = document.getElementById('graphCat');
      if (sel && sel.value !== graphCatFocus) sel.value = graphCatFocus;
      renderGraphs();
    }

    function setDashUpcoming(days) {
      dashUpcomingDays = days === 30 ? 30 : 7;
      const tab7 = document.getElementById('dashUp7');
      const tab30 = document.getElementById('dashUp30');
      if (tab7) tab7.classList.toggle('active', dashUpcomingDays === 7);
      if (tab30) tab30.classList.toggle('active', dashUpcomingDays === 30);
      render();
    }

    function upcomingEvents() {
      const items = [];
      openDues().forEach(d => {
        if (!d.dueDate) return;
        items.push({
          date: d.dueDate,
          title: d.title,
          sub: `${d.direction === 'owed_to_me' ? 'Owed to you' : 'You owe'} · ${money(d.amount)}`,
          kind: 'Due'
        });
      });
      data.taxes.filter(t => t.nextDue && isCurrentTax(t)).forEach(t => {
        items.push({
          date: t.nextDue,
          title: t.title || t.type,
          sub: `Tax next due · last paid ${money(t.amount)}`,
          kind: 'Tax'
        });
      });
      activeSubs().forEach(s => {
        if (!s.nextDue) return;
        items.push({
          date: s.nextDue,
          title: s.name,
          sub: `Subscription · ${money(s.amount)} / ${s.cycle || 'monthly'}`,
          kind: 'Sub'
        });
      });
      activeUtilities().forEach(u => {
        if (!u.nextDue) return;
        const renewed = utilFamilySiblings(u).some(x => utilRoleInFamily(x) === 'upcoming');
        items.push({
          date: u.nextDue,
          title: u.name,
          sub: `${u.type || 'Utility'} · ${money(u.amount)} · ${cycleLabel(u.cycle, utilDays(u))}${renewed ? ' · Already renewed ✓' : ''}`,
          kind: 'Utility',
          renewed
        });
      });
      (data.documents || []).forEach(d => {
        if (!d.expiryDate) return;
        items.push({
          date: d.expiryDate,
          title: d.name || d.type,
          sub: `${d.type}${d.number ? ' · ' + d.number : ''}`,
          kind: 'Document'
        });
      });
      openReminders().forEach(r => {
        if (!r.dueDate) return;
        items.push({
          date: r.dueDate,
          title: r.title,
          sub: r.notes || 'Reminder',
          kind: 'Reminder'
        });
      });
      openTodos().forEach(t => {
        if (!t.dueDate) return;
        items.push({
          date: t.dueDate,
          title: t.title,
          sub: t.kind === 'buy' ? `Buy list${t.amount ? ' · ' + money(t.amount) : ''}` : (t.notes || 'Todo'),
          kind: t.kind === 'buy' ? 'Buy' : 'Todo'
        });
      });
      (data.creditCards || []).forEach(c => {
        const cycle = ccOpenCycle(c);
        if (ccIsPaid(c.id, cycle.periodKey)) return;
        items.push({
          date: cycle.dueDate,
          title: c.name,
          sub: `Credit card · statement ${formatDate(cycle.statementDate)}`,
          kind: 'Card'
        });
      });
      return items.sort((a, b) => (a.date || '').localeCompare(b.date || ''));
    }

    function tableOrEmpty(rowsHtml, emptyMsg) {
      return rowsHtml ? rowsHtml : `<div class="empty">${emptyMsg}</div>`;
    }

    function actionBtns(type, id, extra = '') {
      const eye = '<svg fill="none" stroke="currentColor" stroke-width="1.8" viewBox="0 0 24 24"><path d="M1 12s4-7 11-7 11 7 11 7-4 7-11 7S1 12 1 12z"/><circle cx="12" cy="12" r="3"/></svg>';
      const pencil = '<svg fill="none" stroke="currentColor" stroke-width="1.8" viewBox="0 0 24 24"><path d="M12 20h9"/><path d="M16.5 3.5a2.1 2.1 0 013 3L7 19l-4 1 1-4 12.5-12.5z"/></svg>';
      const trash = '<svg fill="none" stroke="currentColor" stroke-width="1.8" viewBox="0 0 24 24"><path d="M3 6h18M8 6V4h8v2M19 6l-1 14H6L5 6"/></svg>';
      return `<td class="actions">
        ${extra}
        <button class="icon-btn" title="View" aria-label="View" onclick="openView('${type}','${id}')">${eye}</button>
        <button class="icon-btn" title="Edit" aria-label="Edit" onclick="openModal('${type}','${id}')">${pencil}</button>
        <button class="icon-btn danger" title="Delete" aria-label="Delete" onclick="removeItem('${type}','${id}')">${trash}</button>
      </td>`;
    }

    function viewRow(label, value) {
      if (value == null || value === '') return '';
      return `<div class="view-row"><span>${esc(label)}</span><div>${value}</div></div>`;
    }

    function openView(type, id) {
      const item = findItem(type, id);
      if (!item) return;
      editingId = id;
      modalType = 'view';
      const title = {
        due: item.title || 'Due',
        tax: item.title || item.type || 'Tax',
        utility: item.name || 'Utility bill',
        sub: item.name || 'Subscription',
        expense: item.title || 'Expense',
        purchase: item.title || 'Purchase',
        rental: item.title || 'Rental',
        card: item.name || 'Credit card',
        document: item.name || item.type || 'Document',
        reminder: item.title || 'Reminder',
        todo: item.title || 'Todo'
      }[type] || 'Details';
      let rows = '';
      if (type === 'due') {
        rows = viewRow('Person', esc(item.person || '—'))
          + viewRow('Amount', money(item.amount))
          + viewRow('Direction', item.direction === 'owed_to_me' ? 'Owed to you' : 'You owe')
          + viewRow('Due date', formatDate(item.dueDate))
          + viewRow('Status', item.status === 'paid' ? 'Settled' : 'Open')
          + viewRow('Paid on', formatDate(item.paidOn))
          + viewRow('Notes', esc(item.notes || '—'));
      }
      if (type === 'tax') {
        const history = taxFamilyRows(id);
        rows = viewRow('Type', esc(item.type || '—'))
          + viewRow('Property / account', esc(item.account || '—'))
          + viewRow('Period', esc(item.fyStart ? taxPeriodLabel(item.fyStart, item.half, item.type) : (item.period || '—')))
          + viewRow('Amount', money(item.amount))
          + viewRow('Paid on', formatDate(item.paidOn))
          + viewRow('Next due', formatDate(item.nextDue))
          + viewRow('In expenses', taxExpense(item.id) ? 'Yes' : 'No')
          + viewRow('Notes', esc(item.notes || '—'))
          + (history.length > 1
            ? `<h3 class="section-title" style="margin-top:18px">Payment history (${history.length})</h3>
               <table><thead><tr><th>Period</th><th>Amount</th><th>Paid on</th><th>Next due</th></tr></thead><tbody>${history.map(h => `
                 <tr${h.id === id ? ' class="util-current"' : ''}>
                   <td>${esc(taxPeriodLabel(h.fyStart, h.half, h.type) || '—')}${h.id === id ? ' · <em>this entry</em>' : ''}</td>
                   <td>${money(h.amount)}</td>
                   <td>${formatDate(h.paidOn)}</td>
                   <td>${formatDate(h.nextDue)}</td>
                 </tr>`).join('')}</tbody></table>`
            : '');
      }
      if (type === 'utility') {
        const st = utilPayStatus(item);
        const history = utilFamilyRows(id);
        rows = viewRow('Type', esc(item.type || '—'))
          + viewRow('Account', esc(item.account || '—'))
          + viewRow('Amount', money(item.amount))
          + viewRow('Cycle', esc(cycleLabel(item.cycle, utilDays(item))))
          + viewRow('Start date', formatDate(utilStart(item)))
          + viewRow('Paid on', formatDate(item.lastPaid))
          + viewRow('Expires / next due', formatDate(item.nextDue))
          + viewRow('Status', esc(st.label))
          + viewRow('In expenses', utilExpense(item) ? 'Yes' : 'No')
          + viewRow('Notes', esc(item.notes || '—'))
          + (history.length > 1
            ? `<h3 class="section-title" style="margin-top:18px">Past recharges (${history.length - 1})</h3>`
              + `<table><thead><tr><th>Period</th><th>Amount</th><th>Paid on</th><th>Expires</th><th>Status</th></tr></thead><tbody>${history.map(h => {
                const hs = utilPayStatus(h);
                const cur = h.id === id;
                return `<tr${cur ? ' class="util-current"' : ''}>
                  <td>${formatDate(utilStart(h))}${cur ? ' · <em>current</em>' : ''}</td>
                  <td>${money(h.amount)}</td>
                  <td>${formatDate(h.lastPaid)}</td>
                  <td>${formatDate(h.nextDue)}</td>
                  <td><span class="pill ${hs.pill}">${esc(hs.label)}</span></td>
                </tr>`;
              }).join('')}</tbody></table>`
            : '');
      }
      if (type === 'sub') {
        const renewals = subRenewalHistory(id);
        const archived = subFamilyRows(id).filter(h => h.status === 'ended');
        rows = viewRow('Type', esc(item.category || 'Entertainment'))
          + viewRow('Amount', money(item.amount))
          + viewRow('Cycle', esc(cycleLabel(item.cycle)))
          + viewRow('Start date', formatDate(item.startDate))
          + viewRow('Paid on', formatDate(item.lastPaid))
          + viewRow('Next due', formatDate(item.nextDue))
          + viewRow('Status', item.status === 'stopped' ? 'Stopped' : item.status === 'paused' ? 'Paused' : item.status === 'ended' ? 'Past cycle' : (isOneTimeSub(item.cycle) ? 'One-time' : 'Active'))
          + viewRow('In expenses', subExpense(item) ? 'Yes' : 'No')
          + viewRow('Notes', esc(item.notes || '—'))
          + ((renewals.length || archived.length)
            ? `<h3 class="section-title" style="margin-top:18px">Billing history (${renewals.length || archived.length})</h3>`
              + `<table><thead><tr><th>Start</th><th>Amount</th><th>Paid on</th><th>Next due</th><th>Recorded</th></tr></thead><tbody>${
                (renewals.length ? renewals : archived).map(h => `
                <tr>
                  <td>${formatDate(h.startDate)}</td>
                  <td>${money(h.amount)}</td>
                  <td>${formatDate(h.lastPaid)}</td>
                  <td>${isOneTimeSub(h.cycle) ? '—' : formatDate(h.nextDue)}</td>
                  <td>${formatDate(h.loggedOn || h.lastPaid)}</td>
                </tr>`).join('')
              }</tbody></table>`
            : '<h3 class="section-title" style="margin-top:18px">Billing history</h3><div class="empty">No past cycles yet — history is saved each time you tap Renew</div>');
      }
      if (type === 'expense') {
        rows = viewRow('Amount', money(item.amount))
          + viewRow('Date', formatDate(item.date))
          + viewRow('Category', esc(item.category || 'Other'))
          + viewRow('Subcategory', esc(item.subcategory || '—'))
          + viewRow('Payment mode', esc(item.paymentMode || '—'))
          + viewRow('Notes', esc(item.notes || '—'));
      }
      if (type === 'purchase') {
        const ws = warrantyStatus(item);
        const rs = purchaseReturnStatus(item);
        rows = viewRow('Amount', money(item.amount))
          + viewRow('Date', formatDate(item.date))
          + viewRow('Vendor', esc(item.vendor || '—'))
          + viewRow('Warranty', item.warrantyYears ? `${item.warrantyYears} ${item.warrantyYears === 1 ? 'year' : 'years'}` : '—')
          + viewRow('Warranty until', ws ? `${formatDate(item.warrantyUntil)} · ${ws.label}` : '—')
          + viewRow('Return status', rs ? `<span class="pill ${rs.pill}">${esc(rs.label)}</span>` : 'Kept')
          + (item.returnStatus && item.returnStatus !== 'kept' ? viewRow('Returned on', formatDate(item.returnDate)) : '')
          + (item.returnStatus === 'refunded' ? viewRow('Refund received on', formatDate(item.refundDate)) : '')
          + viewRow('In expenses', purchaseExpense(item) ? 'Yes' : 'No')
          + viewRow('Notes', esc(item.notes || '—'));
      }
      if (type === 'document') {
        const st = docStatus(item);
        rows = viewRow('Type', esc(item.type || '—'))
          + viewRow('Number', esc(item.number || '—'))
          + viewRow('Insurer / authority', esc(item.provider || '—'))
          + viewRow('Premium / cost', item.amount ? money(item.amount) : '—')
          + viewRow('Issue date', formatDate(item.issueDate))
          + viewRow('Expiry date', formatDate(item.expiryDate))
          + viewRow('Status', `<span class="pill ${st.pill}">${esc(st.label)}</span>`)
          + viewRow('In expenses', docExpense(item) ? 'Yes' : 'No')
          + viewRow('Notes', esc(item.notes || '—'));
      }
      if (type === 'rental') {
        const ag = agreementStatus(item);
        const pays = rentPaymentsFor(item.id);
        const timing = item.rentTiming || 'upfront';
        const rs = rentMonthStatus(item);
        rows = viewRow('Tenant', esc(item.tenant || '—'))
          + viewRow('Phone', esc(item.phone || '—'))
          + viewRow('Monthly rent', item.rentAmount ? money(item.rentAmount) : '—')
          + viewRow('Collection', `${rentTimingLabel(timing)} · ${RENT_TIMINGS.find(t => t.id === timing)?.hint || ''}`)
          + viewRow('Rent due', 'On the ' + ordinal(item.dueDay || 1) + ' of each month')
          + viewRow('This cycle', `<span class="pill ${rs.pill}">${esc(rs.label)}</span>`)
          + viewRow('Agreement signed', formatDate(item.agreementStart))
          + viewRow('Agreement expires', ag ? `${formatDate(item.agreementEnd)} · ${ag.label}` : '—')
          + viewRow('Status', item.status === 'vacant' ? 'Vacant' : 'Rented')
          + viewRow('Notes', esc(item.notes || '—'))
          + `<h3 class="section-title" style="margin-top:18px">Rent received (${pays.length})</h3>`
          + (pays.length
            ? `<table><thead><tr><th>Month</th><th>Paid on</th><th></th></tr></thead><tbody>${pays.map(p => `
                <tr>
                  <td>${esc(monthLabel(p.month))}</td>
                  <td>${formatDate(p.paidOn)}</td>
                  <td><button class="icon-btn danger" title="Delete entry" aria-label="Delete entry" onclick="removeRentPayment('${p.id}')"><svg fill="none" stroke="currentColor" stroke-width="1.8" viewBox="0 0 24 24"><path d="M3 6h18M8 6V4h8v2M19 6l-1 14H6L5 6"/></svg></button></td>
                </tr>`).join('')}</tbody></table>`
            : '<div class="empty">No rent recorded yet</div>');
      }
      if (type === 'card') {
        const cycle = ccOpenCycle(item);
        const pays = ccPaymentsFor(item.id);
        const curRec = ccPaymentRecord(item.id, cycle.periodKey);
        rows = viewRow('Billing period', esc(cycle.billingLabel))
          + viewRow('Statement day', ordinal(item.statementDay || 1) + ' of month')
          + viewRow('Grace period', ccGraceDays(item) + ' days after statement')
          + viewRow('Current statement', formatDate(cycle.statementDate))
          + viewRow('Current due', formatDate(cycle.dueDate) + ' <span class="muted">(auto)</span>')
          + viewRow('Status', curRec
            ? (curRec.noDue
                ? '<span class="pill pill-muted">No dues for ' + esc(monthLabel(cycle.periodKey)) + '</span>'
                : '<span class="pill pill-ok">Paid for ' + esc(monthLabel(cycle.periodKey)) + '</span>')
            : `<span class="pill ${daysUntil(cycle.dueDate) < 0 ? 'pill-low' : daysUntil(cycle.dueDate) <= 7 ? 'pill-warn' : 'pill-info'}">${daysUntil(cycle.dueDate) < 0 ? 'Overdue' : 'Due ' + formatDate(cycle.dueDate)}</span>`)
          + viewRow('Notes', esc(item.notes || '—'))
          + `<h3 class="section-title" style="margin-top:18px">Payment history (${pays.length})</h3>`
          + (pays.length
            ? `<table><thead><tr><th>Statement month</th><th>Status</th><th>Paid on</th><th></th></tr></thead><tbody>${pays.map(p => `
                <tr>
                  <td>${esc(monthLabel(p.periodKey))}</td>
                  <td>${p.noDue ? '<span class="pill pill-muted">No dues</span>' : '<span class="pill pill-ok">Paid</span>'}</td>
                  <td>${formatDate(p.paidOn)}</td>
                  <td><button class="icon-btn danger" title="Delete entry" aria-label="Delete entry" onclick="removeCcPayment('${p.id}')"><svg fill="none" stroke="currentColor" stroke-width="1.8" viewBox="0 0 24 24"><path d="M3 6h18M8 6V4h8v2M19 6l-1 14H6L5 6"/></svg></button></td>
                </tr>`).join('')}</tbody></table>`
            : '<div class="empty">No payments recorded yet</div>');
      }
      if (type === 'reminder') {
        rows = viewRow('When', formatDate(item.dueDate))
          + viewRow('Status', item.done ? 'Done' : 'Open')
          + viewRow('Notes', esc(item.notes || '—'));
      }
      if (type === 'todo') {
        rows = viewRow('List', item.kind === 'buy' ? 'Buy list' : 'Todo')
          + viewRow('When', formatDate(item.dueDate))
          + viewRow('Est. amount', item.amount ? money(item.amount) : '—')
          + viewRow('Status', item.done ? 'Done' : 'Open')
          + viewRow('Notes', esc(item.notes || '—'));
      }
      document.getElementById('modalContent').innerHTML = `
        <h2>${esc(title)}</h2>
        ${rows}
        <div class="modal-actions">
          <button class="btn btn-ghost" onclick="closeModal()">Close</button>
          ${type === 'rental' ? `<button class="btn btn-ok" onclick="openRentPayment('${id}')">Record rent</button>` : ''}
          ${type === 'card' ? `<button class="btn btn-ok" onclick="openCcPayment('${id}')">Mark paid</button>` : ''}
          <button class="btn btn-primary" onclick="openModal('${type}','${id}')">Edit</button>
        </div>`;
      document.getElementById('modalBackdrop').classList.add('show');
    }

    function render() {
      if (!document.getElementById('expenseMonth').value) {
        document.getElementById('expenseMonth').value = currentMonth();
      }

      const dash = data.dashboard || {};
      const monthExpenses = expensesInMonth(currentMonth());
      const monthSpend = dash.monthSpend ?? monthExpenses.reduce((s, e) => s + (Number(e.amount) || 0), 0);
      const iOwe = dash.iOwe ?? openDues().filter(d => d.direction !== 'owed_to_me').reduce((s, d) => s + (Number(d.amount) || 0), 0);
      const owedMe = dash.owedMe ?? openDues().filter(d => d.direction === 'owed_to_me').reduce((s, d) => s + (Number(d.amount) || 0), 0);
      const subMonthly = dash.subMonthly ?? activeSubs().reduce((s, sub) => {
        const amt = Number(sub.amount) || 0;
        if (isOneTimeSub(sub.cycle)) return s;
        if (sub.cycle === 'yearly') return s + amt / 12;
        if (sub.cycle === 'quarterly') return s + amt / 3;
        if (sub.cycle === 'bimonthly') return s + amt / 2;
        return s + amt;
      }, 0);

      const events = Array.isArray(dash.upcoming) ? dash.upcoming : upcomingEvents();
      const soon = events.filter(e => {
        const d = daysUntil(e.date);
        return d !== null && d <= 7 && !e.renewed;
      });
      const attention = Array.isArray(dash.attention) ? dash.attention : events.filter(e => {
        const d = daysUntil(e.date);
        return d !== null && d <= 2 && !e.renewed;
      });
      const overdue = events.filter(e => daysUntil(e.date) < 0 && !e.renewed);

      const duesOpen = openDues().length;
      document.getElementById('duesBadge').textContent = duesOpen;
      document.getElementById('duesBadge').classList.toggle('show', duesOpen > 0);
      document.getElementById('duesBadge').classList.toggle('hot', overdue.some(e => e.kind === 'Due'));

      const taxSoon = data.taxes.filter(t => isCurrentTax(t)).some(t => {
        const d = daysUntil(t.nextDue);
        return d !== null && d <= 14;
      });
      document.getElementById('taxBadge').classList.toggle('show', taxSoon);

      const subSoon = activeSubs().filter(s => {
        const d = daysUntil(s.nextDue);
        return d !== null && d <= 7;
      }).length;
      document.getElementById('subsBadge').textContent = subSoon;
      document.getElementById('subsBadge').classList.toggle('show', subSoon > 0);
      document.getElementById('subsBadge').classList.toggle('hot', activeSubs().some(s => daysUntil(s.nextDue) < 0));

      const utilSoon = activeUtilities().filter(u => {
        const d = daysUntil(u.nextDue);
        return d !== null && d <= 7;
      }).length;
      document.getElementById('utilBadge').textContent = utilSoon;
      document.getElementById('utilBadge').classList.toggle('show', utilSoon > 0);
      document.getElementById('utilBadge').classList.toggle('hot', activeUtilities().some(u => daysUntil(u.nextDue) < 0));

      const remindHot = openReminders().some(r => {
        const d = daysUntil(r.dueDate);
        return d !== null && d <= 0;
      });
      document.getElementById('remindBadge').classList.toggle('show', remindHot);

      const todoOpen = openTodos().length;
      const todoBadge = document.getElementById('todoBadge');
      if (todoBadge) {
        todoBadge.textContent = todoOpen;
        todoBadge.classList.toggle('show', todoOpen > 0);
      }

      const rentalSoon = (data.rentals || []).some(r => {
        const st = agreementStatus(r);
        return st && st.days <= 30;
      });
      document.getElementById('rentalBadge').classList.toggle('show', rentalSoon);

      const ccDueSoon = (data.creditCards || []).filter(c => {
        const cycle = ccOpenCycle(c);
        return !ccIsPaid(c.id, cycle.periodKey) && daysUntil(cycle.dueDate) !== null && daysUntil(cycle.dueDate) <= 7;
      }).length;
      const ccBadge = document.getElementById('ccBadge');
      if (ccBadge) {
        ccBadge.textContent = ccDueSoon;
        ccBadge.classList.toggle('show', ccDueSoon > 0);
        ccBadge.classList.toggle('hot', (data.creditCards || []).some(c => {
          const cycle = ccOpenCycle(c);
          return !ccIsPaid(c.id, cycle.periodKey) && daysUntil(cycle.dueDate) < 0;
        }));
      }

      const budgetYm = document.getElementById('budgetMonth')?.value || currentMonth();
      const budgetOver = budgetCategories(budgetYm).some(cat => {
        const p = budgetPlanned(budgetYm, cat);
        return p > 0 && budgetActual(budgetYm, cat) > p;
      });
      const budgetBadge = document.getElementById('budgetBadge');
      if (budgetBadge) budgetBadge.classList.toggle('show', budgetOver);

      document.getElementById('dashStats').innerHTML = `
        <div class="card stat-card ${overdue.length ? 'alert' : ''}">
          <div class="label">Overdue</div>
          <div class="value">${dash.overdueCount ?? overdue.length}</div>
          <div class="sub">${dash.soonCount ?? soon.length} due in 7 days</div>
        </div>
        <div class="card stat-card">
          <div class="label">You owe</div>
          <div class="value">${money(iOwe)}</div>
          <div class="sub">${money(owedMe)} owed to you</div>
        </div>
        <div class="card stat-card">
          <div class="label">This month spent</div>
          <div class="value">${money(monthSpend)}</div>
          <div class="sub">${dash.monthExpenseCount ?? monthExpenses.length} expenses</div>
        </div>
        <div class="card stat-card">
          <div class="label">Subs / month</div>
          <div class="value">${money(Math.round(subMonthly))}</div>
          <div class="sub">${dash.activeSubCount ?? activeSubs().length} active</div>
        </div>
      `;

      document.getElementById('dashAlerts').innerHTML = attention.length
        ? attention.slice(0, 6).map(e => {
            const lab = dueLabel(e.date);
            const cls = daysUntil(e.date) < 0 ? '' : 'warn';
            return `<div class="alert-card ${cls}">
              <div>
                <strong>${esc(e.title)}</strong>
                <span>${esc(e.kind)} · ${esc(lab.text)} · ${esc(e.sub)}</span>
              </div>
            </div>`;
          }).join('')
        : '<div class="card empty">Nothing urgent right now</div>';

      const upcomingWindow = events.filter(e => {
        const d = daysUntil(e.date);
        return d !== null && d >= 0 && d <= dashUpcomingDays;
      });
      document.getElementById('dashUpcoming').innerHTML = upcomingWindow.length
        ? upcomingWindow.map(e => {
            const lab = dueLabel(e.date);
            return `<div class="upcoming-item">
              <div class="when ${lab.cls}">${esc(lab.text)}</div>
              <div><strong>${esc(e.title)}</strong><span>${esc(e.sub)}</span></div>
            </div>`;
          }).join('')
        : `<div class="empty">No upcoming items in the next ${dashUpcomingDays} days</div>`;

      const dashRem = [...openReminders()].sort((a, b) => (a.dueDate || '9999').localeCompare(b.dueDate || '9999')).slice(0, 8);
      document.getElementById('dashReminders').innerHTML = dashRem.length
        ? dashRem.map(r => `
            <div class="remind-check">
              <input type="checkbox" onchange="toggleReminder('${r.id}')" />
              <div>
                <label>${esc(r.title)}</label>
                <div class="muted">${r.dueDate ? formatDate(r.dueDate) : 'No date'}${r.notes ? ' · ' + esc(r.notes) : ''}</div>
              </div>
            </div>`).join('')
        : '<div class="empty">No open reminders</div>';

      renderDues();
      renderTax();
      renderUtilities();
      renderSubs();
      renderExpenses();
      try { renderGraphs(); } catch (err) { console.error(err); }
      renderPurchases();
      renderRentals();
      renderCards();
      renderDocuments();
      renderSettings();
      renderBudget();
      renderReminders();
      renderTodos();
      renderRentalDashboardBox();
      renderStmtReviewBox();
      renderCcDashboardBox();
    }

    function renderDues() {
      const filter = document.getElementById('dueFilter').value;
      let list = [...data.dues];
      if (filter === 'open') list = list.filter(d => d.status !== 'paid');
      if (filter === 'paid') list = list.filter(d => d.status === 'paid');
      if (filter === 'i_owe') list = list.filter(d => d.direction !== 'owed_to_me' && d.status !== 'paid');
      if (filter === 'owed_to_me') list = list.filter(d => d.direction === 'owed_to_me' && d.status !== 'paid');
      list.sort((a, b) => (a.dueDate || '9999').localeCompare(b.dueDate || '9999'));

      document.getElementById('duesList').innerHTML = tableOrEmpty(list.length ? `
        <table><thead><tr><th>Title</th><th>Who</th><th>Amount</th><th>Due</th><th>Status</th><th></th></tr></thead>
        <tbody>${list.map(d => {
          const inAmt = d.direction === 'owed_to_me';
          return `<tr>
            <td><strong>${esc(d.title)}</strong></td>
            <td>${esc(d.person || '—')}</td>
            <td class="amount ${inAmt ? 'amount-in' : 'amount-out'}">${money(d.amount)}</td>
            <td>${formatDate(d.dueDate)}</td>
            <td>${d.status === 'paid'
              ? `<span class="pill pill-ok">Settled</span>`
              : `<span class="pill ${daysUntil(d.dueDate) < 0 ? 'pill-low' : 'pill-warn'}">Open</span>`}</td>
            ${actionBtns('due', d.id, d.status !== 'paid'
              ? `<button class="btn btn-ok btn-sm" onclick="settleDue('${d.id}')">Mark paid</button>` : '')}
          </tr>`;
        }).join('')}</tbody></table>` : '', 'No dues yet — add one to start tracking');
    }

    let taxTab = 'all';

    function setTaxTab(tab) {
      taxTab = tab;
      const map = { all: 'taxTabAll', 'Water tax': 'taxTabWater', 'Property tax': 'taxTabProperty', 'Advance tax': 'taxTabAdv' };
      Object.values(map).forEach(id => document.getElementById(id)?.classList.remove('active'));
      document.getElementById(map[tab])?.classList.add('active');
      render();
    }

    function renameCategory(oldName) {
      const newName = (prompt('Rename category', oldName) || '').trim();
      if (!newName || newName === oldName) return;
      if (data.settings.categories.some(c => c.toLowerCase() === newName.toLowerCase() && c !== oldName)) {
        toast('A category with that name already exists');
        return;
      }
      data.settings.categories = data.settings.categories.map(c => c === oldName ? newName : c);
      if (data.settings.subcategories[oldName] && !data.settings.subcategories[newName]) {
        data.settings.subcategories[newName] = data.settings.subcategories[oldName];
        delete data.settings.subcategories[oldName];
      }
      (data.expenses || []).forEach(e => { if (e.category === oldName) e.category = newName; });
      (data.budgets || []).forEach(b => { if (b.category === oldName) b.category = newName; });
      save();
      toast('Category renamed — existing expenses updated');
    }

    function renameSubcategory(cat, oldName) {
      const newName = (prompt('Rename subcategory', oldName) || '').trim();
      if (!newName || newName === oldName) return;
      const list = data.settings.subcategories[cat] || [];
      if (list.some(s => s.toLowerCase() === newName.toLowerCase() && s !== oldName)) {
        toast('A subcategory with that name already exists');
        return;
      }
      data.settings.subcategories[cat] = list.map(s => s === oldName ? newName : s);
      (data.expenses || []).forEach(e => { if (e.category === cat && e.subcategory === oldName) e.subcategory = newName; });
      save();
      toast('Subcategory renamed — existing expenses updated');
    }

    function renamePaymentMode(oldName) {
      const newName = (prompt('Rename payment mode', oldName) || '').trim();
      if (!newName || newName === oldName) return;
      if (data.settings.paymentModes.some(m => m.toLowerCase() === newName.toLowerCase() && m !== oldName)) {
        toast('A payment mode with that name already exists');
        return;
      }
      data.settings.paymentModes = data.settings.paymentModes.map(m => m === oldName ? newName : m);
      (data.expenses || []).forEach(e => { if (e.paymentMode === oldName) e.paymentMode = newName; });
      save();
      toast('Payment mode renamed — existing expenses updated');
    }

    function renderSettings() {
      const catChips = document.getElementById('categoryChips');
      if (!catChips) return;
      catChips.innerHTML = `<div class="chip-row">${categoryList().map(c => `
        <span class="chip">${esc(c)}<button onclick="renameCategory('${esc(c).replace(/'/g, "\\'")}')" title="Rename">✎</button><button onclick="deleteCategory('${esc(c).replace(/'/g, "\\'")}')" title="Remove">×</button></span>
      `).join('') || '<span class="muted">No categories yet</span>'}</div>`;

      const catSel = document.getElementById('subcatCategorySelect');
      const prevCat = catSel.value;
      catSel.innerHTML = categoryList().map(c => `<option ${c === prevCat ? 'selected' : ''}>${esc(c)}</option>`).join('');
      const activeCat = catSel.value || categoryList()[0] || '';

      const subChips = document.getElementById('subcategoryChips');
      const subs = subcategoryList(activeCat);
      subChips.innerHTML = `<div class="chip-row">${subs.map(s => `
        <span class="chip">${esc(s)}<button onclick="renameSubcategory('${esc(activeCat).replace(/'/g, "\\'")}', '${esc(s).replace(/'/g, "\\'")}')" title="Rename">✎</button><button onclick="deleteSubcategory('${esc(activeCat).replace(/'/g, "\\'")}', '${esc(s).replace(/'/g, "\\'")}')" title="Remove">×</button></span>
      `).join('') || `<span class="muted">No subcategories under ${esc(activeCat)} yet</span>`}</div>`;

      const modeChips = document.getElementById('paymentModeChips');
      modeChips.innerHTML = `<div class="chip-row">${paymentModeList().map(m => `
        <span class="chip">${esc(m)}<button onclick="renamePaymentMode('${esc(m).replace(/'/g, "\\'")}')" title="Rename">✎</button><button onclick="deletePaymentMode('${esc(m).replace(/'/g, "\\'")}')" title="Remove">×</button></span>
      `).join('') || '<span class="muted">No payment modes yet</span>'}</div>`;
    }

    function taxFamilyId(t) {
      return t.familyId || t.id;
    }

    function taxFamilyKey(t) {
      return `${t.type || ''}|${(t.account || '').trim().toLowerCase()}`;
    }

    function taxFamilyRows(id) {
      const t = (data.taxes || []).find(x => x.id === id);
      if (!t) return [];
      const fid = taxFamilyId(t);
      return (data.taxes || []).filter(x => taxFamilyId(x) === fid)
        .sort((a, b) => (a.paidOn || '').localeCompare(b.paidOn || ''));
    }

    function ensureTaxFamilies(d) {
      if (!d.settings) d.settings = {};
      (d.taxes || []).forEach(t => {
        if (t.account === undefined) t.account = '';
        const title = t.title || '';
        // Each of these is backfilled independently — a record that already had
        // fyStart set (the app has long auto-set this on every save) must not
        // skip account parsing, or every property collapses into one family.
        if (!t.half && isHalfYearTax(t.type)) {
          const halfMatch = title.match(/\bH([12])\b/i);
          if (halfMatch) t.half = 'H' + halfMatch[1];
        }
        if (!t.fyStart && t.paidOn) {
          t.fyStart = String(indianFyStartYear(new Date(t.paidOn + 'T00:00:00')));
        }
        if (!t.account && title) {
          let base = title.replace(/\s*-\s*H[12]\s*$/i, '').trim();
          const typeRe = new RegExp('^' + String(t.type || '').replace(/[.*+?^${}()|[\]\\]/g, '\\$&'), 'i');
          base = base.replace(typeRe, '').trim();
          if (base) t.account = base;
        }
      });
      if (!d.settings.taxFamiliesFixedV2) {
        // One-time repair: an earlier version of this migration could merge
        // different properties into a single family when account parsing was
        // wrongly skipped. Rebuild every family strictly from (type + account)
        // once, then never auto-rebuild again so later manual links hold.
        (d.taxes || []).forEach(t => { delete t.familyId; });
        d.settings.taxFamiliesFixedV2 = true;
      }
      (d.taxes || []).forEach(t => {
        if (t.familyId) return;
        const key = taxFamilyKey(t);
        const match = (d.taxes || []).find(x => x !== t && x.familyId && taxFamilyKey(x) === key);
        t.familyId = match ? match.familyId : t.id;
      });
    }

    function isCurrentTax(t) {
      const fid = taxFamilyId(t);
      const siblings = (data.taxes || []).filter(x => taxFamilyId(x) === fid);
      if (siblings.length <= 1) return true;
      const latest = siblings.reduce((a, b) => (b.paidOn || '') > (a.paidOn || '') ? b : a);
      return latest.id === t.id;
    }

    function openTaxRenew(id) {
      const t = (data.taxes || []).find(x => x.id === id);
      if (!t) return;
      let nextFy = t.fyStart, nextHalf = t.half, nextDue = '';
      if (isHalfYearTax(t.type)) {
        if (t.half === 'H1') { nextHalf = 'H2'; nextFy = t.fyStart; }
        else { nextHalf = 'H1'; nextFy = String(Number(t.fyStart || indianFyStartYear()) + 1); }
        nextDue = taxHalfEnd(nextFy, nextHalf);
      } else if (t.fyStart) {
        nextFy = String(Number(t.fyStart) + 1);
      }
      openModal('tax', null, {
        type: t.type, account: t.account || '', title: '',
        fyStart: nextFy, half: nextHalf,
        amount: t.amount, paidOn: todayKey(), nextDue,
        familyId: taxFamilyId(t), notes: ''
      });
    }
    let modalPrefill = null;

    function renderTax() {
      const paidThisFY = data.taxes.reduce((s, t) => s + (Number(t.amount) || 0), 0);
      const currentTaxes = data.taxes.filter(t => isCurrentTax(t));
      const next = [...currentTaxes].filter(t => t.nextDue).sort((a, b) => a.nextDue.localeCompare(b.nextDue))[0];
      const last = [...data.taxes].sort((a, b) => (b.paidOn || '').localeCompare(a.paidOn || ''))[0];

      document.getElementById('taxStats').innerHTML = `
        <div class="card stat-card"><div class="label">Logged payments</div><div class="value">${money(paidThisFY)}</div><div class="sub">${data.taxes.length} entries</div></div>
        <div class="card stat-card"><div class="label">Next due</div><div class="value" style="font-size:20px">${next ? formatDate(next.nextDue) : '—'}</div><div class="sub">${next ? esc(next.title || next.type) : 'No upcoming date'}</div></div>
        <div class="card stat-card"><div class="label">Last payment</div><div class="value" style="font-size:20px">${last ? formatDate(last.paidOn) : '—'}</div><div class="sub">${last ? money(last.amount) : 'None yet'}</div></div>
      `;

      let list = [...currentTaxes];
      if (taxTab !== 'all') list = list.filter(t => t.type === taxTab);
      list.sort((a, b) => (b.paidOn || '').localeCompare(a.paidOn || ''));
      document.getElementById('taxList').innerHTML = tableOrEmpty(list.length ? `
        <table><thead><tr><th>Paid on</th><th>Type / property</th><th>Period</th><th>Amount</th><th>Next due</th><th></th></tr></thead>
        <tbody>${list.map(t => {
          const label = t.title || (t.type + (t.account ? ' · ' + t.account : ''));
          const period = taxPeriodLabel(t.fyStart, t.half, t.type);
          const dueArrived = !t.nextDue || daysUntil(t.nextDue) <= 0;
          const logNextBtn = dueArrived
            ? `<button class="btn btn-ghost btn-sm" onclick="openTaxRenew('${t.id}')" title="Carry forward type, property and amount to the next period">Log next</button>`
            : `<button class="btn btn-ghost btn-sm" disabled title="Available once this period's due date (${formatDate(t.nextDue)}) arrives">Log next</button>`;
          return `<tr>
            <td>${formatDate(t.paidOn)}</td>
            <td><strong>${esc(label)}</strong></td>
            <td>${period ? esc(period) : '<span class="muted">—</span>'}</td>
            <td class="amount">${money(t.amount)}</td>
            <td>${formatDate(t.nextDue)}</td>
            ${actionBtns('tax', t.id,
              logNextBtn +
              (taxExpense(t.id)
                ? `<button class="btn btn-ghost btn-sm" onclick="revertTaxExpense('${t.id}')">Undo</button>`
                : `<button class="btn btn-ok btn-sm" onclick="pushTaxToExpense('${t.id}')">Expense</button>`))}
          </tr>`;
        }).join('')}</tbody></table>` : '', taxTab === 'all' ? 'No tax payments logged yet' : `No ${esc(taxTab)} payments logged yet`);
    }

    function renderUtilities() {
      const filter = document.getElementById('utilFilter').value;
      let list = [...(data.utilities || [])];
      if (filter === 'current') list = list.filter(u => isCurrentUtil(u));
      if (filter === 'history') list = list.filter(u => u.status === 'ended');
      if (filter === 'paused') list = list.filter(u => u.status === 'paused');
      if (filter === 'stopped') list = list.filter(u => u.status === 'stopped');
      if (UTILITY_TYPES.includes(filter)) list = list.filter(u => u.type === filter);
      list.sort((a, b) => {
        const ac = isCurrentUtil(a) ? 0 : 1;
        const bc = isCurrentUtil(b) ? 0 : 1;
        if (ac !== bc) return ac - bc;
        const ar = utilRoleInFamily(a) === 'upcoming' ? 1 : 0;
        const br = utilRoleInFamily(b) === 'upcoming' ? 1 : 0;
        if (ar !== br) return ar - br;
        return (b.startDate || b.lastPaid || '').localeCompare(a.startDate || a.lastPaid || '');
      });

      const active = activeUtilities();
      const monthEst = active.reduce((s, u) => {
        const amt = Number(u.amount) || 0;
        const days = utilDays(u);
        if (isPrepaidCycle(u.cycle) && days) return s + amt * 30 / days;
        return s + amt / cycleMonths(u.cycle);
      }, 0);
      const next = [...active].filter(u => u.nextDue).sort((a, b) => a.nextDue.localeCompare(b.nextDue))[0];

      document.getElementById('utilStats').innerHTML = `
        <div class="card stat-card"><div class="label">Active bills</div><div class="value">${active.length}</div><div class="sub">${money(Math.round(monthEst))} / month est.</div></div>
        <div class="card stat-card"><div class="label">Next due</div><div class="value" style="font-size:20px">${next ? formatDate(next.nextDue) : '—'}</div><div class="sub">${next ? esc(next.name) + ' · ' + money(next.amount) : 'None scheduled'}</div></div>
        <div class="card stat-card"><div class="label">Due in 7 days</div><div class="value">${utilSoonCount()}</div><div class="sub">including overdue</div></div>
      `;

      document.getElementById('utilitiesList').innerHTML = tableOrEmpty(list.length ? `
        <table><thead><tr><th>Bill</th><th>Amount</th><th>Start</th><th>Expires</th><th>Status</th><th></th></tr></thead>
        <tbody>${list.map(u => {
          const st = utilPayStatus(u);
          const paused = u.status === 'paused';
          const stopped = u.status === 'stopped';
          const ended = u.status === 'ended';
          const role = utilRoleInFamily(u);
          const alreadyRenewed = utilFamilySiblings(u).some(x => utilRoleInFamily(x) === 'upcoming');
          const current = isCurrentUtil(u);
          return `<tr class="${current ? 'util-current' : 'util-past'}">
            <td><strong>${esc(u.name)}</strong></td>
            <td class="amount">${money(u.amount)}</td>
            <td>${formatDate(utilStart(u))}</td>
            <td>${stopped ? '—' : formatDate(u.nextDue)}</td>
            <td><span class="pill ${st.pill}">${esc(st.label)}</span>${alreadyRenewed ? ' <span class="pill pill-muted" style="margin-left:6px">Renewed ✓</span>' : ''}</td>
            ${actionBtns('utility', u.id,
              (paused || ended || role !== 'current' || alreadyRenewed ? '' : `<button class="btn btn-ok btn-sm" onclick="openUtilRenew('${u.id}')">Renew</button>`) +
              (utilExpense(u)
                ? `<button class="btn btn-ghost btn-sm" onclick="revertUtilExpense('${u.id}')">Undo</button>`
                : `<button class="btn btn-ok btn-sm" onclick="pushUtilToExpense('${u.id}')">Expense</button>`))}
          </tr>`;
        }).join('')}</tbody></table>` : '', 'No utility bills yet — add internet, mobile, or EB');
    }

    function utilSoonCount() {
      return activeUtilities().filter(u => {
        const d = daysUntil(u.nextDue);
        return d !== null && d <= 7;
      }).length;
    }

    let subCatTab = 'Entertainment';

    function setSubCat(cat) {
      subCatTab = cat === 'Education' ? 'Education' : 'Entertainment';
      const ent = document.getElementById('subTabEnt');
      const edu = document.getElementById('subTabEdu');
      if (ent) ent.classList.toggle('active', subCatTab === 'Entertainment');
      if (edu) edu.classList.toggle('active', subCatTab === 'Education');
      render();
    }

    function renderSubs() {
      const filter = document.getElementById('subFilter').value;
      const catFilter = subCatTab;
      let list = [...data.subscriptions];
      if (filter === 'active') list = list.filter(s => isCurrentSub(s));
      if (filter === 'history') list = list.filter(s => s.status === 'ended');
      if (filter === 'paused') list = list.filter(s => s.status === 'paused');
      if (filter === 'stopped') list = list.filter(s => s.status === 'stopped');
      list = list.filter(s => (s.category || 'Entertainment') === catFilter);
      list.sort((a, b) => {
        const ac = isCurrentSub(a) ? 0 : 1;
        const bc = isCurrentSub(b) ? 0 : 1;
        if (ac !== bc) return ac - bc;
        return (b.startDate || b.lastPaid || '').localeCompare(a.startDate || a.lastPaid || '');
      });

      document.getElementById('subsList').innerHTML = tableOrEmpty(list.length ? `
        <table><thead><tr><th>Service</th><th>Amount</th><th>Last paid</th><th>Next due</th><th>Status</th><th></th></tr></thead>
        <tbody>${list.map(s => {
          const paused = s.status === 'paused';
          const stopped = s.status === 'stopped';
          const ended = s.status === 'ended';
          const oneTime = isOneTimeSub(s.cycle);
          return `<tr class="${ended ? 'util-past' : ''}">
            <td><strong>${esc(s.name)}</strong></td>
            <td class="amount">${money(s.amount)}</td>
            <td>${formatDate(s.lastPaid)}</td>
            <td>${oneTime || stopped || ended ? '—' : formatDate(s.nextDue)}</td>
            <td>${ended ? '<span class="pill pill-muted">Past cycle</span>'
              : stopped ? '<span class="pill pill-muted">Stopped</span>'
              : paused ? '<span class="pill pill-muted">Paused</span>'
              : oneTime ? '<span class="pill pill-info">One-time</span>'
              : daysUntil(s.nextDue) < 0 ? '<span class="pill pill-low">Overdue</span>'
              : '<span class="pill pill-ok">Active</span>'}</td>
            ${actionBtns('sub', s.id,
              (paused || oneTime || ended ? '' : `<button class="btn btn-ok btn-sm" onclick="openSubRenew('${s.id}')">Renew</button>`) +
              (subExpense(s)
                ? `<button class="btn btn-ghost btn-sm" onclick="revertSubExpense('${s.id}')">Undo</button>`
                : `<button class="btn btn-ok btn-sm" onclick="pushSubToExpense('${s.id}')">Expense</button>`))}
          </tr>`;
        }).join('')}</tbody></table>` : '', catFilter === 'Education' ? 'No education subscriptions yet' : 'No subscriptions yet');
    }

    function renderExpenses() {
      const ym = document.getElementById('expenseMonth').value || currentMonth();
      const catSel = document.getElementById('expenseCat');
      const subSel = document.getElementById('expenseSubCat');
      const modeSel = document.getElementById('expenseMode');
      const cats = [...new Set([...categoryList(), ...data.expenses.map(e => e.category).filter(Boolean)])];
      const current = catSel.value;
      catSel.innerHTML = '<option value="">All categories</option>' + cats.map(c =>
        `<option ${c === current ? 'selected' : ''}>${esc(c)}</option>`).join('');

      const monthList = expensesInMonth(ym);
      const subSource = catSel.value
        ? monthList.filter(e => e.category === catSel.value)
        : monthList;
      const subcats = [...new Set(subSource.map(e => e.subcategory).filter(Boolean))].sort();
      const currentSub = subSel.value;
      subSel.innerHTML = '<option value="">All subcategories</option>' + subcats.map(s =>
        `<option ${s === currentSub ? 'selected' : ''}>${esc(s)}</option>`).join('');
      subSel.disabled = subcats.length === 0;

      const modes = [...new Set([
        ...paymentModeList(),
        ...monthList.map(e => expensePaymentMode(e))
      ])];
      const currentMode = modeSel.value;
      modeSel.innerHTML = '<option value="">All payment modes</option>' + modes.map(m =>
        `<option ${m === currentMode ? 'selected' : ''}>${esc(m)}</option>`).join('');

      let list = monthList;
      if (catSel.value) list = list.filter(e => e.category === catSel.value);
      if (subSel.value) list = list.filter(e => e.subcategory === subSel.value);
      if (modeSel.value) list = list.filter(e => expensePaymentMode(e) === modeSel.value);
      list.sort((a, b) => (b.date || '').localeCompare(a.date || ''));
      const total = list.reduce((s, e) => s + (Number(e.amount) || 0), 0);
      const byCat = {};
      list.forEach(e => {
        const k = e.category || 'Other';
        byCat[k] = (byCat[k] || 0) + (Number(e.amount) || 0);
      });
      const top = Object.entries(byCat).sort((a, b) => b[1] - a[1])[0];
      const byMode = expensesByPaymentMode(monthList);
      const topMode = byMode[0];

      document.getElementById('expenseStats').innerHTML = `
        <div class="card stat-card"><div class="label">Month total</div><div class="value">${money(total)}</div><div class="sub">${list.length} entries${modeSel.value || catSel.value || subSel.value ? ' · filtered' : ''}</div></div>
        <div class="card stat-card"><div class="label">Top category</div><div class="value" style="font-size:20px">${top ? esc(top[0]) : '—'}</div><div class="sub">${top ? money(top[1]) : ''}</div></div>
        <div class="card stat-card"><div class="label">Top payment mode</div><div class="value" style="font-size:20px">${topMode ? esc(topMode.label) : '—'}</div><div class="sub">${topMode ? money(topMode.value) : ''}</div></div>
      `;

      const modeCard = document.getElementById('expenseModeCard');
      const modeBreakdown = expensesByPaymentMode(monthList);
      const modeMonthTotal = monthList.reduce((s, e) => s + (Number(e.amount) || 0), 0);
      if (modeCard) {
        modeCard.style.display = modeBreakdown.length ? '' : 'none';
        document.getElementById('expenseModeBreakdown').innerHTML = hBars(modeBreakdown, { total: modeMonthTotal });
        wireChartTooltips(modeCard);
      }

      document.getElementById('expensesList').innerHTML = tableOrEmpty(list.length ? `
        <table><thead><tr><th>Date</th><th>Category</th><th>Subcategory</th><th>What</th><th>Mode</th><th>Amount</th><th></th></tr></thead>
        <tbody>${list.map(e => `
          <tr>
            <td>${formatDate(e.date)}</td>
            <td><span class="pill pill-info">${esc(e.category || 'Other')}</span></td>
            <td>${e.subcategory ? esc(e.subcategory) : '<span class="muted">—</span>'}</td>
            <td><strong>${esc(e.title)}</strong></td>
            <td>${e.paymentMode ? `<span class="pill pill-muted">${esc(e.paymentMode)}</span>` : '<span class="muted">—</span>'}</td>
            <td class="amount amount-out">${money(e.amount)}</td>
            ${actionBtns('expense', e.id)}
          </tr>`).join('')}</tbody></table>` : '', 'No expenses in this month');
    }

    function monthLabel(ym) {
      const [y, m] = (ym || '').split('-');
      if (!y || !m) return ym || '—';
      return new Date(Number(y), Number(m) - 1, 1).toLocaleDateString('en-IN', { month: 'short', year: '2-digit' });
    }

    function lastNMonths(n) {
      const out = [];
      const d = new Date(todayKey() + 'T00:00:00');
      d.setDate(1);
      for (let i = n - 1; i >= 0; i--) {
        const x = new Date(d);
        x.setMonth(d.getMonth() - i);
        out.push(`${x.getFullYear()}-${String(x.getMonth() + 1).padStart(2, '0')}`);
      }
      return out;
    }

    function niceMax(n) {
      if (n <= 0) return 1;
      const mag = Math.pow(10, Math.floor(Math.log10(n)));
      const nrm = n / mag;
      const nice = nrm <= 1 ? 1 : nrm <= 2 ? 2 : nrm <= 5 ? 5 : 10;
      return nice * mag;
    }

    function compactMoney(n) {
      const v = Number(n) || 0;
      if (v >= 100000) return `${Math.round(v / 1000)}k`;
      if (v >= 1000) return `${(v / 1000).toFixed(v >= 10000 ? 0 : 1)}k`;
      return String(Math.round(v));
    }

    function chartTipText(label, value, extra) {
      const pct = extra && extra.total ? ` · ${Math.round(value / extra.total * 100)}%` : '';
      return `${label}: ${money(value)}${pct}`;
    }

    function wireChartTooltips(root) {
      const tip = document.getElementById('chartTooltip');
      if (!tip) return;
      (root || document).querySelectorAll('[data-chart-tip]').forEach(el => {
        if (el.dataset.tipWired) return;
        el.dataset.tipWired = '1';
        el.addEventListener('mouseenter', () => {
          tip.textContent = el.getAttribute('data-chart-tip') || '';
          tip.classList.add('show');
        });
        el.addEventListener('mousemove', e => {
          tip.style.left = `${e.clientX + 12}px`;
          tip.style.top = `${e.clientY + 12}px`;
        });
        el.addEventListener('mouseleave', () => tip.classList.remove('show'));
      });
    }

    function svgBarChart(items, opts = {}) {
      const width = opts.width || 720;
      const height = opts.height || 260;
      const padL = 48;
      const padR = 12;
      const padT = 16;
      const padB = 36;
      const max = niceMax(Math.max(0, ...items.map(i => i.value)));
      const innerW = width - padL - padR;
      const innerH = height - padT - padB;
      const gap = items.length > 20 ? 2 : items.length > 12 ? 4 : 8;
      const barW = items.length ? Math.max(4, (innerW - gap * (items.length + 1)) / items.length) : 0;
      const ticks = 4;
      const grid = [];
      for (let t = 0; t <= ticks; t++) {
        const val = max * (1 - t / ticks);
        const y = padT + innerH * (t / ticks);
        grid.push(`<line class="chart-grid" x1="${padL}" y1="${y}" x2="${width - padR}" y2="${y}" />
          <text class="axis" x="${padL - 8}" y="${y + 4}" text-anchor="end">${esc(compactMoney(val))}</text>`);
      }
      const bars = items.map((item, i) => {
        const h = max ? (item.value / max) * innerH : 0;
        const x = padL + gap + i * (barW + gap);
        const y = padT + innerH - h;
        const showLabel = items.length <= 14 || i % Math.ceil(items.length / 12) === 0 || i === items.length - 1;
        const tip = chartTipText(item.label, item.value);
        return `<rect class="bar chart-tip-target${item.alt ? ' alt' : ''}" x="${x}" y="${y}" width="${barW}" height="${Math.max(h, item.value ? 2 : 0)}" rx="3" data-chart-tip="${esc(tip)}">
            <title>${esc(tip)}</title>
          </rect>
          ${showLabel ? `<text class="axis" x="${x + barW / 2}" y="${height - 12}" text-anchor="middle">${esc(item.short || item.label)}</text>` : ''}`;
      }).join('');
      return `<svg class="chart-svg" viewBox="0 0 ${width} ${height}" role="img">${grid.join('')}${bars}</svg>`;
    }

    function hBars(items, opts = {}) {
      const max = Math.max(1, ...items.map(i => i.value));
      const total = opts.total || items.reduce((s, i) => s + i.value, 0);
      if (!items.length) return '<div class="empty">No data for this month</div>';
      return items.map(i => {
        const tip = chartTipText(i.label, i.value, { total });
        const active = opts.activeLabel && opts.activeLabel === i.label ? ' active' : '';
        const catAttr = opts.clickable ? ` data-graph-cat="${esc(i.label)}"` : '';
        return `
        <div class="hbar-row chart-tip-target${active}${opts.clickable ? ' clickable' : ''}" data-chart-tip="${esc(tip)}"${catAttr}>
          <span>${esc(i.label)}</span>
          <div class="hbar-track"><div class="hbar-fill" style="width:${Math.max(2, (i.value / max) * 100)}%"></div></div>
          <span class="amount">${money(i.value)}</span>
        </div>`;
      }).join('');
    }

    function wireGraphCatBars() {
      const el = document.getElementById('chartCategory');
      if (!el || el.dataset.catWired) return;
      el.dataset.catWired = '1';
      el.addEventListener('click', e => {
        const row = e.target.closest('[data-graph-cat]');
        if (!row) return;
        const cat = row.getAttribute('data-graph-cat');
        setGraphCatFocus(graphCatFocus === cat ? '' : cat);
      });
    }

    function renderGraphs() {
      const monthEl = document.getElementById('graphMonth');
      if (!monthEl.value) monthEl.value = currentMonth();
      const ym = monthEl.value || currentMonth();
      const monthList = expensesInMonth(ym);
      const monthTotal = monthList.reduce((s, e) => s + (Number(e.amount) || 0), 0);
      const months = lastNMonths(12);
      const monthly = months.map(m => ({
        label: monthLabel(m),
        short: monthLabel(m).replace(' ', '\u00A0'),
        value: expensesInMonth(m).reduce((s, e) => s + (Number(e.amount) || 0), 0),
        alt: m === ym
      }));
      const yearTotal = monthly.reduce((s, i) => s + i.value, 0);
      const byCat = {};
      monthList.forEach(e => {
        const k = e.category || 'Other';
        byCat[k] = (byCat[k] || 0) + (Number(e.amount) || 0);
      });
      const catItems = Object.entries(byCat)
        .sort((a, b) => b[1] - a[1])
        .map(([label, value]) => ({ label, value }));
      if (graphCatFocus && !byCat[graphCatFocus]) graphCatFocus = '';
      const catSel = document.getElementById('graphCat');
      if (catSel) {
        catSel.innerHTML = '<option value="">All categories</option>' + catItems.map(c =>
          `<option value="${esc(c.label)}" ${c.label === graphCatFocus ? 'selected' : ''}>${esc(c.label)}</option>`).join('');
      }
      const focusedList = graphCatFocus
        ? monthList.filter(e => (e.category || 'Other') === graphCatFocus)
        : monthList;
      const modeItems = expensesByPaymentMode(focusedList);
      const modeTotal = focusedList.reduce((s, e) => s + (Number(e.amount) || 0), 0);
      const days = daysInMonth(ym);
      const dailyMap = {};
      monthList.forEach(e => {
        const day = (e.date || '').slice(8, 10);
        if (!day) return;
        dailyMap[day] = (dailyMap[day] || 0) + (Number(e.amount) || 0);
      });
      const daily = Array.from({ length: days }, (_, i) => {
        const d = String(i + 1).padStart(2, '0');
        return { label: `Day ${i + 1}`, short: String(i + 1), value: dailyMap[d] || 0 };
      });
      const peak = daily.reduce((a, b) => b.value > a.value ? b : a, { value: 0, short: '—' });

      document.getElementById('graphStats').innerHTML = `
        <div class="card stat-card"><div class="label">Selected month</div><div class="value">${money(monthTotal)}</div><div class="sub">${monthList.length} expenses · ${monthLabel(ym)}</div></div>
        <div class="card stat-card"><div class="label">Last 12 months</div><div class="value">${money(yearTotal)}</div><div class="sub">${money(Math.round(yearTotal / 12))} avg / month</div></div>
        <div class="card stat-card"><div class="label">Peak day</div><div class="value">${peak.value ? money(peak.value) : '—'}</div><div class="sub">${peak.value ? 'Day ' + peak.short : 'No spend yet'}</div></div>
      `;
      document.getElementById('chartMonthly').innerHTML = monthly.some(i => i.value)
        ? svgBarChart(monthly)
        : '<div class="empty">Add expenses to see monthly bars</div>';
      document.getElementById('chartCatSub').textContent = `${monthLabel(ym)} · click a category to see its payment mode split`;
      document.getElementById('chartModeSub').textContent = graphCatFocus
        ? `${graphCatFocus} · ${monthLabel(ym)} · ${money(modeTotal)}`
        : `${monthLabel(ym)} · all categories`;
      document.getElementById('chartDailySub').textContent = monthLabel(ym);
      document.getElementById('chartCategory').innerHTML = hBars(catItems, {
        clickable: true,
        activeLabel: graphCatFocus,
        total: monthTotal
      });
      document.getElementById('chartPaymentMode').innerHTML = modeItems.length
        ? hBars(modeItems, { total: modeTotal })
        : `<div class="empty">${graphCatFocus ? 'No payment mode data for ' + esc(graphCatFocus) : 'No payment mode data this month'}</div>`;
      document.getElementById('chartDaily').innerHTML = monthList.length
        ? svgBarChart(daily)
        : '<div class="empty">No daily spend this month</div>';
      wireGraphCatBars();
      wireChartTooltips(document.getElementById('view-graphs'));
    }

    function warrantyStatus(p) {
      if (!p.warrantyUntil) return null;
      const d = daysUntil(p.warrantyUntil);
      if (d < 0) return { pill: 'pill-low', label: 'Expired' };
      if (d === 0) return { pill: 'pill-warn', label: 'Expires today' };
      if (d <= 30) return { pill: 'pill-warn', label: `${d}d left` };
      return { pill: 'pill-ok', label: 'In warranty' };
    }

    function docStatus(d) {
      if (!d.expiryDate) return { pill: 'pill-muted', label: 'No expiry set' };
      const days = daysUntil(d.expiryDate);
      if (days < 0) return { pill: 'pill-low', label: 'Expired' };
      if (days === 0) return { pill: 'pill-warn', label: 'Expires today' };
      if (days <= 30) return { pill: 'pill-warn', label: `Expires in ${days}d` };
      if (days <= 60) return { pill: 'pill-info', label: `Expires in ${days}d` };
      return { pill: 'pill-ok', label: 'Active' };
    }

    function docSourceId(d) {
      return `document:${d.id}`;
    }

    function docExpense(d) {
      if (!d) return;
      const sid = docSourceId(d);
      return (data.expenses || []).find(e => e.sourceId === sid);
    }

    function docExpensePayload(d) {
      return {
        title: `${d.name || d.type} (${d.type})`,
        amount: d.amount,
        date: d.issueDate || todayKey(),
        category: 'Bills',
        notes: [d.number ? `No. ${d.number}` : '', d.provider, d.notes].filter(Boolean).join(' · '),
        sourceId: docSourceId(d)
      };
    }

    function pushDocToExpense(id) {
      const d = (data.documents || []).find(x => x.id === id);
      if (!d) return;
      if (docExpense(d)) {
        toast('Already in expenses');
        return;
      }
      if (!addExpenseFromPayment(docExpensePayload(d))) {
        toast('Add an amount first');
        return;
      }
      save();
      toast('Added to expenses');
    }

    function revertDocExpense(id) {
      const d = (data.documents || []).find(x => x.id === id);
      const e = docExpense(d);
      if (!e) {
        toast('Not in expenses');
        return;
      }
      data.expenses = data.expenses.filter(x => x.id !== e.id);
      save();
      toast('Removed from expenses');
    }

    function syncDocExpense(d) {
      const e = docExpense(d);
      if (!e) return;
      const payload = docExpensePayload(d);
      e.title = payload.title;
      e.amount = Number(payload.amount) || 0;
      e.date = payload.date;
      e.category = payload.category;
      e.notes = payload.notes;
    }

    function renderDocuments() {
      const filter = document.getElementById('docFilter')?.value || 'all';
      let list = [...(data.documents || [])];
      if (filter === 'soon') list = list.filter(d => { const days = daysUntil(d.expiryDate); return days !== null && days >= 0 && days <= 30; });
      if (filter === 'expired') list = list.filter(d => daysUntil(d.expiryDate) < 0);
      list.sort((a, b) => (a.expiryDate || '9999').localeCompare(b.expiryDate || '9999'));

      const soonCount = (data.documents || []).filter(d => { const days = daysUntil(d.expiryDate); return days !== null && days <= 30; }).length;
      const badge = document.getElementById('docsBadge');
      if (badge) {
        badge.textContent = soonCount;
        badge.classList.toggle('show', soonCount > 0);
      }

      document.getElementById('documentsList').innerHTML = tableOrEmpty(list.length ? `
        <table><thead><tr><th>Name</th><th>Type</th><th>Number</th><th>Expires</th><th>Status</th></tr></thead>
        <tbody>${list.map(d => {
          const st = docStatus(d);
          return `<tr>
            <td><strong>${esc(d.name || d.type)}</strong></td>
            <td>${esc(d.type)}</td>
            <td>${d.number ? esc(d.number) : '<span class="muted">—</span>'}</td>
            <td>${formatDate(d.expiryDate)}</td>
            <td><span class="pill ${st.pill}">${esc(st.label)}</span></td>
            ${actionBtns('document', d.id, docExpense(d)
              ? `<button class="btn btn-ghost btn-sm" onclick="revertDocExpense('${d.id}')">Undo</button>`
              : `<button class="btn btn-ok btn-sm" onclick="pushDocToExpense('${d.id}')">Expense</button>`)}
          </tr>`;
        }).join('')}</tbody></table>` : '', 'No insurance or documents added yet');
    }

    function purchaseReturnStatus(p) {
      if (!p.returnStatus || p.returnStatus === 'kept') return null;
      if (p.returnStatus === 'refunded') return { pill: 'pill-ok', label: `Refunded${p.refundAmount ? ' · ' + money(p.refundAmount) : ''}` };
      return { pill: 'pill-warn', label: 'Refund pending' };
    }

    function syncPurchaseRefund(p) {
      const sid = `refund:${p.id}`;
      const existing = (data.expenses || []).find(e => e.sourceId === sid);
      if (p.returnStatus === 'refunded' && Number(p.refundAmount) > 0) {
        if (existing) {
          existing.title = `Refund: ${p.title}`;
          existing.amount = -Number(p.refundAmount);
          existing.date = p.refundDate || todayKey();
        } else {
          addExpenseFromPayment({
            title: `Refund: ${p.title}`,
            amount: -Number(p.refundAmount),
            date: p.refundDate || todayKey(),
            category: 'Shopping',
            notes: 'Refund received',
            sourceId: sid
          });
        }
      } else if (existing) {
        data.expenses = data.expenses.filter(e => e.id !== existing.id);
      }
    }

    function markPurchaseReturned(id) {
      const p = (data.purchases || []).find(x => x.id === id);
      if (!p) return;
      p.returnStatus = 'pending';
      p.returnDate = todayKey();
      if (!p.refundAmount) p.refundAmount = p.amount;
      save();
      toast('Marked as returned — refund pending');
    }

    function markPurchaseRefunded(id) {
      const p = (data.purchases || []).find(x => x.id === id);
      if (!p) return;
      p.returnStatus = 'refunded';
      p.refundDate = todayKey();
      if (!p.refundAmount) p.refundAmount = p.amount;
      syncPurchaseRefund(p);
      save();
      toast('Marked as refunded');
    }

    function renderPurchases() {
      const list = [...data.purchases].sort((a, b) => (b.date || '').localeCompare(a.date || ''));
      document.getElementById('purchasesList').innerHTML = tableOrEmpty(list.length ? `
        <table><thead><tr><th>Date</th><th>Item</th><th>Amount</th><th>Warranty</th><th>Return</th><th></th></tr></thead>
        <tbody>${list.map(p => {
          const ws = warrantyStatus(p);
          const rs = purchaseReturnStatus(p);
          const returnBtn = !p.returnStatus || p.returnStatus === 'kept'
            ? `<button class="btn btn-ghost btn-sm" onclick="markPurchaseReturned('${p.id}')">Returned?</button>`
            : p.returnStatus === 'pending'
              ? `<button class="btn btn-ok btn-sm" onclick="markPurchaseRefunded('${p.id}')">Mark refunded</button>`
              : '';
          return `<tr>
            <td>${formatDate(p.date)}</td>
            <td><strong>${esc(p.title)}</strong></td>
            <td class="amount">${money(p.amount)}</td>
            <td>${ws
              ? `<span class="pill ${ws.pill}">${ws.label}</span><div class="muted">till ${formatDate(p.warrantyUntil)}</div>`
              : '<span class="muted">No warranty</span>'}</td>
            <td>${rs ? `<span class="pill ${rs.pill}">${esc(rs.label)}</span>` : '<span class="muted">—</span>'}</td>
            ${actionBtns('purchase', p.id, returnBtn + (purchaseExpense(p)
              ? `<button class="btn btn-ghost btn-sm" onclick="revertPurchaseExpense('${p.id}')">Undo</button>`
              : `<button class="btn btn-ok btn-sm" onclick="pushPurchaseToExpense('${p.id}')">Expense</button>`))}
          </tr>`;
        }).join('')}</tbody></table>` : '', 'No purchases logged yet');
    }

    function ordinal(n) {
      n = Number(n);
      if (!n) return '';
      const s = ['th', 'st', 'nd', 'rd'], v = n % 100;
      return n + (s[(v - 20) % 10] || s[v] || s[0]);
    }

    function agreementStatus(r) {
      if (!r.agreementEnd) return null;
      const d = daysUntil(r.agreementEnd);
      if (d < 0) return { pill: 'pill-low', label: 'Expired', days: d };
      if (d === 0) return { pill: 'pill-warn', label: 'Expires today', days: d };
      if (d <= 30) return { pill: 'pill-warn', label: `Expires in ${d}d`, days: d };
      if (d <= 60) return { pill: 'pill-info', label: `Expires in ${d}d`, days: d };
      return { pill: 'pill-ok', label: 'Active', days: d };
    }

    function rentPaymentsFor(rid) {
      return (data.rentPayments || []).filter(p => p.rentalId === rid).sort((a, b) => (b.month || '').localeCompare(a.month || ''));
    }

    function renderRentals() {
      const ym = currentMonth();
      const list = [...(data.rentals || [])];
      list.sort((a, b) => {
        const av = a.status === 'vacant' ? 1 : 0;
        const bv = b.status === 'vacant' ? 1 : 0;
        if (av !== bv) return av - bv;
        return (a.agreementEnd || '9999').localeCompare(b.agreementEnd || '9999');
      });
      const active = list.filter(r => r.status !== 'vacant');
      const paidThis = active.filter(r => rentMonthStatus(r).paid).length;
      const nextExp = [...list].filter(r => r.agreementEnd).sort((a, b) => a.agreementEnd.localeCompare(b.agreementEnd))[0];
      const expSoon = nextExp ? daysUntil(nextExp.agreementEnd) <= 30 : false;

      document.getElementById('rentalStats').innerHTML = `
        <div class="card stat-card"><div class="label">Flats rented</div><div class="value">${active.length}</div><div class="sub">${list.length - active.length} vacant</div></div>
        <div class="card stat-card"><div class="label">Rent collected</div><div class="value">${paidThis} / ${active.length}</div><div class="sub">current billing cycle</div></div>
        <div class="card stat-card ${expSoon ? 'alert' : ''}"><div class="label">Next agreement expiry</div><div class="value" style="font-size:20px">${nextExp ? formatDate(nextExp.agreementEnd) : '—'}</div><div class="sub">${nextExp ? esc(nextExp.title) + (expSoon ? ' · ' + agreementStatus(nextExp).label : '') : 'No agreements'}</div></div>
      `;

      document.getElementById('rentalsList').innerHTML = tableOrEmpty(list.length ? `
        <table><thead><tr><th>Flat</th><th>Tenant</th><th>Collection</th><th>Agreement</th><th>Rent status</th><th></th></tr></thead>
        <tbody>${list.map(r => {
          const ag = agreementStatus(r);
          const vacant = r.status === 'vacant';
          const rs = rentMonthStatus(r);
          const timing = r.rentTiming || 'upfront';
          const subLine = [r.phone, r.rentAmount ? money(r.rentAmount) : ''].filter(Boolean).join(' · ');
          return `<tr>
            <td><strong>${esc(r.title)}</strong></td>
            <td>${esc(r.tenant || '—')}${subLine ? `<div class="muted">${esc(subLine)}</div>` : ''}</td>
            <td><span class="pill ${timing === 'after' ? 'pill-info' : 'pill-muted'}">${esc(rentTimingLabel(timing))}</span>${!vacant ? `<div class="muted">due on the ${ordinal(r.dueDay || 1)}</div>` : ''}</td>
            <td>${ag
              ? `<span class="pill ${ag.pill}">${ag.label}</span><div class="muted">till ${formatDate(r.agreementEnd)}</div>`
              : '<span class="muted">—</span>'}</td>
            <td>${vacant ? '<span class="muted">—</span>'
              : `<span class="pill ${rs.pill}">${esc(rs.label)}</span>`}</td>
            ${actionBtns('rental', r.id, (!vacant && !rs.paid
              ? `<button class="btn btn-ok btn-sm" onclick="openRentPayment('${r.id}')">Mark received</button>` : ''))}
          </tr>`;
        }).join('')}</tbody></table>` : '', 'No rentals yet — add a flat you rent out');
    }

    function renderRentalDashboardBox() {
      const items = (data.rentals || [])
        .map(r => ({ r, st: agreementStatus(r) }))
        .filter(x => x.st && x.st.days <= 30)
        .sort((a, b) => a.st.days - b.st.days);
      const box = document.getElementById('rentalBox');
      if (box) box.style.display = items.length ? '' : 'none';
      document.getElementById('rentalAlerts').innerHTML = items.map(({ r, st }) => `
        <div class="alert-card ${st.days < 0 ? '' : 'warn'}">
          <div>
            <strong>${esc(r.title)}${r.tenant ? ' · ' + esc(r.tenant) : ''}</strong>
            <span>Agreement ${st.days < 0 ? `expired on ${formatDate(r.agreementEnd)}` : `ends in ${st.days}d · ${formatDate(r.agreementEnd)}`}${r.dueDay ? ` · ${rentTimingLabel(r.rentTiming || 'upfront')} · due on the ${ordinal(r.dueDay)}` : ''}</span>
          </div>
        </div>`).join('');
    }

    function renderCcDashboardBox() {
      const items = (data.creditCards || [])
        .map(c => ({ c, cycle: ccOpenCycle(c) }))
        .filter(x => !ccIsPaid(x.c.id, x.cycle.periodKey))
        .map(x => ({ ...x, left: daysUntil(x.cycle.dueDate) }))
        .filter(x => x.left !== null && x.left <= 14)
        .sort((a, b) => a.left - b.left);
      const box = document.getElementById('ccBox');
      if (box) box.style.display = items.length ? '' : 'none';
      document.getElementById('ccAlerts').innerHTML = items.map(({ c, cycle, left }) => `
        <div class="alert-card ${left < 0 ? '' : 'warn'}">
          <div style="flex:1">
            <strong>${esc(c.name)}</strong>
            <span>Due ${left < 0 ? `${Math.abs(left)}d overdue` : left === 0 ? 'today' : `in ${left}d`} · ${formatDate(cycle.dueDate)} · statement ${formatDate(cycle.statementDate)}</span>
          </div>
          <button class="btn btn-ok btn-sm" onclick="openCcPayment('${c.id}')">Mark paid</button>
          <button class="btn btn-ghost btn-sm" onclick="markCcNoDue('${c.id}')" title="Didn't use the card this cycle">No dues</button>
        </div>`).join('');
    }

    function ccStmtReviewed(cardId, periodKey) {
      return (data.ccStmtReviews || []).some(r => r.cardId === cardId && r.periodKey === periodKey);
    }

    function markStmtReviewed(cardId, periodKey) {
      if (!Array.isArray(data.ccStmtReviews)) data.ccStmtReviews = [];
      if (!ccStmtReviewed(cardId, periodKey)) {
        data.ccStmtReviews.push({ cardId, periodKey, reviewedOn: todayKey() });
      }
      save();
      toast('Statement marked reviewed');
    }

    function renderStmtReviewBox() {
      const items = (data.creditCards || [])
        .map(c => ({ c, cycle: ccOpenCycle(c) }))
        // Statement day has passed (show from the day AFTER it is generated),
        // it isn't already paid, and it hasn't been reviewed yet.
        .filter(x => {
          const sinceStmt = -daysUntil(x.cycle.statementDate);
          return sinceStmt >= 1
            && !ccIsPaid(x.c.id, x.cycle.periodKey)
            && !ccStmtReviewed(x.c.id, x.cycle.periodKey);
        })
        .map(x => ({ ...x, sinceStmt: -daysUntil(x.cycle.statementDate) }))
        .sort((a, b) => b.sinceStmt - a.sinceStmt);

      const box = document.getElementById('stmtBox');
      if (box) box.style.display = items.length ? '' : 'none';
      const el = document.getElementById('stmtAlerts');
      if (!el) return;
      el.innerHTML = items.map(({ c, cycle, sinceStmt }) => `
        <div class="alert-card warn">
          <div style="flex:1">
            <strong>${esc(c.name)}</strong>
            <span>Statement generated on ${formatDate(cycle.statementDate)} (${sinceStmt}d ago) · review needed · due ${formatDate(cycle.dueDate)}</span>
          </div>
          <button class="btn btn-ghost btn-sm" onclick="markStmtReviewed('${c.id}','${cycle.periodKey}')">Reviewed</button>
        </div>`).join('');
    }

    function renderCards() {
      const list = [...(data.creditCards || [])];
      const dueSoon = list.filter(c => {
        const cycle = ccOpenCycle(c);
        return !ccIsPaid(c.id, cycle.periodKey) && daysUntil(cycle.dueDate) !== null && daysUntil(cycle.dueDate) <= 7;
      }).length;
      const unpaid = list.filter(c => {
        const cycle = ccOpenCycle(c);
        return !ccIsPaid(c.id, cycle.periodKey);
      }).length;

      document.getElementById('ccStats').innerHTML = `
        <div class="card stat-card"><div class="label">Cards tracked</div><div class="value">${list.length}</div><div class="sub">${unpaid} with open dues</div></div>
        <div class="card stat-card ${dueSoon ? 'alert' : ''}"><div class="label">Due in 7 days</div><div class="value">${dueSoon}</div><div class="sub">unpaid statements</div></div>
        <div class="card stat-card"><div class="label">Payments logged</div><div class="value">${(data.ccPayments || []).length}</div><div class="sub">all time</div></div>
      `;

      document.getElementById('cardsList').innerHTML = tableOrEmpty(list.length ? `
        <table><thead><tr><th>Card</th><th>Billing period</th><th>Statement</th><th>Generated?</th><th>Due</th><th>Status</th><th></th></tr></thead>
        <tbody>${list.map(c => {
          const cycle = ccOpenCycle(c);
          const rec = ccPaymentRecord(c.id, cycle.periodKey);
          const paid = !!rec;
          const left = daysUntil(cycle.dueDate);
          return `<tr>
            <td><strong>${esc(c.name)}</strong></td>
            <td>${esc(cycle.billingLabel)}</td>
            <td>${formatDate(cycle.statementDate)}</td>
            <td>${(() => {
              const sd = daysUntil(cycle.statementDate);
              if (sd === null) return '<span class="muted">—</span>';
              if (sd > 0) return `<span class="pill pill-muted" title="Generates in ${sd} days">No</span>`;
              return `<span class="pill pill-ok" title="${sd === 0 ? 'Generated today' : 'Generated ' + (-sd) + ' days ago'}">Yes</span>`;
            })()}</td>
            <td>${formatDate(cycle.dueDate)}</td>
            <td>${paid
              ? (rec.noDue
                  ? `<span class="pill pill-muted">No dues · ${monthLabel(cycle.periodKey)}</span>`
                  : `<span class="pill pill-ok">Paid · ${monthLabel(cycle.periodKey)}</span>`)
              : left < 0 ? `<span class="pill pill-low">Overdue</span>`
              : left <= 7 ? `<span class="pill pill-warn">Due in ${left}d</span>`
              : `<span class="pill pill-info">Due ${formatDate(cycle.dueDate)}</span>`}</td>
            ${actionBtns('card', c.id, !paid ? `<button class="btn btn-ok btn-sm" onclick="openCcPayment('${c.id}')">Mark paid</button><button class="btn btn-ghost btn-sm" onclick="markCcNoDue('${c.id}')" title="Didn't use the card this cycle">No dues</button>` : '')}
          </tr>`;
        }).join('')}</tbody></table>` : '', 'No credit cards yet — add one to track billing cycles');
    }

    function renderBudget() {
      const monthEl = document.getElementById('budgetMonth');
      if (!monthEl.value) monthEl.value = currentMonth();
      const ym = monthEl.value || currentMonth();
      const cats = budgetCategories(ym);
      const plannedTotal = cats.reduce((s, c) => s + budgetPlanned(ym, c), 0);
      const actualTotal = cats.reduce((s, c) => s + budgetActual(ym, c), 0);
      const overCount = cats.filter(c => budgetPlanned(ym, c) > 0 && budgetActual(ym, c) > budgetPlanned(ym, c)).length;

      document.getElementById('budgetStats').innerHTML = `
        <div class="card stat-card"><div class="label">Planned</div><div class="value">${money(plannedTotal)}</div><div class="sub">${monthLabel(ym)}</div></div>
        <div class="card stat-card ${actualTotal > plannedTotal && plannedTotal > 0 ? 'alert' : ''}"><div class="label">Actual</div><div class="value">${money(actualTotal)}</div><div class="sub">${actualTotal > plannedTotal && plannedTotal > 0 ? money(actualTotal - plannedTotal) + ' over' : plannedTotal > actualTotal ? money(plannedTotal - actualTotal) + ' under' : 'on track'}</div></div>
        <div class="card stat-card ${overCount ? 'alert' : ''}"><div class="label">Over budget</div><div class="value">${overCount}</div><div class="sub">categories</div></div>
      `;

      const rows = cats.map(cat => {
        const planned = budgetPlanned(ym, cat);
        const actual = budgetActual(ym, cat);
        const diff = actual - planned;
        const pct = planned > 0 ? Math.round(actual / planned * 100) : 0;
        const over = planned > 0 && actual > planned;
        return `<tr>
          <td><strong>${esc(cat)}</strong></td>
          <td class="amount">${planned ? money(planned) : '<span class="muted">—</span>'}</td>
          <td class="amount amount-out">${money(actual)}</td>
          <td class="amount ${over ? 'amount-out' : ''}">${planned ? (diff > 0 ? '+' : '') + money(diff) : '—'}</td>
          <td>${planned ? `<span class="pill ${over ? 'pill-low' : pct >= 90 ? 'pill-warn' : 'pill-ok'}">${pct}%</span>` : '<span class="muted">—</span>'}</td>
        </tr>`;
      }).join('');

      document.getElementById('budgetList').innerHTML = tableOrEmpty(cats.length ? `
        <table><thead><tr><th>Category</th><th>Planned</th><th>Actual</th><th>Variance</th><th>Used</th></tr></thead>
        <tbody>${rows}</tbody></table>` : '', 'No categories yet — add a plan or log expenses');
    }

    function openBudgetEdit() {
      const ym = document.getElementById('budgetMonth')?.value || currentMonth();
      modalType = 'budget';
      editingId = ym;
      const cats = budgetCategories(ym);
      document.getElementById('modalContent').innerHTML = `
        <h2>Budget plan · ${esc(monthLabel(ym))}</h2>
        <p class="form-hint">Set planned amounts per category. Leave blank to skip.</p>
        ${cats.map(cat => `
          <div class="form-row" style="align-items:center;margin-bottom:8px">
            <div class="form-group" style="flex:1;margin:0"><label>${esc(cat)}</label>
              <input id="budget-${cat.replace(/\W/g, '_')}" type="number" min="0" step="1" value="${budgetPlanned(ym, cat) || ''}" placeholder="0" />
            </div>
            <div class="muted" style="min-width:90px;text-align:right">${money(budgetActual(ym, cat))} spent</div>
          </div>`).join('')}
        <div class="modal-actions">
          <button class="btn btn-ghost" onclick="closeModal()">Cancel</button>
          <button class="btn btn-primary" onclick="saveBudgetPlan()">Save plan</button>
        </div>`;
      document.getElementById('modalBackdrop').classList.add('show');
    }

    function saveBudgetPlan() {
      const ym = editingId;
      if (!ym) return;
      const cats = budgetCategories(ym);
      data.budgets = (data.budgets || []).filter(b => b.month !== ym);
      cats.forEach(cat => {
        const el = document.getElementById('budget-' + cat.replace(/\W/g, '_'));
        const planned = el ? parseFloat(el.value) : 0;
        if (Number.isFinite(planned) && planned > 0) {
          data.budgets.push({ id: uid(), month: ym, category: cat, planned });
        }
      });
      save();
      closeModal();
      toast('Budget plan saved');
    }

    function openCcPayment(id) {
      const c = (data.creditCards || []).find(x => x.id === id);
      if (!c) return;
      const cycle = ccOpenCycle(c);
      modalType = 'ccPayment';
      editingId = id;
      document.getElementById('modalContent').innerHTML = `
        <h2>Mark paid · ${esc(c.name)}</h2>
        <p class="form-hint">Statement ${formatDate(cycle.statementDate)} · due ${formatDate(cycle.dueDate)} · ${esc(cycle.billingLabel)}</p>
        <div class="form-row">
          <div class="form-group"><label>Statement month</label><input id="f-periodKey" type="month" value="${cycle.periodKey}" /></div>
          <div class="form-group"><label>Paid on</label>${dateInput('f-paidOn', todayKey())}</div>
        </div>
        <div class="modal-actions">
          <button class="btn btn-ghost" onclick="closeModal()">Cancel</button>
          <button class="btn btn-primary" onclick="saveCcPayment()">Save</button>
        </div>`;
      document.getElementById('modalBackdrop').classList.add('show');
      wireDatePickers();
    }

    function saveCcPayment() {
      const c = (data.creditCards || []).find(x => x.id === editingId);
      if (!c) return;
      const periodKey = val('f-periodKey');
      const paidOn = val('f-paidOn') || todayKey();
      if (!periodKey) {
        toast('Pick the statement month');
        return;
      }
      if (!Array.isArray(data.ccPayments)) data.ccPayments = [];
      const existing = data.ccPayments.find(p => p.cardId === c.id && p.periodKey === periodKey);
      if (existing) {
        existing.paidOn = paidOn;
      } else {
        data.ccPayments.push({ id: uid(), cardId: c.id, periodKey, paidOn });
      }
      save();
      closeModal();
      toast('Payment recorded');
    }

    function removeCcPayment(pid) {
      const p = (data.ccPayments || []).find(x => x.id === pid);
      if (!p) return;
      const cid = p.cardId;
      if (!confirm('Delete this payment entry?')) return;
      data.ccPayments = (data.ccPayments || []).filter(x => x.id !== pid);
      save();
      openView('card', cid);
      toast('Payment entry deleted');
    }

    function openRentPayment(id) {
      const r = (data.rentals || []).find(x => x.id === id);
      if (!r) return;
      modalType = 'rentPayment';
      editingId = id;
      document.getElementById('modalContent').innerHTML = `
        <h2>Rent received · ${esc(r.title)}</h2>
        <p class="form-hint">${esc(r.tenant || 'Tenant')} · ${rentTimingLabel(r.rentTiming || 'upfront')}</p>
        <div class="form-row">
          <div class="form-group"><label>For month</label><input id="f-payMonth" type="month" value="${rentTargetMonth(r)}" /></div>
          <div class="form-group"><label>Paid on</label>${dateInput('f-payOn', todayKey())}</div>
        </div>
        <div class="modal-actions">
          <button class="btn btn-ghost" onclick="closeModal()">Cancel</button>
          <button class="btn btn-primary" onclick="saveRentPayment()">Save</button>
        </div>`;
      document.getElementById('modalBackdrop').classList.add('show');
      wireDatePickers();
    }

    function saveRentPayment() {
      const r = (data.rentals || []).find(x => x.id === editingId);
      if (!r) return;
      const month = val('f-payMonth');
      const paidOn = val('f-payOn') || todayKey();
      if (!month) {
        toast('Pick the month');
        return;
      }
      if (!Array.isArray(data.rentPayments)) data.rentPayments = [];
      if (data.rentPayments.some(p => p.rentalId === r.id && p.month === month)) {
        toast('Already recorded for ' + monthLabel(month));
        return;
      }
      data.rentPayments.push({ id: uid(), rentalId: r.id, month, paidOn });
      save();
      closeModal();
      toast('Rent recorded · ' + monthLabel(month));
    }

    function removeRentPayment(pid) {
      const p = (data.rentPayments || []).find(x => x.id === pid);
      if (!p) return;
      const rid = p.rentalId;
      if (!confirm('Delete this rent entry?')) return;
      data.rentPayments = (data.rentPayments || []).filter(x => x.id !== pid);
      save();
      openView('rental', rid);
      toast('Rent entry deleted');
    }

    function renderReminders() {
      const filter = document.getElementById('remindFilter').value;
      let list = [...data.reminders];
      if (filter === 'open') list = list.filter(r => !r.done);
      if (filter === 'done') list = list.filter(r => r.done);
      list.sort((a, b) => (a.dueDate || '9999').localeCompare(b.dueDate || '9999'));

      document.getElementById('remindersList').innerHTML = tableOrEmpty(list.length ? `
        <table><thead><tr><th></th><th>Reminder</th><th>When</th><th></th></tr></thead>
        <tbody>${list.map(r => {
          return `<tr>
            <td><input type="checkbox" ${r.done ? 'checked' : ''} onchange="toggleReminder('${r.id}')" /></td>
            <td class="${r.done ? 'muted' : ''}"><strong>${esc(r.title)}</strong></td>
            <td>${formatDate(r.dueDate)}</td>
            ${actionBtns('reminder', r.id)}
          </tr>`;
        }).join('')}</tbody></table>` : '', 'No reminders yet');
    }

    let todoKindTab = 'todo';

    function setTodoKind(kind) {
      todoKindTab = kind === 'buy' ? 'buy' : kind === 'today' ? 'today' : 'todo';
      const task = document.getElementById('todoTabTask');
      const buy = document.getElementById('todoTabBuy');
      const today = document.getElementById('todoTabToday');
      if (task) task.classList.toggle('active', todoKindTab === 'todo');
      if (buy) buy.classList.toggle('active', todoKindTab === 'buy');
      if (today) today.classList.toggle('active', todoKindTab === 'today');
      const filterSel = document.getElementById('todoFilter');
      const addBtn = document.getElementById('todoAddBtn');
      if (filterSel) filterSel.style.display = todoKindTab === 'today' ? 'none' : '';
      if (addBtn) addBtn.style.display = todoKindTab === 'today' ? 'none' : '';
      render();
    }

    function renderTodos() {
      if (todoKindTab === 'today') return renderTodayTab();
      const filter = document.getElementById('todoFilter')?.value || 'open';
      let list = [...(data.todos || [])].filter(t => (t.kind || 'todo') === todoKindTab);
      if (filter === 'open') list = list.filter(t => !t.done);
      if (filter === 'done') list = list.filter(t => t.done);
      list.sort((a, b) => (a.dueDate || '9999').localeCompare(b.dueDate || '9999'));
      const isBuy = todoKindTab === 'buy';
      const empty = isBuy ? 'Nothing on the buy list yet' : 'No todos yet';

      document.getElementById('todosList').innerHTML = tableOrEmpty(list.length ? `
        <table><thead><tr><th></th><th>${isBuy ? 'Item' : 'Todo'}</th>${isBuy ? '<th>Est. amount</th>' : ''}<th>When</th><th></th></tr></thead>
        <tbody>${list.map(t => {
          return `<tr class="${t.done ? 'muted' : ''}">
            <td><input type="checkbox" ${t.done ? 'checked' : ''} onchange="toggleTodo('${t.id}')" /></td>
            <td><strong>${esc(t.title)}</strong></td>
            ${isBuy ? `<td class="amount">${t.amount ? money(t.amount) : '—'}</td>` : ''}
            <td>${formatDate(t.dueDate)}</td>
            ${actionBtns('todo', t.id)}
          </tr>`;
        }).join('')}</tbody></table>` : '', empty);
    }

    function renderTodayTab() {
      const events = upcomingEvents();
      const todayItems = events.filter(e => daysUntil(e.date) === 0 && !e.renewed);
      const overdueItems = events.filter(e => daysUntil(e.date) < 0 && !e.renewed);

      const section = (label, arr, cls) => {
        if (!arr.length) return '';
        return `
          <div class="section-title" style="margin:${cls === 'overdue-block' ? '0 0 8px' : '18px 0 8px'}">${esc(label)} (${arr.length})</div>
          ${arr.map(e => `
            <div class="upcoming-item">
              <div class="when ${cls}">${esc(e.kind)}</div>
              <div><strong>${esc(e.title)}</strong><span>${esc(e.sub)}</span></div>
            </div>
          `).join('')}`;
      };

      const html = section('Overdue', overdueItems, 'overdue') + section('Due today', todayItems, 'soon');

      document.getElementById('todosList').innerHTML = tableOrEmpty(html, 'Nothing due today \u2014 dues, reminders and payments will show up here on their due date');
    }

    function toggleTodo(id) {
      const t = (data.todos || []).find(x => x.id === id);
      if (!t) return;
      t.done = !t.done;
      save();
    }

    function collectionFor(type) {
      return {
        due: 'dues',
        tax: 'taxes',
        utility: 'utilities',
        sub: 'subscriptions',
        expense: 'expenses',
        purchase: 'purchases',
        rental: 'rentals',
        card: 'creditCards',
        document: 'documents',
        reminder: 'reminders',
        todo: 'todos'
      }[type];
    }

    function removeItem(type, id) {
      if (!confirm('Delete this entry?')) return;
      const key = collectionFor(type);
      let subFid;
      if (type === 'sub') {
        const s = data.subscriptions.find(x => x.id === id);
        subFid = s?.familyId || id;
      }
      data[key] = data[key].filter(x => x.id !== id);
      if (type === 'tax') data.expenses = (data.expenses || []).filter(e => e.sourceId !== taxSourceId(id));
      if (type === 'sub') {
        data.expenses = (data.expenses || []).filter(e => !String(e.sourceId || '').startsWith(`sub:${id}`));
        data.subRenewalLog = (data.subRenewalLog || []).filter(x => x.familyId !== subFid);
      }
      if (type === 'utility') data.expenses = (data.expenses || []).filter(e => !String(e.sourceId || '').startsWith(`utility:${id}`));
      if (type === 'purchase') data.expenses = (data.expenses || []).filter(e => e.sourceId !== `purchase:${id}` && e.sourceId !== `refund:${id}`);
      if (type === 'rental') data.rentPayments = (data.rentPayments || []).filter(p => p.rentalId !== id);
      if (type === 'card') data.ccPayments = (data.ccPayments || []).filter(p => p.cardId !== id);
      if (type === 'card') data.ccStmtReviews = (data.ccStmtReviews || []).filter(r => r.cardId !== id);
      if (type === 'document') data.expenses = (data.expenses || []).filter(e => e.sourceId !== `document:${id}`);
      save();
      toast('Deleted');
    }

    function taxSourceId(id) {
      return `tax:${id}`;
    }

    function taxExpense(id) {
      const sid = taxSourceId(id);
      return (data.expenses || []).find(e => e.sourceId === sid);
    }

    function taxExpensePayload(t) {
      return {
        title: t.title || t.type || 'Tax',
        amount: t.amount,
        date: t.paidOn || todayKey(),
        category: 'Tax',
        notes: [t.type, t.period, t.notes].filter(Boolean).join(' · '),
        sourceId: taxSourceId(t.id)
      };
    }

    function pushTaxToExpense(id) {
      const t = data.taxes.find(x => x.id === id);
      if (!t) return;
      if (taxExpense(id)) {
        toast('Already in expenses');
        return;
      }
      if (!addExpenseFromPayment(taxExpensePayload(t))) {
        toast('Add an amount first');
        return;
      }
      save();
      toast('Added to expenses');
    }

    function revertTaxExpense(id) {
      const e = taxExpense(id);
      if (!e) {
        toast('Not in expenses');
        return;
      }
      data.expenses = data.expenses.filter(x => x.id !== e.id);
      save();
      toast('Removed from expenses');
    }

    function syncTaxExpense(t) {
      const e = taxExpense(t.id);
      if (!e) return;
      const payload = taxExpensePayload(t);
      e.title = payload.title;
      e.amount = Number(payload.amount) || 0;
      e.date = payload.date;
      e.category = payload.category;
      e.notes = payload.notes;
    }

    function subPayDay(s) {
      return s.lastPaid || s.startDate || todayKey();
    }

    function subSourceId(s) {
      return `sub:${s.id}:${subPayDay(s)}`;
    }

    function subExpense(s) {
      if (!s) return;
      const sid = subSourceId(s);
      return (data.expenses || []).find(e => e.sourceId === sid);
    }

    function subExpensePayload(s) {
      return {
        title: s.name || 'Subscription',
        amount: s.amount,
        date: subPayDay(s),
        category: s.category || 'Entertainment',
        notes: [s.category, s.cycle, s.notes].filter(Boolean).join(' · '),
        sourceId: subSourceId(s)
      };
    }

    function pushSubToExpense(id) {
      const s = data.subscriptions.find(x => x.id === id);
      if (!s) return;
      if (subExpense(s)) {
        toast('Already in expenses');
        return;
      }
      if (!addExpenseFromPayment(subExpensePayload(s))) {
        toast('Add an amount first');
        return;
      }
      save();
      toast('Added to expenses');
    }

    function revertSubExpense(id) {
      const s = data.subscriptions.find(x => x.id === id);
      const e = subExpense(s);
      if (!e) {
        toast('Not in expenses');
        return;
      }
      data.expenses = data.expenses.filter(x => x.id !== e.id);
      save();
      toast('Removed from expenses');
    }

    function syncSubExpense(s) {
      const e = subExpense(s);
      if (!e) return;
      const payload = subExpensePayload(s);
      e.title = payload.title;
      e.amount = Number(payload.amount) || 0;
      e.date = payload.date;
      e.category = payload.category;
      e.notes = payload.notes;
    }

    function utilPayDay(u) {
      return u.lastPaid || utilStart(u) || todayKey();
    }

    function utilSourceId(u) {
      return `utility:${u.id}:${utilPayDay(u)}`;
    }

    function utilExpense(u) {
      if (!u) return;
      const sid = utilSourceId(u);
      return (data.expenses || []).find(e => e.sourceId === sid);
    }

    function utilExpensePayload(u) {
      return {
        title: u.name || 'Utility bill',
        amount: u.amount,
        date: utilPayDay(u),
        category: 'Bills',
        notes: [u.type, u.account].filter(Boolean).join(' · '),
        sourceId: utilSourceId(u)
      };
    }

    function pushUtilToExpense(id) {
      const u = (data.utilities || []).find(x => x.id === id);
      if (!u) return;
      if (utilExpense(u)) {
        toast('Already in expenses');
        return;
      }
      if (!addExpenseFromPayment(utilExpensePayload(u))) {
        toast('Add an amount first');
        return;
      }
      save();
      toast('Added to expenses');
    }

    function revertUtilExpense(id) {
      const u = (data.utilities || []).find(x => x.id === id);
      const e = utilExpense(u);
      if (!e) {
        toast('Not in expenses');
        return;
      }
      data.expenses = data.expenses.filter(x => x.id !== e.id);
      save();
      toast('Removed from expenses');
    }

    function syncUtilExpense(u) {
      const e = utilExpense(u);
      if (!e) return;
      const payload = utilExpensePayload(u);
      e.title = payload.title;
      e.amount = Number(payload.amount) || 0;
      e.date = payload.date;
      e.category = payload.category;
      e.notes = payload.notes;
    }

    function purchaseSourceId(p) {
      return `purchase:${p.id}`;
    }

    function purchaseExpense(p) {
      if (!p) return;
      const sid = purchaseSourceId(p);
      return (data.expenses || []).find(e => e.sourceId === sid);
    }

    function purchaseExpensePayload(p) {
      return {
        title: p.title || 'Purchase',
        amount: p.amount,
        date: p.date || todayKey(),
        category: 'Shopping',
        notes: [p.vendor, p.warrantyUntil ? `Warranty till ${formatDate(p.warrantyUntil)}` : '', p.notes].filter(Boolean).join(' · '),
        sourceId: purchaseSourceId(p)
      };
    }

    function pushPurchaseToExpense(id) {
      const p = (data.purchases || []).find(x => x.id === id);
      if (!p) return;
      if (purchaseExpense(p)) {
        toast('Already in expenses');
        return;
      }
      if (!addExpenseFromPayment(purchaseExpensePayload(p))) {
        toast('Add an amount first');
        return;
      }
      save();
      toast('Added to expenses');
    }

    function revertPurchaseExpense(id) {
      const p = (data.purchases || []).find(x => x.id === id);
      const e = purchaseExpense(p);
      if (!e) {
        toast('Not in expenses');
        return;
      }
      data.expenses = data.expenses.filter(x => x.id !== e.id);
      save();
      toast('Removed from expenses');
    }

    function syncPurchaseExpense(p) {
      const e = purchaseExpense(p);
      if (!e) return;
      const payload = purchaseExpensePayload(p);
      e.title = payload.title;
      e.amount = Number(payload.amount) || 0;
      e.date = payload.date;
      e.category = payload.category;
      e.notes = payload.notes;
    }

    function addExpenseFromPayment({ title, amount, date, category, subcategory, notes, sourceId }) {
      if (!Array.isArray(data.expenses)) data.expenses = [];
      const amt = Number(amount) || 0;
      if (!amt) return false;
      const day = date || todayKey();
      if (sourceId && data.expenses.some(e => e.sourceId === sourceId || String(e.sourceId || '').startsWith(sourceId + ':'))) return false;
      data.expenses.unshift({
        id: uid(),
        title,
        amount: amt,
        date: day,
        category: category || 'Bills',
        subcategory: subcategory || '',
        notes: notes || '',
        sourceId: sourceId || `pay:${uid()}`
      });
      return true;
    }

    function logUtilityPayment(u, paidDate) {
      const day = paidDate || todayKey();
      return addExpenseFromPayment({
        title: u.name,
        amount: u.amount,
        date: day,
        category: 'Bills',
        notes: [u.type, u.account].filter(Boolean).join(' · '),
        sourceId: `utility:${u.id}:${day}`
      });
    }

    function utilityExpenseOnDay(u, day) {
      const prefix = `utility:${u.id}:${day}`;
      return (data.expenses || []).some(e => {
        const sid = String(e.sourceId || '');
        if (sid === prefix || sid.startsWith(prefix + ':')) return true;
        return e.title === u.name && e.date === day && Number(e.amount) === Number(u.amount);
      });
    }

    function backfillUtilityExpenses() {
      let added = 0;
      (data.utilities || []).forEach(u => {
        const day = utilStart(u);
        if (day && logUtilityPayment(u, day)) added++;
      });
      if (added) save();
      return added;
    }

    function settleDue(id) {
      const d = data.dues.find(x => x.id === id);
      if (!d) return;
      d.status = 'paid';
      d.paidOn = todayKey();
      if (d.direction !== 'owed_to_me') {
        addExpenseFromPayment({
          title: d.title || 'Due paid',
          amount: d.amount,
          date: d.paidOn,
          category: 'Bills',
          notes: d.person ? `Paid to ${d.person}` : 'Due settled',
          sourceId: `due:${d.id}:${d.paidOn}`
        });
      }
      save();
      toast('Marked as paid');
    }

    function openSubRenew(id) {
      const s = data.subscriptions.find(x => x.id === id);
      if (!s) return;
      if (isOneTimeSub(s.cycle)) {
        toast('This is a one-time payment');
        return;
      }
      editingId = id;
      modalType = 'subRenew';
      const start = (s.nextDue && daysUntil(s.nextDue) >= 0) ? s.nextDue : todayKey();
      const paid = todayKey();
      const next = nextFromCycle(start, s.cycle || 'monthly');
      document.getElementById('modalContent').innerHTML = `
        <h2>Renew ${esc(s.name)}</h2>
        <p class="form-hint">${esc(s.category || 'Entertainment')} · ${esc(cycleLabel(s.cycle))} · ${money(s.amount)}</p>
        <div class="form-group"><label>Start date</label>${dateInput('f-startDate', start)}</div>
        <div class="form-group"><label>Payment made on</label>${dateInput('f-lastPaid', paid)}</div>
        <p class="form-hint" id="subRenewHint">${next ? `Next due will be ${formatDate(next)}` : 'Pick a start date to set next due.'}</p>
        <div class="modal-actions">
          <button class="btn btn-ghost" onclick="closeModal()">Cancel</button>
          ${s.status !== 'stopped' ? `<button class="btn btn-danger btn-sm" onclick="stopSubRenew()">Stop</button>` : ''}
          <button class="btn btn-primary" onclick="saveSubRenew()">Renew</button>
        </div>`;
      document.getElementById('modalBackdrop').classList.add('show');
      wireDatePickers();
      const startEl = document.getElementById('f-startDate');
      const hint = document.getElementById('subRenewHint');
      const updateHint = () => {
        if (!startEl?.value) {
          if (hint) hint.textContent = 'Pick a start date to set next due.';
          return;
        }
        const due = nextFromCycle(startEl.value, s.cycle || 'monthly');
        if (hint) hint.textContent = due ? `Next due will be ${formatDate(due)}` : '';
      };
      if (startEl) startEl.addEventListener('change', updateHint);
    }

    function saveSubRenew() {
      const s = data.subscriptions.find(x => x.id === editingId);
      if (!s) return;
      const start = val('f-startDate');
      const paid = val('f-lastPaid');
      if (!start) {
        toast('Pick a start date');
        return;
      }
      if (!paid) {
        toast('Pick the payment date');
        return;
      }
      if (s.lastPaid || s.startDate) {
        logSubRenewal(s);
        archiveSubOnRenew(s);
      }
      ensureSubFamily(s);
      s.startDate = start;
      s.lastPaid = paid;
      s.nextDue = nextFromCycle(start, s.cycle || 'monthly');
      s.status = 'active';
      save();
      closeModal();
      toast('Renewed · next due ' + formatDate(s.nextDue));
    }

    function stopSubRenew() {
      const s = data.subscriptions.find(x => x.id === editingId);
      if (!s) return;
      s.status = 'stopped';
      s.nextDue = '';
      save();
      closeModal();
      toast('Stopped');
    }

    function openUtilRenew(id) {
      const u = (data.utilities || []).find(x => x.id === id);
      if (!u) return;
      editingId = id;
      modalType = 'utilRenew';
      const start = (u.nextDue && daysUntil(u.nextDue) >= 0) ? u.nextDue : todayKey();
      const paid = todayKey();
      const next = nextFromCycle(start, u.cycle, utilDays(u));
      document.getElementById('modalContent').innerHTML = `
        <h2>Renew ${esc(u.name)}</h2>
        <p class="form-hint">${esc(u.type || 'Utility')} · ${esc(cycleLabel(u.cycle, utilDays(u)))} · ${money(u.amount)}</p>
        <div class="form-group"><label>Start date</label>${dateInput('f-startDate', start)}</div>
        <div class="form-group"><label>Payment made on</label>${dateInput('f-lastPaid', paid)}</div>
        <p class="form-hint" id="utilRenewHint">${next ? `Next due / expiry will be ${formatDate(next)}` : 'Pick a start date to set next due.'}</p>
        <div class="modal-actions">
          <button class="btn btn-ghost" onclick="closeModal()">Cancel</button>
          ${u.status !== 'stopped' ? `<button class="btn btn-danger btn-sm" onclick="stopUtilRenew()">Stop</button>` : ''}
          <button class="btn btn-primary" onclick="saveUtilRenew()">Renew</button>
        </div>`;
      document.getElementById('modalBackdrop').classList.add('show');
      wireDatePickers();
      const startEl = document.getElementById('f-startDate');
      const hint = document.getElementById('utilRenewHint');
      const updateHint = () => {
        if (!startEl?.value) {
          if (hint) hint.textContent = 'Pick a start date to set next due.';
          return;
        }
        const due = nextFromCycle(startEl.value, u.cycle, utilDays(u));
        if (hint) hint.textContent = due ? `Next due / expiry will be ${formatDate(due)}` : '';
      };
      if (startEl) startEl.addEventListener('change', updateHint);
    }

    function saveUtilRenew() {
      const u = (data.utilities || []).find(x => x.id === editingId);
      if (!u) return;
      const start = val('f-startDate');
      const paid = val('f-lastPaid');
      if (!start) {
        toast('Pick a start date');
        return;
      }
      if (!paid) {
        toast('Pick the payment date');
        return;
      }
      if (u.lastPaid || u.startDate) {
        archiveUtilOnRenew(u);
      }
      ensureUtilFamily(u);
      u.startDate = start;
      u.lastPaid = paid;
      u.nextDue = nextFromCycle(start, u.cycle, utilDays(u));
      u.status = 'active';
      save();
      closeModal();
      toast('Renewed · next due ' + formatDate(u.nextDue));
    }

    function stopUtilRenew() {
      const u = (data.utilities || []).find(x => x.id === editingId);
      if (!u) return;
      u.status = 'stopped';
      u.nextDue = '';
      save();
      closeModal();
      toast('Stopped');
    }

    function toggleReminder(id) {
      const r = data.reminders.find(x => x.id === id);
      if (!r) return;
      r.done = !r.done;
      save();
    }

    function findItem(type, id) {
      return data[collectionFor(type)].find(x => x.id === id);
    }

    function openModal(type, id, prefill) {
      modalType = type;
      editingId = id || null;
      modalPrefill = prefill || null;
      const item = id ? findItem(type, id) : (prefill || {});
      const titleMap = {
        due: id ? 'Edit due' : 'Add due',
        tax: id ? 'Edit tax payment' : 'Add tax payment',
        utility: id ? 'Edit utility bill' : 'Add utility bill',
        sub: id ? 'Edit subscription' : 'Add subscription',
        expense: id ? 'Edit expense' : 'Add expense',
        purchase: id ? 'Edit purchase' : 'Add purchase',
        rental: id ? 'Edit rental' : 'Add rental',
        card: id ? 'Edit credit card' : 'Add credit card',
        document: id ? 'Edit document' : 'Add insurance / document',
        reminder: id ? 'Edit reminder' : 'Add reminder',
        todo: id ? 'Edit item' : (todoKindTab === 'buy' ? 'Add buy item' : 'Add todo')
      };

      let body = '';
      if (type === 'due') {
        body = `
          <div class="form-group"><label>Title</label><input id="f-title" value="${esc(item.title || '')}" placeholder="Rent, friend, credit card…" /></div>
          <div class="form-row">
            <div class="form-group"><label>Person / payee</label><input id="f-person" value="${esc(item.person || '')}" /></div>
            <div class="form-group"><label>Amount</label><input id="f-amount" type="number" min="0" step="1" value="${item.amount ?? ''}" /></div>
          </div>
          <div class="form-row">
            <div class="form-group"><label>Direction</label>
              <select id="f-direction">
                <option value="i_owe" ${item.direction !== 'owed_to_me' ? 'selected' : ''}>I owe</option>
                <option value="owed_to_me" ${item.direction === 'owed_to_me' ? 'selected' : ''}>Owed to me</option>
              </select>
            </div>
            <div class="form-group"><label>Due date</label>${dateInput('f-dueDate', item.dueDate || '')}</div>
          </div>
          <div class="form-group"><label>Status</label>
            <select id="f-status">
              <option value="open" ${item.status !== 'paid' ? 'selected' : ''}>Open</option>
              <option value="paid" ${item.status === 'paid' ? 'selected' : ''}>Settled</option>
            </select>
          </div>
          <div class="form-group"><label>Notes</label><textarea id="f-notes">${esc(item.notes || '')}</textarea></div>`;
      }

      if (type === 'tax') {
        const fyDefault = String(item.fyStart || indianFyStartYear());
        const halfDefault = item.half || currentTaxHalf();
        const halfTax = isHalfYearTax(item.type || TAX_TYPES[0]);
        const nextDefault = item.nextDue || (halfTax ? taxHalfEnd(fyDefault, halfDefault) : '');
        body = `
          <div class="form-row">
            <div class="form-group"><label>Type</label>
              <select id="f-type">${TAX_TYPES.map(t => `<option ${(item.type || TAX_TYPES[0]) === t ? 'selected' : ''}>${t}</option>`).join('')}</select>
            </div>
            <div class="form-group"><label>Property / account ref <span class="muted">(optional)</span></label><input id="f-account" value="${esc(item.account || '')}" placeholder="4213, Home, Flat 2B…" /></div>
          </div>
          <div class="form-group"><label>Label <span class="muted">(optional override)</span></label><input id="f-title" value="${esc(item.title || '')}" placeholder="Leave blank to auto-generate from type + property" /></div>
          <div class="form-row">
            <div class="form-group"><label>Financial year</label>
              <select id="f-fyStart">${fyOptions(fyDefault).map(y => `<option value="${y.id}" ${y.id === fyDefault ? 'selected' : ''}>${esc(y.label)}</option>`).join('')}</select>
            </div>
            <div class="form-group" id="taxHalfWrap" style="${halfTax ? '' : 'display:none'}">
              <label>Half</label>
              <select id="f-half">${TAX_HALVES.map(h => `<option value="${h.id}" ${h.id === halfDefault ? 'selected' : ''}>${esc(h.label)}</option>`).join('')}</select>
            </div>
          </div>
          <p class="form-hint" id="taxPeriodHint">${halfTax ? 'Property and water tax: Apr–Sep is 1st half, Oct–Mar is 2nd half.' : 'Indian FY: April to March.'}</p>
          <div class="form-row">
            <div class="form-group"><label>Amount paid</label><input id="f-amount" type="number" min="0" step="1" value="${item.amount ?? ''}" /></div>
            <div class="form-group"><label>Paid on</label>${dateInput('f-paidOn', item.paidOn || todayKey())}</div>
          </div>
          <div class="form-group"><label>Next due</label>${dateInput('f-nextDue', nextDefault)}</div>
          <div class="form-group"><label>Notes</label><textarea id="f-notes">${esc(item.notes || '')}</textarea></div>`;
      }

      if (type === 'utility') {
        const cycle = isPrepaidCycle(item.cycle) || !item.cycle ? 'prepaid' : item.cycle;
        const startDate = utilStart(item) || todayKey();
        const days = utilDays(item) || '';
        const nextDue = item.nextDue || nextFromCycle(startDate, cycle, days);
        body = `
          <div class="form-group"><label>Name</label><input id="f-name" value="${esc(item.name || '')}" placeholder="Hathway, Jio, TNEB…" /></div>
          <div class="form-row">
            <div class="form-group"><label>Type</label>
              <select id="f-type">${UTILITY_TYPES.map(t => `<option ${ (item.type || 'Internet') === t ? 'selected' : ''}>${t}</option>`).join('')}</select>
            </div>
            <div class="form-group"><label>Account / consumer no.</label><input id="f-account" value="${esc(item.account || '')}" /></div>
          </div>
          <div class="form-row">
            <div class="form-group"><label>Amount</label><input id="f-amount" type="number" min="0" step="1" value="${item.amount ?? ''}" /></div>
            <div class="form-group"><label>Cycle</label>
              <select id="f-cycle">${UTILITY_CYCLES.map(c => `<option value="${c.id}" ${cycle === c.id ? 'selected' : ''}>${c.label}</option>`).join('')}</select>
            </div>
          </div>
          <div id="prepaidFields">
            <div class="form-row">
              <div class="form-group"><label>Start date</label>${dateInput('f-startDate', startDate)}</div>
              <div class="form-group">
                <label>Valid for (days)</label>
                <input id="f-validityDays" type="number" min="1" step="1" value="${esc(days)}" placeholder="30, 72, 84…" />
              </div>
            </div>
            <div class="form-group"><label>Expiry date</label>${dateInput('f-nextDue', nextDue, 'readonly')}</div>
            <p class="form-hint" id="utilDueHint">Expiry is start date + validity days.</p>
          </div>
          <div id="calendarBillFields" class="form-row" style="display:none">
            <div class="form-group"><label>Last paid</label>${dateInput('f-lastPaid', item.lastPaid || startDate)}</div>
            <div class="form-group"><label>Next due</label>${dateInput('f-nextDueCal', nextDue)}</div>
          </div>
          <div class="form-group"><label>Status</label>
            <select id="f-status">
              <option value="active" ${!item.status || item.status === 'active' ? 'selected' : ''}>Active</option>
              <option value="paused" ${item.status === 'paused' ? 'selected' : ''}>Paused</option>
              <option value="stopped" ${item.status === 'stopped' ? 'selected' : ''}>Stopped</option>
            </select>
          </div>
          <div class="form-group"><label>Notes</label><textarea id="f-notes">${esc(item.notes || '')}</textarea></div>`;
      }

      if (type === 'sub') {
        const startDate = item.startDate || item.lastPaid || todayKey();
        const lastPaid = item.lastPaid || startDate;
        const oneTime = isOneTimeSub(item.cycle);
        const nextDue = oneTime ? '' : (item.nextDue || nextFromCycle(startDate, item.cycle || 'monthly'));
        const catDefault = item.category || subCatTab || 'Entertainment';
        body = `
          <div class="form-group"><label>Service</label><input id="f-name" value="${esc(item.name || '')}" placeholder="Netflix, Coursera…" /></div>
          <div class="form-row">
            <div class="form-group"><label>Amount</label><input id="f-amount" type="number" min="0" step="1" value="${item.amount ?? ''}" /></div>
            <div class="form-group"><label>Cycle</label>
              <select id="f-cycle">${SUB_CYCLES.map(c => `<option value="${c.id}" ${(item.cycle || 'monthly') === c.id ? 'selected' : ''}>${c.label}</option>`).join('')}</select>
            </div>
          </div>
          <div class="form-group"><label>Start date</label>${dateInput('f-startDate', startDate)}</div>
          <p class="form-hint" id="subDueHint">${oneTime ? 'One-time payment — no renewal date.' : 'Next due is start date plus the billing cycle.'}</p>
          <div class="form-row">
            <div class="form-group"><label>Paid on</label>${dateInput('f-lastPaid', lastPaid)}</div>
            <div class="form-group" id="subNextWrap" style="${oneTime ? 'display:none' : ''}"><label>Next due</label>${dateInput('f-nextDue', nextDue)}</div>
          </div>
          <div class="form-row">
            <div class="form-group"><label>Type</label>
              <select id="f-category">${SUB_CATS.map(c => `<option ${ catDefault === c ? 'selected' : ''}>${c}</option>`).join('')}</select>
            </div>
            <div class="form-group"><label>Status</label>
              <select id="f-status">
                <option value="active" ${!item.status || item.status === 'active' ? 'selected' : ''}>Active</option>
                <option value="paused" ${item.status === 'paused' ? 'selected' : ''}>Paused</option>
                <option value="stopped" ${item.status === 'stopped' ? 'selected' : ''}>Stopped</option>
              </select>
            </div>
          </div>
          <div class="form-group"><label>Notes</label><textarea id="f-notes">${esc(item.notes || '')}</textarea></div>`;
      }

      if (type === 'expense') {
        const modeDefault = item.paymentMode || 'Cash';
        const catDefault = item.category || categoryList()[0] || 'Other';
        const subOpts = expenseSubcatsFor(catDefault);
        body = `
          <div class="form-group"><label>What</label><input id="f-title" value="${esc(item.title || '')}" placeholder="Lunch, cab, groceries…" /></div>
          <div class="form-row">
            <div class="form-group"><label>Amount</label><input id="f-amount" type="number" min="0" step="1" value="${item.amount ?? ''}" /></div>
            <div class="form-group"><label>Date</label>${dateInput('f-date', item.date || todayKey())}</div>
          </div>
          <div class="form-row">
            <div class="form-group"><label>Category</label>
              <select id="f-category">${categoryList().map(c => `<option ${catDefault === c ? 'selected' : ''}>${esc(c)}</option>`).join('')}</select>
            </div>
            <div class="form-group"><label>Subcategory</label>
              <select id="f-subcategory">
                <option value="">Optional</option>
                ${subOpts.map(s => `<option ${item.subcategory === s ? 'selected' : ''}>${esc(s)}</option>`).join('')}
              </select>
            </div>
          </div>
          <div class="form-group"><label>Payment mode</label>
            <select id="f-paymentMode">${paymentModeList().map(m => `<option ${modeDefault === m ? 'selected' : ''}>${esc(m)}</option>`).join('')}</select>
          </div>
          <div class="form-group"><label>Notes</label><textarea id="f-notes">${esc(item.notes || '')}</textarea></div>
          <p class="form-hint">Need a new category, subcategory or payment mode? Add it once in <strong>Settings</strong> and it'll show up here.</p>`;
      }

      if (type === 'purchase') {
        const years = item.warrantyYears ?? deriveWarrantyYears(item.date, item.warrantyUntil);
        const until = years ? addYears(item.date || todayKey(), years) : (item.warrantyUntil || '');
        body = `
          <div class="form-group"><label>Item</label><input id="f-title" value="${esc(item.title || '')}" placeholder="Phone, shoes, appliance…" /></div>
          <div class="form-row">
            <div class="form-group"><label>Amount</label><input id="f-amount" type="number" min="0" step="1" value="${item.amount ?? ''}" /></div>
            <div class="form-group"><label>Date</label>${dateInput('f-date', item.date || todayKey())}</div>
          </div>
          <div class="form-row">
            <div class="form-group"><label>Vendor</label><input id="f-vendor" value="${esc(item.vendor || '')}" /></div>
            <div class="form-group"><label>Warranty (years)</label>
              <input id="f-warrantyYears" type="number" min="0" step="0.5" value="${esc(years)}" placeholder="e.g. 1, 2, 0.5" />
            </div>
          </div>
          <div class="form-group"><label>Warranty until (auto)</label>${dateInput('f-warrantyUntil', until, 'readonly')}</div>
          <p class="form-hint" id="warrantyHint">${years ? `Purchase date + ${years} ${years === 1 ? 'year' : 'years'} → ${formatDate(until)}` : 'Enter warranty years to set the expiry date automatically.'}</p>
          <div class="form-group"><label>Return status</label>
            <select id="f-returnStatus">
              <option value="kept" ${(!item.returnStatus || item.returnStatus === 'kept') ? 'selected' : ''}>Kept</option>
              <option value="pending" ${item.returnStatus === 'pending' ? 'selected' : ''}>Returned — refund pending</option>
              <option value="refunded" ${item.returnStatus === 'refunded' ? 'selected' : ''}>Refunded</option>
            </select>
          </div>
          <div id="returnFields" class="form-row" style="${item.returnStatus && item.returnStatus !== 'kept' ? '' : 'display:none'}">
            <div class="form-group"><label>Return date</label>${dateInput('f-returnDate', item.returnDate || todayKey())}</div>
            <div class="form-group"><label>Refund amount</label><input id="f-refundAmount" type="number" min="0" step="1" value="${item.refundAmount ?? item.amount ?? ''}" /></div>
          </div>
          <div class="form-group" id="refundDateWrap" style="${item.returnStatus === 'refunded' ? '' : 'display:none'}">
            <label>Refund received on</label>${dateInput('f-refundDate', item.refundDate || todayKey())}
          </div>
          <div class="form-group"><label>Notes</label><textarea id="f-notes">${esc(item.notes || '')}</textarea></div>`;
      }

      if (type === 'document') {
        body = `
          <div class="form-row">
            <div class="form-group"><label>Type</label>
              <select id="f-type">${DOC_TYPES.map(t => `<option ${(item.type || 'Bike Insurance') === t ? 'selected' : ''}>${t}</option>`).join('')}</select>
            </div>
            <div class="form-group"><label>Name / Vehicle</label><input id="f-name" value="${esc(item.name || '')}" placeholder="Activa 5G, Swift, My licence…" /></div>
          </div>
          <div class="form-row">
            <div class="form-group"><label>Policy / Document no.</label><input id="f-number" value="${esc(item.number || '')}" /></div>
            <div class="form-group"><label>Insurer / Issuing authority</label><input id="f-provider" value="${esc(item.provider || '')}" /></div>
          </div>
          <div class="form-row">
            <div class="form-group"><label>Premium / Cost</label><input id="f-amount" type="number" min="0" step="1" value="${item.amount ?? ''}" placeholder="Optional" /></div>
            <div class="form-group"><label>Issue date</label>${dateInput('f-issueDate', item.issueDate || '')}</div>
          </div>
          <div class="form-group"><label>Expiry date</label>${dateInput('f-expiryDate', item.expiryDate || '')}</div>
          <div class="form-group"><label>Notes</label><textarea id="f-notes">${esc(item.notes || '')}</textarea></div>`;
      }

      if (type === 'rental') {
        const start = item.agreementStart || todayKey();
        const months = item.agreementMonths || '';
        const end = months && start ? addMonths(start, Number(months)) : (item.agreementEnd || '');
        const timing = item.rentTiming || 'upfront';
        body = `
          <div class="form-group"><label>Flat</label><input id="f-title" value="${esc(item.title || '')}" placeholder="Flat 302, Green Apartments…" /></div>
          <div class="form-row">
            <div class="form-group"><label>Tenant</label><input id="f-tenant" value="${esc(item.tenant || '')}" placeholder="Tenant name" /></div>
            <div class="form-group"><label>Phone</label><input id="f-phone" value="${esc(item.phone || '')}" placeholder="Optional" /></div>
          </div>
          <div class="form-row">
            <div class="form-group"><label>Monthly rent</label><input id="f-rentAmount" type="number" min="0" step="1" value="${item.rentAmount ?? ''}" placeholder="Optional" /></div>
            <div class="form-group"><label>Collection style</label>
              <select id="f-rentTiming">${RENT_TIMINGS.map(t => `<option value="${t.id}" ${timing === t.id ? 'selected' : ''}>${t.label}</option>`).join('')}</select>
            </div>
          </div>
          <p class="form-hint" id="rentTimingHint">${esc(RENT_TIMINGS.find(t => t.id === timing)?.hint || '')}</p>
          <div class="form-row">
            <div class="form-group"><label>Rent due day</label><input id="f-dueDay" type="number" min="1" max="31" step="1" value="${item.dueDay || 1}" /></div>
            <div class="form-group"><label>Status</label>
              <select id="f-status">
                <option value="active" ${item.status !== 'vacant' ? 'selected' : ''}>Rented</option>
                <option value="vacant" ${item.status === 'vacant' ? 'selected' : ''}>Vacant</option>
              </select>
            </div>
          </div>
          <div class="form-row">
            <div class="form-group"><label>Agreement signed</label>${dateInput('f-agreementStart', start)}</div>
            <div class="form-group"><label>Agreement (months)</label><input id="f-agreementMonths" type="number" min="0" step="1" value="${esc(months)}" placeholder="e.g. 11, 12, 24" /></div>
          </div>
          <div class="form-group"><label>Agreement expires (auto)</label>${dateInput('f-agreementEnd', end, 'readonly')}</div>
          <p class="form-hint" id="agreementHint">${months ? `Signed ${formatDate(start)} + ${months} months → ${formatDate(end)}` : 'Enter the duration in months to set the expiry date automatically.'}</p>
          <div class="form-group"><label>Notes</label><textarea id="f-notes">${esc(item.notes || '')}</textarea></div>`;
      }

      if (type === 'card') {
        const stmtDay = item.statementDay || 18;
        const grace = item.gracePeriodDays ?? 18;
        const sampleStmt = dateFromDay(currentMonth(), stmtDay);
        const sampleDue = addDays(sampleStmt, grace);
        body = `
          <div class="form-group"><label>Card name</label><input id="f-name" value="${esc(item.name || '')}" placeholder="HDFC Regalia, SBI SimplySAVE…" /></div>
          <div class="form-row">
            <div class="form-group"><label>Billing period start (day)</label><input id="f-billingStartDay" type="number" min="1" max="31" step="1" value="${item.billingStartDay || 1}" /></div>
            <div class="form-group"><label>Billing period end (day)</label><input id="f-billingEndDay" type="number" min="1" max="31" step="1" value="${item.billingEndDay || 1}" /></div>
          </div>
          <p class="form-hint">e.g. 19 – 18 → July 19 – Aug 18 for the August statement</p>
          <div class="form-row">
            <div class="form-group"><label>Statement day</label><input id="f-statementDay" type="number" min="1" max="31" step="1" value="${stmtDay}" /></div>
            <div class="form-group"><label>Grace period (days)</label><input id="f-gracePeriodDays" type="number" min="1" max="60" step="1" value="${grace}" /></div>
          </div>
          <p class="form-hint" id="ccDueHint">Due date = statement + grace · e.g. ${formatDate(sampleStmt)} → ${formatDate(sampleDue)}</p>
          <div class="form-group"><label>Notes</label><textarea id="f-notes">${esc(item.notes || '')}</textarea></div>`;
      }

      if (type === 'todo') {
        const kind = item.kind || todoKindTab || 'todo';
        const isBuy = kind === 'buy';
        body = `
          <div class="form-group"><label>${isBuy ? 'Item' : 'Todo'}</label><input id="f-title" value="${esc(item.title || '')}" placeholder="${isBuy ? 'Phone, shoes, groceries…' : 'Call bank, renew passport…'}" /></div>
          <div class="form-row">
            <div class="form-group"><label>List</label>
              <select id="f-kind">${TODO_KINDS.map(k => `<option value="${k.id}" ${kind === k.id ? 'selected' : ''}>${k.label}</option>`).join('')}</select>
            </div>
            <div class="form-group"><label>When</label>${dateInput('f-dueDate', item.dueDate || '')}</div>
          </div>
          <div class="form-group" id="todoAmtWrap" style="${isBuy ? '' : 'display:none'}">
            <label>Estimated amount</label>
            <input id="f-amount" type="number" min="0" step="1" value="${item.amount ?? ''}" placeholder="Optional" />
          </div>
          <div class="form-group"><label>Notes</label><textarea id="f-notes">${esc(item.notes || '')}</textarea></div>`;
      }

      if (type === 'reminder') {
        body = `
          <div class="form-group"><label>Reminder</label><input id="f-title" value="${esc(item.title || '')}" /></div>
          <div class="form-group"><label>When</label>${dateInput('f-dueDate', item.dueDate || '')}</div>
          <div class="form-group"><label>Notes</label><textarea id="f-notes">${esc(item.notes || '')}</textarea></div>`;
      }

      document.getElementById('modalContent').innerHTML = `
        <h2>${titleMap[type]}</h2>
        ${body}
        <div class="modal-actions">
          <button class="btn btn-ghost" onclick="closeModal()">Cancel</button>
          <button class="btn btn-primary" onclick="saveModal()">Save</button>
        </div>`;
      document.getElementById('modalBackdrop').classList.add('show');
      wireDatePickers();
      if (type === 'utility') wireUtilityDueCalc();
      if (type === 'tax') wireTaxPeriod();
      if (type === 'sub') wireSubDueCalc();
      if (type === 'expense') wireExpenseSubcat();
      if (type === 'todo') wireTodoKind();
      if (type === 'purchase') wireWarrantyCalc();
      if (type === 'purchase') wireReturnStatus();
      if (type === 'expense') wireExpenseCategory();
      if (type === 'rental') wireAgreementCalc();
      if (type === 'rental') wireRentTimingHint();
      if (type === 'card') wireCcDueCalc();
    }

    function wireExpenseSubcat() {
      const cat = document.getElementById('f-category');
      const subList = document.getElementById('subcatList');
      if (!cat || !subList) return;
      const refresh = () => {
        const opts = expenseSubcatsFor(cat.value || 'Other');
        subList.innerHTML = opts.map(s => `<option value="${esc(s)}">`).join('');
      };
      cat.addEventListener('input', refresh);
      cat.addEventListener('change', refresh);
      refresh();
    }

    function wireCcDueCalc() {
      const stmt = document.getElementById('f-statementDay');
      const grace = document.getElementById('f-gracePeriodDays');
      const startDay = document.getElementById('f-billingStartDay');
      const endDay = document.getElementById('f-billingEndDay');
      const hint = document.getElementById('ccDueHint');
      if (!stmt || !grace || !hint) return;
      const update = () => {
        const sd = Math.min(31, Math.max(1, parseInt(stmt.value, 10) || 18));
        const g = Math.max(1, parseInt(grace.value, 10) || 18);
        const sampleStmt = dateFromDay(currentMonth(), sd);
        const card = {
          billingStartDay: Math.min(31, Math.max(1, parseInt(startDay?.value, 10) || 1)),
          billingEndDay: Math.min(31, Math.max(1, parseInt(endDay?.value, 10) || 1)),
          statementDay: sd,
          gracePeriodDays: g
        };
        hint.textContent = `${ccBillingLabel(card, currentMonth())} · due ${formatDate(addDays(sampleStmt, g))} (statement ${formatDate(sampleStmt)} + ${g}d)`;
      };
      stmt.addEventListener('input', update);
      grace.addEventListener('input', update);
      if (startDay) startDay.addEventListener('input', update);
      if (endDay) endDay.addEventListener('input', update);
      update();
    }

    function wireRentTimingHint() {
      const sel = document.getElementById('f-rentTiming');
      const hint = document.getElementById('rentTimingHint');
      if (!sel || !hint) return;
      sel.addEventListener('change', () => {
        hint.textContent = RENT_TIMINGS.find(t => t.id === sel.value)?.hint || '';
      });
    }

    function wireTodoKind() {
      const kind = document.getElementById('f-kind');
      const wrap = document.getElementById('todoAmtWrap');
      if (!kind) return;
      kind.addEventListener('change', () => {
        if (wrap) wrap.style.display = kind.value === 'buy' ? '' : 'none';
      });
    }

    function wireDatePickers() {
      document.querySelectorAll('#modalContent input[type="date"]').forEach(el => {
        el.addEventListener('click', () => { try { el.showPicker(); } catch (_) {} });
      });
    }

    function wireSubDueCalc() {
      const start = document.getElementById('f-startDate');
      const last = document.getElementById('f-lastPaid');
      const cycle = document.getElementById('f-cycle');
      const next = document.getElementById('f-nextDue');
      const nextWrap = document.getElementById('subNextWrap');
      const hint = document.getElementById('subDueHint');
      if (!start || !cycle) return;
      const fill = () => {
        const oneTime = isOneTimeSub(cycle.value);
        if (nextWrap) nextWrap.style.display = oneTime ? 'none' : '';
        if (oneTime) {
          if (next) next.value = '';
          if (hint) hint.textContent = 'One-time payment — no renewal date.';
          if (last && !last.value && start.value) last.value = start.value;
          return;
        }
        if (!start.value) {
          if (hint) hint.textContent = 'Pick a start date to set next due.';
          return;
        }
        if (next) next.value = nextFromCycle(start.value, cycle.value);
        if (last && !last.value) last.value = start.value;
        if (hint && next?.value) {
          hint.textContent = `Started ${formatDate(start.value)} → next due ${formatDate(next.value)}`;
        }
      };
      start.addEventListener('change', fill);
      cycle.addEventListener('change', fill);
    }

    function wireTaxPeriod() {
      const typeEl = document.getElementById('f-type');
      const fy = document.getElementById('f-fyStart');
      const half = document.getElementById('f-half');
      const halfWrap = document.getElementById('taxHalfWrap');
      const hint = document.getElementById('taxPeriodHint');
      const next = document.getElementById('f-nextDue');
      if (!typeEl || !fy) return;
      const syncHalfUi = () => {
        const show = isHalfYearTax(typeEl.value);
        if (halfWrap) halfWrap.style.display = show ? '' : 'none';
        if (hint) hint.textContent = show
          ? 'Property and water tax: Apr–Sep is 1st half, Oct–Mar is 2nd half.'
          : 'Indian FY: April to March.';
        if (show && next && half) next.value = taxHalfEnd(fy.value, half.value);
      };
      typeEl.addEventListener('change', syncHalfUi);
      fy.addEventListener('change', () => {
        if (isHalfYearTax(typeEl.value) && next && half) next.value = taxHalfEnd(fy.value, half.value);
      });
      if (half) half.addEventListener('change', () => {
        if (isHalfYearTax(typeEl.value) && next) next.value = taxHalfEnd(fy.value, half.value);
      });
    }

    function wireUtilityDueCalc() {
      const start = document.getElementById('f-startDate');
      const last = document.getElementById('f-lastPaid');
      const cycle = document.getElementById('f-cycle');
      const days = document.getElementById('f-validityDays');
      const next = document.getElementById('f-nextDue');
      const nextCal = document.getElementById('f-nextDueCal');
      const hint = document.getElementById('utilDueHint');
      const prepaidWrap = document.getElementById('prepaidFields');
      const calWrap = document.getElementById('calendarBillFields');
      if (!cycle) return;
      const toggleWraps = () => {
        const prepaid = isPrepaidCycle(cycle.value);
        if (prepaidWrap) prepaidWrap.style.display = prepaid ? 'block' : 'none';
        if (calWrap) calWrap.style.display = prepaid ? 'none' : 'grid';
        return prepaid;
      };
      const recalcPrepaid = () => {
        if (!start || !start.value) {
          if (hint) hint.textContent = 'Pick a start date, then enter validity days.';
          return;
        }
        const n = num('f-validityDays');
        if (!n) {
          if (hint) hint.textContent = 'Enter validity days (30, 72, 84…) to set expiry.';
          return;
        }
        if (next) next.value = nextFromCycle(start.value, 'prepaid', n);
        if (hint && next?.value) {
          hint.textContent = `Start ${formatDate(start.value)} + ${n} days → expires ${formatDate(next.value)}`;
        }
      };
      const recalcCalendar = () => {
        if (!last || !last.value) return;
        if (nextCal) nextCal.value = nextFromCycle(last.value, cycle.value);
      };
      // Initial paint only toggles which fields show — it must NOT overwrite an
      // already-correct stored Next due (e.g. right after a renewal, where the
      // cycle's start date and the payment date are deliberately different).
      const prepaidNow = toggleWraps();
      if (prepaidNow) recalcPrepaid();
      if (start) start.addEventListener('change', recalcPrepaid);
      if (days) days.addEventListener('input', recalcPrepaid);
      if (last) last.addEventListener('change', () => { if (!toggleWraps()) recalcCalendar(); });
      cycle.addEventListener('change', () => { if (toggleWraps()) recalcPrepaid(); else recalcCalendar(); });
    }

    function wireWarrantyCalc() {
      const date = document.getElementById('f-date');
      const years = document.getElementById('f-warrantyYears');
      const until = document.getElementById('f-warrantyUntil');
      const hint = document.getElementById('warrantyHint');
      if (!years || !until) return;
      const fill = () => {
        const n = Number(years.value);
        const d = date?.value;
        if (!n || n <= 0 || !d) {
          until.value = '';
          if (hint) hint.textContent = 'Enter warranty years to set the expiry date automatically.';
          return;
        }
        until.value = addYears(d, n);
        if (hint) hint.textContent = `Purchase date + ${n} ${n === 1 ? 'year' : 'years'} → expires ${formatDate(until.value)}`;
      };
      if (date) date.addEventListener('change', fill);
      years.addEventListener('input', fill);
      fill();
    }

    function wireReturnStatus() {
      const sel = document.getElementById('f-returnStatus');
      const returnFields = document.getElementById('returnFields');
      const refundDateWrap = document.getElementById('refundDateWrap');
      if (!sel) return;
      const toggle = () => {
        const v = sel.value;
        if (returnFields) returnFields.style.display = v === 'kept' ? 'none' : 'grid';
        if (refundDateWrap) refundDateWrap.style.display = v === 'refunded' ? 'block' : 'none';
      };
      sel.addEventListener('change', toggle);
      toggle();
    }

    function wireExpenseCategory() {
      const catSel = document.getElementById('f-category');
      const subSel = document.getElementById('f-subcategory');
      if (!catSel || !subSel) return;
      catSel.addEventListener('change', () => {
        const opts = expenseSubcatsFor(catSel.value);
        subSel.innerHTML = '<option value="">Optional</option>' + opts.map(s => `<option>${esc(s)}</option>`).join('');
      });
    }

    function wireAgreementCalc() {
      const start = document.getElementById('f-agreementStart');
      const months = document.getElementById('f-agreementMonths');
      const end = document.getElementById('f-agreementEnd');
      const hint = document.getElementById('agreementHint');
      if (!months || !end) return;
      const fill = () => {
        const n = Number(months.value);
        const d = start?.value;
        if (!n || n <= 0 || !d) {
          end.value = '';
          if (hint) hint.textContent = 'Enter the duration in months to set the expiry date automatically.';
          return;
        }
        end.value = addMonths(d, n);
        if (hint) hint.textContent = `Signed ${formatDate(d)} + ${n} months → expires ${formatDate(end.value)}`;
      };
      if (start) start.addEventListener('change', fill);
      months.addEventListener('input', fill);
      fill();
    }

    function closeModal() {
      document.getElementById('modalBackdrop').classList.remove('show');
      editingId = null;
      modalType = null;
      modalPrefill = null;
    }

    document.getElementById('modalBackdrop').addEventListener('click', (e) => {
      if (e.target.id === 'modalBackdrop') closeModal();
    });

    function saveModal() {
      const type = modalType;
      const key = collectionFor(type);
      let rec = editingId ? findItem(type, editingId) : { id: uid() };
      if (!rec) rec = { id: uid() };

      if (type === 'due') {
        rec.title = val('f-title') || 'Due';
        rec.person = val('f-person');
        rec.amount = num('f-amount');
        rec.direction = val('f-direction');
        rec.dueDate = val('f-dueDate');
        rec.status = val('f-status');
        rec.notes = val('f-notes');
        if (rec.status === 'paid' && !rec.paidOn) rec.paidOn = todayKey();
        if (rec.status !== 'paid') rec.paidOn = rec.paidOn && rec.status === 'paid' ? rec.paidOn : null;
      }
      if (type === 'tax') {
        rec.title = val('f-title');
        rec.type = val('f-type');
        rec.account = val('f-account');
        rec.fyStart = Number(val('f-fyStart')) || indianFyStartYear();
        rec.half = isHalfYearTax(rec.type) ? (val('f-half') || currentTaxHalf()) : '';
        rec.period = taxPeriodLabel(rec.fyStart, rec.half, rec.type);
        rec.amount = num('f-amount');
        rec.paidOn = val('f-paidOn');
        rec.nextDue = val('f-nextDue');
        rec.notes = val('f-notes');
        if (!rec.familyId) {
          if (modalPrefill && modalPrefill.familyId) {
            rec.familyId = modalPrefill.familyId;
          } else {
            const key = taxFamilyKey(rec);
            const match = (data.taxes || []).find(x => x.id !== rec.id && x.familyId && taxFamilyKey(x) === key);
            rec.familyId = match ? match.familyId : rec.id;
          }
        }
        syncTaxExpense(rec);
      }
      if (type === 'utility') {
        rec.name = val('f-name') || 'Utility bill';
        rec.type = val('f-type') || 'Other';
        rec.account = val('f-account');
        rec.amount = num('f-amount');
        rec.cycle = val('f-cycle') || 'prepaid';
        rec.validityDays = isPrepaidCycle(rec.cycle) ? num('f-validityDays') : 0;
        rec.startDate = isPrepaidCycle(rec.cycle) ? val('f-startDate') : val('f-lastPaid');
        rec.lastPaid = rec.startDate;
        rec.nextDue = isPrepaidCycle(rec.cycle) ? val('f-nextDue') : val('f-nextDueCal');
        rec.status = val('f-status');
        rec.notes = val('f-notes');
        if (!rec.familyId) {
          const match = (data.utilities || []).find(x => x.id !== rec.id && utilFamilyKey(x) === utilFamilyKey(rec));
          rec.familyId = match ? utilFamilyId(match) : rec.id;
        }
        syncUtilExpense(rec);
      }
      if (type === 'sub') {
        const existing = editingId ? data.subscriptions.find(x => x.id === editingId) : null;
        const prevPaid = existing?.lastPaid || '';
        const snapBefore = existing ? JSON.parse(JSON.stringify(existing)) : null;
        rec.name = val('f-name') || 'Subscription';
        rec.amount = num('f-amount');
        rec.cycle = val('f-cycle') || 'monthly';
        rec.startDate = val('f-startDate') || val('f-lastPaid');
        rec.lastPaid = val('f-lastPaid') || rec.startDate;
        rec.nextDue = isOneTimeSub(rec.cycle) ? '' : (val('f-nextDue') || nextFromCycle(rec.startDate, rec.cycle));
        rec.category = val('f-category') || 'Entertainment';
        rec.status = val('f-status');
        rec.notes = val('f-notes');
        ensureSubFamily(rec);
        if (snapBefore && prevPaid && rec.lastPaid && prevPaid !== rec.lastPaid) {
          logSubRenewal(snapBefore);
          archiveSubOnRenew(snapBefore);
        }
        syncSubExpense(rec);
      }
      if (type === 'expense') {
        rec.title = val('f-title') || 'Expense';
        rec.amount = num('f-amount');
        rec.date = val('f-date') || todayKey();
        rec.category = val('f-category') || 'Other';
        rec.subcategory = val('f-subcategory');
        rec.paymentMode = val('f-paymentMode') || 'Cash';
        rec.notes = val('f-notes');
      }
      if (type === 'purchase') {
        rec.title = val('f-title') || 'Purchase';
        rec.amount = num('f-amount');
        rec.date = val('f-date') || todayKey();
        rec.vendor = val('f-vendor');
        rec.warrantyYears = num('f-warrantyYears');
        rec.warrantyUntil = rec.warrantyYears > 0 ? addYears(rec.date, rec.warrantyYears) : '';
        rec.returnStatus = val('f-returnStatus') || 'kept';
        rec.returnDate = rec.returnStatus !== 'kept' ? val('f-returnDate') : '';
        rec.refundAmount = rec.returnStatus !== 'kept' ? num('f-refundAmount') : 0;
        rec.refundDate = rec.returnStatus === 'refunded' ? val('f-refundDate') : '';
        rec.notes = val('f-notes');
        syncPurchaseExpense(rec);
        syncPurchaseRefund(rec);
      }
      if (type === 'document') {
        rec.type = val('f-type') || 'Other';
        rec.name = val('f-name') || rec.type;
        rec.number = val('f-number');
        rec.provider = val('f-provider');
        rec.amount = num('f-amount');
        rec.issueDate = val('f-issueDate');
        rec.expiryDate = val('f-expiryDate');
        rec.notes = val('f-notes');
        syncDocExpense(rec);
      }
      if (type === 'rental') {
        rec.title = val('f-title') || 'Rental';
        rec.tenant = val('f-tenant');
        rec.phone = val('f-phone');
        rec.rentAmount = num('f-rentAmount');
        rec.rentTiming = val('f-rentTiming') || 'upfront';
        rec.dueDay = Math.min(31, Math.max(1, Math.round(num('f-dueDay')) || 1));
        rec.agreementStart = val('f-agreementStart');
        rec.agreementMonths = num('f-agreementMonths');
        rec.agreementEnd = rec.agreementMonths > 0 && rec.agreementStart
          ? addMonths(rec.agreementStart, rec.agreementMonths)
          : '';
        rec.status = val('f-status') || 'active';
        rec.notes = val('f-notes');
      }
      if (type === 'card') {
        rec.name = val('f-name') || 'Credit card';
        rec.billingStartDay = Math.min(31, Math.max(1, Math.round(num('f-billingStartDay')) || 1));
        rec.billingEndDay = Math.min(31, Math.max(1, Math.round(num('f-billingEndDay')) || 1));
        rec.statementDay = Math.min(31, Math.max(1, Math.round(num('f-statementDay')) || 18));
        rec.gracePeriodDays = Math.max(1, Math.round(num('f-gracePeriodDays')) || 18);
        delete rec.dueDay;
        rec.notes = val('f-notes');
      }
      if (type === 'reminder') {
        rec.title = val('f-title') || 'Reminder';
        rec.dueDate = val('f-dueDate');
        rec.notes = val('f-notes');
        if (rec.done == null) rec.done = false;
      }
      if (type === 'todo') {
        rec.title = val('f-title') || (val('f-kind') === 'buy' ? 'Buy item' : 'Todo');
        rec.kind = val('f-kind') || 'todo';
        rec.dueDate = val('f-dueDate');
        rec.amount = rec.kind === 'buy' ? num('f-amount') : 0;
        rec.notes = val('f-notes');
        if (rec.done == null) rec.done = false;
      }

      const idx = data[key].findIndex(x => x.id === rec.id);
      if (idx >= 0) data[key][idx] = rec;
      else data[key].unshift(rec);

      let extra = '';

      save();
      closeModal();
      toast('Saved' + extra);
    }

    async function bootPersonal() {
      const me = await fetch('/api/auth/me', { credentials: 'include' });
      if (!me.ok) {
        location.href = '/login';
        return;
      }
      data = await load();
      await loadTab('dashboard');
      const empty = ['dues','taxes','utilities','subscriptions','expenses','purchases','rentals','creditCards','documents','budgets','reminders','todos']
        .every(k => !(data[k] || []).length);
      document.getElementById('loadBackupBtn').hidden = !empty;
      applyTheme();
      document.getElementById('expenseMonth').value = currentMonth();
      const budgetMonthEl = document.getElementById('budgetMonth');
      if (budgetMonthEl && !budgetMonthEl.value) budgetMonthEl.value = currentMonth();
      ensureUtilityFamilies();
      ensureSubFamilies();
      render();
      updateClock();
      setInterval(updateClock, 1000);
    }
    bootPersonal();
  
    window.addCategory = addCategory;
    window.addPaymentMode = addPaymentMode;
    window.addSubcategory = addSubcategory;
    window.closeModal = closeModal;
    window.deleteCategory = deleteCategory;
    window.deletePaymentMode = deletePaymentMode;
    window.deleteSubcategory = deleteSubcategory;
    window.esc = esc;
    window.markCcNoDue = markCcNoDue;
    window.markPurchaseRefunded = markPurchaseRefunded;
    window.markPurchaseReturned = markPurchaseReturned;
    window.markStmtReviewed = markStmtReviewed;
    window.openBudgetEdit = openBudgetEdit;
    window.openCcPayment = openCcPayment;
    window.openDatePicker = openDatePicker;
    window.openModal = openModal;
    window.openRentPayment = openRentPayment;
    window.openSubRenew = openSubRenew;
    window.openTaxRenew = openTaxRenew;
    window.openUtilRenew = openUtilRenew;
    window.openView = openView;
    window.pushDocToExpense = pushDocToExpense;
    window.pushPurchaseToExpense = pushPurchaseToExpense;
    window.pushSubToExpense = pushSubToExpense;
    window.pushTaxToExpense = pushTaxToExpense;
    window.pushUtilToExpense = pushUtilToExpense;
    window.removeCcPayment = removeCcPayment;
    window.removeItem = removeItem;
    window.removeRentPayment = removeRentPayment;
    window.renameCategory = renameCategory;
    window.renamePaymentMode = renamePaymentMode;
    window.renameSubcategory = renameSubcategory;
    window.revertDocExpense = revertDocExpense;
    window.revertPurchaseExpense = revertPurchaseExpense;
    window.revertSubExpense = revertSubExpense;
    window.revertTaxExpense = revertTaxExpense;
    window.revertUtilExpense = revertUtilExpense;
    window.saveBudgetPlan = saveBudgetPlan;
    window.saveCcPayment = saveCcPayment;
    window.saveModal = saveModal;
    window.saveRentPayment = saveRentPayment;
    window.saveSubRenew = saveSubRenew;
    window.saveUtilRenew = saveUtilRenew;
    window.setDashUpcoming = setDashUpcoming;
    window.setSubCat = setSubCat;
    window.setTaxTab = setTaxTab;
    window.setTodoKind = setTodoKind;
    window.settleDue = settleDue;
    window.stopSubRenew = stopSubRenew;
    window.stopUtilRenew = stopUtilRenew;
    window.render = render;
    window.setGraphCatFocus = setGraphCatFocus;
    window.renderSettings = renderSettings;
    window.toggleReminder = toggleReminder;
    window.toggleTodo = toggleTodo;
    window.val = val;
  })();
  return () => {
    root.dataset.ready = "";
  };
}
