import { useEffect, useRef } from "react";
import EnvBadge from "../../../EnvBadge";
import LeaveMarkup from "../LeaveMarkup";
import { startLeaveApp } from "../leaveApp";
import "../leave.css";

export default function LeavePage({ env }) {
  const rootRef = useRef(null);

  useEffect(() => startLeaveApp(rootRef.current), []);

  return (
    <div className="leave-app" ref={rootRef} data-theme="light">
      <div className="leave-env"><EnvBadge env={env} /></div>
      <div id="leave-load-error" className="leave-load-error" hidden></div>
      <LeaveMarkup />
    </div>
  );
}
