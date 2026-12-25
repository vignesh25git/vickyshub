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

export const groceryApi = {
  dashboard: () => request("/api/grocery/dashboard"),
  purchases: (date) => request("/api/grocery/purchases" + (date && date !== "all" ? `?date=${encodeURIComponent(date)}` : "")),
  create: (payload) => request("/api/grocery/purchases", { method: "POST", body: JSON.stringify(payload) }),
  update: (id, payload) => request(`/api/grocery/purchases/${id}`, { method: "PUT", body: JSON.stringify(payload) }),
  remove: (id) => request(`/api/grocery/purchases/${id}`, { method: "DELETE" }),
  items: () => request("/api/grocery/items"),
  history: (name) => request(`/api/grocery/items/history?name=${encodeURIComponent(name)}`),
  dates: () => request("/api/grocery/dates"),
  dateDetail: (date) => request(`/api/grocery/dates/${date}`),
  corrections: () => request("/api/grocery/corrections"),
  markOk: (names) => request("/api/grocery/corrections/ok", { method: "POST", body: JSON.stringify({ names }) }),
  clearOk: () => request("/api/grocery/corrections/ok", { method: "DELETE" }),
  importBill: (rows) => request("/api/grocery/import", { method: "POST", body: JSON.stringify(rows) }),
  backup: (payload) => request("/api/grocery/backup", { method: "POST", body: JSON.stringify(payload) }),
};
