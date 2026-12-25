import { useEffect, useState } from "react";

export function useEnvironment() {
  const [env, setEnv] = useState(null);

  useEffect(() => {
    let live = true;
    fetch("/api/health")
      .then((res) => (res.ok ? res.json() : null))
      .then((data) => {
        if (live) setEnv(data);
      })
      .catch(() => {
        if (live) setEnv(null);
      });
    return () => {
      live = false;
    };
  }, []);

  useEffect(() => {
    if (!env?.profile) return undefined;
    const profile = String(env.profile).toLowerCase();
    const previous = document.title.replace(/^\[(DEV|PROD)\]\s*/, "");
    document.title = `[${profile === "dev" ? "DEV" : "PROD"}] ${previous}`;
    document.documentElement.dataset.env = profile;
    return () => {
      document.title = previous;
      delete document.documentElement.dataset.env;
    };
  }, [env]);

  return env;
}

export default function EnvBadge({ env }) {
  if (!env?.profile) return null;
  const profile = String(env.profile).toLowerCase();
  const dev = profile === "dev";
  return (
    <span className={`env-badge ${dev ? "dev" : "prod"}`} title={env.database || profile}>
      {dev ? "DEV" : "PROD"}
    </span>
  );
}
