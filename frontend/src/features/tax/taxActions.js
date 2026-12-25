import { taxApi } from "./api/taxApi";
import { cloneDoc, currentYear, persistTax } from "./taxSave";

export function draftOf(board) {
  const draft = cloneDoc(board.document);
  draft.fy = board.fy || draft.fy || "2026-27";
  currentYear(draft);
  return draft;
}

export async function saveDraft(board, mutate) {
  const draft = draftOf(board);
  await mutate(draft, currentYear(draft));
  await persistTax(board, draft);
}

export async function changeDef(board, key, side, raw) {
  if (side === "comment") {
    await saveDraft(board, (_draft, year) => {
      year.def = year.def || {};
      year.def[key] = { ...(year.def[key] || { monthly: 0, annual: 0, comment: "" }), comment: raw };
    });
    return;
  }
  const preview = await taxApi.previewDefinition(side, Number(raw) || 0);
  await saveDraft(board, (_draft, year) => {
    year.def = year.def || {};
    year.def[key] = { monthly: preview.monthly, annual: preview.annual, comment: year.def[key]?.comment || "" };
  });
  await taxApi.applyDefinition(board.fy);
}

export function nextFyKey(labels) {
  const starts = Object.keys(labels || {}).map((fy) => Number(String(fy).slice(0, 4))).filter(Boolean);
  const start = (starts.length ? Math.max(...starts) : 2027) + 1;
  return { start, key: start + "-" + String(start + 1).slice(-2) };
}

export function extraYearRule(board, start, key) {
  const cfg = board.cfg || {};
  return {
    label: "FY " + start + "–" + String(start + 1).slice(-2) + " (added)",
    start,
    newSlabs: cfg.newSlabs, oldSlabs: cfg.oldSlabs,
    stdNew: cfg.stdNew, stdOld: cfg.stdOld,
    rebateNew: cfg.rebateNew, rebateOld: cfg.rebateOld,
    foodCap: cfg.foodCap, foodNew: cfg.foodNew,
    stcgEq: cfg.stcgEq, ltcgEq: cfg.ltcgEq, ltcgEx: cfg.ltcgEx, ltcgOt: cfg.ltcgOt,
  };
}
