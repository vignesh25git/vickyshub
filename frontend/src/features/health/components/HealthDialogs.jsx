import { doseUnit, todayIso } from "../healthFormat";

export default function HealthDialogs({
  visitDraft, setVisitDraft, onSaveVisit,
  visitDetail, setVisitDetail, onEditVisit,
  medDraft, setMedDraft, onSaveMed,
  invDraft, setInvDraft, onSaveInv, medicineNames,
  vitalDraft, setVitalDraft, onSaveVital,
  confirm, setConfirm,
}) {
  const dose = doseUnit(medDraft?.type || "Tablet");
  return (
    <>
      {visitDraft ? (
        <div className="modal fade show" style={{ display: "block", background: "rgba(0,0,0,.45)" }}>
          <div className="modal-dialog modal-xl modal-dialog-scrollable">
            <div className="modal-content">
              <div className="modal-header modal-header-custom"><h5 className="modal-title">{visitDraft.id ? "Edit Visit" : "Add Doctor Visit"}</h5><button type="button" className="btn-close btn-close-white" onClick={() => setVisitDraft(null)}></button></div>
              <div className="modal-body">
                <div className="row g-3 mb-3">
                  <div className="col-md-3"><label className="form-label">Visit Date *</label><input type="date" className="form-control" value={visitDraft.date || ""} onChange={(e) => setVisitDraft({ ...visitDraft, date: e.target.value })} /></div>
                  <div className="col-md-3"><label className="form-label">Visit Time</label><input type="time" className="form-control" value={visitDraft.time || ""} onChange={(e) => setVisitDraft({ ...visitDraft, time: e.target.value })} /></div>
                  <div className="col-md-6"><label className="form-label">Hospital / Clinic *</label><input className="form-control" value={visitDraft.hospital || ""} onChange={(e) => setVisitDraft({ ...visitDraft, hospital: e.target.value })} /></div>
                  <div className="col-md-4"><label className="form-label">Doctor Name *</label><input className="form-control" value={visitDraft.doctor || ""} onChange={(e) => setVisitDraft({ ...visitDraft, doctor: e.target.value })} /></div>
                  <div className="col-md-4"><label className="form-label">Specialization</label><input className="form-control" value={visitDraft.spec || ""} onChange={(e) => setVisitDraft({ ...visitDraft, spec: e.target.value })} /></div>
                  <div className="col-md-4"><label className="form-label">Next Review Date</label><input type="date" className="form-control" value={visitDraft.nextReview || ""} onChange={(e) => setVisitDraft({ ...visitDraft, nextReview: e.target.value })} /></div>
                  <div className="col-md-6"><label className="form-label">Reason for Visit *</label><input className="form-control" value={visitDraft.reason || ""} onChange={(e) => setVisitDraft({ ...visitDraft, reason: e.target.value })} /></div>
                  <div className="col-md-6"><label className="form-label">Symptoms</label><input className="form-control" value={visitDraft.symptoms || ""} onChange={(e) => setVisitDraft({ ...visitDraft, symptoms: e.target.value })} /></div>
                  <div className="col-12"><label className="form-label">Diagnosis</label><textarea className="form-control" rows="2" value={visitDraft.diagnosis || ""} onChange={(e) => setVisitDraft({ ...visitDraft, diagnosis: e.target.value })} /></div>
                  <div className="col-md-2 col-6"><label className="form-label">BP</label><input className="form-control" value={visitDraft.bp || ""} onChange={(e) => setVisitDraft({ ...visitDraft, bp: e.target.value })} /></div>
                  <div className="col-md-2 col-6"><label className="form-label">Sugar</label><input className="form-control" value={visitDraft.sugar || ""} onChange={(e) => setVisitDraft({ ...visitDraft, sugar: e.target.value })} /></div>
                  <div className="col-md-2 col-6"><label className="form-label">Weight</label><input className="form-control" value={visitDraft.weight || ""} onChange={(e) => setVisitDraft({ ...visitDraft, weight: e.target.value })} /></div>
                  <div className="col-md-2 col-6"><label className="form-label">Temp</label><input className="form-control" value={visitDraft.temp || ""} onChange={(e) => setVisitDraft({ ...visitDraft, temp: e.target.value })} /></div>
                  <div className="col-md-2 col-6"><label className="form-label">SpO2</label><input className="form-control" value={visitDraft.o2 || ""} onChange={(e) => setVisitDraft({ ...visitDraft, o2: e.target.value })} /></div>
                  <div className="col-12"><label className="form-label">Doctor Notes</label><textarea className="form-control" rows="3" value={visitDraft.notes || ""} onChange={(e) => setVisitDraft({ ...visitDraft, notes: e.target.value })} /></div>
                </div>
              </div>
              <div className="modal-footer"><button className="btn btn-secondary" onClick={() => setVisitDraft(null)}>Cancel</button><button className="btn-primary-custom" onClick={onSaveVisit}>Save Visit</button></div>
            </div>
          </div>
        </div>
      ) : null}
      {visitDetail ? (
        <div className="modal fade show" style={{ display: "block", background: "rgba(0,0,0,.45)" }}>
          <div className="modal-dialog modal-xl modal-dialog-scrollable">
            <div className="modal-content">
              <div className="modal-header modal-header-custom"><h5 className="modal-title">Visit Details</h5><button type="button" className="btn-close btn-close-white" onClick={() => setVisitDetail(null)}></button></div>
              <div className="modal-body">
                <div className="detail-grid">
                  {[["Date", visitDetail.date], ["Time", visitDetail.time], ["Hospital", visitDetail.hospital], ["Doctor", visitDetail.doctor], ["Specialization", visitDetail.spec], ["Reason", visitDetail.reason], ["Symptoms", visitDetail.symptoms], ["Next Review", visitDetail.nextReview], ["BP", visitDetail.bp], ["Sugar", visitDetail.sugar], ["Weight", visitDetail.weight], ["Temp", visitDetail.temp], ["SpO2", visitDetail.o2], ["Diagnosis", visitDetail.diagnosis], ["Notes", visitDetail.notes]].filter((row) => row[1]).map(([label, value]) => (
                    <div className="detail-item" key={label}><div className="detail-label">{label}</div><div className="detail-value">{value}</div></div>
                  ))}
                </div>
              </div>
              <div className="modal-footer"><button className="btn btn-secondary" onClick={() => setVisitDetail(null)}>Close</button><button className="btn-primary-custom" onClick={() => { onEditVisit(visitDetail); setVisitDetail(null); }}>Edit</button></div>
            </div>
          </div>
        </div>
      ) : null}
      {medDraft ? (
        <div className="modal fade show" style={{ display: "block", background: "rgba(0,0,0,.45)" }}>
          <div className="modal-dialog modal-lg modal-dialog-scrollable">
            <div className="modal-content">
              <div className="modal-header modal-header-custom"><h5 className="modal-title">{medDraft.id ? "Edit Medicine" : "Add Medicine"}</h5><button type="button" className="btn-close btn-close-white" onClick={() => setMedDraft(null)}></button></div>
              <div className="modal-body">
                <div className="row g-3">
                  <div className="col-md-6"><label className="form-label">Medicine Name *</label><input className="form-control" value={medDraft.name || ""} onChange={(e) => setMedDraft({ ...medDraft, name: e.target.value })} /></div>
                  <div className="col-md-3"><label className="form-label">Strength</label><input className="form-control" value={medDraft.strength || ""} onChange={(e) => setMedDraft({ ...medDraft, strength: e.target.value })} /></div>
                  <div className="col-md-3"><label className="form-label">Type</label>
                    <select className="form-select" value={medDraft.type || "Tablet"} onChange={(e) => setMedDraft({ ...medDraft, type: e.target.value, frequency: e.target.value === "Test Strip" || e.target.value === "Other" ? "asneeded" : medDraft.frequency })}>
                      {["Tablet", "Capsule", "Syrup", "Injection", "Inhaler", "Nebulizer", "Drops", "Test Strip", "Other"].map((type) => <option key={type}>{type}</option>)}
                    </select>
                  </div>
                  <div className="col-md-6"><label className="form-label">Purpose</label><input className="form-control" value={medDraft.purpose || ""} onChange={(e) => setMedDraft({ ...medDraft, purpose: e.target.value })} /></div>
                  <div className="col-md-6"><label className="form-label">Prescribed By</label><input className="form-control" value={medDraft.prescribedBy || ""} onChange={(e) => setMedDraft({ ...medDraft, prescribedBy: e.target.value })} /></div>
                  <div className="col-12"><div className="form-section-title">Dosage Schedule <span style={{ marginLeft: 8, fontSize: 11 }}>{dose.hint}</span></div></div>
                  {["morning", "afternoon", "night"].map((slot) => (
                    <div className="col-md-3 col-6" key={slot}><label className="form-label">{slot}</label><div className="input-group input-group-sm"><input className="form-control" disabled={medDraft.frequency === "asneeded"} value={medDraft[slot] || ""} placeholder={dose.placeholder} onChange={(e) => setMedDraft({ ...medDraft, [slot]: e.target.value })} /><span className="input-group-text">{dose.unit}</span></div></div>
                  ))}
                  <div className="col-md-3 col-6"><label className="form-label">Timing</label><select className="form-select" value={medDraft.timing || "After Food"} onChange={(e) => setMedDraft({ ...medDraft, timing: e.target.value })}>{["After Food", "Before Food", "Empty Stomach", "With Food", "Anytime"].map((t) => <option key={t}>{t}</option>)}</select></div>
                  <div className="col-md-3 col-6"><label className="form-label">Frequency</label><select className="form-select" value={medDraft.frequency || "daily"} onChange={(e) => setMedDraft({ ...medDraft, frequency: e.target.value, morning: e.target.value === "asneeded" ? "" : medDraft.morning, afternoon: e.target.value === "asneeded" ? "" : medDraft.afternoon, night: e.target.value === "asneeded" ? "" : medDraft.night })}><option value="daily">Daily</option><option value="alternate">Alternate Days</option><option value="asneeded">As Needed / Occasional</option></select></div>
                  <div className="col-md-3 col-6"><label className="form-label">Start Date</label><input type="date" className="form-control" value={medDraft.start || todayIso()} onChange={(e) => setMedDraft({ ...medDraft, start: e.target.value })} /></div>
                  <div className="col-md-3 col-6"><label className="form-label">End Date</label><input type="date" className="form-control" value={medDraft.end || ""} onChange={(e) => setMedDraft({ ...medDraft, end: e.target.value })} /></div>
                  <div className="col-md-3 col-6"><label className="form-label">Status</label><select className="form-select" value={medDraft.status || "active"} onChange={(e) => setMedDraft({ ...medDraft, status: e.target.value })}><option value="active">Active</option><option value="stopped">Stopped</option></select></div>
                  <div className="col-12"><label className="form-label">Remarks</label><textarea className="form-control" rows="2" value={medDraft.remarks || ""} onChange={(e) => setMedDraft({ ...medDraft, remarks: e.target.value })} /></div>
                </div>
              </div>
              <div className="modal-footer"><button className="btn btn-secondary" onClick={() => setMedDraft(null)}>Cancel</button><button className="btn-primary-custom" onClick={onSaveMed}>Save Medicine</button></div>
            </div>
          </div>
        </div>
      ) : null}
      {invDraft ? (
        <div className="modal fade show" style={{ display: "block", background: "rgba(0,0,0,.45)" }}>
          <div className="modal-dialog"><div className="modal-content">
            <div className="modal-header modal-header-custom"><h5 className="modal-title">{invDraft.id ? "Edit Stock" : "Add Stock"}</h5><button type="button" className="btn-close btn-close-white" onClick={() => setInvDraft(null)}></button></div>
            <div className="modal-body"><div className="row g-3">
              <div className="col-12"><label className="form-label">Medicine Name *</label><input className="form-control" list="medNameList" value={invDraft.med || ""} onChange={(e) => setInvDraft({ ...invDraft, med: e.target.value })} /><datalist id="medNameList">{(medicineNames || []).map((name) => <option key={name} value={name} />)}</datalist></div>
              <div className="col-6"><label className="form-label">Current Quantity *</label><input type="number" className="form-control" value={invDraft.qty ?? ""} onChange={(e) => setInvDraft({ ...invDraft, qty: e.target.value })} /></div>
              <div className="col-6"><label className="form-label">Minimum Quantity *</label><input type="number" className="form-control" value={invDraft.minQty ?? "5"} onChange={(e) => setInvDraft({ ...invDraft, minQty: e.target.value })} /></div>
              <div className="col-6"><label className="form-label">Purchase Date</label><input type="date" className="form-control" value={invDraft.purchase || ""} onChange={(e) => setInvDraft({ ...invDraft, purchase: e.target.value })} /></div>
              <div className="col-6"><label className="form-label">Expiry Date</label><input type="date" className="form-control" value={invDraft.expiry || ""} onChange={(e) => setInvDraft({ ...invDraft, expiry: e.target.value })} /></div>
            </div></div>
            <div className="modal-footer"><button className="btn btn-secondary" onClick={() => setInvDraft(null)}>Cancel</button><button className="btn-primary-custom" onClick={onSaveInv}>Save</button></div>
          </div></div>
        </div>
      ) : null}
      {vitalDraft ? (
        <div className="modal fade show" style={{ display: "block", background: "rgba(0,0,0,.45)" }}>
          <div className="modal-dialog modal-lg"><div className="modal-content">
            <div className="modal-header modal-header-custom"><h5 className="modal-title">{vitalDraft.id ? "Edit Reading" : "Add Vital Reading"}</h5><button type="button" className="btn-close btn-close-white" onClick={() => setVitalDraft(null)}></button></div>
            <div className="modal-body"><div className="row g-3">
              <div className="col-md-6"><label className="form-label">Date *</label><input type="date" className="form-control" value={vitalDraft.date || ""} onChange={(e) => setVitalDraft({ ...vitalDraft, date: e.target.value })} /></div>
              <div className="col-md-6"><label className="form-label">Time *</label><input type="time" className="form-control" value={vitalDraft.time || ""} onChange={(e) => setVitalDraft({ ...vitalDraft, time: e.target.value })} /></div>
              <div className="col-md-3 col-6"><label className="form-label">Blood Pressure</label><input className="form-control" value={vitalDraft.bp || ""} onChange={(e) => setVitalDraft({ ...vitalDraft, bp: e.target.value })} /></div>
              <div className="col-md-3 col-6"><label className="form-label">Blood Sugar</label><input className="form-control" value={vitalDraft.sugar || ""} onChange={(e) => setVitalDraft({ ...vitalDraft, sugar: e.target.value })} /></div>
              <div className="col-md-3 col-6"><label className="form-label">SpO2</label><input className="form-control" value={vitalDraft.spo2 || ""} onChange={(e) => setVitalDraft({ ...vitalDraft, spo2: e.target.value })} /></div>
              <div className="col-md-3 col-6"><label className="form-label">Temperature</label><input className="form-control" value={vitalDraft.temp || ""} onChange={(e) => setVitalDraft({ ...vitalDraft, temp: e.target.value })} /></div>
              <div className="col-md-3 col-6"><label className="form-label">Pulse Rate</label><input className="form-control" value={vitalDraft.pulse || ""} onChange={(e) => setVitalDraft({ ...vitalDraft, pulse: e.target.value })} /></div>
              <div className="col-12"><label className="form-label">Comments</label><textarea className="form-control" rows="2" value={vitalDraft.comment || ""} onChange={(e) => setVitalDraft({ ...vitalDraft, comment: e.target.value })} /></div>
            </div></div>
            <div className="modal-footer"><button className="btn btn-secondary" onClick={() => setVitalDraft(null)}>Cancel</button><button className="btn-primary-custom" onClick={onSaveVital}>Save Reading</button></div>
          </div></div>
        </div>
      ) : null}
      {confirm ? (
        <div className="modal fade show" style={{ display: "block", background: "rgba(0,0,0,.45)" }}>
          <div className="modal-dialog modal-sm"><div className="modal-content">
            <div className="modal-header" style={{ background: "var(--red)", color: "#fff" }}><h5 className="modal-title">Confirm Delete</h5></div>
            <div className="modal-body"><p>{confirm.message}</p></div>
            <div className="modal-footer"><button className="btn btn-secondary btn-sm" onClick={() => setConfirm(null)}>Cancel</button><button className="btn btn-danger btn-sm" onClick={confirm.onYes}>Delete</button></div>
          </div></div>
        </div>
      ) : null}
    </>
  );
}
