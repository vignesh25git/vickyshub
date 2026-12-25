async function request(path, options = {}) {
  const response = await fetch(path, {
    credentials: "include",
    headers: {
      "Content-Type": "application/json",
      ...(options.headers || {}),
    },
    ...options,
  });
  if (response.status === 401) {
    const error = new Error("Please sign in");
    error.status = 401;
    throw error;
  }
  if (response.status === 204) return null;
  const text = await response.text();
  const data = text ? JSON.parse(text) : null;
  if (!response.ok) {
    throw new Error((data && data.message) || "Request failed");
  }
  return data;
}

function query(params) {
  const search = new URLSearchParams();
  Object.entries(params || {}).forEach(([key, value]) => {
    if (value !== undefined && value !== null && value !== "") search.set(key, value);
  });
  const text = search.toString();
  return text ? `?${text}` : "";
}

export const leaveApi = {
  document: () => request("/api/leave"),
  dashboard: () => request("/api/leave/dashboard"),
  overview: () => request("/api/leave/overview"),
  balances: () => request("/api/leave/balances"),
  balancesList: () => request("/api/leave/balances-list"),
  calendar: (year) => request("/api/leave/calendar" + query({ year })),
  day: (date) => request(`/api/leave/day/${date}`),
  planningBoard: (params) => request("/api/leave/planning-board" + query(params)),
  actualBoard: (params) => request("/api/leave/actual-board" + query(params)),
  reportBoard: (year) => request("/api/leave/report-board" + query({ year })),
  yearEndEl: (year) => request("/api/leave/year-end-el" + query({ year })),
  planned: () => request("/api/leave/planned"),
  createPlanned: (payload) => request("/api/leave/planned", { method: "POST", body: JSON.stringify(payload) }),
  updatePlanned: (id, payload) => request(`/api/leave/planned/${id}`, { method: "PUT", body: JSON.stringify(payload) }),
  deletePlanned: (id) => request(`/api/leave/planned/${id}`, { method: "DELETE" }),
  markTaken: (id) => request(`/api/leave/planned/${id}/taken`, { method: "POST" }),
  markNotTaken: (id) => request(`/api/leave/planned/${id}/not-taken`, { method: "POST" }),
  validatePlanned: (payload, id) =>
    request("/api/leave/planned/validate" + query({ id }), { method: "POST", body: JSON.stringify(payload) }),
  actual: () => request("/api/leave/actual"),
  createActual: (payload) => request("/api/leave/actual", { method: "POST", body: JSON.stringify(payload) }),
  updateActual: (id, payload) => request(`/api/leave/actual/${id}`, { method: "PUT", body: JSON.stringify(payload) }),
  deleteActual: (id) => request(`/api/leave/actual/${id}`, { method: "DELETE" }),
  validateActual: (payload, id) =>
    request("/api/leave/actual/validate" + query({ id }), { method: "POST", body: JSON.stringify(payload) }),
  holidays: () => request("/api/leave/holidays"),
  createHoliday: (payload) => request("/api/leave/holidays", { method: "POST", body: JSON.stringify(payload) }),
  updateHoliday: (id, payload) => request(`/api/leave/holidays/${id}`, { method: "PUT", body: JSON.stringify(payload) }),
  deleteHoliday: (id) => request(`/api/leave/holidays/${id}`, { method: "DELETE" }),
  importHolidays: (payload) => request("/api/leave/holidays/import", { method: "POST", body: JSON.stringify(payload) }),
  settings: () => request("/api/leave/settings"),
  saveSettings: (payload) => request("/api/leave/settings", { method: "PUT", body: JSON.stringify(payload) }),
  saveNote: (date, note) => request(`/api/leave/notes/${date}`, { method: "PUT", body: JSON.stringify({ note }) }),
  reports: (year) => request("/api/leave/reports" + query({ year })),
  export: () => request("/api/leave/export"),
  backup: (payload) => request("/api/leave/backup", { method: "POST", body: JSON.stringify(payload) }),
  reset: () => request("/api/leave/reset", { method: "POST" }),
};
