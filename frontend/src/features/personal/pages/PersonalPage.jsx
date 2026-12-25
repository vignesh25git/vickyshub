import { useEffect, useRef } from "react";
import EnvBadge from "../../../EnvBadge";
import markup from "../personalMarkup.html?raw";
import { startPersonalApp } from "../personalApp";
import "../personal.css";

export default function PersonalPage({ env }) {
  const rootRef = useRef(null);

  useEffect(() => startPersonalApp(rootRef.current), []);

  return (
    <div className="personal-app" ref={rootRef} data-theme="light">
      <div className="personal-env"><EnvBadge env={env} /></div>
      <div dangerouslySetInnerHTML={{ __html: markup }} />
    </div>
  );
}
