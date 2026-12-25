(function () {
  function label(env) {
    const profile = String(env.profile || "prod").toLowerCase();
    return profile === "dev" ? "DEV" : "PROD";
  }

  function paint(env) {
    const profile = String(env.profile || "prod").toLowerCase();
    document.documentElement.dataset.env = profile;
    document.title = "[" + (profile === "dev" ? "DEV" : "PROD") + "] " + document.title.replace(/^\[(DEV|PROD)\]\s*/, "");
    if (document.getElementById("envBadgeBar")) return;
    const style = document.createElement("style");
    style.textContent = [
      "#envBadgeBar{position:fixed;top:10px;right:10px;z-index:9999;display:inline-flex;align-items:center;",
      "min-height:28px;padding:6px 10px;border-radius:999px;pointer-events:none;",
      "font:800 11px/1.2 Inter,Segoe UI,sans-serif;letter-spacing:.04em;box-shadow:0 8px 20px rgba(16,20,40,.18);}",
      "#envBadgeBar.dev{background:#f59e0b;color:#1f1300;}",
      "#envBadgeBar.prod{background:#14532d;color:#ecfdf3;}"
    ].join("");
    document.head.appendChild(style);
    const bar = document.createElement("div");
    bar.id = "envBadgeBar";
    bar.className = profile === "dev" ? "dev" : "prod";
    bar.textContent = label(env);
    document.body.appendChild(bar);
  }

  fetch("/api/health", { credentials: "include" })
    .then(function (res) { return res.ok ? res.json() : null; })
    .then(function (env) { if (env) paint(env); })
    .catch(function () {});
})();
