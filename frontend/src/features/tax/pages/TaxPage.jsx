import { useEffect, useRef } from "react";
import EnvBadge from "../../../EnvBadge";
import markup from "../taxMarkup.html?raw";
import { startTaxApp } from "../taxApp";
import "../tax.css";

export default function TaxPage({ env }) {
  const rootRef = useRef(null);

  useEffect(() => startTaxApp(rootRef.current), []);

  return (
    <div className="tax-app" ref={rootRef} data-theme="light">
      <div className="tax-env"><EnvBadge env={env} /></div>
      <div dangerouslySetInnerHTML={{ __html: markup }} />
    </div>
  );
}
