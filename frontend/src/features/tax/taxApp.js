/* Tax tracker UI logic, moved from the old HTML page. */
export function startTaxApp(root) {
  if (!root || root.dataset.ready === "1") {
    return () => {};
  }
  root.dataset.ready = "1";
  (() => {

  const STORE = 'tax-tracker-years-v2';
  const MONTHS = ['April','May','June','July','August','September','October','November','December','January','February','March'];
  const EARN_KEYS = ['basic','hra','special','conveyance','medical','payout','arrears','food','pf','vpf','pt','it','hraEx','foodEx'];
  const EARN_HEAD = ['Month','Basic','HRA','Special Allowance','Conveyance','Medical','Special Payout','Arrears (Gross)','Food','PF','VPF','Prof. Tax','Income Tax','HRA Exemption','Food Exemption'];
  const EARN_LABELS = { basic:'Basic', hra:'HRA', special:'Special Allowance', conveyance:'Conveyance', medical:'Medical',
    payout:'Special Payout', arrears:'Arrears (Gross)', food:'Food', pf:'PF', vpf:'VPF', pt:'Prof. Tax',
    it:'Income Tax', hraEx:'HRA Exemption', foodEx:'Food Exemption' };
  const EARN_GROUPS = [
    { cls: 'g-pay', label: 'Salary components', keys: ['basic','hra','special','conveyance','medical','payout','arrears','food'] },
    { cls: 'g-ded', label: 'Statutory deductions', keys: ['pf','vpf','pt'] },
    { cls: 'g-tax', label: 'Tax deducted', keys: ['it'] },
    { cls: 'g-ex', label: 'Exemptions (auto)', keys: ['hraEx','foodEx'] }
  ];
  const EARN_TOGGLE_KEYS = ['basic','hra','special','conveyance','medical','payout','arrears','food','pf','vpf','pt','it'];
  function ptOn(d) { return d.ptDeduct !== false; }
  function colOn(d, k) { return d.earnCols ? d.earnCols[k] !== false : true; }
  const DEF_COMP = [
    ['basic','Basic'],
    ['hra','HRA'],
    ['special','Special Allowance'],
    ['conveyance','Conveyance Allowance'],
    ['medical','Medical Allowance'],
    ['payout','Special Payout'],
    ['arrears','Arrears (Gross)'],
    ['food','Food (meal card / canteen)'],
    ['incentive','Incentive / bonus (annual)'],
    ['pf','Provident Fund'],
    ['vpf','Voluntary Provident Fund']
  ];
  const C80 = [
    ['pf','PF (from salary)'],['vpf','VPF'],['ppf','PPF'],['ssa','SSA'],['nsc','NSC'],
    ['nscInt','Accrued interest on NSC'],['lic','LIC'],['ulip','ULIP'],['tuition','Tuition fee'],
    ['elss','Mutual fund (ELSS)'],['pension','Pension fund'],['fd','Tax-saving FD'],
    ['hlPrincipal','Housing loan – principal / stamp / registration'],['npsCcd1','NPS employee u/s 80CCD(1)']
  ];
  const VIA = [
    ['medPrem','Medical premium (80D)'],['medSr','Medical expenditure – very senior citizen'],
    ['disabled','Maintenance of physically challenged dependent'],['medTreat','Certain medical treatments (80DDB)']
  ];
  const CCD = [
    ['nps1b','NPS contribution — 80CCD(1B)'],['nps2','NPS contribution — 80CCD(2) employer']
  ];
  const NEW_A = [
    {upto:300000,rate:0},{upto:700000,rate:.05},{upto:1000000,rate:.10},
    {upto:1200000,rate:.15},{upto:1500000,rate:.20},{upto:Infinity,rate:.30}
  ];
  const NEW_B = [
    {upto:400000,rate:0},{upto:800000,rate:.05},{upto:1200000,rate:.10},
    {upto:1600000,rate:.15},{upto:2000000,rate:.20},{upto:2400000,rate:.25},{upto:Infinity,rate:.30}
  ];
  const YEARS = {
    '2024-25': { label:'FY 2024–25 (previous)', start:2024, newSlabs:NEW_A, stdNew:75000, stdOld:50000, rebateNew:{limit:700000,max:25000}, rebateOld:{limit:500000,max:12500}, foodCap:2200, foodNew:false },
    '2025-26': { label:'FY 2025–26 (previous)', start:2025, newSlabs:NEW_B, stdNew:75000, stdOld:50000, rebateNew:{limit:1200000,max:60000}, rebateOld:{limit:500000,max:12500}, foodCap:2200, foodNew:false },
    '2026-27': { label:'FY 2026–27 (current)', start:2026, newSlabs:NEW_B, stdNew:75000, stdOld:50000, rebateNew:{limit:1200000,max:60000}, rebateOld:{limit:500000,max:12500}, foodCap:8800, foodNew:true },
    '2027-28': { label:'FY 2027–28 (next)', start:2027, newSlabs:NEW_B, stdNew:75000, stdOld:50000, rebateNew:{limit:1200000,max:60000}, rebateOld:{limit:500000,max:12500}, foodCap:8800, foodNew:true }
  };

  function emptyDef() {
    return Object.fromEntries(DEF_COMP.map(([k]) => [k, { monthly:0, annual:0, comment:'' }]));
  }
  function emptyMonth() {
    const o = {}; EARN_KEYS.forEach(k => o[k] = 0); return o;
  }
  const ADV_DUE = ['15 June','15 September','15 December','15 March'];
  function emptyYear(fy) {
    return {
      regime: 'new',
      employer: 'Employer',
      metro: false,
      foodAddToGross: false,
      ptDeduct: true,
      extra: { rentPaid:0, eduLoan:0, donation:0, houseLoanPrev:0, profTax:0 },
      c80: Object.fromEntries(C80.map(([k]) => [k, {a:0,d:0}])),
      via: Object.fromEntries(VIA.map(([k]) => [k, {a:0,pe:0,d:0}])),
      ccd: Object.fromEntries(CCD.map(([k]) => [k, {a:0,pe:0,d:0}])),
      months: MONTHS.map(() => emptyMonth()),
      props: [],
      def: emptyDef(),
      advance: ADV_DUE.map(due => ({ due, amount:0, note:'' })),
      otherIncome: [
        { name:'Savings bank interest', amount:0, tta:true },
        { name:'Interest from other deposits', amount:0, tta:false },
        { name:'Other income', amount:0, tta:false }
      ],
      takeHomeMonth: 0,
      sales: [],
      dividends: []
    };
  }
  function emptyDb() {
    return { fy:'2026-27', years:{}, extraYears:{}, holdings:[] };
  }
  function fromSaved(p) {
    if (!p || typeof p !== 'object') return emptyDb();
    return { fy: p.fy || '2026-27', years: p.years || {}, extraYears: p.extraYears || {}, holdings: p.holdings || [] };
  }
  let db = emptyDb();
  let saveChain = Promise.resolve();
  let taxLoaded = false;
  function showLoadError(message) {
    taxLoaded = false;
    const box = document.getElementById('loadError');
    if (!box) return;
    box.hidden = false;
    box.textContent = (message || 'Could not load tax data') + ' Saving is turned off until a successful reload.';
  }
  let slabsEditing = false;
  let propRestoreMsg = '';
  function normalizeFy(fy) {
    return String(fy || '2026-27').replace(/[–—]/g, '-').trim();
  }
  function ensureFy() {
    db.fy = normalizeFy(db.fy);
    const listed = allYears();
    if (!listed[db.fy]) db.fy = listed['2026-27'] ? '2026-27' : (Object.keys(listed)[0] || '2026-27');
  }
  function yearStart(key) {
    const ycfg = allYears()[key];
    return ycfg && ycfg.start != null ? ycfg.start : 0;
  }
  function cloneProps(list) {
    return JSON.parse(JSON.stringify(list || []));
  }
  function propsFromOtherYear() {
    const cur = db.fy;
    const prev = prevFyKey();
    if (prev && db.years[prev] && (db.years[prev].props || []).length) {
      return { key: prev, props: db.years[prev].props };
    }
    let found = null;
    Object.keys(db.years || {}).forEach(k => {
      if (k === cur) return;
      const ps = db.years[k] && db.years[k].props;
      if (!ps || !ps.length) return;
      if (!found || yearStart(k) > yearStart(found.key)) found = { key: k, props: ps };
    });
    return found;
  }
  function y() {
    ensureFy();
    if (!db.years[db.fy]) db.years[db.fy] = emptyYear(db.fy);
    const d = db.years[db.fy];
    if (!d.def) d.def = emptyDef();
    DEF_COMP.forEach(([k]) => {
      if (!d.def[k]) d.def[k] = { monthly:0, annual:0, comment:'' };
    });
    if (d.def.food && !d.def.food.comment) {
      const cap = cfg().foodCap;
      d.def.food.comment = cap >= 8800
        ? 'Exempt up to ₹8,800/month (₹200 × 2 meals × 22 days) from FY 2026–27 — both regimes'
        : 'Exempt up to ₹2,200/month (₹50 × 2 meals × 22 days); mainly old regime before FY 2026–27';
    }
    d.months.forEach(m => {
      if (m.food == null) m.food = 0;
      if (m.foodEx == null) m.foodEx = 0;
      if (m.pt == null) m.pt = 0;
      if (m.vpf == null) m.vpf = 0;
    });
    if (d.def.pf && !d.def.pf.comment) {
      d.def.pf.comment = 'Statutory PF — usually 12% of Basic. Deduction, not part of gross. Goes to 80C.';
    }
    if (d.def.vpf && !d.def.vpf.comment) {
      d.def.vpf.comment = 'Maximum: 88% of Basic per month, or PF + VPF ≤ Basic per month';
    }
    if (d.def.incentive && !d.def.incentive.comment) {
      d.def.incentive.comment = 'Part of your offered package (CTC). Not added to tax here — when you receive it, enter the actual amount on Earnings (Special Payout / Arrears).';
    }
    if (!d.c80) d.c80 = Object.fromEntries(C80.map(([k]) => [k, {a:0,d:0}]));
    C80.forEach(([k]) => { if (!d.c80[k]) d.c80[k] = {a:0,d:0}; });
    if (!d.via) d.via = Object.fromEntries(VIA.map(([k]) => [k, {a:0,pe:0,d:0}]));
    VIA.forEach(([k]) => { if (!d.via[k]) d.via[k] = {a:0,pe:0,d:0}; });
    if (!d.ccd) d.ccd = Object.fromEntries(CCD.map(([k]) => [k, {a:0,pe:0,d:0}]));
    CCD.forEach(([k]) => { if (!d.ccd[k]) d.ccd[k] = {a:0,pe:0,d:0}; });
    if (!d.extra) d.extra = { rentPaid:0, eduLoan:0, donation:0, houseLoanPrev:0, profTax:0 };
    if (d.foodAddToGross == null) d.foodAddToGross = false;
    if (d.ptDeduct == null) d.ptDeduct = true;
    if (!d.advance || !d.advance.length) d.advance = ADV_DUE.map(due => ({ due, amount:0, note:'' }));
    if (!d.otherIncome) {
      d.otherIncome = [
        { name:'Savings bank interest', amount:0, tta:true },
        { name:'Interest from other deposits', amount:0, tta:false },
        { name:'Other income', amount:0, tta:false }
      ];
    }
    if (d.takeHomeMonth == null) d.takeHomeMonth = 0;
    if (!d.sales) d.sales = [];
    if (!d.dividends) d.dividends = [];
    d.props = d.props || [];
    if (!d.props.length && !d.propsSeeded) {
      d.propsSeeded = true;
      const src = propsFromOtherYear();
      if (src && src.props.length) {
        d.props = cloneProps(src.props);
        propRestoreMsg = 'Restored ' + src.props.length + ' propert' + (src.props.length === 1 ? 'y' : 'ies') + ' from ' + src.key;
      }
    }
    d.props.forEach(p => {
      if (p.principal == null) p.principal = 0;
      if (p.interest == null) p.interest = 0;
      if (p.inCalc == null) p.inCalc = true;
    });
    return d;
  }
  let serverCompute = null;
  const TAX_TABS = {
    tax: fy => '/api/tax/compute?fy=' + encodeURIComponent(fy),
    comp: fy => '/api/tax/compute?fy=' + encodeURIComponent(fy),
    define: fy => '/api/tax/year?fy=' + encodeURIComponent(fy),
    earnings: fy => '/api/tax/earnings?fy=' + encodeURIComponent(fy),
    deductions: fy => '/api/tax/deductions?fy=' + encodeURIComponent(fy),
    rent: fy => '/api/tax/properties?fy=' + encodeURIComponent(fy),
    advance: fy => '/api/tax/advance?fy=' + encodeURIComponent(fy),
    invest: () => '/api/tax/holdings',
    stocks: fy => '/api/tax/sales?fy=' + encodeURIComponent(fy),
    other: fy => '/api/tax/other-income?fy=' + encodeURIComponent(fy),
    filing: fy => '/api/tax/compute?fy=' + encodeURIComponent(fy),
    takehome: fy => '/api/tax/year?fy=' + encodeURIComponent(fy),
    slabs: fy => '/api/tax/year?fy=' + encodeURIComponent(fy)
  };
  async function loadTaxTab(view) {
    const path = TAX_TABS[view];
    if (!path) return;
    try {
      const res = await fetch(path(db.fy), { credentials: 'include' });
      if (res.status === 401) { location.href = '/login'; return; }
      if (!res.ok) { showLoadError('Could not load tax data'); return; }
      const payload = await res.json();
      if (view === 'tax' || view === 'comp' || view === 'filing') serverCompute = payload;
      if (view === 'earnings' && Array.isArray(payload)) y().months = payload;
      if (view === 'deductions') { y().c80 = payload.c80 || y().c80; y().via = payload.via || y().via; y().ccd = payload.ccd || y().ccd; }
      if (view === 'rent' && Array.isArray(payload)) y().props = payload;
      if (view === 'advance' && Array.isArray(payload)) y().advance = payload;
      if (view === 'invest' && Array.isArray(payload)) db.holdings = payload;
      if (view === 'stocks' && Array.isArray(payload)) y().sales = payload;
      if (view === 'other' && Array.isArray(payload)) y().otherIncome = payload;
    } catch {
      showLoadError('Could not load tax data');
    }
  }
  let savedSnapshot = null;
  async function taxRequest(path, options) {
    const res = await fetch(path, {
      credentials: 'include',
      headers: { 'Content-Type': 'application/json', ...((options && options.headers) || {}) },
      ...(options || {})
    });
    if (res.status === 401) { location.href = '/login'; throw new Error('Please sign in'); }
    if (res.status === 204) return null;
    const text = await res.text();
    const data = text ? JSON.parse(text) : null;
    if (!res.ok) throw new Error((data && data.message) || 'Could not save');
    return data;
  }
  function yearHeader(year) {
    return {
      regime: year.regime, employer: year.employer, metro: year.metro, foodAddToGross: year.foodAddToGross,
      ptDeduct: year.ptDeduct, actualTill: year.actualTill, takeHomeMonth: year.takeHomeMonth, propsSeeded: year.propsSeeded,
      extra: year.extra, earnCols: year.earnCols, newSlabs: year.newSlabs, oldSlabs: year.oldSlabs,
      stdNew: year.stdNew, stdOld: year.stdOld, foodCap: year.foodCap, foodNew: year.foodNew
    };
  }
  async function syncList(prev, next, createPath, updatePath, deletePath, idOf) {
    const before = new Map((prev || []).map(row => [String(idOf(row)), row]));
    const after = new Map();
    for (const row of next || []) {
      const id = idOf(row);
      const key = id == null || id === '' ? '' : String(id);
      if (!key || !before.has(key)) {
        const created = await taxRequest(createPath, { method: 'POST', body: JSON.stringify(row) });
        if (created) Object.assign(row, created);
        after.set(String(idOf(row)), row);
      } else {
        after.set(key, row);
        if (JSON.stringify(before.get(key)) !== JSON.stringify(row)) {
          const saved = await taxRequest(updatePath(id), { method: 'PUT', body: JSON.stringify(row) });
          if (saved) Object.assign(row, saved);
        }
      }
    }
    for (const id of before.keys()) {
      if (!after.has(id) && id !== 'undefined' && id !== 'null' && id !== '') {
        await taxRequest(deletePath(id), { method: 'DELETE' });
      }
    }
  }
  async function persistTax() {
    await taxRequest('/api/tax/settings', { method: 'PUT', body: JSON.stringify({ fy: db.fy }) });
    const prev = savedSnapshot || emptyDb();
    for (const [fy, year] of Object.entries(db.years || {})) {
      await taxRequest('/api/tax/years/' + encodeURIComponent(fy), { method: 'PUT', body: JSON.stringify(yearHeader(year)) });
      const months = year.months || [];
      for (let i = 0; i < months.length; i++) {
        await taxRequest('/api/tax/years/' + encodeURIComponent(fy) + '/months/' + i, { method: 'PUT', body: JSON.stringify(months[i]) });
      }
      for (const [component, item] of Object.entries(year.def || {})) {
        await taxRequest('/api/tax/years/' + encodeURIComponent(fy) + '/definitions/' + encodeURIComponent(component), { method: 'PUT', body: JSON.stringify(item) });
      }
      for (const section of ['c80', 'via', 'ccd']) {
        for (const [key, item] of Object.entries(year[section] || {})) {
          await taxRequest('/api/tax/years/' + encodeURIComponent(fy) + '/deductions/' + section + '/' + encodeURIComponent(key), { method: 'PUT', body: JSON.stringify(item) });
        }
      }
      const prevYear = (prev.years || {})[fy] || {};
      await syncList(prevYear.props, year.props, '/api/tax/years/' + encodeURIComponent(fy) + '/properties', id => '/api/tax/properties/' + id, id => '/api/tax/properties/' + id, row => row.id);
      await syncList(prevYear.sales, year.sales, '/api/tax/years/' + encodeURIComponent(fy) + '/sales', id => '/api/tax/sales/' + id, id => '/api/tax/sales/' + id, row => row.id);
      await syncList(prevYear.dividends, year.dividends, '/api/tax/years/' + encodeURIComponent(fy) + '/dividends', id => '/api/tax/dividends/' + id, id => '/api/tax/dividends/' + id, row => row.id);
      await syncList(prevYear.advance, year.advance, '/api/tax/years/' + encodeURIComponent(fy) + '/advance', id => '/api/tax/advance/' + id, id => '/api/tax/advance/' + id, row => row.id);
      await syncList(prevYear.otherIncome, year.otherIncome, '/api/tax/years/' + encodeURIComponent(fy) + '/other-income', id => '/api/tax/other-income/' + id, id => '/api/tax/other-income/' + id, row => row.id);
    }
    for (const [fy, rule] of Object.entries(db.extraYears || {})) {
      await taxRequest('/api/tax/rules/' + encodeURIComponent(fy), { method: 'PUT', body: JSON.stringify(rule) });
    }
    await syncList(prev.holdings, db.holdings, '/api/tax/holdings', id => '/api/tax/holdings/' + encodeURIComponent(id), id => '/api/tax/holdings/' + encodeURIComponent(id), row => row.id);
    db = fromSaved(await taxRequest('/api/tax'));
    savedSnapshot = JSON.parse(JSON.stringify(db));
  }
  function save() {
    if (!taxLoaded) { toast('Tax data did not load. Saving is turned off.'); return; }
    serverCompute = null;
    saveChain = saveChain.then(() => persistTax()).then(async () => {
      const computeRes = await fetch('/api/tax/compute?fy=' + encodeURIComponent(db.fy), { credentials: 'include' });
      if (computeRes.ok) serverCompute = await computeRes.json();
      renderAll();
    }).catch(() => toast('Could not save'));
  }
  const money = n => '₹' + Math.round(n || 0).toLocaleString('en-IN');
  const toast = m => {
    const t = document.getElementById('toast');
    if (!t) return;
    t.textContent = m;
    t.classList.add('show');
    setTimeout(() => t.classList.remove('show'), 2000);
  };
  function num(v) { return Math.max(0, Number(String(v).replace(/,/g,'')) || 0); }

  function defaultOldSlabs() {
    return [{upto:250000,rate:0},{upto:500000,rate:.05},{upto:1000000,rate:.20},{upto:Infinity,rate:.30}];
  }
  function cloneSlabs(slabs) {
    return (slabs || []).map(s => ({ upto: s.upto == null ? Infinity : s.upto, rate: Number(s.rate) || 0 }));
  }
  function allYears() {
    return Object.assign({}, YEARS, db.extraYears || {});
  }
  function fyKey(start) {
    return start + '-' + String(start + 1).slice(-2);
  }
  function prevFyKey() {
    const start = cfg().start;
    if (start == null) return null;
    const key = fyKey(start - 1);
    return allYears()[key] ? key : null;
  }
  function cfg() {
    const listed = allYears()[db.fy] || YEARS['2026-27'];
    const d = db.years[db.fy] || {};
    return {
      label: listed.label || ('FY ' + db.fy),
      start: listed.start,
      newSlabs: cloneSlabs(d.newSlabs || listed.newSlabs),
      oldSlabs: cloneSlabs(d.oldSlabs || listed.oldSlabs || defaultOldSlabs()),
      stdNew: d.stdNew != null ? d.stdNew : listed.stdNew,
      stdOld: d.stdOld != null ? d.stdOld : listed.stdOld,
      rebateNew: Object.assign({}, listed.rebateNew, d.rebateNew || {}),
      rebateOld: Object.assign({}, listed.rebateOld, d.rebateOld || {}),
      foodCap: d.foodCap != null ? d.foodCap : listed.foodCap,
      foodNew: d.foodNew != null ? d.foodNew : listed.foodNew,
      stcgEq: listed.stcgEq != null ? listed.stcgEq : (listed.start >= 2025 ? 0.20 : 0.15),
      ltcgEq: listed.ltcgEq != null ? listed.ltcgEq : (listed.start >= 2025 ? 0.125 : 0.10),
      ltcgEx: listed.ltcgEx != null ? listed.ltcgEx : (listed.start >= 2025 ? 125000 : 100000),
      ltcgOt: listed.ltcgOt != null ? listed.ltcgOt : 0.125
    };
  }
  function otherTotals() {
    const rows = y().otherIncome || [];
    const total = rows.reduce((s, r) => s + num(r.amount), 0);
    const sb = rows.reduce((s, r) => s + (r.tta ? num(r.amount) : 0), 0);
    return { total, sb };
  }
  function advanceTotal() {
    return (y().advance || []).reduce((s, r) => s + num(r.amount), 0);
  }
  const CG_KIND = [
    ['eq-st','Equity STCG (111A)'],
    ['eq-lt','Equity LTCG (112A)'],
    ['ot-st','Other STCG (slab)'],
    ['ot-lt','Other LTCG']
  ];
  function stockTotals() {
    const d = y();
    const out = { dividends:0, eqSt:0, eqLt:0, otSt:0, otLt:0 };
    (d.dividends || []).forEach(r => { out.dividends += num(r.amount); });
    (d.sales || []).forEach(r => {
      const g = num(r.sale) - num(r.cost);
      if (r.kind === 'eq-lt') out.eqLt += g;
      else if (r.kind === 'ot-st') out.otSt += g;
      else if (r.kind === 'ot-lt') out.otLt += g;
      else out.eqSt += g;
    });
    return out;
  }
  function cgTax(year, st) {
    const g = { eqSt: Math.max(0, st.eqSt), otSt: Math.max(0, st.otSt), eqLt: Math.max(0, st.eqLt), otLt: Math.max(0, st.otLt) };
    const setOff = (loss, keys) => keys.forEach(k => { const used = Math.min(loss, g[k]); g[k] -= used; loss -= used; });
    // short-term loss can reduce any gain; long-term loss only long-term gains
    setOff(Math.max(0, -st.eqSt) + Math.max(0, -st.otSt), ['otSt','eqSt','otLt','eqLt']);
    setOff(Math.max(0, -st.eqLt) + Math.max(0, -st.otLt), ['otLt','eqLt']);
    const eqLtTaxable = Math.max(0, g.eqLt - year.ltcgEx);
    const eqSt = g.eqSt * year.stcgEq;
    const eqLt = eqLtTaxable * year.ltcgEq;
    const otLt = g.otLt * year.ltcgOt;
    return { eqSt, eqLt, otLt, special: eqSt + eqLt + otLt, otStNet: g.otSt, eqLtTaxable };
  }
  function slabTax(income, slabs) {
    let tax = 0, prev = 0, rows = [];
    const ti = Math.max(0, income);
    for (const s of slabs) {
      const amt = Math.max(0, Math.min(ti, s.upto) - prev);
      const t = amt * s.rate;
      if (amt > 0) rows.push({ amt, rate:s.rate, tax:t });
      tax += t; prev = s.upto;
      if (ti <= s.upto) break;
    }
    return { tax, rows };
  }
  function hraMonth(m, rentAnnual, metro) {
    const rent = rentAnnual / 12;
    if (!m.hra || !rent || !m.basic) return 0;
    return Math.max(0, Math.min(m.hra, Math.max(0, rent - .1 * m.basic), (metro ? .5 : .4) * m.basic));
  }
  function totals() {
    const d = y();
    const t = emptyMonth();
    d.months.forEach(m => EARN_KEYS.forEach(k => t[k] += num(m[k])));
    t.food = t.food || 0;
    t.grossCore = t.basic + t.hra + t.special + t.conveyance + t.medical + t.payout + t.arrears;
    t.gross = t.grossCore + (d.foodAddToGross ? t.food : 0);
    return t;
  }
  function packageCtc() {
    const d = y();
    let salaryA = 0, salaryM = 0;
    DEF_COMP.forEach(([k]) => {
      if (k === 'pf' || k === 'vpf' || k === 'incentive') return;
      salaryA += num(d.def[k] && d.def[k].annual);
      salaryM += num(d.def[k] && d.def[k].monthly);
    });
    const foodA = num(d.def.food && d.def.food.annual);
    const foodM = num(d.def.food && d.def.food.monthly);
    const inc = num(d.def.incentive && d.def.incentive.annual);
    const pf = num(d.def.pf && d.def.pf.annual);
    const vpf = num(d.def.vpf && d.def.vpf.annual);
    const cashA = salaryA - foodA;
    const cashM = salaryM - foodM;
    const grossCompA = cashA + pf + vpf;
    const grossCompM = cashM + num(d.def.pf && d.def.pf.monthly) + num(d.def.vpf && d.def.vpf.monthly);
    const ctc = grossCompA + inc;
    return {
      salaryA, inc, pf, vpf, cashA,
      taxGrossA: d.foodAddToGross ? salaryA : cashA,
      taxGrossM: d.foodAddToGross ? salaryM : cashM,
      grossCompA, grossCompM, ctc
    };
  }
  function sumAD(obj, keys) {
    return keys.reduce((s,[k]) => {
      const row = (obj && obj[k]) || { a:0, d:0, pe:0 };
      return s + num(row.a) + num(row.d) + num(row.pe || 0);
    }, 0);
  }
  function loanOn(p) {
    return p.hasLoan !== false && (p.hasLoan || num(p.interest) > 0 || num(p.principal) > 0);
  }
  function propInCalc(p) {
    return p.inCalc !== false;
  }
  function houseProperty(regime) {
    const d = y();
    let letNet = 0, selfInterest = 0;
    (d.props || []).forEach(p => {
      if (!propInCalc(p)) return;
      const interest = loanOn(p) ? num(p.interest) : 0;
      if (p.type === 'self') {
        selfInterest += interest;
        return;
      }
      const nav = Math.max(0, num(p.rent) - num(p.muni));
      letNet += nav - nav * 0.3 - interest;
    });
    if (regime === 'new') return letNet > 0 ? letNet : 0;
    const net = letNet - Math.min(selfInterest, 200000);
    if (net >= 0) return net;
    return Math.max(net, -200000);
  }
  function propNet(p, regime) {
    const interest = loanOn(p) ? num(p.interest) : 0;
    if (p.type === 'self') return regime === 'new' ? 0 : -interest;
    const nav = Math.max(0, num(p.rent) - num(p.muni));
    return nav - nav * 0.3 - interest;
  }
  function propsPrincipal() {
    return (y().props || []).reduce((s, p) => s + (propInCalc(p) && loanOn(p) ? num(p.principal) : 0), 0);
  }
  function compute() {
    if (serverCompute && serverCompute.fy === db.fy && serverCompute.used && serverCompute.officeNew) return serverCompute;
    const year = cfg();
    const d = y();
    const t = totals();
    d.c80.pf.a = t.pf;
    d.c80.vpf.a = t.vpf || 0;
    d.c80.hlPrincipal.a = propsPrincipal();
    const prevHl = num(d.extra.houseLoanPrev);
    const rent = num(d.extra.rentPaid);
    d.months.forEach(m => {
      m.hraEx = hraMonth(m, rent, d.metro);
      m.foodEx = Math.min(num(m.food), year.foodCap);
    });
    const t2 = totals();
    const principal = propsPrincipal();
    d.c80.hlPrincipal.a = principal;
    const c80Salary = sumAD(d.c80, C80);
    const c80raw = c80Salary + prevHl;
    const c80Itr = Math.min(c80raw, 150000);
    const c80Office = Math.min(Math.max(0, c80Salary - principal), 150000);
    const via = sumAD(d.via, VIA) + num(d.extra.eduLoan) + num(d.extra.donation);
    const nps1b = Math.min(sumAD({nps1b:d.ccd.nps1b}, [['nps1b']]), 50000);
    const nps2 = sumAD({nps2:d.ccd.nps2}, [['nps2']]);
    const hpOld = houseProperty('old');
    const hpNew = houseProperty('new');
    const prof = ptOn(d) ? t.pt : 0;
    d.extra.profTax = prof;
    const oth = otherTotals();
    const stAll = stockTotals();
    function pack(regime, skipProp) {
      const std = regime === 'new' ? year.stdNew : year.stdOld;
      const hraEx = regime === 'old' ? t2.hraEx : 0;
      const foodEx = (regime === 'new' && !year.foodNew) ? 0 : t2.foodEx;
      const hpAmt = skipProp ? 0 : (regime === 'new' ? hpNew : hpOld);
      const c80 = regime === 'old' ? (skipProp ? c80Office : c80Itr) : 0;
      const tta = (regime === 'old' && !skipProp) ? Math.min(oth.sb, 10000) : 0;
      const st = skipProp ? { dividends:0, eqSt:0, eqLt:0, otSt:0, otLt:0 } : stAll;
      const cg = cgTax(year, st);
      const otherInc = skipProp ? 0 : oth.total + st.dividends + cg.otStNet;
      const gti = t2.gross - Math.min(std, t2.gross) - hraEx - foodEx - prof + hpAmt + otherInc;
      let ti = gti;
      if (regime === 'old') ti = gti - c80 - nps1b - nps2 - via - tta;
      else ti = gti - nps2;
      ti = Math.max(0, Math.round(ti));
      const slabs = regime === 'new' ? year.newSlabs : year.oldSlabs;
      const rebate = regime === 'new' ? year.rebateNew : year.rebateOld;
      const s = slabTax(ti, slabs);
      let rebateAmt = ti <= rebate.limit ? Math.min(s.tax, rebate.max) : 0;
      let after = Math.max(0, s.tax - rebateAmt);
      if (regime === 'new' && ti > rebate.limit && s.tax > (ti - rebate.limit)) {
        after = ti - rebate.limit;
        rebateAmt = s.tax - after;
      }
      const cess = (after + cg.special) * 0.04;
      const total = Math.round(after + cg.special + cess);
      return { std, hraEx, foodEx, gti, ti, tax:s.tax, rebateAmt, cess, total, rows:s.rows, hp: hpAmt, c80, nps1b: regime==='old'?nps1b:0, nps2, via: regime==='old'?via:0, otherInc, tta, dividend: st.dividends, otSt: cg.otStNet, cg, st };
    }
    const used = pack(d.regime, false);
    const office = pack(d.regime, true);
    const neu = pack('new', false);
    const old = pack('old', false);
    const officeNew = pack('new', true);
    const officeOld = pack('old', true);
    return {
      t: t2, used, office, neu, old, officeNew, officeOld, c80raw, hp: houseProperty(d.regime),
      declared: { c80: c80raw, c80Capped: c80Itr, c80OfficeRaw: Math.max(0, c80Salary - principal), nps1b, nps2, via, hra: t2.hraEx, food: t2.foodEx, pf: t.pf, rent: rent, hpLoss: hpOld < 0 ? Math.abs(hpOld) : 0, other: oth.total, tta: Math.min(oth.sb, 10000) }
    };
  }

  function rowHtml(label, val, bold) {
    return `<div class="row${bold?' b':''}"><span>${label}</span><span class="num">${money(val)}</span></div>`;
  }
  function rowMaybe(label, applied, declared, blocked) {
    if (blocked && declared > 0) {
      return `<div class="row skip"><span>${label}<small>Entered ${money(declared)} — not allowed in new regime. Switch to Old regime to apply.</small></span><span class="num">₹0</span></div>`;
    }
    if (blocked) {
      return `<div class="row skip"><span>${label}<small>Not allowed in new regime</small></span><span class="num">₹0</span></div>`;
    }
    return rowHtml(label, applied);
  }

  function tdsPlan(tax, includeAdvance) {
    const months = y().months;
    let last = -1;
    months.forEach((m, i) => { if (num(m.it) > 0) last = i; });
    const recoveredTds = months.reduce((s, m) => s + num(m.it), 0);
    const adv = includeAdvance === false ? 0 : advanceTotal();
    const recovered = recoveredTds + adv;
    const leftMonths = 11 - last;
    const next = last < 11 ? MONTHS[last + 1] : null;
    const remain = Math.round(tax - recovered);
    const planned = leftMonths > 0 ? Math.round(remain / leftMonths) : 0;
    return {
      last,
      lastName: last >= 0 ? MONTHS[last] : null,
      next,
      leftMonths,
      recoveredTds,
      adv,
      recovered,
      remain,
      planned
    };
  }

  function tdsPlanHtml(p) {
    if (!p.next) {
      return `<div class="lbl">TDS plan</div><div class="val">${money(p.recovered)}</div><div class="mini">All 12 months have TDS entered</div>`;
    }
    if (p.remain <= 0) {
      return `<div class="lbl">For ${p.next}</div><div class="val" style="color:var(--green)">₹0</div><div class="mini">TDS already covers the tax${p.lastName ? ' · last entry ' + p.lastName : ''}</div>`;
    }
    return `<div class="lbl">Planned TDS for ${p.next}</div><div class="val">${money(p.planned)}</div><div class="mini">${p.lastName ? 'TDS till ' + p.lastName + ' · ' : 'No TDS yet · '}${p.leftMonths} month${p.leftMonths===1?'':'s'} left · remaining ${money(p.remain)} ÷ ${p.leftMonths}</div>`;
  }

  function renderTax() {
    const r = compute();
    const d = y();
    const cheaper = r.officeNew.total <= r.officeOld.total ? 'new' : 'old';
    const p = tdsPlan(r.office.total, false);
    document.getElementById('taxStats').innerHTML = `
      <div class="card stat ${d.regime==='new'?'win':''}"><div class="lbl">New regime tax</div><div class="val">${money(r.officeNew.total)}</div><div class="mini">${cheaper==='new'?'Cheaper this year':'Higher'}</div></div>
      <div class="card stat ${d.regime==='old'?'win':''}"><div class="lbl">Old regime tax</div><div class="val">${money(r.officeOld.total)}</div><div class="mini">${cheaper==='old'?'Cheaper this year':'Higher'}</div></div>
      <div class="card stat">${tdsPlanHtml(p)}</div>`;
    const newOn = d.regime === 'new';
    document.getElementById('regimeNote').innerHTML = newOn
      ? `<strong>New regime is on.</strong> Standard deduction, food (up to the cap), employer NPS 80CCD(2) and professional tax reduce income. <strong>80C (including PF), 80D, HRA, 80CCD(1B), 80TTA and house-property loss do not.</strong> Open Deductions / enter rent for HRA, then switch to <strong>Old regime</strong> to see those apply.`
      : `<strong>Old regime is on.</strong> 80C (PF from Earnings is included, capped at ₹1.5 lakh), 80D, HRA (needs rent paid), 80CCD(1B), 80TTA on savings interest and house-property loss can reduce income. Food exemption still applies.`;
    document.getElementById('addBox').innerHTML =
      `<div class="hint" style="margin-bottom:8px">Gross salary — ${d.employer} (office view — no property, other income or stock gains)</div>` +
      rowHtml('Salary (Basic, HRA, allowances, arrears)', r.t.grossCore) +
      (d.foodAddToGross
        ? rowHtml('Food added on top of salary', r.t.food)
        : `<div class="row skip"><span>Food (already inside salary)<small>Exemption only — not added again to gross. That is why tax can fall.</small></span><span class="num">${money(r.t.food)}</span></div>`) +
      rowHtml('Gross for tax', r.t.gross, true);
    const taken = r.office.std + r.office.foodEx + r.office.hraEx + num(d.extra.profTax);
    document.getElementById('dedBox').innerHTML =
      `<div class="ital">Taken off salary in this regime</div>` +
      rowHtml('Professional tax', num(d.extra.profTax)) +
      rowHtml('Standard deduction', r.office.std, true) +
      rowHtml('Food / meal voucher exemption', r.office.foodEx) +
      rowMaybe('HRA exemption', r.office.hraEx, r.declared.hra, newOn) +
      rowHtml('Total deducted here', taken, true);
    document.getElementById('compute').innerHTML =
      rowHtml('Standard deduction', r.office.std, true) +
      `<div class="ital">Allowance exempt under Sec 10 / perquisite rules</div>` +
      rowMaybe('HRA exemption', r.office.hraEx, r.declared.hra, newOn) +
      rowHtml('Food / meal voucher exemption', r.office.foodEx) +
      rowMaybe('Deductions from income — Sec 80C (restricted to ₹1.5 lakh)', r.office.c80, r.declared.c80OfficeRaw, newOn) +
      rowMaybe('Deductions from income — Sec 80CCD (1B)', r.office.nps1b, r.declared.nps1b, newOn) +
      rowHtml('Deductions from income — Sec 80CCD (2) employer NPS', r.office.nps2) +
      rowMaybe('Deductions from income — Chapter VI-A', r.office.via, r.declared.via, newOn) +
      rowHtml('Total income (rounded)', r.office.ti, true) +
      rowHtml('Tax on total income (slabs)', r.office.tax) +
      rowHtml('Deduction from tax — sec 87A', r.office.rebateAmt) +
      rowHtml('Surcharge', 0) +
      rowHtml('Health & education cess', r.office.cess) +
      rowHtml('Total income tax (rounded)', r.office.total, true);
    document.getElementById('payBox').innerHTML =
      `<div class="ital">Income tax already paid (salary TDS only — advance tax is tracked on the ITR view)</div>` +
      rowHtml(d.employer + ' — TDS', p.recoveredTds, true) +
      (p.next ? rowHtml('Planned TDS for ' + p.next, Math.max(0, p.planned), true) : '') +
      rowHtml(p.remain>=0 ? 'Income tax payable — balance' : 'Refund (paid exceeds tax)', Math.abs(p.remain), true);
    renderHowTax();
    renderAdvance();
    renderOther();
    renderStocks();
    renderTakeHome();
  }

  function slabBreakHtml(title, pack, slabs) {
    const ti = pack.ti;
    let prev = 0, rows = '';
    slabs.forEach((s, i) => {
      const from = i ? prev + 1 : 0;
      const inBand = Math.max(0, Math.min(ti, s.upto) - prev);
      const tax = inBand * s.rate;
      const range = s.upto === Infinity ? `Above ${money(prev)}` : `${money(from)} – ${money(s.upto)}`;
      rows += `<tr${inBand ? '' : ' class="skip"'}><td>${range}</td><td class="num">${Math.round(inBand).toLocaleString('en-IN')}</td><td class="num">${Math.round(s.rate * 1000) / 10}%</td><td class="num">${Math.round(tax).toLocaleString('en-IN')}</td></tr>`;
      prev = s.upto === Infinity ? prev : s.upto;
    });
    return `<div class="card">${title ? `<div class="card-h">${title}</div>` : ''}<div class="card-b">
      ${rowHtml('Total income', ti, true)}
      <table class="ded" style="margin-top:10px"><thead><tr><th>Slab</th><th>Income in this slab</th><th>Rate</th><th>Tax</th></tr></thead><tbody>${rows}
      <tr class="tot"><td colspan="3">Tax on total income</td><td class="num">${Math.round(pack.tax).toLocaleString('en-IN')}</td></tr></tbody></table>
      <p class="hint" style="margin-top:10px">Each row is income that falls in that band × the rate. Unused slabs show ₹0. Rebate 87A ${money(pack.rebateAmt)} is not in this total.</p>
    </div></div>`;
  }
  function renderHowTax() {
    const r = compute();
    const year = cfg();
    document.getElementById('howTaxBox').innerHTML =
      slabBreakHtml('New regime (office view)', r.officeNew, year.newSlabs) +
      slabBreakHtml('Old regime (office view)', r.officeOld, year.oldSlabs);
  }
  function openFilingTaxModal(kind) {
    const r = compute();
    const year = cfg();
    const regime = y().regime;
    const slabs = regime === 'new' ? year.newSlabs : year.oldSlabs;
    const label = regime === 'new' ? 'New regime' : 'Old regime';
    const office = kind === 'office';
    const pack = office ? r.office : r.used;
    document.getElementById('taxModalTitle').textContent = office
      ? label + ' — office / salary only'
      : label + ' — ITR (salary + properties)';
    const hint = office
      ? 'Office total income (salary only — no property, dividends or capital gains).'
      : 'ITR total income (salary + properties, other income, dividends in slabs). Special-rate capital gains tax is extra, after slabs.';
    let extra = '';
    if (!office && pack.cg && pack.cg.special) {
      extra = rowHtml('Tax on equity STCG (111A)', pack.cg.eqSt) +
        rowHtml('Tax on equity LTCG (112A)', pack.cg.eqLt) +
        rowHtml('Tax on other LTCG', pack.cg.otLt);
    }
    document.getElementById('taxModalBody').innerHTML =
      `<p class="hint" style="margin-bottom:12px">${hint}</p>` +
      slabBreakHtml('', pack, slabs) +
      `<div class="ledger" style="margin-top:12px">
        ${rowHtml('Tax on total income (slabs)', pack.tax, true)}
        ${rowHtml('Less 87A rebate', pack.rebateAmt)}
        ${extra}
        ${rowHtml('Health & education cess', pack.cess)}
        ${rowHtml(office ? 'Tax (office / Form 16)' : 'Tax on ITR', pack.total, true)}
      </div>`;
    document.getElementById('taxModalBack').classList.add('show');
  }

  function renderAdvance() {
    const rows = y().advance;
    let h = '<table class="ded"><thead><tr><th>Due / date</th><th>Amount</th><th>Note</th><th></th></tr></thead><tbody>';
    let tot = 0;
    rows.forEach((r, i) => {
      tot += num(r.amount);
      h += `<tr>
        <td><input data-adv="${i}" data-f="due" value="${(r.due||'').replace(/"/g,'&quot;')}" style="text-align:left;max-width:none;width:100%"></td>
        <td><input data-adv="${i}" data-f="amount" value="${r.amount||0}"></td>
        <td><input data-adv="${i}" data-f="note" value="${(r.note||'').replace(/"/g,'&quot;')}" style="text-align:left;max-width:none;width:100%"></td>
        <td><button type="button" class="btn btn-g" data-del-adv="${i}">Remove</button></td>
      </tr>`;
    });
    h += `<tr class="tot"><td>TOTAL</td><td class="num">${Math.round(tot).toLocaleString('en-IN')}</td><td colspan="2"></td></tr></tbody></table>`;
    h += '<div class="card-b"><button type="button" class="btn btn-g" id="addAdv">+ Add payment</button></div>';
    document.getElementById('advBox').innerHTML = h;
  }

  function renderOther() {
    const rows = y().otherIncome;
    let h = '<table class="ded"><thead><tr><th>Source</th><th>Amount</th><th>80TTA</th><th></th></tr></thead><tbody>';
    let tot = 0;
    rows.forEach((r, i) => {
      tot += num(r.amount);
      h += `<tr>
        <td><input data-oi="${i}" data-f="name" value="${(r.name||'').replace(/"/g,'&quot;')}" style="text-align:left;max-width:none;width:100%"></td>
        <td><input data-oi="${i}" data-f="amount" value="${r.amount||0}"></td>
        <td style="text-align:center"><input type="checkbox" data-oi="${i}" data-f="tta" ${r.tta?'checked':''}></td>
        <td><button type="button" class="btn btn-g" data-del-oi="${i}">Remove</button></td>
      </tr>`;
    });
    h += `<tr class="tot"><td>TOTAL</td><td class="num">${Math.round(tot).toLocaleString('en-IN')}</td><td colspan="2"></td></tr></tbody></table>`;
    h += '<div class="card-b"><button type="button" class="btn btn-g" id="addOi">+ Add source</button></div>';
    document.getElementById('otherBox').innerHTML = h;
  }

  function kindSelect(cur, i) {
    return `<select data-sale="${i}" data-f="kind">${CG_KIND.map(([k,l]) => `<option value="${k}" ${cur===k?'selected':''}>${l}</option>`).join('')}</select>`;
  }
  function renderStocks() {
    const d = y();
    const year = cfg();
    const st = stockTotals();
    const cg = cgTax(year, st);
    document.getElementById('stockHero').innerHTML = `
      <div class="card stat"><div class="lbl">Dividends (slabs)</div><div class="val">${money(st.dividends)}</div><div class="mini">Added to taxable income</div></div>
      <div class="card stat"><div class="lbl">Equity STCG / LTCG</div><div class="val">${money(Math.max(0,st.eqSt))} / ${money(st.eqLt)}</div><div class="mini">LTCG exempt ${money(year.ltcgEx)} · taxable ${money(cg.eqLtTaxable)} after loss set-off</div></div>
      <div class="card stat"><div class="lbl">Special-rate tax</div><div class="val">${money(cg.special)}</div><div class="mini">STCG ${Math.round(year.stcgEq*100)}% · LTCG ${year.ltcgEq*100}% · cess extra on ITR</div></div>`;
    let sh = '<table class="ded"><thead><tr><th>Date</th><th>Scrip / fund</th><th>Qty</th><th>Sale value</th><th>Cost</th><th>Gain</th><th>Type</th><th></th></tr></thead><tbody>';
    let gtot = 0;
    (d.sales || []).forEach((r, i) => {
      const g = num(r.sale) - num(r.cost);
      gtot += g;
      sh += `<tr>
        <td><input data-sale="${i}" data-f="date" value="${(r.date||'').replace(/"/g,'&quot;')}" style="text-align:left;max-width:120px"></td>
        <td><input data-sale="${i}" data-f="name" value="${(r.name||'').replace(/"/g,'&quot;')}" style="text-align:left;max-width:none;width:100%"></td>
        <td><input data-sale="${i}" data-f="qty" value="${r.qty||0}"></td>
        <td><input data-sale="${i}" data-f="sale" value="${r.sale||0}"></td>
        <td><input data-sale="${i}" data-f="cost" value="${r.cost||0}"></td>
        <td class="num">${Math.round(g).toLocaleString('en-IN')}</td>
        <td>${kindSelect(r.kind||'eq-st', i)}</td>
        <td><button type="button" class="btn btn-g" data-del-sale="${i}">Remove</button></td>
      </tr>`;
    });
    sh += `<tr class="tot"><td colspan="5">TOTAL GAIN</td><td class="num">${Math.round(gtot).toLocaleString('en-IN')}</td><td colspan="2"></td></tr></tbody></table>`;
    sh += '<div class="card-b"><button type="button" class="btn btn-g" id="addSale">+ Add sale</button></div>';
    document.getElementById('salesBox').innerHTML = sh;
    let dh = '<table class="ded"><thead><tr><th>Source / company</th><th>Amount</th><th></th></tr></thead><tbody>';
    let dt = 0;
    (d.dividends || []).forEach((r, i) => {
      dt += num(r.amount);
      dh += `<tr>
        <td><input data-div="${i}" data-f="source" value="${(r.source||'').replace(/"/g,'&quot;')}" style="text-align:left;max-width:none;width:100%"></td>
        <td><input data-div="${i}" data-f="amount" value="${r.amount||0}"></td>
        <td><button type="button" class="btn btn-g" data-del-div="${i}">Remove</button></td>
      </tr>`;
    });
    dh += `<tr class="tot"><td>TOTAL</td><td class="num">${Math.round(dt).toLocaleString('en-IN')}</td><td></td></tr></tbody></table>`;
    dh += '<div class="card-b"><button type="button" class="btn btn-g" id="addDiv">+ Add dividend</button></div>';
    document.getElementById('divBox').innerHTML = dh;
  }

  const INV_TYPES = {
    share: { label:'Listed share', months:12, eq:true },
    eqmf: { label:'Equity mutual fund / ETF', months:12, eq:true },
    goldetf: { label:'Gold / silver ETF (listed)', months:12 },
    debt: { label:'Debt mutual fund', months:24 },
    gold: { label:'Physical gold', months:24 },
    unlisted: { label:'Unlisted share', months:24 }
  };
  let sellKey = null;
  const esc = s => String(s || '').replace(/&/g,'&amp;').replace(/</g,'&lt;').replace(/"/g,'&quot;');
  const round2 = n => Math.round(n * 100) / 100;
  const qtyFmt = n => (Math.round(n * 10000) / 10000).toLocaleString('en-IN', { maximumFractionDigits:4 });
  const lotKey = l => l.type + '|' + l.name.trim().toLowerCase();
  const linkedSales = () => Object.values(db.years).flatMap(d => d.sales || []).filter(s => s.lotId);
  const leftQty = l => Math.max(0, l.qty - linkedSales().reduce((a, s) => a + (s.lotId === l.id ? num(s.qty) : 0), 0));
  const lotsOf = key => db.holdings.filter(l => lotKey(l) === key).sort((a, b) => a.date.localeCompare(b.date));
  const fyOfDate = iso => { const [yr, mo] = iso.split('-').map(Number); return fyKey(mo >= 4 ? yr : yr - 1); };
  function cgKind(lot, sellDate) {
    const t = INV_TYPES[lot.type];
    if (lot.type === 'debt' && lot.date >= '2023-04-01') return 'ot-st';
    const [yr, mo, day] = lot.date.split('-').map(Number);
    const limit = new Date(Date.UTC(yr, mo - 1 + t.months, day)).toISOString().slice(0, 10);
    return (t.eq ? 'eq-' : 'ot-') + (sellDate > limit ? 'lt' : 'st');
  }
  function sellUnits(key, date, qty, price, charges) {
    if (!date || !(qty > 0) || !(price > 0)) return 'Enter sale date, quantity and price';
    const fy = fyOfDate(date);
    if (!allYears()[fy]) return 'FY ' + fy + ' is not in your year list';
    const lots = lotsOf(key);
    const ids = new Set(lots.map(l => l.id));
    if (linkedSales().some(s => ids.has(s.lotId) && s.date > date)) return 'A later sale is already recorded. Remove it, then enter sales in date order';
    const open = lots.filter(l => l.date <= date).map(l => ({ l, left: leftQty(l) })).filter(o => o.left > 1e-6);
    if (qty > open.reduce((a, o) => a + o.left, 0) + 1e-6) return 'You did not hold that many units on that date';
    if (!db.years[fy]) db.years[fy] = emptyYear(fy);
    const list = db.years[fy].sales = db.years[fy].sales || [];
    let need = qty;
    open.forEach(({ l, left }) => {
      if (need <= 1e-6) return;
      const q = Math.min(left, need);
      need -= q;
      let unit = l.price;
      if (INV_TYPES[l.type].eq && l.date < '2018-02-01' && l.fmv > 0) unit = Math.max(l.price, Math.min(l.fmv, price));
      list.push({ lotId:l.id, buyDate:l.date, date, name:l.name, qty:q, sale:round2(q * price),
        cost:round2(q * unit + l.charges * q / l.qty + charges * q / qty), kind:cgKind(l, date) });
    });
    return '';
  }
  function renderInvest() {
    const sel = document.getElementById('invType');
    if (!sel.options.length) sel.innerHTML = Object.entries(INV_TYPES).map(([k, t]) => `<option value="${k}">${t.label}</option>`).join('');
    const groups = {};
    db.holdings.forEach(l => {
      const g = groups[lotKey(l)] = groups[lotKey(l)] || { name:l.name, type:l.type, qty:0, cost:0 };
      const left = leftQty(l);
      g.qty += left;
      g.cost += left * (l.price + l.charges / l.qty);
    });
    const held = Object.entries(groups).filter(([, g]) => g.qty > 1e-6);
    document.getElementById('invHold').innerHTML = held.length
      ? '<table class="ded"><thead><tr><th>Name</th><th>Type</th><th>Units held</th><th>Cost</th><th></th></tr></thead><tbody>' +
        held.map(([k, g]) => `<tr><td>${esc(g.name)}</td><td class="num">${INV_TYPES[g.type].label}</td><td class="num">${qtyFmt(g.qty)}</td><td class="num">${money(g.cost)}</td><td class="num"><button type="button" class="btn btn-g" data-sell="${esc(k)}">Sell</button></td></tr>`).join('') +
        '</tbody></table>'
      : '<div class="card-b hint">Nothing held yet. Add a purchase above.</div>';
    document.getElementById('invLots').innerHTML = db.holdings.length
      ? '<table class="ded"><thead><tr><th>Name</th><th>Buy date</th><th>Bought</th><th>Price</th><th>Left</th><th></th></tr></thead><tbody>' +
        db.holdings.map(l => { const left = leftQty(l); return `<tr><td>${esc(l.name)}</td><td class="num">${l.date}</td><td class="num">${qtyFmt(l.qty)}</td><td class="num">${l.price}</td><td class="num">${qtyFmt(left)}</td><td class="num">${left >= l.qty - 1e-6 ? `<button type="button" class="btn btn-g" data-del-lot="${l.id}">Remove</button>` : '<span class="hint">has sales</span>'}</td></tr>`; }).join('') +
        '</tbody></table>'
      : '<div class="card-b hint">No purchases recorded.</div>';
    document.getElementById('invSell').style.display = sellKey && groups[sellKey] ? '' : 'none';
    if (sellKey && groups[sellKey]) document.getElementById('invSellTitle').textContent = 'Sell ' + groups[sellKey].name;
  }
  function bindInvest() {
    const val = id => document.getElementById(id).value;
    const clear = ids => ids.forEach(id => document.getElementById(id).value = '');
    document.getElementById('view-invest').addEventListener('click', e => {
      if (e.target.id === 'invAdd') {
        const lot = { id:Date.now().toString(36) + Math.random().toString(36).slice(2, 6), type:val('invType'), name:val('invName').trim(),
          date:val('invDate'), qty:num(val('invQty')), price:num(val('invPrice')), charges:num(val('invCharges')), fmv:num(val('invFmv')) };
        if (!lot.name || !lot.date || !lot.qty || !lot.price) { toast('Enter name, date, quantity and price'); return; }
        db.holdings.push(lot);
        clear(['invName','invDate','invQty','invPrice','invCharges','invFmv']);
        renderAll();
      }
      if (e.target.dataset.sell) { sellKey = e.target.dataset.sell; clear(['sellDate','sellQty','sellPrice','sellCharges']); renderInvest(); }
      if (e.target.id === 'sellCancel') { sellKey = null; renderInvest(); }
      if (e.target.id === 'sellSave') {
        const date = val('sellDate');
        const err = sellUnits(sellKey, date, num(val('sellQty')), num(val('sellPrice')), num(val('sellCharges')));
        if (err) { toast(err); return; }
        sellKey = null;
        renderAll();
        toast('Sale added to Stocks & gains, FY ' + fyOfDate(date));
      }
      if (e.target.dataset.delLot && confirm('Remove this purchase?')) {
        db.holdings = db.holdings.filter(l => l.id !== e.target.dataset.delLot);
        renderAll();
      }
    });
  }

  function renderTakeHome() {
    const d = y();
    const sel = document.getElementById('takeHomeMonth');
    const idx = Math.min(Math.max(0, num(d.takeHomeMonth)), 11);
    sel.innerHTML = MONTHS.map((n, i) => `<option value="${i}" ${i===idx?'selected':''}>${n}</option>`).join('');
    const m = d.months[idx];
    const p = tdsPlan(compute().office.total, false);
    const fyStart = cfg().start;
    const calYear = idx < 9 ? fyStart : fyStart + 1;
    const payDate = new Date(calYear, (3 + idx) % 12 + 1, 0);
    const today = new Date(); today.setHours(0,0,0,0);
    const paid = today >= payDate;
    const payTxt = payDate.toLocaleDateString('en-IN', { day:'numeric', month:'short', year:'numeric' });
    const core = [
      ['basic','Basic'],
      ['hra','House Rent Allowance'],
      ['conveyance','Conveyance Allowance'],
      ['special','Special Allowance']
    ];
    const extraEarn = [
      ['medical','Medical Allowance'],
      ['payout','Special Payout'],
      ['arrears','Arrears (Gross)']
    ];
    let earnTot = 0;
    const earnRows = [];
    core.forEach(([k, lab]) => {
      const v = num(m[k]);
      earnTot += v;
      earnRows.push([lab, v]);
    });
    extraEarn.forEach(([k, lab]) => {
      if (!colOn(d, k)) return;
      const v = num(m[k]);
      if (!v) return;
      earnTot += v;
      earnRows.push([lab, v]);
    });
    if (d.foodAddToGross && colOn(d, 'food') && num(m.food)) {
      earnTot += num(m.food);
      earnRows.push(['Food', num(m.food)]);
    }
    const showPt = colOn(d, 'pt');
    const pt = showPt ? num(m.pt) : 0;
    const pf = colOn(d, 'pf') ? num(m.pf) : 0;
    const vpf = colOn(d, 'vpf') ? num(m.vpf) : 0;
    let tds = num(m.it);
    const planned = !paid && !tds && idx > p.last && p.planned > 0;
    if (planned) tds = Math.max(0, p.planned);
    const dedRows = [
      ...(showPt ? [['Profession tax', pt]] : []),
      ...(colOn(d,'pf') ? [['Provident fund — employee contribution', pf]] : []),
      ...(vpf ? [['Voluntary provident fund', vpf]] : []),
      [planned ? 'TDS (planned — not yet entered)' : 'TDS (tax deducted at source)', tds]
    ];
    const dedTot = pt + pf + vpf + tds;
    const net = earnTot - dedTot;
    const slipRow = ([lab, v]) => `<div class="slip-row"><span>${lab}</span><span class="amt">₹${Math.round(v).toLocaleString('en-IN')}</span></div>`;
    document.getElementById('slipBox').innerHTML = `
      <div class="card-h">${MONTHS[idx]} — ${paid ? 'take home · paid on ' + payTxt : 'expected take home · due ' + payTxt}</div>
      <div class="card-b">
        <div class="slip-grid">
          <div class="card">
            <div class="slip-head"><span class="slip-dot" style="background:var(--green)"></span><div class="slip-head-txt"><div class="t">Earnings</div><div class="s">(A) ${paid ? 'what was credited' : 'what gets credited'}</div></div></div>
            <div class="slip-body">
              <div class="slip-rows">${earnRows.map(slipRow).join('')}</div>
              <div class="slip-total"><span>Total earnings</span><span>₹${Math.round(earnTot).toLocaleString('en-IN')}</span></div>
            </div>
          </div>
          <div class="card">
            <div class="slip-head"><span class="slip-dot" style="background:var(--amber)"></span><div class="slip-head-txt"><div class="t">Deductions</div><div class="s">(B) ${paid ? 'taken off before payout' : 'to be taken off before payout'}</div></div></div>
            <div class="slip-body">
              <div class="slip-rows">${dedRows.map(slipRow).join('')}</div>
              <div class="slip-total"><span>Total deductions</span><span>₹${Math.round(dedTot).toLocaleString('en-IN')}</span></div>
            </div>
          </div>
        </div>
        <div class="slip-net">
          <div><div class="lbl">${paid ? 'Net salary credited' : 'Expected net salary'} — (A) − (B)</div><div class="val">₹${Math.round(net).toLocaleString('en-IN')}</div></div>
          <div class="sub">₹${Math.round(earnTot).toLocaleString('en-IN')} earned − ₹${Math.round(dedTot).toLocaleString('en-IN')} deducted</div>
        </div>
      </div>
      <p class="hint" style="padding:0 16px 16px">Profession tax is the Prof. Tax you typed on Earnings for this month (August can be ₹1,250 and other months ₹0). The switch above only controls whether it is reduced from taxable income in the tax calculation — ${ptOn(d) ? 'it is ON now.' : 'it is OFF now (tax is calculated as if your office has not considered it yet).'} If this month has no TDS yet, the planned TDS figure (from the office / salary-only view) is used so take-home is expected, not zero tax.</p>`;
  }

  function openColsModal() {
    const d = y();
    document.getElementById('colsModalBody').innerHTML =
      `<p class="hint" style="margin-bottom:10px">Turn off any component you never use — it disappears from the Earnings table (and Take home) for this FY. Nothing is deleted; switch it back on any time.</p>` +
      EARN_GROUPS.filter(g => g.cls !== 'g-ex').map(g => `
        <div style="margin-bottom:14px">
          <div class="ital" style="margin-bottom:6px">${g.label}</div>
          ${g.keys.map(k => `
            <label class="switch" style="display:flex;justify-content:space-between;padding:8px 0;border-bottom:1px solid var(--border)">
              <span>${EARN_LABELS[k]}</span>
              <span style="display:flex;align-items:center;gap:8px"><input type="checkbox" data-earncol="${k}" ${colOn(d,k)?'checked':''}><span class="switch-ui"></span></span>
            </label>`).join('')}
        </div>`).join('');
    document.getElementById('colsModalBack').classList.add('show');
  }
  function renderEarn() {
    const d = y();
    const t = totals();
    const p = tdsPlan(compute().office.total, false);
    document.getElementById('tdsPlanEarn').innerHTML = p.next
      ? `<strong>For ${p.next}:</strong> enter ${money(Math.max(0, p.planned))} TDS` +
        ` <span class="hint">(${p.lastName ? 'TDS till ' + p.lastName : 'no TDS yet'} · remaining ${money(p.remain)} ÷ ${p.leftMonths} remaining months). Type it in the Income Tax column yourself.</span>`
      : `<span class="hint">TDS is entered for all 12 months. Recovered ${money(p.recovered)}.</span>`;
    document.getElementById('tdsPlanEarn').innerHTML +=
      ` <span class="hint">Months with TDS are locked — My definition only updates rows where Income Tax is 0.</span>`;
    const GROSS_PARTS = [
      ['basic','Basic'],['hra','HRA'],['special','Special Allowance'],['conveyance','Conveyance'],
      ['medical','Medical'],['payout','Special Payout'],['arrears','Arrears']
    ];
    const parts = GROSS_PARTS.filter(([k]) => t[k] > 0).map(([k, lab]) => `${lab} ${money(t[k])}`);
    if (d.foodAddToGross && t.food > 0) parts.push('Food ' + money(t.food));
    const skipped = GROSS_PARTS.filter(([k]) => !t[k]).map(([, lab]) => lab);
    let foodNote = d.foodAddToGross
      ? (t.food ? '' : '')
      : ` Food ${money(t.food)} is not in this total (already inside salary — exemption only).`;
    document.getElementById('earnGross').innerHTML = parts.length
      ? `<strong>Gross for tax ${money(t.gross)}</strong> = ${parts.join(' + ')}.` +
        (skipped.length ? ` <span class="hint">${skipped.join(', ')} ${skipped.length===1?'is':'are'} 0, so not added.</span>` : '') +
        `<span class="hint">${foodNote} Provident Fund, VPF, professional tax and TDS are deductions, not part of gross.</span>`
      : `<span class="hint">Gross for tax is ₹0 — fill Basic / HRA / allowances on the months below (or My definition).</span>`;
    function visible(k) {
      if (k === 'hraEx') return colOn(d, 'hra');
      if (k === 'foodEx') return colOn(d, 'food');
      return colOn(d, k);
    }
    const GROUPS = EARN_GROUPS.map(g => ({ ...g, keys: g.keys.filter(visible) })).filter(g => g.keys.length);
    const VIS_KEYS = EARN_KEYS.filter(visible);
    const grpStart = new Set(GROUPS.map(g => g.keys[0]));
    let html = '<table class="data"><thead>' +
      '<tr class="grp"><th class="g-blank" rowspan="2">Month</th>' +
      GROUPS.map(g => `<th class="${g.cls} g-start" colspan="${g.keys.length}">${g.label}</th>`).join('') +
      '</tr><tr class="lbl">' +
      GROUPS.map(g => g.keys.map((k, i) => `<th${i===0?' class="g-start"':''}>${EARN_LABELS[k]}</th>`).join('')).join('') +
      '</tr></thead><tbody>';
    MONTHS.forEach((name, i) => {
      const m = d.months[i];
      const locked = num(m.it) > 0;
      html += `<tr class="${locked?'locked':''}"><td><div class="month-cell">${name}${locked?'<span class="locked-badge" title="My definition will not overwrite this row">TDS set</span>':''}</div></td>` + VIS_KEYS.map(k => {
        const ro = (k === 'hraEx' || k === 'foodEx') ? 'readonly' : '';
        const start = grpStart.has(k) ? ' g-start' : '';
        return `<td class="${start}"><input data-m="${i}" data-k="${k}" value="${m[k]||0}" ${ro}></td>`;
      }).join('') + '</tr>';
    });
    html += `<tr class="tot"><td>TOTAL</td>` + VIS_KEYS.map(k => `<td class="num${grpStart.has(k)?' g-start':''}">${Math.round(t[k]).toLocaleString('en-IN')}</td>`).join('') + '</tr></tbody></table>';
    document.getElementById('earnTable').innerHTML = html;
  }

  function dedTable(titleKeys, store, hasPe) {
    const d = y();
    let h = `<table class="ded"><thead><tr><th>Investment type</th><th>Actuals (A)</th>${hasPe?'<th>Prev. employment (PE)</th>':''}<th>Declaration (D)</th><th>(A)+(D)${hasPe?'+(PE)':''}</th></tr></thead><tbody>`;
    let tot = 0;
    titleKeys.forEach(([k, lab]) => {
      const row = d[store][k];
      const sum = num(row.a)+num(row.d)+num(row.pe||0);
      tot += sum;
      const lock = store==='c80' && (k==='pf' || k==='vpf' || k==='hlPrincipal');
      h += `<tr><td>${lab}</td><td><input data-s="${store}" data-k="${k}" data-f="a" value="${row.a||0}" ${lock?'readonly':''}></td>`;
      if (hasPe) h += `<td><input data-s="${store}" data-k="${k}" data-f="pe" value="${row.pe||0}"></td>`;
      h += `<td><input data-s="${store}" data-k="${k}" data-f="d" value="${row.d||0}"></td><td class="num">${sum.toLocaleString('en-IN')}</td></tr>`;
    });
    h += `<tr class="tot"><td>TOTAL</td><td colspan="${hasPe?3:2}"></td><td class="num">${tot.toLocaleString('en-IN')}</td></tr></tbody></table>`;
    return h;
  }
  function renderDed() {
    y().c80.pf.a = totals().pf;
    y().c80.vpf.a = totals().vpf || 0;
    y().c80.hlPrincipal.a = propsPrincipal();
    y().extra.profTax = ptOn(y()) ? totals().pt : 0;
    document.getElementById('c80').innerHTML = dedTable(C80, 'c80', false);
    document.getElementById('via').innerHTML = dedTable(VIA, 'via', true);
    document.getElementById('ccd').innerHTML = dedTable(CCD, 'ccd', true);
    const e = y().extra;
    const extraRows = [
      ['rentPaid','Rent paid (HRA)'],
      ['eduLoan','Education loan interest (80E)'],
      ['donation','Donation (80G)'],
      ['houseLoanPrev','House loan principal — previous employment (80C, ITR only)'],
      ['profTax','Professional tax']
    ];
    document.getElementById('extra').innerHTML = `
      <div class="ledger">
        ${extraRows.map(([k,l]) => {
          const lock = k === 'profTax';
          return `<div class="row"><span>${l}${lock?'<small>Sum of Prof. Tax on Earnings — type it on the month (e.g. August ₹1,250)</small>':''}</span><input data-extra="${k}" value="${e[k]||0}" ${lock?'readonly':''}></div>`;
        }).join('')}
        <div class="row"><span>Employer name for TDS line</span><input type="text" data-extra="employer" value="${y().employer||''}" style="width:160px"></div>
        <label class="hint" style="display:flex;gap:8px;align-items:center;margin-top:8px"><input type="checkbox" id="metro" ${y().metro?'checked':''}> Metro city (HRA 50% of basic)</label>
      </div>`;
  }

  function emptyProp() {
    return { name:'', type:'let', rent:0, muni:0, hasLoan:false, interest:0, principal:0, inCalc:true };
  }
  function renderProps() {
    const d = y();
    if (propRestoreMsg) { toast(propRestoreMsg); propRestoreMsg = ''; }
    const prev = prevFyKey();
    const copyBtn = document.getElementById('copyPropsPrev');
    if (!prev || !(db.years[prev] && (db.years[prev].props || []).length)) {
      const other = propsFromOtherYear();
      if (!other) copyBtn.style.display = 'none';
      else {
        copyBtn.style.display = '';
        const lab = (allYears()[other.key] && allYears()[other.key].label) || other.key;
        copyBtn.textContent = 'Copy properties from ' + lab.replace(/\s*\(.*\)\s*$/, '');
        copyBtn.dataset.from = other.key;
      }
    } else {
      copyBtn.style.display = '';
      const lab = (allYears()[prev] && allYears()[prev].label) || prev;
      copyBtn.textContent = 'Copy properties from ' + lab.replace(/\s*\(.*\)\s*$/, '');
      copyBtn.dataset.from = prev;
    }
    const hpOld = houseProperty('old');
    const hpNew = houseProperty('new');
    let h = `<div class="card-b" style="border-bottom:1px solid var(--border)">
      <div class="row" style="display:flex;justify-content:space-between;gap:12px;padding:4px 0"><span>Properties in calculation</span><strong>${d.props.filter(propInCalc).length} of ${d.props.length}</strong></div>
      <div class="row" style="display:flex;justify-content:space-between;gap:12px;padding:4px 0"><span>Home-loan principal → 80C</span><strong>${money(propsPrincipal())}</strong></div>
      <div class="row" style="display:flex;justify-content:space-between;gap:12px;padding:4px 0"><span>House property (old regime, after ₹2 lakh loss cap)</span><strong>${money(hpOld)}</strong></div>
      <div class="row" style="display:flex;justify-content:space-between;gap:12px;padding:4px 0"><span>House property (new regime)</span><strong>${money(hpNew)}</strong></div>
    </div>`;
    if (!d.props.length) {
      const other = propsFromOtherYear();
      const otherNote = other
        ? ` ${other.props.length} propert${other.props.length===1?'y':'ies'} still saved on ${other.key}. Use the copy button above, or switch the FY dropdown to that year.`
        : '';
      h += `<div class="card-b hint">Add each house separately. + Add property opens a popup. Saved houses sit on one line — View, Edit or Remove from there.${otherNote}</div>`;
      document.getElementById('propBox').innerHTML = h;
      return;
    }
    d.props.forEach((p,i) => {
      const netOld = propNet(p, 'old');
      const on = propInCalc(p);
      const kind = p.type === 'self' ? 'Self-occupied' : 'Let-out';
      const loan = loanOn(p) ? ('Loan ' + money(p.interest) + ' int · ' + money(p.principal) + ' prin') : 'No loan';
      const extra = p.type === 'self' ? loan : ('Rent ' + money(p.rent) + ' · ' + loan);
      h += `<div class="prop-row${on?'':' off'}">
        <div><strong>${(p.name || ('Property '+(i+1))).replace(/</g,'')}</strong><div class="hint">${extra}</div></div>
        <div>${kind}</div>
        <div class="num">${money(netOld)}</div>
        <label class="switch">
          <input type="checkbox" data-p="${i}" data-f="inCalc" ${on?'checked':''}>
          <span class="switch-ui"></span>
          <span class="hint">${on?'In calc':'Off'}</span>
        </label>
        <div class="prop-actions">
          <button type="button" class="btn btn-g" data-prop-view="${i}">View</button>
          <button type="button" class="btn btn-g" data-prop-edit="${i}">Edit</button>
          <button type="button" class="btn btn-g" data-prop-del="${i}">Remove</button>
        </div>
      </div>`;
    });
    h += '<div class="card-b hint">Let-out: rent − municipal tax − 30% standard deduction − that house’s interest. Self-occupied: interest only (old regime, ₹2 lakh cap). Principal goes to 80C. New regime: no self-occupied interest and no house-property loss vs salary.</div>';
    document.getElementById('propBox').innerHTML = h;
  }

  let propDraft = { idx: null, mode: 'edit' };
  function closePropModal() {
    document.getElementById('propModalBack').classList.remove('show');
  }
  function fillPropForm(p, readonly) {
    const dis = readonly ? 'disabled' : '';
    const rentOff = readonly || p.type === 'self' ? 'disabled' : '';
    const loanOff = readonly || !p.hasLoan ? 'disabled' : '';
    document.getElementById('propModalBody').innerHTML = `
      <div class="prop-grid">
        <div><label class="hint">Name</label><input id="pfName" value="${(p.name||'').replace(/"/g,'&quot;')}" style="text-align:left;width:100%;max-width:none" ${dis}></div>
        <div><label class="hint">Use</label>
          <select id="pfType" style="width:100%" ${dis}>
            <option value="self" ${p.type==='self'?'selected':''}>Self-occupied</option>
            <option value="let" ${p.type==='let'?'selected':''}>Let-out</option>
          </select>
        </div>
        <div><label class="hint">In tax calculation</label>
          <label class="switch" style="margin-top:8px"><input type="checkbox" id="pfInCalc" ${p.inCalc!==false?'checked':''} ${dis}><span class="switch-ui"></span></label>
        </div>
        <div><label class="hint">Annual rent received</label><input id="pfRent" value="${p.rent||0}" ${rentOff}></div>
        <div><label class="hint">Municipal tax</label><input id="pfMuni" value="${p.muni||0}" ${dis}></div>
        <div style="display:flex;align-items:flex-end;padding-bottom:8px">
          <label class="hint" style="display:flex;gap:8px;align-items:center"><input type="checkbox" id="pfLoan" ${p.hasLoan?'checked':''} ${dis}> Home loan on this property</label>
        </div>
        <div><label class="hint">Interest paid this year (Sec 24b)</label><input id="pfInterest" value="${p.interest||0}" ${loanOff}></div>
        <div><label class="hint">Principal repaid this year (80C)</label><input id="pfPrincipal" value="${p.principal||0}" ${loanOff}></div>
        <div><label class="hint">Net for this house (old regime)</label><div class="num" style="padding:8px 0;font-weight:600">${money(propNet(p,'old'))}</div></div>
      </div>`;
    const foot = document.getElementById('propModalFoot');
    if (readonly) {
      foot.innerHTML = `<button type="button" class="btn btn-p" id="propToEdit">Edit</button><button type="button" class="btn btn-g" id="propModalCancel">Close</button>`;
    } else {
      foot.innerHTML = `<button type="button" class="btn btn-p" id="propModalSave">Save</button><button type="button" class="btn btn-g" id="propModalCancel">Cancel</button>`;
    }
  }
  function readPropForm() {
    return {
      name: document.getElementById('pfName').value.trim() || 'Property',
      type: document.getElementById('pfType').value,
      rent: num(document.getElementById('pfRent').value),
      muni: num(document.getElementById('pfMuni').value),
      hasLoan: document.getElementById('pfLoan').checked,
      interest: num(document.getElementById('pfInterest').value),
      principal: num(document.getElementById('pfPrincipal').value),
      inCalc: document.getElementById('pfInCalc').checked
    };
  }
  function openPropModal(idx, mode) {
    propDraft = { idx, mode };
    const p = idx == null ? emptyProp() : Object.assign({}, y().props[idx]);
    document.getElementById('propModalTitle').textContent = idx == null ? 'Add property' : (mode === 'view' ? 'View property' : 'Edit property');
    fillPropForm(p, mode === 'view');
    document.getElementById('propModalBack').classList.add('show');
  }

  function renderSlabs() {
    const year = cfg();
    const extra = !!(db.extraYears && db.extraYears[db.fy]);
    document.getElementById('editSlabs').textContent = slabsEditing ? 'Done' : 'Edit slabs';
    document.getElementById('delFy').style.display = extra ? '' : 'none';
    document.getElementById('slabHint').textContent = extra
      ? 'This year was added by you. Edit slabs after clicking Edit. Delete this year removes it from the FY list (built-in years cannot be deleted).'
      : 'Tables stay read-only until you click Edit slabs. After Budget, add the next year, click Edit, change the rates.';
    function readTbl(title, slabs, std, reb) {
      let rows = ''; let prev = 0;
      slabs.forEach((s, i) => {
        const range = s.upto === Infinity ? `Above ${money(prev)}` : `${money(i ? prev + 1 : 0)} – ${money(s.upto)}`;
        rows += `<tr><td>${range}</td><td class="num">${Math.round(s.rate * 100)}%</td></tr>`;
        prev = s.upto === Infinity ? prev : s.upto;
      });
      return `<div class="card"><div class="card-h">${title}</div><div class="card-b"><table class="ded"><thead><tr><th>Income</th><th>Rate</th></tr></thead><tbody>${rows}</tbody></table>
        <p class="hint" style="margin-top:10px">Std deduction ${money(std)}. 87A ${money(reb.max)} if taxable ≤ ${money(reb.limit)}.</p></div></div>`;
    }
    function editTbl(title, which) {
      const slabs = which === 'new' ? year.newSlabs : year.oldSlabs;
      let rows = ''; let prev = 0;
      slabs.forEach((s, i) => {
        const last = s.upto === Infinity;
        const from = i ? prev + 1 : 0;
        rows += `<tr>
          <td class="num">${money(from)} –</td>
          <td>${last ? '<span class="hint">and above</span>' : `<input data-slab="${which}" data-i="${i}" data-f="upto" value="${s.upto}">`}</td>
          <td><input data-slab="${which}" data-i="${i}" data-f="rate" value="${Math.round(s.rate*100)}"></td>
        </tr>`;
        prev = last ? prev : s.upto;
      });
      const std = which === 'new' ? year.stdNew : year.stdOld;
      const reb = which === 'new' ? year.rebateNew : year.rebateOld;
      return `<div class="card"><div class="card-h">${title}</div><div class="card-b">
        <table class="ded"><thead><tr><th>From</th><th>Up to</th><th>Rate %</th></tr></thead><tbody>${rows}</tbody></table>
        <div class="ledger" style="margin-top:12px">
          <div class="row"><span>Standard deduction</span><input data-cfg="${which==='new'?'stdNew':'stdOld'}" value="${std}"></div>
          <div class="row"><span>87A rebate max</span><input data-reb="${which}" data-f="max" value="${reb.max}"></div>
          <div class="row"><span>87A if taxable income ≤</span><input data-reb="${which}" data-f="limit" value="${reb.limit}"></div>
        </div>
      </div></div>`;
    }
    document.getElementById('slabBox').innerHTML = slabsEditing
      ? editTbl('New regime', 'new') + editTbl('Old regime (below 60)', 'old')
      : readTbl('New regime', year.newSlabs, year.stdNew, year.rebateNew) + readTbl('Old regime (below 60)', year.oldSlabs, year.stdOld, year.rebateOld);
  }

  function applyDef() {
    const d = y();
    d.months.forEach(m => {
      if (num(m.it) > 0) return;
      DEF_COMP.forEach(([k]) => {
        if (k === 'incentive') return;
        if (!d.def[k]) return;
        m[k] = num(d.def[k].monthly);
      });
    });
  }

  function renderDef() {
    const d = y();
    let pfM = 0, pfA = 0;
    let h = '<table class="ded def"><thead><tr><th>Components</th><th>Monthly</th><th>Annual</th><th>Comments</th></tr></thead><tbody>';
    DEF_COMP.forEach(([k, lab]) => {
      const row = d.def[k] || { monthly:0, annual:0, comment:'' };
      const m = num(row.monthly), a = num(row.annual);
      if (k === 'pf' || k === 'vpf') { pfM += m; pfA += a; }
      h += `<tr>
        <td>${lab}</td>
        <td><input data-def="${k}" data-side="monthly" value="${row.monthly||0}"></td>
        <td><input data-def="${k}" data-side="annual" value="${row.annual||0}"></td>
        <td><input class="comment" data-def="${k}" data-side="comment" value="${(row.comment||'').replace(/"/g,'&quot;')}"></td>
      </tr>`;
    });
    const pkg = packageCtc();
    h += `<tr class="tot"><td>Gross for tax</td><td class="num">${Math.round(pkg.taxGrossM).toLocaleString('en-IN')}</td><td class="num">${Math.round(pkg.taxGrossA).toLocaleString('en-IN')}</td><td class="hint">${d.foodAddToGross ? 'Includes food (not PF, not incentive)' : 'No food in tax gross; PF and incentive not included'}</td></tr>`;
    h += `<tr class="tot"><td>PF + VPF</td><td class="num">${Math.round(pfM).toLocaleString('en-IN')}</td><td class="num">${Math.round(pfA).toLocaleString('en-IN')}</td><td class="hint">Employee deductions (80C). Counted once inside CTC.</td></tr>`;
    h += `<tr class="tot"><td>Gross compensation</td><td class="num">${Math.round(pkg.grossCompM).toLocaleString('en-IN')}</td><td class="num">${Math.round(pkg.grossCompA).toLocaleString('en-IN')}</td><td class="hint">Basic + HRA + allowances + PF. Food card and incentive not in this total.</td></tr>`;
    h += `<tr class="tot"><td>CTC / total compensation</td><td class="num">${Math.round(pkg.ctc / 12).toLocaleString('en-IN')}</td><td class="num">${Math.round(pkg.ctc).toLocaleString('en-IN')}</td><td class="hint">Gross compensation + incentive ${money(pkg.inc)}. Tax does not use this bonus until you enter it on Earnings.</td></tr>`;
    h += '</tbody></table>';
    h += `<label class="hint" style="display:flex;gap:8px;align-items:flex-start;padding:14px 16px">
      <input type="checkbox" id="foodAddToGross" ${d.foodAddToGross?'checked':''} style="margin-top:3px">
      <span>Add food on top of Basic / HRA / Special (only if it is a extra payslip line). Leave unchecked if ₹8,800 was already inside special allowance — then we only apply the exemption, and tax comes down.</span>
    </label>`;
    document.getElementById('defTable').innerHTML = h;
    const prev = prevFyKey();
    const btn = document.getElementById('copyDefPrev');
    if (!prev) {
      btn.style.display = 'none';
    } else {
      btn.style.display = '';
      const lab = (allYears()[prev] && allYears()[prev].label) || prev;
      btn.textContent = 'Copy definition from ' + lab.replace(/\s*\(.*\)\s*$/, '');
    }
  }

  function renderFiling() {
    const r = compute();
    const plan = tdsPlan(r.used.total);
    const tds = plan.recoveredTds;
    const adv = plan.adv;
    const officeTax = r.office.total;
    const itrTax = r.used.total;
    const remainOffice = officeTax - tds;
    const remainItr = itrTax - tds - adv;
    const extra = remainItr - remainOffice;
    const officePlan = tdsPlan(officeTax, false);
    document.getElementById('filingHero').innerHTML = `
      <div class="card stat"><div class="lbl">Without property (office / Form 16)</div><div class="val">${money(Math.max(0, remainOffice))}</div><div class="mini">${remainOffice>=0?'TDS still needed on salary':'Salary TDS already exceeds salary tax by '+money(-remainOffice)}</div></div>
      <div class="card stat"><div class="lbl">With property (what ITR will show)</div><div class="val">${money(Math.max(0, remainItr))}</div><div class="mini">${remainItr>=0?'Still to pay after TDS + advance tax':'Refund vs TDS + advance '+money(-remainItr)}</div></div>
      <div class="card stat win"><div class="lbl">${extra>=0?'Extra to pay when you file':'ITR tax lower than Form 16'}</div><div class="val">${money(Math.abs(extra))}</div><div class="mini">Balance on ITR ${money(remainItr)} − balance on office ${money(remainOffice)}</div></div>`;
    document.getElementById('filingCols').innerHTML = `
      <div class="card"><div class="card-h" style="display:flex;justify-content:space-between;align-items:center;gap:8px">Office view — salary only <button type="button" class="btn btn-g" id="viewOfficeTax">View</button></div><div class="card-b ledger">
        ${rowHtml('Total income (no property)', r.office.ti)}
        ${rowHtml('House property', 0)}
        ${rowHtml('Home-loan principal in 80C', 0)}
        ${rowHtml('Tax (office / Form 16)', r.office.total, true)}
        ${rowHtml('TDS already cut at office', tds)}
        ${rowHtml(remainOffice>=0?'TDS remaining (salary story)':'Excess TDS vs salary tax', Math.abs(remainOffice), true)}
        ${officePlan.next ? rowHtml('Planned TDS for ' + officePlan.next, Math.max(0, officePlan.planned), true) : ''}
      </div></div>
      <div class="card"><div class="card-h" style="display:flex;justify-content:space-between;align-items:center;gap:8px">ITR view — salary + both properties <button type="button" class="btn btn-g" id="viewItrTax">View</button></div><div class="card-b ledger">
        ${rowHtml('Total income (with property)', r.used.ti)}
        ${rowHtml('House property in computation', r.used.hp)}
        ${rowHtml('Other income (interest, dividends, other STCG)', r.used.otherInc)}
        ${rowHtml('Tax on ITR', r.used.total, true)}
        ${rowHtml('TDS already cut at office', tds)}
        ${rowHtml('Advance tax already paid', adv)}
        ${rowHtml(remainItr>=0?'Balance on ITR after TDS + advance':'Refund on ITR', Math.abs(remainItr), true)}
        ${rowHtml(extra>=0?'Additional tax vs Form 16':'Saving vs Form 16', Math.abs(extra), true)}
      </div></div>
      <p class="hint" style="grid-column:1/-1">Office never tds’s rental income, home-loan interest, dividends or capital gains. If ITR tax is higher, that gap is what you pay while filing. New / Old regime buttons at the top apply to both columns.</p>`;
  }

  let howList = [];
  const rs = n => (n < 0 ? '− ' : '') + '₹' + Math.abs(Number(n) || 0).toLocaleString('en-IN', { maximumFractionDigits:2 });
  const txt = v => String(v || '').replace(/&/g,'&amp;').replace(/</g,'&lt;');
  const note = t => `<p class="hint" style="padding:8px 0">${t}</p>`;
  const line = (l, v, b) => `<div class="row${b?' b':''}"><span>${l}</span><span class="num">${v}</span></div>`;
  const list = (pairs, empty) => pairs.filter(([, v]) => v).map(([l, v]) => line(l, rs(v))).join('') || note(empty);
  function explain(p, office, r) {
    const d = y(), year = cfg(), newOn = d.regime === 'new';
    const slabs = newOn ? year.newSlabs : year.oldSlabs;
    const reb = newOn ? year.rebateNew : year.rebateOld;
    const tds = tdsPlan(r.office.total, false).recoveredTds;
    const adv = office ? 0 : advanceTotal();
    const none = 'Not part of the office view, which covers salary only.';
    const months = key => list(d.months.map((m, i) => [MONTHS[i], num(m[key])]), 'Nothing entered in any month.');
    const sales = kind => office ? [] : (d.sales || []).filter(x => (x.kind || 'eq-st') === kind);
    const salesList = kind => sales(kind).map(x => line(`${txt(x.name) || 'Sale'} ${txt(x.date)}<small>${rs(num(x.sale))} sale − ${rs(num(x.cost))} cost</small>`, rs(num(x.sale) - num(x.cost)))).join('') || note(office ? none : 'No sales of this type in this year.');
    const gain = kind => sales(kind).reduce((a, x) => a + num(x.sale) - num(x.cost), 0);
    const cgHow = (kind, rate, tax, exempt) => {
      const g = gain(kind);
      const taxable = rate ? tax / rate : 0;
      const reduced = Math.max(0, g) - taxable - (exempt ? Math.min(exempt, Math.max(0, g)) : 0);
      return salesList(kind) + line('Net gain of this type', rs(g), true) +
        (exempt ? line('Less exempt limit', rs(Math.min(exempt, Math.max(0, g)))) : '') +
        (reduced > 0.01 ? line('Less losses set off', rs(reduced)) : '') +
        line(`Taxable ${rs(taxable)} × ${rate * 100}%`, rs(tax), true) + note('Cess is added on the cess line.');
    };
    const c80How = () => {
      if (newOn) return note('80C is not allowed in the new regime.');
      const items = C80.filter(([k]) => !(office && k === 'hlPrincipal')).map(([k, lab]) => [lab, num(d.c80[k].a) + num(d.c80[k].d)]);
      if (!office) items.push(['Home loan principal, previous employment', num(d.extra.houseLoanPrev)]);
      return list(items, 'Nothing entered.') + line('Total entered', rs(items.reduce((a, [, v]) => a + v, 0))) + line('Allowed (limit ₹1,50,000)', rs(p.c80), true);
    };
    const hpHow = () => {
      if (office) return note(none);
      const rows = (d.props || []).filter(propInCalc).map(x => {
        const i = loanOn(x) ? num(x.interest) : 0;
        const nav = Math.max(0, num(x.rent) - num(x.muni));
        const how = x.type === 'self' ? `Self-occupied, interest ${rs(i)}` : `${rs(num(x.rent))} rent − ${rs(num(x.muni))} municipal tax − 30% (${rs(nav * 0.3)}) − ${rs(i)} interest`;
        return line(`${txt(x.name) || 'Property'}<small>${how}</small>`, rs(propNet(x, d.regime)));
      }).join('');
      return (rows || note('No properties included.')) + line('Counted in tax', rs(p.hp), true) +
        note(newOn ? 'New regime: a net house property loss is not set off against other income.' : 'Old regime: loss set off against other income is limited to ₹2,00,000.');
    };
    const special = p.cg || { eqSt:0, eqLt:0, otLt:0 };
    const afterReb = p.tax - p.rebateAmt;
    const paidBal = p.total - tds - adv;
    return {
      gross: list([['Basic', r.t.basic], ['HRA', r.t.hra], ['Special allowance', r.t.special], ['Conveyance', r.t.conveyance], ['Medical', r.t.medical], ['Special payout', r.t.payout], ['Arrears', r.t.arrears], ['Food', d.foodAddToGross ? r.t.food : 0]], 'No salary entered.') + line('Gross salary', rs(r.t.gross), true),
      std: line('Standard deduction for this regime', rs(p.std)) + line('Allowed (cannot exceed gross salary)', rs(Math.min(p.std, r.t.gross)), true),
      hra: newOn ? note('HRA exemption is not allowed in the new regime.') : note(`Each month: the lowest of HRA received, rent minus 10% of basic, and ${d.metro ? 50 : 40}% of basic. Rent paid for the year: ${rs(num(d.extra.rentPaid))}.`) + months('hraEx') + line('Total', rs(p.hraEx), true),
      food: (newOn && !year.foodNew) ? note('Food exemption is not applied in the new regime for this year.') : note(`Each month: food amount, up to ${rs(year.foodCap)}.`) + months('foodEx') + line('Total', rs(p.foodEx), true),
      pt: ptOn(d) ? months('pt') + line('Total', rs(num(d.extra.profTax)), true) : note('The profession tax switch is off, so it is not deducted.'),
      hp: hpHow(),
      other: office ? note(none) : list((d.otherIncome || []).map(x => [txt(x.name), num(x.amount)]), 'Nothing entered.') + line('Total', rs(p.otherInc - p.dividend - p.otSt), true),
      div: office ? note(none) : list((d.dividends || []).map(x => [txt(x.source) || 'Dividend', num(x.amount)]), 'No dividends entered.') + line('Total', rs(p.dividend), true),
      otst: salesList('ot-st') + line('Added to slab income after loss set-off', rs(p.otSt), true),
      gti: line('Gross salary', rs(r.t.gross)) + line('Less standard deduction', rs(Math.min(p.std, r.t.gross))) + line('Less HRA exemption', rs(p.hraEx)) + line('Less food exemption', rs(p.foodEx)) + line('Less professional tax', rs(num(d.extra.profTax))) + line('House property', rs(p.hp)) + line('Other income, dividends, slab-rate gains', rs(p.otherInc)) + line('Gross total income', rs(p.gti), true),
      c80: c80How(),
      nps1b: newOn ? note('80CCD(1B) is not allowed in the new regime.') : line('NPS entered', rs(sumAD({ nps1b:d.ccd.nps1b }, [['nps1b']]))) + line('Allowed (limit ₹50,000)', rs(p.nps1b), true),
      nps2: list([['Employer NPS entered', p.nps2]], 'Nothing entered under 80CCD(2).'),
      via: newOn ? note('Chapter VI-A deductions are not allowed in the new regime.') : list(VIA.map(([k, lab]) => [lab, sumAD({ [k]:d.via[k] }, [[k]])]).concat([['Education loan interest', num(d.extra.eduLoan)], ['Donation', num(d.extra.donation)]]), 'Nothing entered.') + line('Total', rs(p.via), true),
      tta: (office || newOn) ? note(office ? none : '80TTA is not allowed in the new regime.') : note('Savings bank interest, up to ₹10,000.') + line('Allowed', rs(p.tta), true),
      ti: line('Gross total income', rs(p.gti)) + line('Less deductions', rs(p.c80 + p.nps1b + p.nps2 + p.via + p.tta)) + line('Total income, rounded (not below zero)', rs(p.ti), true),
      slab: slabBreakHtml('', p, slabs),
      rebate: note(`Rebate applies when total income is up to ${rs(reb.limit)}, to a maximum of ${rs(reb.max)}.${newOn ? ' Just above that limit, marginal relief keeps the tax no higher than the income over the limit.' : ''}`) + line('Total income', rs(p.ti)) + line('Tax on slabs', rs(p.tax)) + line('Rebate or relief', rs(p.rebateAmt), true),
      eqst: cgHow('eq-st', year.stcgEq, special.eqSt, 0),
      eqlt: cgHow('eq-lt', year.ltcgEq, special.eqLt, year.ltcgEx),
      otlt: cgHow('ot-lt', year.ltcgOt, special.otLt, 0),
      cess: line('Slab tax after rebate', rs(afterReb)) + line('Capital gains tax', rs(special.special || 0)) + line('4% of the two together', rs(p.cess), true),
      total: line('Slab tax after rebate', rs(afterReb)) + line('Capital gains tax', rs(special.special || 0)) + line('Cess', rs(p.cess)) + line('Total tax, rounded', rs(p.total), true),
      tds: months('it') + line('Total', rs(tds), true),
      adv: office ? note('Advance tax is counted on the ITR side only.') : list((d.advance || []).map(x => [txt(x.due), num(x.amount)]), 'No advance tax entered.') + line('Total', rs(adv), true),
      bal: line('Total tax', rs(p.total)) + line('Less TDS', rs(tds)) + line('Less advance tax', rs(adv)) + line(paidBal >= 0 ? 'Balance payable' : 'Refund', rs(Math.abs(paidBal)), true)
    };
  }

  function renderComp() {
    const r = compute();
    const d = y();
    const tds = tdsPlan(r.office.total, false).recoveredTds;
    const newOn = d.regime === 'new';
    const head = t => `<div class="ital">${t}</div>`;
    howList = [];
    let how = {}, side = '';
    const signed = (key, label, v, bold) => {
      howList.push({ title: side + ': ' + label.replace('Less: ', ''), body: how[key] });
      return `<div class="row${bold?' b':''}"><span>${label}</span><span style="display:flex;gap:10px;align-items:center"><span class="num">${v < 0 ? '− ' : ''}${money(Math.abs(v))}</span><button type="button" class="btn btn-g" style="padding:2px 8px;font-size:11px" data-how="${howList.length - 1}">How?</button></span></div>`;
    };
    function column(title, p, office) {
      const adv = office ? 0 : advanceTotal();
      const bal = p.total - tds - adv;
      const special = k => p.cg ? p.cg[k] : 0;
      how = explain(p, office, r);
      side = office ? 'Office' : 'ITR';
      return `<div class="card"><div class="card-h">${title}</div><div class="card-b ledger">` +
        head('Salary') +
        signed('gross', 'Gross salary', r.t.gross) +
        signed('std', 'Less: standard deduction', Math.min(p.std, r.t.gross)) +
        signed('hra', 'Less: HRA exemption', p.hraEx) +
        signed('food', 'Less: food exemption', p.foodEx) +
        signed('pt', 'Less: professional tax', num(d.extra.profTax)) +
        head('Other heads') +
        signed('hp', 'House property', p.hp) +
        signed('other', 'Interest and other income', p.otherInc - p.dividend - p.otSt) +
        signed('div', 'Dividends', p.dividend) +
        signed('otst', 'Short-term gains taxed at slab rates', p.otSt) +
        signed('gti', 'Gross total income', p.gti, true) +
        head(newOn ? 'Deductions (new regime allows only employer NPS)' : 'Deductions') +
        signed('c80', '80C', p.c80) +
        signed('nps1b', '80CCD(1B)', p.nps1b) +
        signed('nps2', '80CCD(2) employer NPS', p.nps2) +
        signed('via', 'Chapter VI-A', p.via) +
        signed('tta', '80TTA', p.tta) +
        signed('ti', 'Total income taxed at slab rates', p.ti, true) +
        head('Tax') +
        signed('slab', 'Tax on slabs', p.tax) +
        signed('rebate', 'Less: 87A rebate / marginal relief', p.rebateAmt) +
        signed('eqst', 'Equity STCG tax (111A)', special('eqSt')) +
        signed('eqlt', 'Equity LTCG tax (112A)', special('eqLt')) +
        signed('otlt', 'Other LTCG tax', special('otLt')) +
        signed('cess', 'Health & education cess', p.cess) +
        signed('total', 'Total tax', p.total, true) +
        head('Paid and balance') +
        signed('tds', 'TDS cut by office', tds) +
        signed('adv', 'Advance tax', adv) +
        signed('bal', bal >= 0 ? 'Balance payable' : 'Refund', Math.abs(bal), true) +
        '</div></div>';
    }
    document.getElementById('compCols').innerHTML = column('Office (Form 16)', r.office, true) + column('ITR', r.used, false);
  }

  function renderAll() {
    ensureFy();
    const fySel = document.getElementById('fy');
    ensureFy();
    fySel.innerHTML = Object.entries(allYears()).map(([k,v]) => `<option value="${k}">${v.label}</option>`).join('');
    fySel.value = db.fy;
    if (fySel.value !== db.fy) {
      db.fy = allYears()['2026-27'] ? '2026-27' : (fySel.options[0] ? fySel.options[0].value : '2026-27');
      fySel.value = db.fy;
    }
    document.querySelectorAll('#regimeSeg [data-regime]').forEach(b => b.classList.toggle('on', b.dataset.regime === y().regime));
    document.getElementById('pageSub').textContent = cfg().label + ' · switch year anytime — each year keeps its own tables';
    renderTax(); renderFiling(); renderDef(); renderEarn(); renderDed(); renderProps(); renderSlabs(); renderInvest(); renderComp();
    document.querySelectorAll('[data-pttoggle]').forEach(c => { c.checked = ptOn(y()); });
    save();
  }

  function bind() {
    const fy = document.getElementById('fy');
    fy.innerHTML = Object.entries(allYears()).map(([k,v]) => `<option value="${k}">${v.label}</option>`).join('');
    fy.value = db.fy;

    document.querySelectorAll('.nav-item').forEach(b => b.onclick = () => {
      document.querySelectorAll('.nav-item').forEach(x => x.classList.toggle('active', x===b));
      document.querySelectorAll('.view').forEach(v => v.classList.toggle('active', v.id==='view-'+b.dataset.view));
      document.getElementById('pageTitle').textContent = b.textContent;
      loadTaxTab(b.dataset.view).then(() => renderAll());
      document.getElementById('sidebar').classList.remove('open');
      document.getElementById('overlay').classList.remove('show');
      renderAll();
    });
    const sidebarEl = document.getElementById('sidebar');
    const overlayEl = document.getElementById('overlay');
    document.getElementById('menuBtn').onclick = () => { sidebarEl.classList.add('open'); overlayEl.classList.add('show'); };
    overlayEl.onclick = () => { sidebarEl.classList.remove('open'); overlayEl.classList.remove('show'); };

    fy.onchange = () => { db.fy = fy.value; y(); renderAll(); };
    document.getElementById('regimeSeg').addEventListener('click', e => {
      const b = e.target.closest('[data-regime]');
      if (!b) return;
      y().regime = b.dataset.regime;
      renderAll();
    });
    document.getElementById('taxTabs').addEventListener('click', e => {
      const btn = e.target.closest('[data-tax]');
      if (!btn) return;
      document.querySelectorAll('#taxTabs .sub-tab').forEach(t => t.classList.toggle('active', t === btn));
      document.querySelectorAll('#view-tax > .sub-panel').forEach(p => p.classList.toggle('active', p.id === 'tax-' + btn.dataset.tax));
    });
    document.addEventListener('change', e => {
      if (e.target.dataset && e.target.dataset.pttoggle != null) {
        y().ptDeduct = e.target.checked;
        e.stopPropagation();
        renderAll();
        toast(e.target.checked ? 'Profession tax reduced from taxable income' : 'Profession tax NOT reduced from taxable income');
      }
    }, true);
    document.getElementById('takeHomeMonth').onchange = e => { y().takeHomeMonth = Number(e.target.value); renderAll(); };
    document.getElementById('filingCols').addEventListener('click', e => {
      if (e.target.id === 'viewOfficeTax') openFilingTaxModal('office');
      if (e.target.id === 'viewItrTax') openFilingTaxModal('itr');
    });
    const taxBack = document.getElementById('taxModalBack');
    taxBack.addEventListener('click', e => {
      if (e.target === taxBack || e.target.id === 'taxModalX' || e.target.id === 'taxModalClose') {
        taxBack.classList.remove('show');
      }
    });
    document.getElementById('earnColsBtn').onclick = openColsModal;
    const colsBack = document.getElementById('colsModalBack');
    colsBack.addEventListener('click', e => {
      if (e.target === colsBack || e.target.id === 'colsModalX' || e.target.id === 'colsModalDone') {
        colsBack.classList.remove('show');
      }
    });
    colsBack.addEventListener('change', e => {
      if (e.target.dataset.earncol) {
        const d = y();
        d.earnCols = d.earnCols || {};
        d.earnCols[e.target.dataset.earncol] = e.target.checked;
        renderAll();
      }
    });
    function bindMoneyTable(rootId) {
      const root = document.getElementById(rootId);
      root.addEventListener('input', e => {
        const t = e.target;
        if (t.dataset.adv != null) {
          const row = y().advance[t.dataset.adv];
          if (t.dataset.f === 'amount') row.amount = num(t.value);
          else row[t.dataset.f] = t.value;
          save();
        }
        if (t.dataset.oi != null && t.type !== 'checkbox') {
          const row = y().otherIncome[t.dataset.oi];
          if (t.dataset.f === 'amount') row.amount = num(t.value);
          else row[t.dataset.f] = t.value;
          save();
        }
      });
      root.addEventListener('change', e => {
        const t = e.target;
        if (t.dataset.oi != null && t.dataset.f === 'tta') {
          y().otherIncome[t.dataset.oi].tta = t.checked;
          renderAll();
        }
        if (t.dataset.adv != null || (t.dataset.oi != null && t.dataset.f === 'amount')) renderAll();
      });
      root.addEventListener('click', e => {
        if (e.target.id === 'addAdv') { y().advance.push({ due:'Extra', amount:0, note:'' }); renderAll(); }
        if (e.target.id === 'addOi') { y().otherIncome.push({ name:'Other', amount:0, tta:false }); renderAll(); }
        const da = e.target.closest('[data-del-adv]');
        if (da) { y().advance.splice(Number(da.dataset.delAdv), 1); renderAll(); }
        const doi = e.target.closest('[data-del-oi]');
        if (doi) { y().otherIncome.splice(Number(doi.dataset.delOi), 1); renderAll(); }
      });
    }
    bindMoneyTable('view-advance');
    bindMoneyTable('view-other');
    const stocks = document.getElementById('view-stocks');
    stocks.addEventListener('input', e => {
      const t = e.target;
      if (t.dataset.sale != null) {
        const row = y().sales[t.dataset.sale];
        if (t.dataset.f === 'date' || t.dataset.f === 'name') row[t.dataset.f] = t.value;
        else row[t.dataset.f] = num(t.value);
        save();
      }
      if (t.dataset.div != null) {
        const row = y().dividends[t.dataset.div];
        if (t.dataset.f === 'amount') row.amount = num(t.value);
        else row[t.dataset.f] = t.value;
        save();
      }
    });
    stocks.addEventListener('change', e => {
      const t = e.target;
      if (t.dataset.sale != null && t.dataset.f === 'kind') {
        y().sales[t.dataset.sale].kind = t.value;
        renderAll();
      }
      if (t.dataset.sale != null || t.dataset.div != null) renderAll();
    });
    stocks.addEventListener('click', e => {
      if (e.target.id === 'addSale') {
        y().sales.push({ date:'', name:'', qty:0, sale:0, cost:0, kind:'eq-st' });
        renderAll();
      }
      if (e.target.id === 'addDiv') {
        y().dividends.push({ source:'', amount:0 });
        renderAll();
      }
      const ds = e.target.closest('[data-del-sale]');
      if (ds) { y().sales.splice(Number(ds.dataset.delSale), 1); renderAll(); }
      const dd = e.target.closest('[data-del-div]');
      if (dd) { y().dividends.splice(Number(dd.dataset.delDiv), 1); renderAll(); }
    });
    document.getElementById('editSlabs').onclick = () => {
      slabsEditing = !slabsEditing;
      if (slabsEditing) renderSlabs();
      else renderAll();
    };
    document.getElementById('delFy').onclick = () => {
      if (!(db.extraYears && db.extraYears[db.fy])) return;
      const gone = db.fy;
      delete db.extraYears[gone];
      delete db.years[gone];
      const keys = Object.keys(allYears());
      db.fy = keys.includes('2026-27') ? '2026-27' : keys[keys.length - 1];
      slabsEditing = false;
      y();
      renderAll();
      toast('Removed ' + gone);
    };
    document.getElementById('addFy').onclick = () => {
      const starts = Object.values(allYears()).map(v => v.start);
      const start = Math.max.apply(null, starts) + 1;
      const key = fyKey(start);
      const prev = cfg();
      db.extraYears = db.extraYears || {};
      db.extraYears[key] = {
        label: 'FY ' + start + '–' + String(start + 1).slice(-2) + ' (added)',
        start,
        newSlabs: cloneSlabs(prev.newSlabs),
        oldSlabs: cloneSlabs(prev.oldSlabs),
        stdNew: prev.stdNew, stdOld: prev.stdOld,
        rebateNew: Object.assign({}, prev.rebateNew),
        rebateOld: Object.assign({}, prev.rebateOld),
        foodCap: prev.foodCap, foodNew: prev.foodNew
      };
      renderAll();
      toast('Added ' + key + ' in the FY list. Stay on this year — switch the dropdown when you want that year.');
    };
    document.getElementById('view-slabs').addEventListener('input', e => {
      const t = e.target;
      const d = y();
      if (t.dataset.slab) {
        if (!d.newSlabs) d.newSlabs = cloneSlabs(cfg().newSlabs);
        if (!d.oldSlabs) d.oldSlabs = cloneSlabs(cfg().oldSlabs);
        const list = t.dataset.slab === 'new' ? d.newSlabs : d.oldSlabs;
        const row = list[t.dataset.i];
        if (t.dataset.f === 'rate') row.rate = num(t.value) / 100;
        else row.upto = num(t.value);
        save();
      }
      if (t.dataset.cfg) { d[t.dataset.cfg] = num(t.value); save(); }
      if (t.dataset.reb) {
        const key = t.dataset.reb === 'new' ? 'rebateNew' : 'rebateOld';
        if (!d[key]) d[key] = Object.assign({}, cfg()[key]);
        d[key][t.dataset.f] = num(t.value);
        save();
      }
    });
    document.getElementById('view-slabs').addEventListener('change', e => {
      if (e.target.dataset.slab || e.target.dataset.cfg || e.target.dataset.reb) save();
    });

    function setDefField(k, side, raw) {
      const row = y().def[k];
      if (side === 'comment') { row.comment = raw; return; }
      const v = num(raw);
      if (side === 'monthly') { row.monthly = v; row.annual = Math.round(v * 12); }
      else { row.annual = v; row.monthly = Math.round(v / 12); }
    }
    document.getElementById('view-define').addEventListener('input', e => {
      const k = e.target.dataset.def, side = e.target.dataset.side;
      if (!k) return;
      setDefField(k, side, e.target.value);
      if (side !== 'comment') {
        const row = y().def[k];
        const other = side === 'monthly' ? 'annual' : 'monthly';
        const peer = document.querySelector(`#defTable input[data-def="${k}"][data-side="${other}"]`);
        if (peer) peer.value = row[other];
      }
      applyDef();
      save();
    });
    document.getElementById('view-define').addEventListener('change', e => {
      if (e.target.id === 'foodAddToGross') y().foodAddToGross = e.target.checked;
      renderAll();
    });
    document.getElementById('applyAll').onclick = () => { applyDef(); renderAll(); toast('Updated months that have no TDS yet'); };
    document.getElementById('copyDefPrev').onclick = () => {
      const prev = prevFyKey();
      if (!prev) { toast('No previous year in the list'); return; }
      const src = db.years[prev];
      if (!src || !src.def) { toast('Previous year has no definition saved yet'); return; }
      const d = y();
      d.def = JSON.parse(JSON.stringify(src.def));
      d.foodAddToGross = !!src.foodAddToGross;
      applyDef();
      renderAll();
      toast('Definition copied from ' + prev + ' — months without TDS updated');
    };

    document.getElementById('view-earnings').addEventListener('input', e => {
      const i = e.target.dataset.m, k = e.target.dataset.k;
      if (i == null) return;
      y().months[i][k] = num(e.target.value);
      save();
    });
    document.getElementById('view-earnings').addEventListener('change', () => renderAll());

    document.getElementById('view-deductions').addEventListener('input', e => {
      const t = e.target;
      if (t.dataset.s) { y()[t.dataset.s][t.dataset.k][t.dataset.f] = num(t.value); save(); }
      if (t.dataset.extra === 'employer') { y().employer = t.value; save(); }
      else if (t.dataset.extra) { y().extra[t.dataset.extra] = num(t.value); save(); }
    });
    document.getElementById('view-deductions').addEventListener('change', e => {
      if (e.target.id === 'metro') y().metro = e.target.checked;
      renderAll();
    });
    document.getElementById('dedTabs').addEventListener('click', e => {
      const btn = e.target.closest('[data-ded]');
      if (!btn) return;
      document.querySelectorAll('#dedTabs .sub-tab').forEach(t => t.classList.toggle('active', t === btn));
      document.querySelectorAll('#view-deductions .sub-panel').forEach(p => p.classList.toggle('active', p.id === 'ded-' + btn.dataset.ded));
    });

    document.getElementById('addProp').onclick = () => openPropModal(null, 'edit');
    document.getElementById('copyPropsPrev').onclick = () => {
      const from = document.getElementById('copyPropsPrev').dataset.from;
      const src = from && db.years[from] && db.years[from].props;
      if (!src || !src.length) { toast('No properties on the other year'); return; }
      const d = y();
      d.props = cloneProps(src);
      d.propsSeeded = true;
      renderAll();
      toast('Copied ' + src.length + ' propert' + (src.length === 1 ? 'y' : 'ies') + ' from ' + from);
    };
    document.getElementById('propBox').addEventListener('change', e => {
      if (e.target.dataset.f !== 'inCalc') return;
      y().props[e.target.dataset.p].inCalc = e.target.checked;
      renderAll();
    });
    document.getElementById('propBox').addEventListener('click', e => {
      const v = e.target.closest('[data-prop-view]');
      if (v) { openPropModal(Number(v.dataset.propView), 'view'); return; }
      const ed = e.target.closest('[data-prop-edit]');
      if (ed) { openPropModal(Number(ed.dataset.propEdit), 'edit'); return; }
      const del = e.target.closest('[data-prop-del]');
      if (!del) return;
      if (!confirm('Remove this property from ' + db.fy + '?')) return;
      y().props.splice(Number(del.dataset.propDel), 1);
      y().propsSeeded = true;
      renderAll();
      toast('Property removed');
    });
    const propBack = document.getElementById('propModalBack');
    propBack.addEventListener('click', e => {
      if (e.target === propBack || e.target.id === 'propModalX' || e.target.id === 'propModalCancel') closePropModal();
      if (e.target.id === 'propToEdit' && propDraft.idx != null) openPropModal(propDraft.idx, 'edit');
      if (e.target.id === 'propModalSave') {
        const rec = readPropForm();
        if (!rec.hasLoan) { rec.interest = 0; rec.principal = 0; }
        if (rec.type === 'self') rec.rent = 0;
        if (propDraft.idx == null) y().props.push(rec);
        else y().props[propDraft.idx] = rec;
        closePropModal();
        renderAll();
        toast('Property saved');
      }
    });
    propBack.addEventListener('change', e => {
      if (e.target.id !== 'pfType' && e.target.id !== 'pfLoan') return;
      fillPropForm(readPropForm(), false);
    });

    const themeBtn = document.getElementById('themeBtn');
    const applyTheme = () => {
      const dark = localStorage.getItem('tax-theme')==='dark';
      const app = document.querySelector('.tax-app');
      if (app) app.setAttribute('data-theme', dark?'dark':'light');
      document.documentElement.setAttribute('data-theme', dark?'dark':'light');
      themeBtn.textContent = dark ? 'Light mode' : 'Dark mode';
    };
    themeBtn.onclick = () => { localStorage.setItem('tax-theme', localStorage.getItem('tax-theme')==='dark'?'light':'dark'); applyTheme(); };
    applyTheme();

    document.getElementById('backHubBtn').onclick = () => { location.href = '/'; };
    document.getElementById('loadBackupBtn').onclick = () => document.getElementById('file').click();
    document.getElementById('file').onchange = e => {
      const f = e.target.files[0]; if (!f) return;
      const r = new FileReader();
      r.onload = () => {
        try {
          const p = JSON.parse(r.result);
          if (!p || typeof p !== 'object' || Array.isArray(p) || !p.years) { toast('Bad file'); return; }
          fetch('/api/tax/backup', {
            method: 'POST',
            credentials: 'include',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(p)
          }).then(async res => {
            if (res.status === 401) location.href = '/login';
            else if (!res.ok) toast('Could not load backup');
            else {
              db = fromSaved(await res.json());
              serverCompute = null;
              await loadTaxTab('tax');
              renderAll();
              document.getElementById('loadBackupBtn').hidden = true;
              toast('Old backup loaded');
            }
          }).catch(() => toast('Could not load backup'));
        } catch { toast('Bad file'); }
      };
      r.readAsText(f); e.target.value='';
    };

    function clock() {
      const n = new Date();
      document.getElementById('sideDate').textContent = n.toLocaleDateString('en-IN',{weekday:'long',day:'numeric',month:'long',year:'numeric'});
      document.getElementById('sideTime').textContent = n.toLocaleTimeString('en-IN',{hour:'2-digit',minute:'2-digit',second:'2-digit'});
    }
    bindInvest();
    document.getElementById('compCols').addEventListener('click', e => {
      const b = e.target.closest('[data-how]');
      if (!b) return;
      const h = howList[b.dataset.how];
      document.getElementById('taxModalTitle').textContent = h.title;
      document.getElementById('taxModalBody').innerHTML = `<div class="ledger">${h.body}</div>`;
      document.getElementById('taxModalBack').classList.add('show');
    });
    clock(); setInterval(clock,1000);
    renderAll();
  }
  function taxHasRecords(value) {
    if (typeof value === 'number') return value !== 0;
    if (Array.isArray(value)) return value.some(taxHasRecords);
    if (value && typeof value === 'object') return Object.values(value).some(taxHasRecords);
    return false;
  }
  async function bootTax() {
    const me = await fetch('/api/auth/me', { credentials: 'include' });
    if (!me.ok) { location.href = '/login'; return; }
    try {
      const res = await fetch('/api/tax', { credentials: 'include' });
      if (res.status === 401) { location.href = '/login'; return; }
      if (!res.ok) throw new Error('Could not load tax data');
      const parsed = await res.json();
      db = fromSaved(parsed);
      savedSnapshot = JSON.parse(JSON.stringify(db));
      taxLoaded = true;
      await loadTaxTab('tax');
      if (!taxLoaded) { bind(); return; }
      const empty = !taxHasRecords(parsed);
      const btn = document.getElementById('loadBackupBtn');
      if (btn) btn.hidden = !empty;
      bind();
    } catch (err) {
      showLoadError(err.message || 'Could not load tax data');
      bind();
    }
  }
  bootTax();

  })();
  return () => {};
}
