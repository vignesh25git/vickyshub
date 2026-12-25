export function formatDate(iso) {
  if (!iso) return "—";
  const [y, m, d] = String(iso).split("-").map(Number);
  if (!y || !m || !d) return "—";
  return new Date(y, m - 1, d).toLocaleDateString("en-IN", { day: "2-digit", month: "short", year: "numeric" });
}

export function money(n, currency) {
  return new Intl.NumberFormat("en-IN", {
    style: "currency",
    currency: currency || "INR",
    maximumFractionDigits: 0,
  }).format(Number(n) || 0);
}

export function monthLabel(ym) {
  const [y, m] = String(ym || "").split("-");
  if (!y || !m) return ym || "—";
  return new Date(Number(y), Number(m) - 1, 1).toLocaleDateString("en-IN", { month: "short", year: "2-digit" });
}

export function uid() {
  return Date.now().toString(36) + Math.random().toString(36).slice(2, 7);
}

export const TAX_TYPES = ["Income tax", "Advance tax", "GST", "TDS", "Property tax", "Water tax", "Professional tax", "Other"];
export const TAX_HALVES = [
  { id: "H1", label: "1st half · Apr – Sep" },
  { id: "H2", label: "2nd half · Oct – Mar" },
];
export const TODO_KINDS = [
  { id: "todo", label: "Todo" },
  { id: "buy", label: "Buy list" },
];
export const SUB_CATS = ["Entertainment", "Education"];
export const SUB_CYCLES = [
  { id: "monthly", label: "Monthly" },
  { id: "bimonthly", label: "Every 2 months" },
  { id: "quarterly", label: "Quarterly" },
  { id: "yearly", label: "Yearly" },
  { id: "onetime", label: "One-time" },
];
export const UTILITY_TYPES = ["Internet", "Mobile", "Electricity (EB)", "Water", "Gas", "Other"];
export const DOC_TYPES = ["Bike Insurance", "Car Insurance", "Driving Licence", "RC", "PUC", "Other"];
export const UTILITY_CYCLES = [
  { id: "prepaid", label: "Prepaid (custom days)" },
  { id: "monthly", label: "Monthly (calendar)" },
  { id: "bimonthly", label: "Every 2 months" },
  { id: "quarterly", label: "Quarterly" },
  { id: "yearly", label: "Yearly" },
];
export const RENT_TIMINGS = [
  { id: "upfront", label: "Upfront", hint: "Paid before the month (e.g. before 5th for that month)" },
  { id: "after", label: "After month", hint: "Paid after the month ends (e.g. October for September)" },
];

export function isHalfYearTax(type) {
  return type === "Property tax" || type === "Water tax";
}

export function isPrepaidCycle(cycle) {
  return cycle === "prepaid" || cycle === "prepaid30";
}

export function isOneTimeSub(cycle) {
  return cycle === "onetime" || cycle === "one-time" || cycle === "once";
}
