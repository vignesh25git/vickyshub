async function request(path, options = {}) {
  const response = await fetch(path, {
    credentials: "include",
    headers: { "Content-Type": "application/json", ...(options.headers || {}) },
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
  if (!response.ok) throw new Error((data && data.message) || "Tax request failed");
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

export const taxApi = {
  document: () => request("/api/tax"),
  board: (params) => request("/api/tax/board" + query(params)),
  compute: (fy) => request("/api/tax/compute" + query({ fy })),
  saveSettings: (payload) => request("/api/tax/settings", { method: "PUT", body: JSON.stringify(payload) }),
  saveYear: (fy, payload) => request(`/api/tax/years/${encodeURIComponent(fy)}`, { method: "PUT", body: JSON.stringify(payload) }),
  saveMonth: (fy, index, payload) => request(`/api/tax/years/${encodeURIComponent(fy)}/months/${index}`, { method: "PUT", body: JSON.stringify(payload) }),
  saveDefinition: (fy, component, payload) => request(`/api/tax/years/${encodeURIComponent(fy)}/definitions/${encodeURIComponent(component)}`, { method: "PUT", body: JSON.stringify(payload) }),
  applyDefinition: (fy) => request(`/api/tax/years/${encodeURIComponent(fy)}/apply-definition`, { method: "POST" }),
  previewDefinition: (side, value) => request("/api/tax/preview/definition" + query({ side, value })),
  deleteYear: (fy) => request(`/api/tax/years/${encodeURIComponent(fy)}`, { method: "DELETE" }),
  deleteRule: (fy) => request(`/api/tax/rules/${encodeURIComponent(fy)}`, { method: "DELETE" }),
  saveDeduction: (fy, section, key, payload) => request(`/api/tax/years/${encodeURIComponent(fy)}/deductions/${section}/${encodeURIComponent(key)}`, { method: "PUT", body: JSON.stringify(payload) }),
  createProperty: (fy, payload) => request(`/api/tax/years/${encodeURIComponent(fy)}/properties`, { method: "POST", body: JSON.stringify(payload) }),
  updateProperty: (id, payload) => request(`/api/tax/properties/${id}`, { method: "PUT", body: JSON.stringify(payload) }),
  deleteProperty: (id) => request(`/api/tax/properties/${id}`, { method: "DELETE" }),
  createHolding: (payload) => request("/api/tax/holdings", { method: "POST", body: JSON.stringify(payload) }),
  deleteHolding: (id) => request(`/api/tax/holdings/${encodeURIComponent(id)}`, { method: "DELETE" }),
  sell: (payload) => request("/api/tax/holdings/sell", { method: "POST", body: JSON.stringify(payload) }),
  createSale: (fy, payload) => request(`/api/tax/years/${encodeURIComponent(fy)}/sales`, { method: "POST", body: JSON.stringify(payload) }),
  updateSale: (id, payload) => request(`/api/tax/sales/${id}`, { method: "PUT", body: JSON.stringify(payload) }),
  deleteSale: (id) => request(`/api/tax/sales/${id}`, { method: "DELETE" }),
  createDividend: (fy, payload) => request(`/api/tax/years/${encodeURIComponent(fy)}/dividends`, { method: "POST", body: JSON.stringify(payload) }),
  updateDividend: (id, payload) => request(`/api/tax/dividends/${id}`, { method: "PUT", body: JSON.stringify(payload) }),
  deleteDividend: (id) => request(`/api/tax/dividends/${id}`, { method: "DELETE" }),
  createAdvance: (fy, payload) => request(`/api/tax/years/${encodeURIComponent(fy)}/advance`, { method: "POST", body: JSON.stringify(payload) }),
  updateAdvance: (id, payload) => request(`/api/tax/advance/${id}`, { method: "PUT", body: JSON.stringify(payload) }),
  deleteAdvance: (id) => request(`/api/tax/advance/${id}`, { method: "DELETE" }),
  createOther: (fy, payload) => request(`/api/tax/years/${encodeURIComponent(fy)}/other-income`, { method: "POST", body: JSON.stringify(payload) }),
  updateOther: (id, payload) => request(`/api/tax/other-income/${id}`, { method: "PUT", body: JSON.stringify(payload) }),
  deleteOther: (id) => request(`/api/tax/other-income/${id}`, { method: "DELETE" }),
  saveRule: (fy, payload) => request(`/api/tax/rules/${encodeURIComponent(fy)}`, { method: "PUT", body: JSON.stringify(payload) }),
  backup: (payload) => request("/api/tax/backup", { method: "POST", body: JSON.stringify(payload) }),
};
