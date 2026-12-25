import { taxApi } from "./api/taxApi";
import { yearHeader } from "./taxFormat";

async function syncList(prev, next, create, update, remove, idOf) {
  const before = new Map((prev || []).map((row) => [String(idOf(row)), row]));
  const after = new Map();
  for (const row of next || []) {
    const id = idOf(row);
    const key = id == null || id === "" ? "" : String(id);
    if (!key || !before.has(key)) {
      const created = await create(row);
      if (created) Object.assign(row, created);
      after.set(String(idOf(row)), row);
    } else {
      after.set(key, row);
      if (JSON.stringify(before.get(key)) !== JSON.stringify(row)) {
        const saved = await update(id, row);
        if (saved) Object.assign(row, saved);
      }
    }
  }
  for (const id of before.keys()) {
    if (!after.has(id) && id !== "undefined" && id !== "null" && id !== "") await remove(id);
  }
}

export async function persistTax(board, draft) {
  const fy = draft.fy || board.fy || "2026-27";
  await taxApi.saveSettings({ fy });
  const year = (draft.years || {})[fy] || {};
  await taxApi.saveYear(fy, yearHeader(year));
  const months = year.months || [];
  for (let i = 0; i < months.length; i++) await taxApi.saveMonth(fy, i, months[i]);
  for (const [component, item] of Object.entries(year.def || {})) await taxApi.saveDefinition(fy, component, item);
  for (const section of ["c80", "via", "ccd"]) {
    for (const [key, item] of Object.entries(year[section] || {})) await taxApi.saveDeduction(fy, section, key, item);
  }
  const prev = board.document || { years: {}, holdings: [], extraYears: {} };
  const prevYear = (prev.years || {})[fy] || {};
  await syncList(prevYear.props, year.props, (row) => taxApi.createProperty(fy, row), (id, row) => taxApi.updateProperty(id, row), (id) => taxApi.deleteProperty(id), (row) => row.id);
  await syncList(prevYear.sales, year.sales, (row) => taxApi.createSale(fy, row), (id, row) => taxApi.updateSale(id, row), (id) => taxApi.deleteSale(id), (row) => row.id);
  await syncList(prevYear.dividends, year.dividends, (row) => taxApi.createDividend(fy, row), (id, row) => taxApi.updateDividend(id, row), (id) => taxApi.deleteDividend(id), (row) => row.id);
  await syncList(prevYear.advance, year.advance, (row) => taxApi.createAdvance(fy, row), (id, row) => taxApi.updateAdvance(id, row), (id) => taxApi.deleteAdvance(id), (row) => row.id);
  await syncList(prevYear.otherIncome, year.otherIncome, (row) => taxApi.createOther(fy, row), (id, row) => taxApi.updateOther(id, row), (id) => taxApi.deleteOther(id), (row) => row.id);
  for (const [key, rule] of Object.entries(draft.extraYears || {})) await taxApi.saveRule(key, rule);
  for (const key of Object.keys(prev.extraYears || {})) {
    if (!(draft.extraYears || {})[key]) await taxApi.deleteYear(key);
  }
  await syncList(prev.holdings, draft.holdings, (row) => taxApi.createHolding(row), async () => null, (id) => taxApi.deleteHolding(id), (row) => row.id);
}

export function cloneDoc(doc) {
  return JSON.parse(JSON.stringify(doc || { fy: "2026-27", years: {}, extraYears: {}, holdings: [] }));
}

export function currentYear(draft) {
  const fy = draft.fy || "2026-27";
  if (!draft.years) draft.years = {};
  if (!draft.years[fy]) {
    draft.years[fy] = {
      regime: "new", employer: "Employer", metro: false, foodAddToGross: false, ptDeduct: true, takeHomeMonth: 0, propsSeeded: false,
      extra: { rentPaid: 0, eduLoan: 0, donation: 0, houseLoanPrev: 0, profTax: 0 },
      earnCols: {}, months: [], def: {}, c80: {}, via: {}, ccd: {}, props: [], sales: [], dividends: [], advance: [], otherIncome: [],
    };
  }
  return draft.years[fy];
}
