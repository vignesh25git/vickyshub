function readCookie(name) {
  const parts = document.cookie.split("; ");
  for (const part of parts) {
    const index = part.indexOf("=");
    if (index > 0 && part.slice(0, index) === name) {
      return decodeURIComponent(part.slice(index + 1));
    }
  }
  return "";
}

export async function ensureCsrf() {
  if (readCookie("XSRF-TOKEN")) return readCookie("XSRF-TOKEN");
  const response = await originalFetch("/api/auth/csrf", { credentials: "include" });
  if (!response.ok) return "";
  await response.json();
  return readCookie("XSRF-TOKEN");
}

const originalFetch = window.fetch.bind(window);

window.fetch = async (input, init = {}) => {
  const request = input instanceof Request ? input : null;
  const method = String((init && init.method) || (request && request.method) || "GET").toUpperCase();
  const headers = new Headers((init && init.headers) || (request && request.headers) || undefined);
  if (!["GET", "HEAD", "OPTIONS", "TRACE"].includes(method)) {
    const token = await ensureCsrf();
    if (token && !headers.has("X-XSRF-TOKEN")) {
      headers.set("X-XSRF-TOKEN", token);
    }
  }
  return originalFetch(input, {
    ...init,
    headers,
    credentials: (init && init.credentials) || (request && request.credentials) || "include",
  });
};
