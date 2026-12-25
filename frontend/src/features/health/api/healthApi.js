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

export const healthApi = {
  document: () => request("/api/mothers-health"),
  dashboard: () => request("/api/mothers-health/dashboard"),
  visits: () => request("/api/mothers-health/visits"),
  createVisit: (payload) => request("/api/mothers-health/visits", { method: "POST", body: JSON.stringify(payload) }),
  updateVisit: (id, payload) => request(`/api/mothers-health/visits/${id}`, { method: "PUT", body: JSON.stringify(payload) }),
  deleteVisit: (id) => request(`/api/mothers-health/visits/${id}`, { method: "DELETE" }),
  medicines: () => request("/api/mothers-health/medicines"),
  createMedicine: (payload) => request("/api/mothers-health/medicines", { method: "POST", body: JSON.stringify(payload) }),
  updateMedicine: (id, payload) => request(`/api/mothers-health/medicines/${id}`, { method: "PUT", body: JSON.stringify(payload) }),
  deleteMedicine: (id) => request(`/api/mothers-health/medicines/${id}`, { method: "DELETE" }),
  schedule: () => request("/api/mothers-health/schedule"),
  toggleSchedule: (payload) => request("/api/mothers-health/schedule/toggle", { method: "POST", body: JSON.stringify(payload) }),
  logAsNeeded: (payload) => request("/api/mothers-health/schedule/as-needed", { method: "POST", body: JSON.stringify(payload) }),
  undoAsNeeded: (payload) => request("/api/mothers-health/schedule/as-needed/undo", { method: "POST", body: JSON.stringify(payload) }),
  inventory: () => request("/api/mothers-health/inventory"),
  createInventory: (payload) => request("/api/mothers-health/inventory", { method: "POST", body: JSON.stringify(payload) }),
  updateInventory: (id, payload) => request(`/api/mothers-health/inventory/${id}`, { method: "PUT", body: JSON.stringify(payload) }),
  deleteInventory: (id) => request(`/api/mothers-health/inventory/${id}`, { method: "DELETE" }),
  vitals: () => request("/api/mothers-health/vitals"),
  createVital: (payload) => request("/api/mothers-health/vitals", { method: "POST", body: JSON.stringify(payload) }),
  updateVital: (id, payload) => request(`/api/mothers-health/vitals/${id}`, { method: "PUT", body: JSON.stringify(payload) }),
  deleteVital: (id) => request(`/api/mothers-health/vitals/${id}`, { method: "DELETE" }),
  backup: (payload) => request("/api/mothers-health/backup", { method: "POST", body: JSON.stringify(payload) }),
};
