export const MONTHS = ["April", "May", "June", "July", "August", "September", "October", "November", "December", "January", "February", "March"];
export const EARN_KEYS = ["basic", "hra", "special", "conveyance", "medical", "payout", "arrears", "food", "pf", "vpf", "pt", "it", "hraEx", "foodEx"];
export const EARN_LABELS = { basic: "Basic", hra: "HRA", special: "Special Allowance", conveyance: "Conveyance", medical: "Medical", payout: "Special Payout", arrears: "Arrears (Gross)", food: "Food", pf: "PF", vpf: "VPF", pt: "Prof. Tax", it: "Income Tax", hraEx: "HRA Exemption", foodEx: "Food Exemption" };
export const EARN_GROUPS = [
  { cls: "g-pay", label: "Salary components", keys: ["basic", "hra", "special", "conveyance", "medical", "payout", "arrears", "food"] },
  { cls: "g-ded", label: "Statutory deductions", keys: ["pf", "vpf", "pt"] },
  { cls: "g-tax", label: "Tax deducted", keys: ["it"] },
  { cls: "g-ex", label: "Exemptions (auto)", keys: ["hraEx", "foodEx"] },
];
export const DEF_COMP = [
  ["basic", "Basic"], ["hra", "HRA"], ["special", "Special Allowance"], ["conveyance", "Conveyance Allowance"],
  ["medical", "Medical Allowance"], ["payout", "Special Payout"], ["arrears", "Arrears (Gross)"],
  ["food", "Food (meal card / canteen)"], ["incentive", "Incentive / bonus (annual)"],
  ["pf", "Provident Fund"], ["vpf", "Voluntary Provident Fund"],
];
export const C80 = [
  ["pf", "PF (from salary)"], ["vpf", "VPF"], ["ppf", "PPF"], ["ssa", "SSA"], ["nsc", "NSC"],
  ["nscInt", "Accrued interest on NSC"], ["lic", "LIC"], ["ulip", "ULIP"], ["tuition", "Tuition fee"],
  ["elss", "Mutual fund (ELSS)"], ["pension", "Pension fund"], ["fd", "Tax-saving FD"],
  ["hlPrincipal", "Housing loan – principal / stamp / registration"], ["npsCcd1", "NPS employee u/s 80CCD(1)"],
];
export const VIA = [
  ["medPrem", "Medical premium (80D)"], ["medSr", "Medical expenditure – very senior citizen"],
  ["disabled", "Maintenance of physically challenged dependent"], ["medTreat", "Certain medical treatments (80DDB)"],
];
export const CCD = [
  ["nps1b", "NPS contribution — 80CCD(1B)"], ["nps2", "NPS contribution — 80CCD(2) employer"],
];
export const CG_KIND = [
  ["eq-st", "Equity STCG (111A)"], ["eq-lt", "Equity LTCG (112A)"],
  ["ot-st", "Other STCG (slab)"], ["ot-lt", "Other LTCG"],
];
export const INV_TYPES = [
  ["share", "Listed share"], ["eqmf", "Equity mutual fund / ETF"], ["goldetf", "Gold / silver ETF (listed)"],
  ["debt", "Debt mutual fund"], ["gold", "Physical gold"], ["unlisted", "Unlisted share"],
];
export const VIEWS = [
  ["tax", "Tax details", "Enter earnings and deductions — tax updates as you type"],
  ["comp", "Computation", "Office salary view and ITR view"],
  ["define", "My definition", "Monthly and annual earning definition"],
  ["earnings", "Earnings", "Month-wise salary, PF and TDS"],
  ["deductions", "Deductions", "80C, Chapter VI-A, 80CCD and extra information"],
  ["rent", "Properties", "Let-out and self-occupied houses"],
  ["advance", "Advance tax", "Advance tax payments you make yourself"],
  ["invest", "Investments", "Holdings, purchases and FIFO sales"],
  ["stocks", "Stocks & gains", "Sales, gains and dividends"],
  ["other", "Other income", "Interest and other income besides salary"],
  ["filing", "Office vs ITR", "Form 16 tax compared with ITR tax"],
  ["takehome", "Take home", "Payslip take-home for one month"],
  ["slabs", "Slabs", "New and old regime slabs"],
];

export function money(n) {
  return "₹" + Math.round(Number(n) || 0).toLocaleString("en-IN");
}
export function numText(n) {
  return Math.round(Number(n) || 0).toLocaleString("en-IN");
}
export function colOn(year, key) {
  return year?.earnCols ? year.earnCols[key] !== false : true;
}
export function yearHeader(year) {
  return {
    regime: year.regime, employer: year.employer, metro: year.metro, foodAddToGross: year.foodAddToGross,
    ptDeduct: year.ptDeduct, actualTill: year.actualTill, takeHomeMonth: year.takeHomeMonth, propsSeeded: year.propsSeeded,
    extra: year.extra, earnCols: year.earnCols, newSlabs: year.newSlabs, oldSlabs: year.oldSlabs,
    stdNew: year.stdNew, stdOld: year.stdOld, foodCap: year.foodCap, foodNew: year.foodNew,
  };
}
