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

export const healthApi = {
  document: () => request("/api/mothers-health"),
  dashboard: () => request("/api/mothers-health/dashboard"),
  overview: () => request("/api/mothers-health/overview"),
  visits: () => request("/api/mothers-health/visits"),
  visitBoard: () => request("/api/mothers-health/visits/board"),
  createVisit: (payload) => request("/api/mothers-health/visits", { method: "POST", body: JSON.stringify(payload) }),
  updateVisit: (id, payload) => request(`/api/mothers-health/visits/${id}`, { method: "PUT", body: JSON.stringify(payload) }),
  deleteVisit: (id) => request(`/api/mothers-health/visits/${id}`, { method: "DELETE" }),
  medicines: () => request("/api/mothers-health/medicines"),
  createMedicine: (payload) => request("/api/mothers-health/medicines", { method: "POST", body: JSON.stringify(payload) }),
  updateMedicine: (id, payload) => request(`/api/mothers-health/medicines/${id}`, { method: "PUT", body: JSON.stringify(payload) }),
  deleteMedicine: (id) => request(`/api/mothers-health/medicines/${id}`, { method: "DELETE" }),
  schedule: () => request("/api/mothers-health/schedule"),
  scheduleBoard: (date) => request("/api/mothers-health/schedule/board" + query({ date })),
  toggleSchedule: (payload) => request("/api/mothers-health/schedule/toggle", { method: "POST", body: JSON.stringify(payload) }),
  logAsNeeded: (payload) => request("/api/mothers-health/schedule/as-needed", { method: "POST", body: JSON.stringify(payload) }),
  undoAsNeeded: (payload) => request("/api/mothers-health/schedule/as-needed/undo", { method: "POST", body: JSON.stringify(payload) }),
  checkAll: (payload) => request("/api/mothers-health/schedule/check-all", { method: "POST", body: JSON.stringify(payload) }),
  checkAllDay: (payload) => request("/api/mothers-health/schedule/check-all-day", { method: "POST", body: JSON.stringify(payload) }),
  inventory: () => request("/api/mothers-health/inventory"),
  planner: (start, days) => request("/api/mothers-health/planner" + query({ start, days })),
  alerts: () => request("/api/mothers-health/alerts"),
  createInventory: (payload) => request("/api/mothers-health/inventory", { method: "POST", body: JSON.stringify(payload) }),
  updateInventory: (id, payload) => request(`/api/mothers-health/inventory/${id}`, { method: "PUT", body: JSON.stringify(payload) }),
  adjustInventory: (id, delta) => request(`/api/mothers-health/inventory/${id}/adjust`, { method: "POST", body: JSON.stringify({ delta }) }),
  deleteInventory: (id) => request(`/api/mothers-health/inventory/${id}`, { method: "DELETE" }),
  vitals: () => request("/api/mothers-health/vitals"),
  vitalsBoard: () => request("/api/mothers-health/vitals/board"),
  createVital: (payload) => request("/api/mothers-health/vitals", { method: "POST", body: JSON.stringify(payload) }),
  updateVital: (id, payload) => request(`/api/mothers-health/vitals/${id}`, { method: "PUT", body: JSON.stringify(payload) }),
  deleteVital: (id) => request(`/api/mothers-health/vitals/${id}`, { method: "DELETE" }),
  reports: () => request("/api/mothers-health/reports"),
  backup: (payload) => request("/api/mothers-health/backup", { method: "POST", body: JSON.stringify(payload) }),
};
