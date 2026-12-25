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
  if (!response.ok) throw new Error((data && data.message) || "Personal request failed");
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

function crud(path) {
  return {
    create: (payload) => request(path, { method: "POST", body: JSON.stringify(payload) }),
    update: (id, payload) => request(`${path}/${encodeURIComponent(id)}`, { method: "PUT", body: JSON.stringify(payload) }),
    remove: (id) => request(`${path}/${encodeURIComponent(id)}`, { method: "DELETE" }),
  };
}

export const personalApi = {
  document: () => request("/api/personal"),
  board: (params) => request("/api/personal/board" + query(params)),
  preview: (kind, params) => request(`/api/personal/preview/${kind}` + query(params)),
  saveSettings: (payload) => request("/api/personal/settings", { method: "PUT", body: JSON.stringify(payload) }),
  backup: (payload) => request("/api/personal/backup", { method: "POST", body: JSON.stringify(payload) }),
  dues: crud("/api/personal/dues"),
  taxes: crud("/api/personal/taxes"),
  utilities: crud("/api/personal/utilities"),
  subscriptions: crud("/api/personal/subscriptions"),
  expenses: crud("/api/personal/expenses"),
  purchases: crud("/api/personal/purchases"),
  documents: crud("/api/personal/documents"),
  rentals: crud("/api/personal/rentals"),
  rentPayments: crud("/api/personal/rent-payments"),
  cards: crud("/api/personal/cards"),
  cardPayments: crud("/api/personal/card-payments"),
  reminders: crud("/api/personal/reminders"),
  todos: crud("/api/personal/todos"),
  budgets: crud("/api/personal/budgets"),
  renewals: crud("/api/personal/subscription-renewals"),
  reviewCard: (payload) => request("/api/personal/card-reviews", { method: "POST", body: JSON.stringify(payload) }),
};
