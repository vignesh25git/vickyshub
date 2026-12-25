import { useEffect, useRef } from "react";
import EnvBadge from "../../../EnvBadge";
import markup from "../healthMarkup.html?raw";
import { startHealthApp } from "../healthApp";
import "../health.css";

function ensureStylesheet(href) {
  if (document.querySelector(`link[data-health-asset="${href}"]`)) return;
  const link = document.createElement("link");
  link.rel = "stylesheet";
  link.href = href;
  link.dataset.healthAsset = href;
  document.head.appendChild(link);
}

function ensureScript(src) {
  return new Promise((resolve, reject) => {
    const existing = document.querySelector(`script[data-health-asset="${src}"]`);
    if (existing) {
      if (window.bootstrap) resolve();
      else existing.addEventListener("load", () => resolve());
      return;
    }
    const script = document.createElement("script");
    script.src = src;
    script.dataset.healthAsset = src;
    script.onload = () => resolve();
    script.onerror = () => reject(new Error("Could not load the health screen scripts"));
    document.body.appendChild(script);
  });
}

export default function HealthPage({ env }) {
  const rootRef = useRef(null);

  useEffect(() => {
    const root = rootRef.current;
    if (!root) return undefined;
    ensureStylesheet("https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css");
    ensureStylesheet("https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css");
    ensureStylesheet("https://fonts.googleapis.com/css2?family=Inter:wght@300;400;500;600;700&family=JetBrains+Mono:wght@400;500&display=swap");
    let stop = () => {};
    let cancelled = false;
    ensureScript("https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js")
      .then(() => {
        if (cancelled) return;
        stop = startHealthApp(root);
      })
      .catch((err) => {
        const banner = document.getElementById("loadError");
        if (banner) {
          banner.hidden = false;
          banner.textContent = err.message;
        }
      });
    return () => {
      cancelled = true;
      stop();
    };
  }, []);

  return (
    <div className="health-app" ref={rootRef} data-theme="light">
      <div className="health-env"><EnvBadge env={env} /></div>
      <div dangerouslySetInnerHTML={{ __html: markup }} />
    </div>
  );
}
