/* Mother's Health UI logic, moved from the old HTML page. */
export function startHealthApp(root) {
  if (!root || root.dataset.ready === "1") {
    return () => {};
  }
  root.dataset.ready = "1";
  (() => {
    'use strict';

const STORE={keys:{}};
let saveChain=Promise.resolve();
let healthLoaded=false;
function showLoadError(message){
  healthLoaded=false;
  const box=document.getElementById('loadError');
  if(!box)return;
  box.hidden=false;
  box.textContent=(message||'Could not load health data')+' Saving is turned off until a successful reload.';
}
const HEALTH_PATH={
  'mht-visits':'/api/mothers-health/visits',
  'mht-medicines':'/api/mothers-health/medicines',
  'mht-schedule':'/api/mothers-health/schedule',
  'mht-inventory':'/api/mothers-health/inventory',
  'mht-vitals':'/api/mothers-health/vitals'
};
function healthRoot(){return document.querySelector('.health-app')||document.documentElement;}
async function healthRequest(path, options){
  const res=await fetch(path,{credentials:'include',headers:{'Content-Type':'application/json',...(options&&options.headers||{})},...options});
  if(res.status===401){location.href='/login';throw new Error('Please sign in');}
  if(res.status===204)return null;
  const text=await res.text();
  const data=text?JSON.parse(text):null;
  if(!res.ok)throw new Error((data&&data.message)||'Could not save');
  return data;
}
function snapshotSaved(){STORE.saved=JSON.parse(JSON.stringify(STORE.keys||{}));}
function recordId(row){return row&&row.id;}
async function syncRecords(path, prev, next){
  const before=new Map((prev||[]).map(row=>[recordId(row),row]));
  const after=new Map((next||[]).map(row=>[recordId(row),row]));
  for(const id of before.keys()){
    if(!after.has(id)) await healthRequest(path+'/'+encodeURIComponent(id),{method:'DELETE'});
  }
  for(const [id,row] of after.entries()){
    if(!before.has(id)) await healthRequest(path,{method:'POST',body:JSON.stringify(row)});
    else if(JSON.stringify(before.get(id))!==JSON.stringify(row)) await healthRequest(path+'/'+encodeURIComponent(id),{method:'PUT',body:JSON.stringify(row)});
  }
}
function scheduleKey(row){return [row.date,row.medId,row.slot].join('|');}
async function syncSchedule(prev, next){
  const before=new Map((prev||[]).map(row=>[scheduleKey(row),row]));
  const after=new Map((next||[]).map(row=>[scheduleKey(row),row]));
  for(const [key,row] of before.entries()){
    if(after.has(key)) continue;
    if(row.slot==='asneeded') await healthRequest('/api/mothers-health/schedule/as-needed/undo',{method:'POST',body:JSON.stringify({date:row.date,medId:row.medId,slot:row.slot})});
    else await healthRequest('/api/mothers-health/schedule/toggle',{method:'POST',body:JSON.stringify({date:row.date,medId:row.medId,slot:row.slot})});
  }
  for(const [key,row] of after.entries()){
    if(before.has(key)) continue;
    if(row.slot==='asneeded') await healthRequest('/api/mothers-health/schedule/as-needed',{method:'POST',body:JSON.stringify({date:row.date,medId:row.medId,slot:row.slot})});
    else await healthRequest('/api/mothers-health/schedule/toggle',{method:'POST',body:JSON.stringify({date:row.date,medId:row.medId,slot:row.slot})});
  }
}
async function reloadHealth(){
  const parsed=await healthRequest('/api/mothers-health');
  STORE.keys=(parsed&&parsed.keys&&typeof parsed.keys==='object')?parsed.keys:{};
  snapshotSaved();
}
function persistHealth(key){
  if(!healthLoaded){showToast('Health data did not load. Saving is turned off.','error');return;}
  const path=HEALTH_PATH[key];
  if(!path)return;
  saveChain=saveChain.then(async()=>{
    const prev=(STORE.saved&&STORE.saved[key])||[];
    const next=STORE.keys[key]||[];
    if(key==='mht-schedule') await syncSchedule(prev,next);
    else await syncRecords(path, prev, next);
    if(key==='mht-schedule'||key==='mht-medicines') await reloadHealth();
    else STORE.saved[key]=JSON.parse(JSON.stringify(STORE.keys[key]||[]));
  }).catch(()=>showToast('Could not save','error'));
}
const DB={
  get:(k)=>Object.prototype.hasOwnProperty.call(STORE.keys,k)?STORE.keys[k]:[],
  set:(k,v)=>{STORE.keys[k]=v;persistHealth(k);},
  genId:()=>Date.now().toString(36)+Math.random().toString(36).slice(2,6)
};
const Utils={
  today:()=>{const d=new Date();return d.getFullYear()+'-'+String(d.getMonth()+1).padStart(2,'0')+'-'+String(d.getDate()).padStart(2,'0');},
  addDays:(s,n)=>{const[y,m,d]=s.split('-').map(Number);const dt=new Date(y,m-1,d+n);return dt.getFullYear()+'-'+String(dt.getMonth()+1).padStart(2,'0')+'-'+String(dt.getDate()).padStart(2,'0');},
  fmt:(s)=>{if(!s)return'—';const[y,m,d]=s.split('-').map(Number);return new Date(y,m-1,d).toLocaleDateString('en-IN',{day:'2-digit',month:'short',year:'numeric'});},
  fmtLong:(s)=>{if(!s)return'';const[y,m,d]=s.split('-').map(Number);return new Date(y,m-1,d).toLocaleDateString('en-IN',{weekday:'long',day:'numeric',month:'long',year:'numeric'});},
  dayMonth:(s)=>{if(!s)return{day:'—',mon:'—'};const[y,m,d]=s.split('-').map(Number);const dt=new Date(y,m-1,d);return{day:String(d).padStart(2,'0'),mon:dt.toLocaleDateString('en-IN',{month:'short',year:'2-digit'})};},
  daysUntil:(s)=>{if(!s)return null;const[y,m,d]=s.split('-').map(Number);const[ty,tm,td]=Utils.today().split('-').map(Number);return Math.round((new Date(y,m-1,d)-new Date(ty,tm-1,td))/86400000);},
  daysSinceEpoch:(s)=>{const[y,m,d]=s.split('-').map(Number);return Math.floor(new Date(y,m-1,d)/86400000);},
  isDueOnDate:(med,date)=>{
    if(med.start&&date<med.start)return false;
    if(med.end&&date>med.end)return false;
    const freq=med.frequency||'daily';
    if(freq==='daily'||freq==='asneeded')return true;
    if(freq==='alternate'){
      const ref=med.start||'2024-01-01';
      return(Utils.daysSinceEpoch(date)-Utils.daysSinceEpoch(ref))%2===0;
    }
    return true;
  },
  esc:(s)=>String(s||'').replace(/[&<>"']/g,c=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c])),
  medTypeIcon:(t)=>({'Tablet':'bi-capsule','Capsule':'bi-capsule','Syrup':'bi-droplet-fill','Injection':'bi-thermometer','Inhaler':'bi-wind','Nebulizer':'bi-cloud-fill','Drops':'bi-droplet','Test Strip':'bi-eyedropper','Other':'bi-box'}[t]||'bi-capsule-pill'),
  titleCase:(s)=>s?s.charAt(0).toUpperCase()+s.slice(1):'',

  /* Returns { unit, placeholder, badge } for a given medicine type */
  doseUnit:(type)=>{
    const map={
      'Tablet':    {unit:'tab',    placeholder:'e.g. 1',  badge:'Tablets',   hint:'Enter number of tablets'},
      'Capsule':   {unit:'cap',    placeholder:'e.g. 1',  badge:'Capsules',  hint:'Enter number of capsules'},
      'Syrup':     {unit:'ml',     placeholder:'e.g. 5',  badge:'ml',        hint:'Enter dose in ml'},
      'Drops':     {unit:'drops',  placeholder:'e.g. 2',  badge:'Drops',     hint:'Enter number of drops'},
      'Injection': {unit:'units',  placeholder:'e.g. 10', badge:'Units',     hint:'Enter dose in units'},
      'Inhaler':   {unit:'puffs',  placeholder:'e.g. 2',  badge:'Puffs',     hint:'Enter number of puffs'},
      'Nebulizer': {unit:'ml',     placeholder:'e.g. 2.5',badge:'ml',        hint:'Enter dose in ml'},
      'Test Strip':{unit:'strip',  placeholder:'e.g. 1',  badge:'Strips',    hint:'As needed — log each use from Occasional schedule'},
      'Other':     {unit:'pc',     placeholder:'e.g. 1',  badge:'Pieces',    hint:'Enter quantity used each time'},
    };
    return map[type]||{unit:'dose',placeholder:'e.g. 1',badge:'Dose',hint:'Enter dose'};
  }
};

function showToast(msg,type='success'){
  const id='t'+Date.now();
  const icon={success:'bi-check-circle-fill',error:'bi-x-circle-fill',warning:'bi-exclamation-triangle-fill',info:'bi-info-circle-fill'}[type]||'bi-info-circle-fill';
  document.getElementById('toastContainer').insertAdjacentHTML('beforeend',
    `<div id="${id}" class="toast toast-custom ${type} show align-items-center" role="alert"><div class="d-flex align-items-center gap-2 p-3"><i class="bi ${icon}"></i><span>${Utils.esc(msg)}</span></div></div>`);
  setTimeout(()=>document.getElementById(id)?.remove(),3000);
}

function confirmDelete(msg,cb){
  document.getElementById('confirmMsg').textContent=msg||'Are you sure?';
  const btn=document.getElementById('confirmBtn'),fresh=btn.cloneNode(true);
  btn.parentNode.replaceChild(fresh,btn);
  fresh.addEventListener('click',()=>{cb();bootstrap.Modal.getInstance(document.getElementById('confirmModal'))?.hide();});
  new bootstrap.Modal(document.getElementById('confirmModal')).show();
}

/* Update dosage field labels/placeholders/units when medicine type changes */
function updateDoseUI(type){
  const d=Utils.doseUnit(type);
  /* Badge in section header */
  const badge=document.getElementById('mDoseUnitBadge');
  if(badge)badge.textContent=d.hint;
  /* Unit suffix on each slot */
  ['Morning','Afternoon','Night'].forEach(slot=>{
    const unitEl=document.getElementById('m'+slot+'Unit');
    const realInput=document.getElementById('m'+slot);
    if(unitEl)unitEl.textContent=d.unit;
    if(realInput)realInput.placeholder=d.placeholder;
  });
  /* Strength placeholder */
  const strEl=document.getElementById('mStrength');
  if(strEl){
    const strMap={
      'Syrup':'e.g. 100mg/5ml','Injection':'e.g. 40 IU/ml','Inhaler':'e.g. 25mcg',
      'Nebulizer':'e.g. 2.5mg/2.5ml','Drops':'e.g. 0.5%','Tablet':'e.g. 500mg',
      'Capsule':'e.g. 500mg','Test Strip':'e.g. Accu-Chek / pack of 50','Other':'e.g. size / brand'
    };
    strEl.placeholder=strMap[type]||'e.g. 500mg';
  }
  /* Test strips / supplies → default to as-needed */
  const isSupply=type==='Test Strip'||type==='Other';
  const freqEl=document.getElementById('mFrequency');
  const timingEl=document.getElementById('mTiming');
  if(isSupply&&freqEl&&!document.getElementById('mId')?.value){
    freqEl.value='asneeded';
    if(timingEl)timingEl.value='Anytime';
  }
  if(freqEl){
    const isAsNeeded=freqEl.value==='asneeded';
    ['mMorning','mAfternoon','mNight'].forEach(id=>{
      const el=document.getElementById(id);
      if(el){el.disabled=isAsNeeded;if(isAsNeeded)el.value='';}
    });
  }
}

const Backup={
  KEYS:['mht-visits','mht-medicines','mht-schedule','mht-inventory','mht-vitals'],
  exportJSON(){
    const p={};this.KEYS.forEach(k=>{p[k]=DB.get(k);});p._exported=new Date().toISOString();
    const a=document.createElement('a');
    a.href=URL.createObjectURL(new Blob([JSON.stringify(p,null,2)],{type:'application/json'}));
    a.download='mothers-health-backup-'+Utils.today()+'.json';a.click();
    showToast('Backup downloaded!');
  },
  importJSON(){
    const inp=document.createElement('input');inp.type='file';inp.accept='.json';
    inp.onchange=e=>{
      const file=e.target.files[0];if(!file)return;
      const r=new FileReader();r.onload=ev=>{
        try{
          const data=JSON.parse(ev.target.result);
          if(!data['mht-medicines']&&!data['mht-visits']){showToast('Invalid backup file!','error');return;}
          if(!confirm('Replace ALL current data with backup?'))return;
          fetch('/api/mothers-health/backup',{method:'POST',credentials:'include',headers:{'Content-Type':'application/json'},body:JSON.stringify(data.keys?data:{keys:data})}).then(res=>{
            if(!res.ok)throw new Error('Could not load backup');
            const btn=document.getElementById('loadBackupBtn'); if(btn) btn.hidden=true; showToast('Old backup loaded. Reloading...','success');
            setTimeout(()=>location.reload(),1200);
          }).catch(()=>showToast('Could not load backup.','error'));
        }catch{showToast('Could not read file.','error');}
      };r.readAsText(file);
    };inp.click();
  }
};

/* ═══ AUTO-EXPORT SCHEDULER ═══
   Saves a timestamped JSON backup to the Downloads folder at 10:00 PM.
   The filename includes the date so each night creates a new file.
   NOTE: Browsers always save to the system Downloads folder by default —
   the path /Users/vicky/V/Personal/Health/ is shown in the filename
   so you can easily move/copy files there, or set Chrome's download
   location to that folder in Chrome Settings > Downloads.
*/
const AutoExport={
  KEY:'mht-autoexport-enabled',
  EXPORT_HOUR: 22,   /* 10 PM */
  EXPORT_MIN:  0,
  _timer: null,
  _lastExportDate: null,

  isEnabled(){ return localStorage.getItem(this.KEY) !== 'false'; },

  toggle(){
    const enabled = !this.isEnabled();
    localStorage.setItem(this.KEY, enabled ? 'true' : 'false');
    this.updateUI();
    if(enabled){
      this.schedule();
      showToast('Auto-export enabled — will save at 10:00 PM daily.','success');
    } else {
      if(this._timer){ clearTimeout(this._timer); this._timer=null; }
      showToast('Auto-export disabled.','warning');
    }
  },

  updateUI(){
    const sw   = document.getElementById('aeSwitch');
    const info = document.getElementById('aeNextInfo');
    if(!sw) return;
    const enabled = this.isEnabled();
    sw.className = 'ae-switch' + (enabled ? ' on' : '');
    if(enabled){
      const ms = this.msUntilNext();
      const h  = Math.floor(ms / 3600000);
      const m  = Math.floor((ms % 3600000) / 60000);
      const last = localStorage.getItem('mht-last-autoexport');
      let lastStr = '';
      if(last){
        const d = new Date(last);
        lastStr = ' | Last: ' + d.toLocaleDateString('en-IN',{day:'2-digit',month:'short'}) + ' ' + d.toLocaleTimeString('en-IN',{hour:'2-digit',minute:'2-digit',hour12:true});
      }
      info.textContent = (h > 0 ? 'Next: ' + h + 'h ' + m + 'm away' : 'Next: ' + m + 'm away') + lastStr;
    } else {
      const last = localStorage.getItem('mht-last-autoexport');
      info.textContent = last ? 'OFF | Last: ' + new Date(last).toLocaleDateString('en-IN',{day:'2-digit',month:'short'}) : 'Auto-export is OFF';
    }
  },

  msUntilNext(){
    /* Returns milliseconds until next 10:00 PM */
    const now  = new Date();
    const next = new Date(now);
    next.setHours(this.EXPORT_HOUR, this.EXPORT_MIN, 0, 0);
    if(next <= now) next.setDate(next.getDate() + 1);
    return next - now;
  },

  schedule(){
    /* Stop any existing poll loop first */
    if(this._timer){ clearInterval(this._timer); this._timer = null; }
    if(!this.isEnabled()) return;

    console.log('[AutoExport] Poll loop started — checking every 60s for 10:00 PM');

    /* Poll every 60 seconds — check if it is now 10:00 PM (HH:MM match) */
    this._timer = setInterval(() => {
      const now = new Date();
      const hh  = now.getHours();
      const mm  = now.getMinutes();

      /* Update countdown UI every tick */
      this.updateUI();

      /* Fire when clock reaches 22:00 (any second within that minute) */
      if(hh === this.EXPORT_HOUR && mm === this.EXPORT_MIN){
        const today = Utils.today();
        if(this._lastExportDate !== today){
          console.log('[AutoExport] It is 10:00 PM — running export');
          this.run();
        }
      }
    }, 60000); /* check every 60 seconds — accurate to within 1 minute */
  },

  run(){
    const today = Utils.today();
    /* Don't double-export on the same date */
    if(this._lastExportDate === today){
      console.log('[AutoExport] Already exported today, skipping.');
      return;
    }
    this._lastExportDate = today;

    const payload = {};
    Backup.KEYS.forEach(k => { payload[k] = DB.get(k); });
    payload['_exported']  = new Date().toISOString();
    payload['_autoExport']= true;

    /* Filename includes path hint and date so you can identify each backup */
    const fname = 'Health_Backup_' + today + '.json';

    try{
      const blob = new Blob([JSON.stringify(payload, null, 2)], { type:'application/json' });
      const a    = document.createElement('a');
      a.href     = URL.createObjectURL(blob);
      a.download = fname;
      document.body.appendChild(a);
      a.click();
      document.body.removeChild(a);
      URL.revokeObjectURL(a.href);

      showToast('Auto-export saved: ' + fname, 'success');
      console.log('[AutoExport] Exported:', fname);

      /* Remember last export time */
      localStorage.setItem('mht-last-autoexport', new Date().toISOString());
    } catch(err){
      console.error('[AutoExport] Failed:', err);
      showToast('Auto-export failed. Please export manually.', 'error');
    }
  },

  init(){
    this.updateUI();
    if(this.isEnabled()){
      this.schedule();
      /* Show last export info if available */
      const last = localStorage.getItem('mht-last-autoexport');
      if(last){
        const d = new Date(last);
        console.log('[AutoExport] Last export was:', d.toLocaleString('en-IN'));
      }
    }
  }
};

const App={
  init(){this.startClock();this.updatePageDate();this.loadTheme();showTab('dashboard',document.querySelector('.nav-item[data-tab="dashboard"]'));},
  startClock(){
    const tick=()=>{
      const n=new Date();
      document.getElementById('sidebarTime').textContent=n.toLocaleTimeString('en-IN',{hour:'2-digit',minute:'2-digit',second:'2-digit',hour12:true});
      document.getElementById('sidebarDate').textContent=n.toLocaleDateString('en-IN',{weekday:'long',day:'numeric',month:'long',year:'numeric'});
    };tick();setInterval(tick,1000);
  },
  updatePageDate(){document.getElementById('pageDate').textContent=new Date().toLocaleDateString('en-IN',{weekday:'long',day:'numeric',month:'long',year:'numeric'});},
  toggleTheme(){
    const html=healthRoot(),dark=html.getAttribute('data-theme')==='dark';
    html.setAttribute('data-theme',dark?'light':'dark');
    document.getElementById('themeIcon').className=dark?'bi bi-moon-stars-fill':'bi bi-sun-fill';
    document.getElementById('themeLabel').textContent=dark?'Dark Mode':'Light Mode';
    localStorage.setItem('mht-theme',dark?'light':'dark');
  },
  loadTheme(){
    const s=localStorage.getItem('mht-theme')||'light';
    healthRoot().setAttribute('data-theme',s);
    if(s==='dark'){document.getElementById('themeIcon').className='bi bi-sun-fill';document.getElementById('themeLabel').textContent='Light Mode';}
  }
};

function showTab(tabId,navEl){
  document.querySelectorAll('.tab-panel').forEach(p=>p.classList.remove('active'));
  document.querySelectorAll('.nav-item').forEach(n=>n.classList.remove('active'));
  document.getElementById('tab-'+tabId)?.classList.add('active');
  navEl?.classList.add('active');
  const titles={dashboard:'Dashboard',visits:'Doctor Visit History',medicines:'Medicine Management',schedule:'Daily Medicine Schedule',inventory:'Medicine Inventory',alerts:'Low Stock Alerts',reports:'Reports',vitals:'Vitals Tracker — BP · Sugar · SpO2 · Temp'};
  document.getElementById('pageTitle').textContent=titles[tabId]||tabId;
  switch(tabId){
    case'dashboard':Dashboard.render();break;case'visits':Visits.render();break;
    case'medicines':Medicines.render();break;case'schedule':Schedule.goToday();break;
    case'inventory':Inventory.render();break;case'alerts':Alerts.render();break;case'reports':Reports.render();break;case'vitals':Vitals.render();break;
  }
  document.getElementById('sidebar').classList.remove('open');
  document.querySelector('.sidebar-overlay')?.classList.remove('show');
}

function toggleSidebar(){
  const sb=document.getElementById('sidebar');sb.classList.toggle('open');
  let ov=document.querySelector('.sidebar-overlay');
  if(!ov){ov=document.createElement('div');ov.className='sidebar-overlay';ov.onclick=()=>{sb.classList.remove('open');ov.classList.remove('show');};document.body.appendChild(ov);}
  ov.classList.toggle('show',sb.classList.contains('open'));
}

/* ═══ VISITS ═══ */
const Visits={
  KEY:'mht-visits',PER_PAGE:8,currentPage:1,filtered:[],
  load(){return DB.get(this.KEY);},save_(d){DB.set(this.KEY,d);},
  render(page){
    const data=this.load(),sort=document.getElementById('visitSort')?.value||'desc',q=(document.getElementById('visitSearch')?.value||'').toLowerCase();
    this.filtered=data.filter(v=>!q||[v.doctor,v.hospital,v.reason,v.diagnosis,v.symptoms].some(f=>(f||'').toLowerCase().includes(q))).sort((a,b)=>sort==='desc'?new Date(b.date)-new Date(a.date):new Date(a.date)-new Date(b.date));
    this.currentPage=page||1;
    const pages=Math.ceil(this.filtered.length/this.PER_PAGE),start=(this.currentPage-1)*this.PER_PAGE,slice=this.filtered.slice(start,start+this.PER_PAGE);
    const el=document.getElementById('visitList');
    if(!slice.length){el.innerHTML=`<div class="empty-state"><i class="bi bi-clipboard2-x"></i><p>${q?'No results found.':'No visits recorded yet.'}</p></div>`;document.getElementById('visitPagination').innerHTML='';return;}
    el.innerHTML=slice.map(v=>this.cardHTML(v)).join('');
    this.renderPagination(pages);Alerts.updateBadge();
  },
  cardHTML(v){
    const dm=Utils.dayMonth(v.date),next=v.nextReview?Utils.daysUntil(v.nextReview):null;
    let rb='';
    if(next!==null){const cls=next<0?'soon':next===0?'today':'',lbl=next<0?`Overdue ${Math.abs(next)}d`:next===0?'Today!':'In '+next+'d';rb=`<span class="review-badge ${cls}"><i class="bi bi-calendar-check"></i> ${Utils.fmt(v.nextReview)} (${lbl})</span>`;}
    const vitals=[v.bp?`<span class="vital-chip"><i class="bi bi-heart-pulse"></i> BP: ${Utils.esc(v.bp)}</span>`:'',v.sugar?`<span class="vital-chip"><i class="bi bi-droplet"></i> Sugar: ${Utils.esc(v.sugar)}</span>`:'',v.weight?`<span class="vital-chip"><i class="bi bi-person"></i> ${Utils.esc(v.weight)}kg</span>`:'',v.temp?`<span class="vital-chip"><i class="bi bi-thermometer"></i> ${Utils.esc(v.temp)}°F</span>`:'',v.o2?`<span class="vital-chip"><i class="bi bi-lungs"></i> SpO2: ${Utils.esc(v.o2)}%</span>`:''].filter(Boolean).join('');
    return`<div class="visit-card" id="vc-${v.id}">
      <div class="visit-card-header" onclick="Visits.toggle('${v.id}')">
        <div class="visit-date-badge"><div class="day">${dm.day}</div><div class="mon">${dm.mon}</div></div>
        <div class="visit-card-meta">
          <div class="visit-doctor"><i class="bi bi-person-badge me-1"></i>${Utils.esc(v.doctor)}${v.spec?' <small class="text-muted fs-12">· '+Utils.esc(v.spec)+'</small>':''}</div>
          <div class="visit-hospital"><i class="bi bi-hospital me-1"></i>${Utils.esc(v.hospital)}${v.time?' · '+v.time:''}</div>
          <div class="visit-reason"><i class="bi bi-clipboard2 me-1"></i>${Utils.esc(v.reason)}</div>
        </div>
        <div class="d-flex flex-column align-items-end gap-1 ms-auto">${rb}</div>
        <div class="d-flex gap-1 align-items-center ms-2">
          <button class="btn-icon" onclick="event.stopPropagation();Visits.openForm('${v.id}')" title="Edit"><i class="bi bi-pencil"></i></button>
          <button class="btn-icon danger" onclick="event.stopPropagation();Visits.delete('${v.id}')" title="Delete"><i class="bi bi-trash"></i></button>
          <button class="btn-icon" onclick="event.stopPropagation();Visits.detail('${v.id}')" title="Detail"><i class="bi bi-arrows-fullscreen"></i></button>
          <i class="bi bi-chevron-down collapse-icon text-muted" id="ci-${v.id}"></i>
        </div>
      </div>
      <div class="visit-card-body collapse" id="vb-${v.id}">
        ${vitals?`<div class="vitals-row">${vitals}</div>`:''}
        <div class="detail-grid">
          ${v.diagnosis?`<div class="detail-item"><div class="detail-label">Diagnosis</div><div class="detail-value">${Utils.esc(v.diagnosis)}</div></div>`:''}
          ${v.symptoms?`<div class="detail-item"><div class="detail-label">Symptoms</div><div class="detail-value">${Utils.esc(v.symptoms)}</div></div>`:''}
          ${v.notes?`<div class="detail-item" style="grid-column:1/-1"><div class="detail-label">Doctor Notes</div><div class="detail-value">${Utils.esc(v.notes)}</div></div>`:''}
        </div>
      </div>
    </div>`;
  },
  toggle(id){const body=document.getElementById('vb-'+id);if(!body)return;const open=!body.classList.contains('show');if(open)new bootstrap.Collapse(body,{toggle:false}).show();else new bootstrap.Collapse(body,{toggle:false}).hide();document.getElementById('ci-'+id)?.classList.toggle('collapsed',!open);},
  renderPagination(pages){
    const el=document.getElementById('visitPagination');if(pages<=1){el.innerHTML='';return;}
    let h='<ul class="pagination pagination-sm">';
    h+=`<li class="page-item ${this.currentPage===1?'disabled':''}"><a class="page-link" href="#" onclick="Visits.render(${this.currentPage-1})">&laquo;</a></li>`;
    for(let i=1;i<=pages;i++)h+=`<li class="page-item ${i===this.currentPage?'active':''}"><a class="page-link" href="#" onclick="Visits.render(${i})">${i}</a></li>`;
    h+=`<li class="page-item ${this.currentPage===pages?'disabled':''}"><a class="page-link" href="#" onclick="Visits.render(${this.currentPage+1})">&raquo;</a></li></ul>`;
    el.innerHTML=h;
  },
  search(){this.render(1);},
  openForm(id){
    const v=id?this.load().find(x=>x.id===id):null;
    document.getElementById('visitModalTitle').textContent=v?'Edit Visit':'Add Doctor Visit';
    document.getElementById('visitForm').classList.remove('was-validated');
    const f=(fid,val)=>{const el=document.getElementById(fid);if(el)el.value=val||'';};
    f('vId',v?.id);f('vDate',v?.date||Utils.today());f('vTime',v?.time);f('vHospital',v?.hospital);
    f('vDoctor',v?.doctor);f('vSpec',v?.spec);f('vReason',v?.reason);f('vSymptoms',v?.symptoms);
    f('vDiagnosis',v?.diagnosis);f('vBP',v?.bp);f('vSugar',v?.sugar);f('vWeight',v?.weight);
    f('vTemp',v?.temp);f('vO2',v?.o2);f('vNotes',v?.notes);f('vNextReview',v?.nextReview);
    new bootstrap.Modal(document.getElementById('visitModal')).show();
  },
  save(){
    const form=document.getElementById('visitForm');form.classList.add('was-validated');
    if(!form.checkValidity()){showToast('Please fill required fields.','warning');return;}
    const visits=this.load(),id=document.getElementById('vId').value||DB.genId(),g=fid=>document.getElementById(fid)?.value||'';
    const entry={id,date:g('vDate'),time:g('vTime'),hospital:g('vHospital'),doctor:g('vDoctor'),spec:g('vSpec'),reason:g('vReason'),symptoms:g('vSymptoms'),diagnosis:g('vDiagnosis'),bp:g('vBP'),sugar:g('vSugar'),weight:g('vWeight'),temp:g('vTemp'),o2:g('vO2'),notes:g('vNotes'),nextReview:g('vNextReview'),createdAt:new Date().toISOString()};
    const idx=visits.findIndex(x=>x.id===id);if(idx>=0)visits[idx]=entry;else visits.push(entry);
    this.save_(visits);bootstrap.Modal.getInstance(document.getElementById('visitModal'))?.hide();
    showToast(idx>=0?'Visit updated!':'Visit added!');this.render();Dashboard.render();
  },
  delete(id){confirmDelete('Delete this visit? Cannot be undone.',()=>{this.save_(this.load().filter(v=>v.id!==id));showToast('Deleted.','warning');this.render();Dashboard.render();});},
  detail(id){
    const v=this.load().find(x=>x.id===id);if(!v)return;
    const row=(l,val)=>val?`<div class="detail-item"><div class="detail-label">${l}</div><div class="detail-value">${Utils.esc(val)}</div></div>`:'';
    document.getElementById('visitDetailBody').innerHTML=`<div class="row g-3"><div class="col-12"><h5 class="text-blue fw-600"><i class="bi bi-clipboard2-pulse me-2"></i>Visit — ${Utils.fmt(v.date)}</h5></div><div class="col-12"><div class="detail-grid">${row('Date',Utils.fmt(v.date))}${row('Time',v.time)}${row('Hospital',v.hospital)}${row('Doctor',v.doctor)}${row('Specialization',v.spec)}${row('Reason',v.reason)}${row('Symptoms',v.symptoms)}${row('Next Review',Utils.fmt(v.nextReview))}</div></div><div class="col-12"><div class="form-section-title"><i class="bi bi-activity"></i> Vitals</div><div class="detail-grid">${row('BP',v.bp)}${row('Sugar',v.sugar)}${row('Weight',v.weight)}${row('Temp',v.temp)}${row('SpO2',v.o2)}</div></div>${v.diagnosis||v.notes?`<div class="col-12"><div class="form-section-title"><i class="bi bi-journal-medical"></i> Notes</div><div class="detail-grid">${row('Diagnosis',v.diagnosis)}${row('Notes',v.notes)}</div></div>`:''}</div>`;
    document.getElementById('visitDetailFooter').innerHTML=`<button class="btn btn-secondary" data-bs-dismiss="modal">Close</button><button class="btn-primary-custom" onclick="bootstrap.Modal.getInstance(document.getElementById('visitDetailModal')).hide();Visits.openForm('${v.id}')"><i class="bi bi-pencil me-1"></i>Edit</button>`;
    new bootstrap.Modal(document.getElementById('visitDetailModal')).show();
  }
};

/* ═══ MEDICINES ═══ */
const Medicines={
  KEY:'mht-medicines', filterTab:'active',
  load(){return DB.get(this.KEY);},save_(d){DB.set(this.KEY,d);},
  getActive(){return this.load().filter(m=>m.status==='active');},
  setTab(tab){
    this.filterTab=tab==='stopped'?'stopped':'active';
    document.querySelectorAll('#medTabs .med-tab').forEach(t=>t.classList.toggle('active',t.dataset.filter===this.filterTab));
    this.render();
  },
  render(){
    const data=this.load(),filter=this.filterTab||'active',q=(document.getElementById('medSearch')?.value||'').toLowerCase();
    const activeCount=data.filter(m=>m.status==='active').length;
    const stoppedCount=data.filter(m=>m.status==='stopped').length;
    const ca=document.getElementById('medCountActive'),cs=document.getElementById('medCountStopped');
    if(ca)ca.textContent=activeCount;
    if(cs)cs.textContent=stoppedCount;
    document.querySelectorAll('#medTabs .med-tab').forEach(t=>t.classList.toggle('active',t.dataset.filter===filter));
    let list=data.filter(m=>m.status===filter);
    if(q)list=list.filter(m=>[m.name,m.purpose,m.prescribedBy,m.strength,m.type].some(f=>(f||'').toLowerCase().includes(q)));
    const el=document.getElementById('medList');
    if(!list.length){
      el.innerHTML=`<div class="empty-state"><i class="bi bi-capsule-pill"></i><p>${q?'No matches.':(filter==='stopped'?'No stopped medicines.':'No active medicines yet.')}</p></div>`;
      this.updateDatalist();return;
    }
    el.innerHTML=list.map(m=>this.cardHTML(m)).join('');this.updateDatalist();
  },
  cardHTML(m){
    const du=Utils.doseUnit(m.type);
    const doseStr=(val)=>val?(isNaN(val)?Utils.esc(val):Utils.esc(val)+' '+du.unit):'';
    const doses=[m.morning?`<span class="dose-chip morning"><i class="bi bi-sunrise"></i> Morning: ${doseStr(m.morning)}</span>`:'',m.afternoon?`<span class="dose-chip afternoon"><i class="bi bi-sun"></i> Afternoon: ${doseStr(m.afternoon)}</span>`:'',m.night?`<span class="dose-chip night"><i class="bi bi-moon-stars"></i> Night: ${doseStr(m.night)}</span>`:'',m.timing?`<span class="dose-chip timing"><i class="bi bi-clock"></i> ${Utils.esc(m.timing)}</span>`:'',m.frequency==='alternate'?`<span class="dose-chip alt"><i class="bi bi-arrow-repeat"></i> Alternate Days</span>`:m.frequency==='asneeded'?`<span class="dose-chip" style="background:var(--amber-light);color:var(--amber)"><i class="bi bi-question-circle"></i> As Needed</span>`:''].filter(Boolean).join('');
    return`<div class="med-card ${m.status}"><div class="med-card-body"><div class="med-type-icon"><i class="bi ${Utils.medTypeIcon(m.type)}"></i></div><div class="med-info"><div class="med-name">${Utils.esc(m.name)} <span class="text-muted fs-12">${Utils.esc(m.strength||'')}</span></div><div class="med-strength">${Utils.esc(m.type||'')}${m.purpose?' · '+Utils.esc(m.purpose):''}${m.prescribedBy?' · Dr. '+Utils.esc(m.prescribedBy):''}</div><div class="med-dose-chips mt-1">${doses||'<span class="text-muted fs-12">No dosage set</span>'}</div><div class="mt-1">${m.start?`<span class="fs-12 text-muted"><i class="bi bi-calendar2"></i> ${Utils.fmt(m.start)}${m.end?' → '+Utils.fmt(m.end):''}</span>`:''} ${m.remarks?`<span class="fs-12 text-muted ms-2"><i class="bi bi-chat-text"></i> ${Utils.esc(m.remarks)}</span>`:''}</div></div><div class="d-flex flex-column align-items-end gap-2"><span class="status-badge ${m.status}">${Utils.titleCase(m.status)}</span><div class="d-flex gap-1"><button class="btn-icon" onclick="Medicines.openForm('${m.id}')" title="Edit"><i class="bi bi-pencil"></i></button><button class="btn-icon success" onclick="Medicines.duplicate('${m.id}')" title="Duplicate"><i class="bi bi-copy"></i></button><button class="btn-icon danger" onclick="Medicines.delete('${m.id}')" title="Delete"><i class="bi bi-trash"></i></button></div></div></div></div>`;
  },
  search(){this.render();},
  openForm(id){
    const m=id?this.load().find(x=>x.id===id):null;
    document.getElementById('medModalTitle').textContent=m?'Edit Medicine':'Add Medicine';
    document.getElementById('medForm').classList.remove('was-validated');
    const f=(fid,val)=>{const el=document.getElementById(fid);if(el)el.value=val||'';};
    f('mId',m?.id);f('mName',m?.name);f('mStrength',m?.strength);f('mPurpose',m?.purpose);f('mPrescribedBy',m?.prescribedBy);f('mMorning',m?.morning);f('mAfternoon',m?.afternoon);f('mNight',m?.night);f('mStart',m?.start||Utils.today());f('mEnd',m?.end);f('mRemarks',m?.remarks);
    const chosenType=m?.type||'Tablet';document.getElementById('mType').value=chosenType;document.getElementById('mTiming').value=m?.timing||'After Food';document.getElementById('mStatus').value=m?.status||'active';document.getElementById('mFrequency').value=m?.frequency||'daily';updateDoseUI(chosenType);
    /* If as-needed, dosage slots are not required — clear them */
    const freqEl=document.getElementById('mFrequency');
    freqEl.onchange=function(){
      const isAsNeeded=this.value==='asneeded';
      ['mMorning','mAfternoon','mNight'].forEach(id=>{const el=document.getElementById(id);if(el){el.disabled=isAsNeeded;if(isAsNeeded)el.value='';}});
    };
    freqEl.onchange.call(freqEl);
    new bootstrap.Modal(document.getElementById('medModal')).show();
  },
  save(){
    const form=document.getElementById('medForm');form.classList.add('was-validated');
    if(!form.checkValidity()){showToast('Please fill required fields.','warning');return;}
    const meds=this.load(),id=document.getElementById('mId').value||DB.genId(),g=fid=>document.getElementById(fid)?.value||'';
    const entry={id,name:g('mName'),strength:g('mStrength'),type:g('mType'),purpose:g('mPurpose'),morning:g('mMorning'),afternoon:g('mAfternoon'),night:g('mNight'),timing:g('mTiming'),frequency:g('mFrequency'),start:g('mStart'),end:g('mEnd'),prescribedBy:g('mPrescribedBy'),remarks:g('mRemarks'),status:g('mStatus'),updatedAt:new Date().toISOString()};
    const idx=meds.findIndex(x=>x.id===id);if(idx>=0)meds[idx]=entry;else meds.push(entry);
    this.save_(meds);bootstrap.Modal.getInstance(document.getElementById('medModal'))?.hide();
    showToast(idx>=0?'Medicine updated!':'Medicine added!');this.render();Dashboard.render();Alerts.updateBadge();
  },
  delete(id){confirmDelete('Delete this medicine?',()=>{this.save_(this.load().filter(m=>m.id!==id));showToast('Deleted.','warning');this.render();Dashboard.render();});},
  duplicate(id){const meds=this.load(),orig=meds.find(m=>m.id===id);if(!orig)return;meds.push({...orig,id:DB.genId(),name:orig.name+' (Copy)',updatedAt:new Date().toISOString()});this.save_(meds);showToast('Duplicated!','info');this.render();},
  updateDatalist(){const dl=document.getElementById('medNameList');if(!dl)return;dl.innerHTML=this.load().map(m=>`<option value="${Utils.esc(m.name)}">`).join('');}
};

/* ═══ SCHEDULE ═══ */
const Schedule={
  KEY:'mht-schedule',date:null,slotTab:'morning',
  init(){if(!this.date)this.date=Utils.today();const lbl=document.getElementById('scheduleDate');if(lbl)lbl.textContent=Utils.fmtLong(this.date);this.render();},
  prevDay(){this.date=Utils.addDays(this.date,-1);this.init();},
  nextDay(){this.date=Utils.addDays(this.date,+1);this.init();},
  goToday(){
    this.date=Utils.today();
    const h=new Date().getHours();
    this.slotTab=h<12?'morning':h<17?'afternoon':'night';
    this.init();
  },
  setSlot(slot){
    this.slotTab=['morning','afternoon','night','occasional'].includes(slot)?slot:'morning';
    document.querySelectorAll('#schedTabs .sched-tab').forEach(t=>t.classList.toggle('active',t.dataset.slot===this.slotTab));
    this.render();
  },
  loadDone(){return DB.get(this.KEY);},
  saveDone(d){DB.set(this.KEY,d);},
  isDone(medId,slot,date){const d=date||this.date;return this.loadDone().some(r=>r.date===d&&r.medId===medId&&r.slot===slot);},
  async toggle(medId,slot){
    if(!healthLoaded){showToast('Health data did not load. Saving is turned off.','error');return;}
    try{
      const doc=await healthRequest('/api/mothers-health/schedule/toggle',{method:'POST',body:JSON.stringify({date:this.date,medId,slot})});
      STORE.keys=(doc&&doc.keys)||STORE.keys;
      snapshotSaved();
      this.render();Dashboard.render();Alerts.updateBadge();
    }catch(err){showToast(err.message||'Could not save','error');}
  },
  /* Check (or uncheck, if all already done) every medicine in a slot for the selected date */
  async checkAll(slot){
    if(!healthLoaded){showToast('Health data did not load. Saving is turned off.','error');return;}
    const sm=Medicines.getActive().filter(m=>m.frequency!=='asneeded'&&Utils.isDueOnDate(m,this.date)&&m[slot]);
    if(!sm.length)return;
    const allDone=sm.every(m=>this.isDone(m.id,slot));
    try{
      for(const m of sm){
        const done=this.isDone(m.id,slot);
        if(allDone&&done) await healthRequest('/api/mothers-health/schedule/toggle',{method:'POST',body:JSON.stringify({date:this.date,medId:m.id,slot})});
        else if(!allDone&&!done) await healthRequest('/api/mothers-health/schedule/toggle',{method:'POST',body:JSON.stringify({date:this.date,medId:m.id,slot})});
      }
      await reloadHealth();
      this.render();Dashboard.render();Alerts.updateBadge();
    }catch(err){showToast(err.message||'Could not save','error');}
  },
  /* One click: check (or uncheck, if everything is already done) all medicines
     for the whole selected day — morning, afternoon and night. No popups. */
  async checkAllDay(){
    if(!healthLoaded){showToast('Health data did not load. Saving is turned off.','error');return;}
    const meds=Medicines.getActive().filter(m=>m.frequency!=='asneeded'&&Utils.isDueOnDate(m,this.date));
    const items=[];
    ['morning','afternoon','night'].forEach(slot=>meds.filter(m=>m[slot]).forEach(m=>items.push({m,slot})));
    if(!items.length)return;
    const allDone=items.every(({m,slot})=>this.isDone(m.id,slot));
    try{
      for(const {m,slot} of items){
        const done=this.isDone(m.id,slot);
        if((allDone&&done)||(!allDone&&!done)){
          await healthRequest('/api/mothers-health/schedule/toggle',{method:'POST',body:JSON.stringify({date:this.date,medId:m.id,slot})});
          await reloadHealth();
        }
      }
      this.render();Dashboard.render();Alerts.updateBadge();
    }catch(err){showToast(err.message||'Could not save','error');}
  },
  render(){
    const meds=Medicines.getActive().filter(m=>m.frequency!=='asneeded'&&Utils.isDueOnDate(m,this.date));
    const asNeededMeds=Medicines.getActive().filter(m=>m.frequency==='asneeded'&&Utils.isDueOnDate(m,this.date));
    const slots=['morning','afternoon','night'];
    const slotCounts={morning:0,afternoon:0,night:0,occasional:asNeededMeds.length};
    let total=0,doneCount=0;
    slots.forEach(slot=>{
      const sm=meds.filter(m=>m[slot]);
      slotCounts[slot]=sm.length;
      sm.forEach(m=>{total++;if(this.isDone(m.id,slot))doneCount++;});
    });
    const setCnt=(id,n)=>{const el=document.getElementById(id);if(el)el.textContent=n;};
    setCnt('schedCountMorning',slotCounts.morning);
    setCnt('schedCountAfternoon',slotCounts.afternoon);
    setCnt('schedCountNight',slotCounts.night);
    setCnt('schedCountOccasional',slotCounts.occasional);
    document.querySelectorAll('#schedTabs .sched-tab').forEach(t=>t.classList.toggle('active',t.dataset.slot===this.slotTab));

    let html='';
    if(this.slotTab==='occasional'){
      if(!asNeededMeds.length){
        html=`<div class="empty-state"><i class="bi bi-question-circle"></i><p>No occasional medicines for this day.</p></div>`;
      }else{
        html+=`<div class="schedule-section"><div class="schedule-section-header" style="background:var(--amber-light);color:var(--amber)"><i class="bi bi-question-circle-fill"></i> Occasional / As Needed</div>`;
        asNeededMeds.forEach(m=>{
          const todayLogs=this.loadDone().filter(r=>r.date===this.date&&r.medId===m.id&&r.slot==='asneeded');
          const count=todayLogs.length;
          const useLabel=m.type==='Test Strip'?'Log Use':'Log Dose';
          const unitLabel=Utils.doseUnit(m.type).unit;
          html+=`<div class="schedule-med-row" style="background:var(--amber-light)10">
            <i class="bi ${Utils.medTypeIcon(m.type)}" style="color:var(--amber);font-size:18px;flex-shrink:0"></i>
            <span class="med-sched-name">${Utils.esc(m.name)}${m.strength?' <span class="text-muted fs-12">'+Utils.esc(m.strength)+'</span>':''}</span>
            <span class="med-sched-timing">${Utils.esc(m.timing||'')}${count>0?' &middot; <strong style=\'color:var(--amber)\'>Used '+count+'× today (−'+count+' '+unitLabel+')</strong>':''}</span>
            ${Inventory.stockBadge(m.name)}
            <button class="btn-primary-custom" style="background:var(--amber);padding:5px 12px;font-size:12px;margin-left:4px" onclick="Schedule.logAsNeeded('${m.id}','${Utils.esc(m.name)}')"><i class="bi bi-plus-lg"></i> ${useLabel}</button>
            ${count>0?`<button class="btn-icon danger" style="margin-left:4px" onclick="Schedule.undoAsNeeded('${m.id}','${Utils.esc(m.name)}')" title="Undo last use"><i class="bi bi-arrow-counterclockwise"></i></button>`:''}
          </div>`;
        });
        html+='</div>';
      }
    }else{
      const slot=this.slotTab;
      const labels={morning:'🌅 Morning',afternoon:'☀️ Afternoon',night:'🌙 Night'};
      const icons={morning:'bi-sunrise-fill',afternoon:'bi-sun-fill',night:'bi-moon-stars-fill'};
      const sm=meds.filter(m=>m[slot]);
      if(!sm.length){
        html=`<div class="empty-state"><i class="bi ${icons[slot]}"></i><p>No medicines scheduled for ${slot}.</p></div>`;
      }else{
        const allDone=sm.every(m=>this.isDone(m.id,slot));
        html+=`<div class="schedule-section"><div class="schedule-section-header"><i class="bi ${icons[slot]}"></i> ${labels[slot]}<button type="button" class="btn-primary-custom" style="margin-left:auto;padding:5px 12px;font-size:12px;${allDone?'background:var(--text-muted)':'background:var(--green)'}" onclick="Schedule.checkAll('${slot}')"><i class="bi ${allDone?'bi-x-square':'bi-check2-all'}"></i> ${allDone?'Uncheck All':'Check All'}</button></div>`;
        sm.forEach(m=>{
          const checked=this.isDone(m.id,slot);
          const alt=m.frequency==='alternate'?'<span style="font-size:10px;background:var(--purple-light);color:var(--purple);border-radius:12px;padding:1px 7px;margin-left:6px">Alt Day</span>':'';
          const du2=Utils.doseUnit(m.type);
          const slotDose=m[slot]?(isNaN(m[slot])?Utils.esc(m[slot]):Utils.esc(m[slot])+' '+du2.unit):'';
          html+=`<div class="schedule-med-row ${checked?'done':''}"><input type="checkbox" ${checked?'checked':''} onchange="Schedule.toggle('${m.id}','${slot}')"><span class="med-sched-name">${Utils.esc(m.name)}${m.strength?' <span class="text-muted fs-12">'+Utils.esc(m.strength)+'</span>':''}${alt}</span><span class="med-sched-timing">${Utils.esc(m.timing||'')} &middot; ${slotDose}</span>${Inventory.stockBadge(m.name)}</div>`;
        });
        html+='</div>';
      }
    }

    document.getElementById('scheduleContent').innerHTML=html;
    const pct=total>0?Math.round(doneCount/total*100):0;
    document.getElementById('completionBar').innerHTML=`<div class="pct-label">${pct}%</div><div class="bar-wrap"><div class="bar-fill" style="width:${pct}%"></div></div><div class="bar-text">${doneCount} of ${total} taken${this.date===Utils.today()?' today':' on this day'}</div>`;
  },
  async logAsNeeded(medId,medName){
    if(!healthLoaded){showToast('Health data did not load. Saving is turned off.','error');return;}
    try{
      const doc=await healthRequest('/api/mothers-health/schedule/as-needed',{method:'POST',body:JSON.stringify({date:this.date,medId,slot:'asneeded'})});
      STORE.keys=(doc&&doc.keys)||STORE.keys;
      snapshotSaved();
      const med=Medicines.load().find(m=>m.id===medId);
      const unit=Utils.doseUnit(med?.type).unit;
      showToast('Logged 1 '+unit+' for '+medName+'.');
      this.render();Dashboard.render();Alerts.updateBadge();
    }catch(err){showToast(err.message||'Could not save','error');}
  },
  async undoAsNeeded(medId,medName){
    if(!healthLoaded){showToast('Health data did not load. Saving is turned off.','error');return;}
    if(!this.isDone(medId,'asneeded')){showToast('Nothing to undo.','warning');return;}
    try{
      const doc=await healthRequest('/api/mothers-health/schedule/as-needed/undo',{method:'POST',body:JSON.stringify({date:this.date,medId,slot:'asneeded'})});
      STORE.keys=(doc&&doc.keys)||STORE.keys;
      snapshotSaved();
      showToast('Last use undone for '+medName+'.','warning');
      this.render();Dashboard.render();Alerts.updateBadge();
    }catch(err){showToast(err.message||'Could not save','error');}
  },
  getTodayCompletion(){
    const today=Utils.today(),meds=Medicines.getActive().filter(m=>m.frequency!=='asneeded'&&Utils.isDueOnDate(m,today));
    let total=0,done=0;
    ['morning','afternoon','night'].forEach(slot=>meds.filter(m=>m[slot]).forEach(m=>{total++;if(this.isDone(m.id,slot,today))done++;}));
    return total>0?{pct:Math.round(done/total*100),done,total}:{pct:0,done:0,total:0};
  }
};

/* ═══ INVENTORY ═══ */
const Inventory={
  KEY:'mht-inventory',searchQ:'',view:'stock',statusFilter:'all',
  /* A stock item is "active" if its matching medicine is Active; otherwise (stopped / no match) inactive */
  isActiveItem(i){
    const med=Medicines.load().find(m=>m.name.trim().toLowerCase()===(i.med||'').trim().toLowerCase());
    return !!med&&med.status==='active';
  },
  setFilter(v){this.statusFilter=v;this.renderStock();},
  load(){return DB.get(this.KEY);},save_(d){DB.set(this.KEY,d);},
  stockStatus(i){if(i.qty<=0)return'out';if(i.qty<=i.minQty)return'low';return'ok';},
  /* Projects the date current stock will hit zero, based on the matching medicine's
     scheduled daily dose (respects alternate-day frequency and end date).
     Returns a 'YYYY-MM-DD' string, 'out' if already at/below zero, or null if it
     can't be projected (no matching active medicine, as-needed item, or course
     ends before stock would run out). */
  runOutDate(i){
    const qty=Number(i.qty)||0;
    if(qty<=0)return'out';
    const med=Medicines.load().find(m=>m.name.trim().toLowerCase()===(i.med||'').trim().toLowerCase());
    if(!med||med.frequency==='asneeded')return null;
    const dailyDose=['morning','afternoon','night'].reduce((sum,slot)=>sum+(med[slot]?this.doseAmount(med[slot]):0),0);
    if(dailyDose<=0)return null;
    let remaining=qty,d=Utils.today();
    for(let count=0;count<3650;count++){
      if(med.end&&d>med.end)return null;
      if(Utils.isDueOnDate(med,d)){
        remaining=Math.round((remaining-dailyDose)*100)/100;
        if(remaining<=0)return d;
      }
      d=Utils.addDays(d,1);
    }
    return null;
  },
  setView(view){
    this.view=view==='planner'?'planner':'stock';
    document.querySelectorAll('#invTabs .inv-tab').forEach(t=>t.classList.toggle('active',t.dataset.view===this.view));
    const stock=document.getElementById('invStockView'),plan=document.getElementById('invPlannerView');
    if(stock)stock.style.display=this.view==='stock'?'':'none';
    if(plan)plan.style.display=this.view==='planner'?'':'none';
    if(this.view==='planner')this.renderPlanner();else this.renderStock();
  },
  render(){
    document.querySelectorAll('#invTabs .inv-tab').forEach(t=>t.classList.toggle('active',t.dataset.view===this.view));
    const stock=document.getElementById('invStockView'),plan=document.getElementById('invPlannerView');
    if(stock)stock.style.display=this.view==='stock'?'':'none';
    if(plan)plan.style.display=this.view==='planner'?'':'none';
    if(this.view==='planner')this.renderPlanner();else this.renderStock();
  },
  renderStock(){
    const inv=this.load(),q=this.searchQ.toLowerCase();
    let list=q?inv.filter(i=>i.med.toLowerCase().includes(q)):inv;
    if(this.statusFilter==='active')list=list.filter(i=>this.isActiveItem(i));
    else if(this.statusFilter==='inactive')list=list.filter(i=>!this.isActiveItem(i));
    const sel=document.getElementById('invStatusFilter');if(sel)sel.value=this.statusFilter;
    const el=document.getElementById('invTable');
    if(!el)return;
    if(!list.length){el.innerHTML=`<tr><td colspan="9"><div class="no-results">${q?'No matches.':'No inventory records yet.'}</div></td></tr>`;Alerts.updateBadge();return;}
    el.innerHTML=list.map(i=>{const st=this.stockStatus(i);const ro=this.runOutDate(i);const roTxt=ro==='out'?'Out of stock':ro?Utils.fmt(ro):'—';return`<tr><td><strong>${Utils.esc(i.med)}</strong></td><td class="${{ok:'stock-ok',low:'stock-low',out:'stock-out'}[st]}">${i.qty}</td><td>${i.minQty}</td><td>${Utils.fmt(i.expiry)}</td><td>${Utils.fmt(i.purchase)}</td><td>${i.lastUpdated?new Date(i.lastUpdated).toLocaleDateString('en-IN'):'—'}</td><td>${roTxt}</td><td><span class="stock-chip ${st}">${st==='ok'?'Sufficient':st==='low'?'Low Stock':'Out of Stock'}</span></td><td><div class="d-flex gap-1"><button class="btn-icon success" onclick="Inventory.addQty('${i.id}')" title="Add"><i class="bi bi-plus-lg"></i></button><button class="btn-icon" onclick="Inventory.reduceQty('${i.id}')" title="Reduce"><i class="bi bi-dash"></i></button><button class="btn-icon" onclick="Inventory.openForm('${i.id}')" title="Edit"><i class="bi bi-pencil"></i></button><button class="btn-icon danger" onclick="Inventory.delete('${i.id}')" title="Delete"><i class="bi bi-trash"></i></button></div></td></tr>`;}).join('');
    Alerts.updateBadge();
  },
  /* Doses still to be taken from today up to (but not including) plan start.
     Already-checked doses today are skipped (inventory already deducted). */
  dosesBeforeStart(med,start){
    const today=Utils.today();
    if(!start||start<=today)return 0;
    let used=0;
    let d=today;
    while(d<start){
      if(Utils.isDueOnDate(med,d)){
        ['morning','afternoon','night'].forEach(slot=>{
          if(!med[slot])return;
          if(d===today&&Schedule.isDone(med.id,slot,today))return;
          used+=this.doseAmount(med[slot]);
        });
      }
      d=Utils.addDays(d,1);
    }
    return Math.round(used*100)/100;
  },
  renderPlanner(){
    const startEl=document.getElementById('planStart');
    const daysEl=document.getElementById('planDays');
    if(startEl&&!startEl.value)startEl.value=Utils.addDays(Utils.today(),1);
    const start=startEl?.value||Utils.addDays(Utils.today(),1);
    const days=Math.max(1,parseInt(daysEl?.value||'30',10));
    const end=Utils.addDays(start,days-1);
    const hint=document.getElementById('planRangeHint');
    if(hint){
      const base=`From ${Utils.fmt(start)} to ${Utils.fmt(end)} · ${days} days`;
      hint.textContent=start>Utils.today()
        ? base+' · To buy uses stock left after remaining doses before start'
        : base;
    }

    const meds=Medicines.getActive();
    const scheduled=meds.filter(m=>m.frequency!=='asneeded'&&(m.morning||m.afternoon||m.night));
    const occasional=meds.filter(m=>m.frequency==='asneeded');
    const rows=[];

    scheduled.forEach(m=>{
      const dailyDose=['morning','afternoon','night'].reduce((sum,slot)=>sum+(m[slot]?this.doseAmount(m[slot]):0),0);
      let daysDue=0,needed=0;
      for(let i=0;i<days;i++){
        const d=Utils.addDays(start,i);
        if(!Utils.isDueOnDate(m,d))continue;
        daysDue++;
        ['morning','afternoon','night'].forEach(slot=>{
          if(m[slot])needed+=this.doseAmount(m[slot]);
        });
      }
      needed=Math.round(needed*100)/100;
      const stockItem=this.qtyFor(m.name);
      const inStockNow=stockItem?Number(stockItem.qty)||0:0;
      const before=this.dosesBeforeStart(m,start);
      const atStart=Math.max(0,Math.round((inStockNow-before)*100)/100);
      const toBuy=Math.max(0,Math.round((needed-atStart)*100)/100);
      const unit=Utils.doseUnit(m.type).unit;
      rows.push({
        name:m.name,strength:m.strength||'',unit,dailyDose:Math.round(dailyDose*100)/100,
        daysDue,needed,inStockNow,atStart,before,toBuy,freq:m.frequency||'daily',occasional:false
      });
    });

    occasional.forEach(m=>{
      const stockItem=this.qtyFor(m.name);
      const inStock=stockItem?Number(stockItem.qty)||0:0;
      rows.push({
        name:m.name,strength:m.strength||'',unit:Utils.doseUnit(m.type).unit,
        dailyDose:null,daysDue:null,needed:null,inStockNow:inStock,atStart:inStock,before:0,toBuy:null,freq:'asneeded',occasional:true
      });
    });

    rows.sort((a,b)=>{
      if(a.occasional!==b.occasional)return a.occasional?1:-1;
      return (b.toBuy||0)-(a.toBuy||0)||a.name.localeCompare(b.name);
    });

    const el=document.getElementById('planTable');
    if(!el)return;
    if(!rows.length){
      el.innerHTML=`<tr><td colspan="7"><div class="no-results">No active medicines with doses set.</div></td></tr>`;
      return;
    }
    el.innerHTML=rows.map(r=>{
      if(r.occasional){
        return`<tr>
          <td><strong>${Utils.esc(r.name)}</strong>${r.strength?' <span class="text-muted fs-12">'+Utils.esc(r.strength)+'</span>':''}<div class="fs-12 text-muted">As needed</div></td>
          <td>${Utils.esc(r.unit)}</td>
          <td colspan="3" class="text-muted">Varies — stock as you prefer</td>
          <td>${r.inStockNow}</td>
          <td class="text-muted">—</td>
        </tr>`;
      }
      const buyCls=r.toBuy>0?'buy-need':'buy-ok';
      const buyTxt=r.toBuy>0?r.toBuy:'✓ Enough';
      return`<tr>
        <td><strong>${Utils.esc(r.name)}</strong>${r.strength?' <span class="text-muted fs-12">'+Utils.esc(r.strength)+'</span>':''}${r.freq==='alternate'?' <span class="fs-12 text-muted">(alt days)</span>':''}</td>
        <td>${Utils.esc(r.unit)}</td>
        <td>${r.dailyDose}</td>
        <td>${r.daysDue}</td>
        <td><strong>${r.needed}</strong></td>
        <td>${r.atStart}</td>
        <td class="${buyCls}">${buyTxt}</td>
      </tr>`;
    }).join('');
  },
  search(q){this.searchQ=q;this.renderStock();},
  addQty(id){const n=prompt('Units to add?');if(!n||isNaN(n)||Number(n)<=0)return;const inv=this.load(),item=inv.find(i=>i.id===id);if(!item)return;item.qty=Math.round(((item.qty||0)+parseFloat(n))*100)/100;item.lastUpdated=new Date().toISOString();this.save_(inv);showToast(`Added ${n} units.`);this.render();Alerts.render();Dashboard.render();},
  reduceQty(id){const n=prompt('Units to reduce?');if(!n||isNaN(n)||Number(n)<=0)return;const inv=this.load(),item=inv.find(i=>i.id===id);if(!item)return;item.qty=Math.max(0,Math.round(((item.qty||0)-parseFloat(n))*100)/100);item.lastUpdated=new Date().toISOString();this.save_(inv);showToast(`Reduced ${n} units.`,'warning');this.render();Alerts.render();Dashboard.render();},
  openForm(id){
    const i=id?this.load().find(x=>x.id===id):null;
    document.getElementById('invModalTitle').textContent=i?'Edit Stock':'Add Stock';
    document.getElementById('invForm').classList.remove('was-validated');
    const f=(fid,val)=>{const el=document.getElementById(fid);if(el)el.value=val||'';};
    f('iId',i?.id);f('iMed',i?.med);f('iQty',i?.qty??'');f('iMinQty',i?.minQty??'5');f('iPurchase',i?.purchase);f('iExpiry',i?.expiry);
    Medicines.updateDatalist();new bootstrap.Modal(document.getElementById('invModal')).show();
  },
  save(){
    const form=document.getElementById('invForm');form.classList.add('was-validated');
    if(!form.checkValidity()){showToast('Please fill required fields.','warning');return;}
    const inv=this.load(),id=document.getElementById('iId').value||DB.genId(),g=fid=>document.getElementById(fid)?.value||'';
    const entry={id,med:g('iMed'),qty:parseFloat(g('iQty'))||0,minQty:parseFloat(g('iMinQty'))||5,purchase:g('iPurchase'),expiry:g('iExpiry'),lastUpdated:new Date().toISOString()};
    const idx=inv.findIndex(x=>x.id===id);if(idx>=0)inv[idx]=entry;else inv.push(entry);
    this.save_(inv);bootstrap.Modal.getInstance(document.getElementById('invModal'))?.hide();
    showToast(idx>=0?'Stock updated!':'Stock added!');this.render();Alerts.render();Alerts.updateBadge();Dashboard.render();
  },
  delete(id){confirmDelete('Delete stock record?',()=>{this.save_(this.load().filter(i=>i.id!==id));showToast('Deleted.','warning');this.render();Alerts.updateBadge();Dashboard.render();});},
  getLowItems(){
    const activeNames=new Set(Medicines.getActive().map(m=>m.name.trim().toLowerCase()));
    return this.load().filter(i=>this.stockStatus(i)!=='ok'&&activeNames.has((i.med||'').trim().toLowerCase()));
  },
  qtyFor(medName){
    if(!medName)return null;
    const item=this.load().find(i=>i.med.trim().toLowerCase()===medName.trim().toLowerCase());
    return item?item:null;
  },
  stockBadge(medName){
    const item=this.qtyFor(medName);
    if(!item)return`<span class="med-sched-stock na" title="No inventory record">Stock: —</span>`;
    const st=this.stockStatus(item);
    const label=st==='out'?'Out':st==='low'?'Low':'Left';
    return`<span class="med-sched-stock ${st}" title="Available stock">${label}: ${item.qty}</span>`;
  },
  /* Parse dose like "0.5", "1", "1/2" → number (default 1) */
  doseAmount(val){
    if(val==null||val==='')return 1;
    const s=String(val).trim();
    const n=parseFloat(s);
    if(!isNaN(n)&&n>0)return n;
    if(s.includes('/')){
      const [a,b]=s.split('/').map(Number);
      if(!isNaN(a)&&!isNaN(b)&&b!==0)return a/b;
    }
    return 1;
  },
  adjustByName(medName,delta,silent){
    if(!medName||!delta)return;
    const inv=this.load();
    const item=inv.find(i=>i.med.trim().toLowerCase()===medName.trim().toLowerCase());
    if(!item){return;}
    const before=item.qty;
    item.qty=Math.max(0,Math.round(((item.qty||0)+delta)*100)/100);
    item.lastUpdated=new Date().toISOString();
    this.save_(inv);
    if(!silent&&delta<0&&item.qty<before){
      showToast(Utils.esc(medName)+' stock updated: '+item.qty+' left.',(item.qty<=item.minQty?'warning':'info'));
    }
    Alerts.updateBadge();
  }
};

/* ═══ ALERTS ═══ */
const Alerts={
  render(){
    const low=Inventory.getLowItems(),el=document.getElementById('alertContent');
    if(!low.length){el.innerHTML=`<div class="empty-state"><i class="bi bi-check-circle-fill" style="font-size:48px;color:var(--green)"></i><p>All stocks are sufficient!</p></div>`;return;}
    el.innerHTML=low.map(i=>{const st=Inventory.stockStatus(i);return`<div class="alert-card ${st}"><div class="alert-card-body"><div class="alert-icon ${st}"><i class="bi ${st==='out'?'bi-x-octagon-fill':'bi-exclamation-triangle-fill'}"></i></div><div class="alert-info"><div class="alert-med-name">${Utils.esc(i.med)}</div><div class="alert-stats"><span class="alert-stat">Current: <strong>${i.qty}</strong></span><span class="alert-stat">Minimum: <strong>${i.minQty}</strong></span>${i.expiry?`<span class="alert-stat">Expiry: <strong>${Utils.fmt(i.expiry)}</strong></span>`:''}</div></div><span class="stock-chip ${st}">${st==='out'?'Out of Stock':'Low Stock'}</span><button class="btn-primary-custom" onclick="Inventory.addQty('${i.id}')"><i class="bi bi-plus-lg"></i> Restock</button></div></div>`;}).join('');
  },
  updateBadge(){const c=Inventory.getLowItems().length;document.getElementById('alertBadge').style.display=c>0?'':'none';document.getElementById('mobileAlertBadge').style.display=c>0?'':'none';}
};

/* ═══ DASHBOARD ═══ */
const Dashboard={
  render(){
    const visits=Visits.load(),meds=Medicines.load(),comp=Schedule.getTodayCompletion();
    const low=Inventory.getLowItems(),active=meds.filter(m=>m.status==='active'),today=Utils.today();
    const outOfSt=low.filter(i=>Inventory.stockStatus(i)==='out').length;
    const upcoming=visits.filter(v=>v.nextReview&&v.nextReview>=today).sort((a,b)=>a.nextReview.localeCompare(b.nextReview))[0];
    const cards=[
      {icon:'bi-clipboard2-pulse-fill',color:'#1a6fc4',bg:'#e8f1fb',val:visits.length,lbl:'Total Visits'},
      {icon:'bi-capsule-pill',color:'#1a9e5c',bg:'#e6f7ef',val:active.length,lbl:'Active Medicines'},
      {icon:'bi-calendar2-check-fill',color:'#6c4bb4',bg:'#f0ebfb',val:comp.total,lbl:"Today's Medicines"},
      {icon:'bi-exclamation-triangle',color:'#e07b10',bg:'#fff3e0',val:low.filter(i=>Inventory.stockStatus(i)==='low').length,lbl:'Running Low'},
      {icon:'bi-x-octagon-fill',color:'#d63a3a',bg:'#fdeaea',val:outOfSt,lbl:'Out of Stock'},
      {icon:'bi-patch-check-fill',color:'#1a9e5c',bg:'#e6f7ef',val:comp.pct+'%',lbl:"Today's Completion"}
    ];
    document.getElementById('dashCards').innerHTML=cards.map(c=>`<div class="col-xl-2 col-lg-4 col-sm-6"><div class="dash-card"><div class="dash-card-icon" style="background:${c.bg};color:${c.color}"><i class="bi ${c.icon}"></i></div><div class="dash-card-body"><div class="dash-card-val">${c.val}</div><div class="dash-card-lbl">${c.lbl}</div></div></div></div>`).join('');
    const recent=[...visits].sort((a,b)=>new Date(b.date)-new Date(a.date))[0];
    const rvEl=document.getElementById('dashRecentVisit');
    const row=(l,v)=>v?`<div class="detail-item"><div class="detail-label">${l}</div><div class="detail-value">${Utils.esc(v)}</div></div>`:'';
    rvEl.innerHTML=recent?`<div class="panel-body"><div class="detail-grid">${row('Date',Utils.fmt(recent.date))}${row('Doctor',recent.doctor)}${row('Hospital',recent.hospital)}${row('Reason',recent.reason)}${recent.diagnosis?`<div class="detail-item" style="grid-column:1/-1"><div class="detail-label">Diagnosis</div><div class="detail-value">${Utils.esc(recent.diagnosis)}</div></div>`:''}${upcoming?`<div class="detail-item" style="grid-column:1/-1"><div class="detail-label">Next Review</div><div class="detail-value"><span class="review-badge ${Utils.daysUntil(upcoming.nextReview)<=3?'soon':''}">${Utils.fmt(upcoming.nextReview)} (${Utils.daysUntil(upcoming.nextReview)} days)</span></div></div>`:''}</div></div>`:`<div class="empty-state"><i class="bi bi-clipboard2-x"></i><p>No visits recorded yet</p></div>`;
    const lsEl=document.getElementById('dashLowStock');
    lsEl.innerHTML=low.length?`<div class="panel-body">${low.slice(0,5).map(i=>{const st=Inventory.stockStatus(i);return`<div class="upcoming-review-item"><span class="stock-chip ${st}">${st==='out'?'Out':'Low'}</span><span class="fw-600">${Utils.esc(i.med)}</span><span class="text-muted fs-12 ms-auto">Qty: ${i.qty} / Min: ${i.minQty}</span></div>`;}).join('')}</div>`:`<div class="empty-state"><i class="bi bi-check-circle"></i><p>All stocks sufficient!</p></div>`;
    Alerts.updateBadge();
  }
};

/* ═══ REPORTS ═══ */
const Reports={
  render(){
    const items=[{icon:'📋',title:'Medicine History',desc:'All medicines with dosage details',action:'Reports.showMedHistory()'},{icon:'🏥',title:'Visit History',desc:'All doctor visits with vitals',action:'Reports.showVisitHistory()'},{icon:'📦',title:'Inventory Report',desc:'Stock levels and expiry dates',action:'Reports.showInventory()'},{icon:'⚠️',title:'Low Stock Report',desc:'Medicines needing restock',action:'Reports.showLowStock()'},{icon:'🖨️',title:'Print Full Summary',desc:'Complete health summary',action:'Reports.printAll()'},{icon:'❤️‍🩹',title:'Vitals Report',desc:'BP · Sugar · SpO2 · Temp · Pulse history with stats',action:'Reports.showVitals()'}];
    document.getElementById('reportsContent').innerHTML=items.map(r=>`<div class="col-md-4 col-sm-6"><div class="report-card" onclick="${r.action}"><div class="report-card-icon">${r.icon}</div><div class="report-card-title">${r.title}</div><div class="report-card-desc">${r.desc}</div></div></div>`).join('');
  },
  _open(title,html){
    const w=window.open('','_blank');
    w.document.write(`<!DOCTYPE html><html><head><title>${title}</title><link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet"><style>body{padding:24px;font-size:13px}table{width:100%;border-collapse:collapse}th,td{padding:8px 12px;border:1px solid #ddd;text-align:left}th{background:#e8f1fb;font-weight:600}h2{color:#0f4f93}@media print{button{display:none}}</style></head><body><h2>${title}</h2><p style="color:#666;font-size:12px">Generated: ${new Date().toLocaleString('en-IN')}</p><hr>${html}<br><button onclick="window.print()" class="btn btn-primary btn-sm mt-2">🖨️ Print</button></body></html>`);
    w.document.close();
  },
  showMedHistory(){const m=Medicines.load();if(!m.length){showToast('No medicines.','warning');return;}this._open('Medicine History',`<table><thead><tr><th>Medicine</th><th>Strength</th><th>Type</th><th>Frequency</th><th>Morning</th><th>Afternoon</th><th>Night</th><th>Timing</th><th>Start</th><th>End</th><th>Status</th><th>By</th></tr></thead><tbody>${m.map(x=>`<tr><td>${Utils.esc(x.name)}</td><td>${Utils.esc(x.strength||'')}</td><td>${Utils.esc(x.type||'')}</td><td>${Utils.esc(x.frequency||'daily')}</td><td>${Utils.esc(x.morning||'')}</td><td>${Utils.esc(x.afternoon||'')}</td><td>${Utils.esc(x.night||'')}</td><td>${Utils.esc(x.timing||'')}</td><td>${Utils.fmt(x.start)}</td><td>${Utils.fmt(x.end)}</td><td>${Utils.esc(x.status||'')}</td><td>${Utils.esc(x.prescribedBy||'')}</td></tr>`).join('')}</tbody></table>`);},
  showVisitHistory(){const v=[...Visits.load()].sort((a,b)=>new Date(b.date)-new Date(a.date));if(!v.length){showToast('No visits.','warning');return;}this._open('Visit History',`<table><thead><tr><th>Date</th><th>Doctor</th><th>Hospital</th><th>Reason</th><th>BP</th><th>Sugar</th><th>Weight</th><th>SpO2</th><th>Diagnosis</th><th>Next Review</th></tr></thead><tbody>${v.map(x=>`<tr><td>${Utils.fmt(x.date)}</td><td>${Utils.esc(x.doctor)}</td><td>${Utils.esc(x.hospital)}</td><td>${Utils.esc(x.reason)}</td><td>${Utils.esc(x.bp||'')}</td><td>${Utils.esc(x.sugar||'')}</td><td>${Utils.esc(x.weight||'')}</td><td>${Utils.esc(x.o2||'')}</td><td>${Utils.esc(x.diagnosis||'')}</td><td>${Utils.fmt(x.nextReview)}</td></tr>`).join('')}</tbody></table>`);},
  showInventory(){const i=Inventory.load();if(!i.length){showToast('No inventory.','warning');return;}this._open('Inventory Report',`<table><thead><tr><th>Medicine</th><th>Qty</th><th>Min Qty</th><th>Expiry</th><th>Purchase</th><th>Runs Out On</th><th>Status</th></tr></thead><tbody>${i.map(x=>{const st=Inventory.stockStatus(x);const ro=Inventory.runOutDate(x);const roTxt=ro==='out'?'Out of stock':ro?Utils.fmt(ro):'—';return`<tr><td>${Utils.esc(x.med)}</td><td>${x.qty}</td><td>${x.minQty}</td><td>${Utils.fmt(x.expiry)}</td><td>${Utils.fmt(x.purchase)}</td><td>${roTxt}</td><td>${st==='ok'?'Sufficient':st==='low'?'Low Stock':'Out of Stock'}</td></tr>`;}).join('')}</tbody></table>`);},
  showLowStock(){const l=Inventory.getLowItems();if(!l.length){showToast('All stocks fine!','info');return;}this._open('Low Stock Report',`<table><thead><tr><th>Medicine</th><th>Qty</th><th>Min Qty</th><th>Status</th><th>Expiry</th></tr></thead><tbody>${l.map(x=>{const st=Inventory.stockStatus(x);return`<tr><td>${Utils.esc(x.med)}</td><td>${x.qty}</td><td>${x.minQty}</td><td>${st==='out'?'OUT OF STOCK':'LOW STOCK'}</td><td>${Utils.fmt(x.expiry)}</td></tr>`;}).join('')}</tbody></table>`);},
  showVitals(){
    const recs=[...Vitals.load()].sort((a,b)=>(b.date+b.time).localeCompare(a.date+a.time));
    if(!recs.length){showToast('No vitals recorded yet.','warning');return;}
    const sc=(s)=>s==='ok'?'color:#1a9e5c':s==='warn'?'color:#e07b10':s==='high'?'color:#d63a3a':'color:#888';
    const sl=(s)=>s==='ok'?' ✓':s==='warn'?' ⚠':s==='high'?' ✗':'';
    const cell=(v,s)=>v?('<td style="'+sc(s)+';font-weight:600">'+Utils.esc(v)+sl(s)+'</td>'):'<td style="color:#bbb">—</td>';
    const rows=recs.map(r=>{
      const bpS=Vitals.bpStatus(r.bp),suS=Vitals.sugarStatus(r.sugar),spS=Vitals.spo2Status(r.spo2),teS=Vitals.tempStatus(r.temp),puS=Vitals.pulseStatus(r.pulse);
      return '<tr><td>'+Utils.fmt(r.date)+'</td><td>'+(r.time||'—')+'</td>'+cell(r.bp,bpS)+cell(r.sugar,suS)+cell(r.spo2,spS)+cell(r.temp,teS)+cell(r.pulse,puS)+'<td style="color:#555;font-style:italic">'+Utils.esc(r.comment||'')+'</td></tr>';
    }).join('');
    const statRow=(label,vals,unit)=>{
      if(!vals.length)return '';
      const avg=(vals.reduce((a,b)=>a+b,0)/vals.length).toFixed(1);
      return '<tr><td><b>'+label+'</b></td><td>'+vals.length+'</td><td>'+vals[0]+' '+unit+'</td><td>'+Math.min(...vals)+' '+unit+'</td><td>'+Math.max(...vals)+' '+unit+'</td><td>'+avg+' '+unit+'</td></tr>';
    };
    const nums=(field)=>recs.filter(r=>r[field]&&!isNaN(r[field])).map(r=>Number(r[field]));
    const bpSys=recs.filter(r=>r.bp).map(r=>{const p=r.bp.split('/');return isNaN(p[0])?null:Number(p[0]);}).filter(v=>v!==null);
    const statsTable='<table style="width:auto"><thead><tr><th>Vital</th><th>Count</th><th>Latest</th><th>Min</th><th>Max</th><th>Avg</th></tr></thead><tbody>'
      +statRow('BP (Systolic)',bpSys,'mmHg')
      +statRow('Blood Sugar',nums('sugar'),'mg/dL')
      +statRow('SpO2',nums('spo2'),'%')
      +statRow('Temperature',nums('temp'),'°F')
      +statRow('Pulse Rate',nums('pulse'),'bpm')
      +'</tbody></table>';
    const html='<table><thead><tr><th>Date</th><th>Time</th><th>BP (mmHg)</th><th>Sugar (mg/dL)</th><th>SpO2 (%)</th><th>Temp (°F)</th><th>Pulse (bpm)</th><th>Comments</th></tr></thead><tbody>'+rows+'</tbody></table>'
      +'<br><h3>Summary Statistics</h3>'+statsTable;
    this._open('Vitals History Report',html);
  },
  printAll(){
    const v=[...Visits.load()].sort((a,b)=>new Date(b.date)-new Date(a.date)),m=Medicines.load(),i=Inventory.load(),c=Schedule.getTodayCompletion();
    const vr=[...Vitals.load()].sort((a,b)=>(b.date+b.time).localeCompare(a.date+a.time));
    const vitRows=vr.slice(0,20).map(r=>'<tr><td>'+Utils.fmt(r.date)+'</td><td>'+(r.time||'')+'</td><td>'+(r.bp||'\u2014')+'</td><td>'+(r.sugar||'\u2014')+'</td><td>'+(r.spo2||'\u2014')+'</td><td>'+(r.temp||'\u2014')+'</td><td>'+(r.pulse||'\u2014')+'</td><td>'+Utils.esc(r.comment||'')+'</td></tr>').join('');
    const html=('<p>Visits: <b>'+v.length+'</b> | Active Medicines: <b>'+m.filter(x=>x.status==='active').length+'</b> | Today: <b>'+c.pct+'%</b></p>'
      +'<hr><h3>Recent Visits</h3><table><thead><tr><th>Date</th><th>Doctor</th><th>Hospital</th><th>Reason</th><th>Diagnosis</th></tr></thead><tbody>'
      +v.slice(0,10).map(x=>'<tr><td>'+Utils.fmt(x.date)+'</td><td>'+Utils.esc(x.doctor)+'</td><td>'+Utils.esc(x.hospital)+'</td><td>'+Utils.esc(x.reason)+'</td><td>'+Utils.esc(x.diagnosis||'')+'</td></tr>').join('')
      +'</tbody></table><hr><h3>Active Medicines</h3><table><thead><tr><th>Medicine</th><th>Strength</th><th>Frequency</th><th>Morning</th><th>Afternoon</th><th>Night</th><th>Timing</th></tr></thead><tbody>'
      +m.filter(x=>x.status==='active').map(x=>'<tr><td>'+Utils.esc(x.name)+'</td><td>'+Utils.esc(x.strength||'')+'</td><td>'+Utils.esc(x.frequency||'daily')+'</td><td>'+Utils.esc(x.morning||'')+'</td><td>'+Utils.esc(x.afternoon||'')+'</td><td>'+Utils.esc(x.night||'')+'</td><td>'+Utils.esc(x.timing||'')+'</td></tr>').join('')
      +'</tbody></table><hr><h3>Inventory</h3><table><thead><tr><th>Medicine</th><th>Qty</th><th>Min</th><th>Status</th></tr></thead><tbody>'
      +i.map(x=>{const st=Inventory.stockStatus(x);return'<tr><td>'+Utils.esc(x.med)+'</td><td>'+x.qty+'</td><td>'+x.minQty+'</td><td>'+(st==='ok'?'OK':st==='low'?'LOW':'OUT')+'</td></tr>';}).join('')
      +'</tbody></table><hr><h3>Recent Vitals (Last 20)</h3><table><thead><tr><th>Date</th><th>Time</th><th>BP</th><th>Sugar</th><th>SpO2</th><th>Temp</th><th>Pulse</th><th>Comments</th></tr></thead><tbody>'
      +vitRows+'</tbody></table>');
    this._open("Mother's Health Summary",html);
  }
};

/* ═══ VITALS TRACKER ═══ */
const Vitals={
  KEY:'mht-vitals', PER_PAGE:15, currentPage:1, searchQ:'', filterQ:'all', chartTab:'bp',

  load(){return DB.get(this.KEY);},
  save_(d){DB.set(this.KEY,d);},

  /* Classify a reading: ok / warn / high */
  bpStatus(str){
    if(!str)return'';
    const parts=str.split('/').map(Number);
    if(parts.length<2||isNaN(parts[0])||isNaN(parts[1]))return'';
    const [s,d]=parts;
    if(s>=140||d>=90)return'high';
    if(s>=130||d>=80)return'warn';
    return'ok';
  },
  sugarStatus(v){if(!v)return'';const n=Number(v);if(n>=200)return'high';if(n>=140)return'warn';return'ok';},
  spo2Status(v){if(!v)return'';const n=Number(v);if(n<90)return'high';if(n<95)return'warn';return'ok';},
  tempStatus(v){if(!v)return'';const n=Number(v);if(n>=100.4)return'high';if(n>=99)return'warn';return'ok';},
  pulseStatus(v){if(!v)return'';const n=Number(v);if(n>100||n<60)return'high';if(n>90||n<65)return'warn';return'ok';},

  statusColor(s){return{ok:'var(--green)',warn:'var(--amber)',high:'var(--red)','':'var(--text-muted)'}[s]||'var(--text-muted)';},
  statusIcon(s){return{ok:'bi-check-circle-fill',warn:'bi-exclamation-triangle-fill',high:'bi-x-octagon-fill','':''}[s]||'';},

  openForm(id){
    const rec=id?this.load().find(x=>x.id===id):null;
    document.getElementById('vitalsModalTitle').textContent=rec?'Edit Reading':'Add Vital Reading';
    document.getElementById('vitalsForm').classList.remove('was-validated');
    const f=(fid,val)=>{const el=document.getElementById(fid);if(el)el.value=val||'';};
    const now=new Date();
    f('vtId',rec?.id);
    f('vtDate',rec?.date||Utils.today());
    f('vtTime',rec?.time||(String(now.getHours()).padStart(2,'0')+':'+String(now.getMinutes()).padStart(2,'0')));
    f('vtBP',rec?.bp); f('vtSugar',rec?.sugar); f('vtSpo2',rec?.spo2); f('vtTemp',rec?.temp); f('vtPulse',rec?.pulse);
    f('vtComment',rec?.comment);
    new bootstrap.Modal(document.getElementById('vitalsModal')).show();
  },

  save(){
    const form=document.getElementById('vitalsForm');
    form.classList.add('was-validated');
    if(!form.checkValidity()){showToast('Please fill date and time.','warning');return;}
    const g=fid=>document.getElementById(fid)?.value||'';
    const bp=g('vtBP'),sugar=g('vtSugar'),spo2=g('vtSpo2'),temp=g('vtTemp'),pulse=g('vtPulse');
    if(!bp&&!sugar&&!spo2&&!temp&&!pulse){showToast('Please enter at least one reading.','warning');return;}
    const recs=this.load(), id=g('vtId')||DB.genId();
    const entry={id,date:g('vtDate'),time:g('vtTime'),bp,sugar,spo2,temp,pulse,comment:g('vtComment'),createdAt:new Date().toISOString()};
    const idx=recs.findIndex(x=>x.id===id);
    if(idx>=0)recs[idx]=entry;else recs.push(entry);
    this.save_(recs);
    bootstrap.Modal.getInstance(document.getElementById('vitalsModal'))?.hide();
    showToast(idx>=0?'Reading updated!':'Reading saved!');
    this.render();
  },

  delete(id){
    confirmDelete('Delete this vital reading?',()=>{
      this.save_(this.load().filter(r=>r.id!==id));
      showToast('Deleted.','warning');
      this.render();
    });
  },

  search(q){this.searchQ=q;this.currentPage=1;this.render();},

  render(){
    const all=[...this.load()].sort((a,b)=>(b.date+b.time).localeCompare(a.date+a.time));
    const filt=document.getElementById('vitalFilter')?.value||'all';
    const q=this.searchQ.toLowerCase();

    let list=all;
    if(filt==='bp')    list=all.filter(r=>r.bp);
    if(filt==='sugar') list=all.filter(r=>r.sugar);
    if(filt==='spo2')  list=all.filter(r=>r.spo2);
    if(filt==='temp')  list=all.filter(r=>r.temp);
    if(filt==='pulse') list=all.filter(r=>r.pulse);
    if(q) list=list.filter(r=>[r.date,r.time,r.bp,r.sugar,r.spo2,r.temp,r.pulse,r.comment].some(v=>(v||'').toLowerCase().includes(q)));

    /* Summary Cards — latest value for each vital */
    this.renderSummary(all);
    /* Mini trend charts */
    this.renderCharts(all);

    /* Paginate */
    const pages=Math.ceil(list.length/this.PER_PAGE);
    const start=(this.currentPage-1)*this.PER_PAGE;
    const slice=list.slice(start,start+this.PER_PAGE);

    const el=document.getElementById('vitalsList');
    if(!slice.length){
      el.innerHTML='<div class="empty-state"><i class="bi bi-activity"></i><p>'+(q?'No matching records.':'No readings yet. Click "Add Reading" to start.')+' </p></div>';
      document.getElementById('vitalsPagination').innerHTML='';
      return;
    }
    el.innerHTML=slice.map(r=>this.cardHTML(r)).join('');
    this.renderPagination(pages);
  },

  renderSummary(all){
    const last=(field)=>all.find(r=>r[field]);
    const lBP=last('bp'),lSu=last('sugar'),lSp=last('spo2'),lTe=last('temp'),lPu=last('pulse');
    const fmtTime=(r)=>r?Utils.fmt(r.date)+' '+r.time:'—';
    const card=(cls,icon,label,val,unit,hint,time,status)=>`
      <div class="vital-stat-card ${cls}">
        <div class="vital-stat-label"><i class="bi ${icon} me-1"></i>${label}</div>
        <div class="vital-stat-val">${val||'—'}</div>
        <div class="vital-stat-unit">${val?unit+' <span style="color:'+this.statusColor(status)+';font-size:11px">'+(status==='ok'?'✓ Normal':status==='warn'?'⚠ Borderline':status==='high'?'✗ High':'')+'</span>':''}</div>
        <div class="vital-stat-time">${val?'Last: '+time:''}</div>
      </div>`;
    document.getElementById('vitalsSummary').innerHTML=
      card('bp','bi-heart-pulse','Blood Pressure',lBP?.bp,'mmHg','',fmtTime(lBP),this.bpStatus(lBP?.bp))+
      card('sugar','bi-droplet','Blood Sugar',lSu?.sugar,'mg/dL','',fmtTime(lSu),this.sugarStatus(lSu?.sugar))+
      card('spo2','bi-lungs','SpO2',lSp?.spo2,'%','',fmtTime(lSp),this.spo2Status(lSp?.spo2))+
      card('temp','bi-thermometer','Temperature',lTe?.temp,'°F','',fmtTime(lTe),this.tempStatus(lTe?.temp))+
      card('pulse','bi-heart-fill','Pulse Rate',lPu?.pulse,'bpm','',fmtTime(lPu),this.pulseStatus(lPu?.pulse));
  },

  showChart(field){
    this.chartTab=field;
    const all=[...this.load()].sort((a,b)=>(b.date+b.time).localeCompare(a.date+a.time));
    this.renderCharts(all);
  },
  renderCharts(all){
    const last20=all.slice(0,20).reverse();
    const charts=[
      {field:'bp',   short:'BP',   icon:'bi-heart-pulse', label:'BP Trend (Systolic)',color:'#e04444',  max:180,min:60, parse:v=>{const p=String(v).split('/');return isNaN(p[0])?null:Number(p[0]);}},
      {field:'sugar',short:'Sugar',icon:'bi-droplet',     label:'Sugar Trend',        color:'#e07b10',  max:300,min:40, parse:v=>isNaN(v)?null:Number(v)},
      {field:'spo2', short:'SpO2', icon:'bi-lungs',       label:'SpO2 Trend',         color:'#1a6fc4',  max:100,min:80, parse:v=>isNaN(v)?null:Number(v)},
      {field:'temp', short:'Temp', icon:'bi-thermometer', label:'Temp Trend',         color:'#6c4bb4',  max:104,min:96, parse:v=>isNaN(v)?null:Number(v)},
      {field:'pulse',short:'Pulse',icon:'bi-heart-fill',  label:'Pulse Trend',        color:'#c0396b',  max:130,min:50, parse:v=>isNaN(v)?null:Number(v)},
    ];
    if(!charts.some(c=>c.field===this.chartTab)) this.chartTab='bp';
    const active=charts.find(c=>c.field===this.chartTab)||charts[0];
    const pts=last20.filter(r=>r[active.field]).slice(-16);
    const tabs=charts.map(ch=>`<button type="button" class="vchart-tab ${ch.field===this.chartTab?'active':''}" onclick="Vitals.showChart('${ch.field}')"><span class="vtab-dot" style="background:${ch.color}"></span><i class="bi ${ch.icon}"></i>${ch.short}</button>`).join('');
    let body='';
    if(!pts.length){
      body=`<div class="vchart-empty"><i class="bi ${active.icon}" style="font-size:28px;display:block;margin-bottom:8px;opacity:.4"></i>No ${active.short} readings yet</div>`;
    }else{
      const vals=pts.map(r=>active.parse(r[active.field])).filter(v=>v!==null);
      const mx=Math.max(...vals,active.max),mn=Math.min(...vals,active.min),range=mx-mn||1;
      const bars=pts.map(r=>{
        const v=active.parse(r[active.field]);if(v===null)return'';
        const h=Math.max(6,Math.round(((v-mn)/range)*150));
        const lbl=r.date.slice(5);
        return`<div class="vchart-col"><div class="vchart-bval">${v}</div><div class="vchart-bar" style="height:${h}px;background:${active.color};opacity:.8;"></div><div class="vchart-blabel">${lbl}</div></div>`;
      }).join('');
      body=`<div class="vchart-wrap"><div class="vchart-title"><span>${active.label}</span><span class="vchart-meta">Last ${pts.length} readings</span></div><div class="vchart-bars">${bars}</div></div>`;
    }
    document.getElementById('vitalsCharts').innerHTML=`<div class="vchart-tabs">${tabs}</div>${body}`;
  },

  cardHTML(r){
    const dm=Utils.dayMonth(r.date);
    const chip=(cls,icon,label,val,unit,status)=>{
      if(!val)return'';
      const sc=this.statusColor(status),si=this.statusIcon(status);
      return`<span class="vlog-chip ${cls}" style="${status&&status!=='ok'?'background:'+this.statusColor(status)+'22;border:1px solid '+this.statusColor(status)+'44':''}"><i class="bi ${icon}" style="color:${sc}"></i> <strong>${Utils.esc(val)}</strong> ${unit} ${si?'<i class="bi '+si+'" style="color:'+sc+';font-size:10px"></i>':''}</span>`;
    };
    const chips=[
      chip('bp',   'bi-heart-pulse',   'BP',    r.bp,    'mmHg',this.bpStatus(r.bp)),
      chip('sugar','bi-droplet',        'Sugar', r.sugar, 'mg/dL',this.sugarStatus(r.sugar)),
      chip('spo2', 'bi-lungs',          'SpO2',  r.spo2,  '%',   this.spo2Status(r.spo2)),
      chip('temp', 'bi-thermometer',    'Temp',  r.temp,  '°F',  this.tempStatus(r.temp)),
      chip('pulse','bi-heart-fill',       'Pulse', r.pulse, 'bpm', this.pulseStatus(r.pulse)),
    ].filter(Boolean).join('');
    return`<div class="vlog-card">
      <div class="vlog-card-body">
        <div class="vlog-date-badge"><div class="vday">${dm.day}</div><div class="vmon">${dm.mon}</div></div>
        <div style="flex:1;min-width:0">
          <div class="vlog-readings">${chips}</div>
          ${r.comment?`<div class="vlog-comment"><i class="bi bi-chat-text me-1"></i>${Utils.esc(r.comment)}</div>`:''}
        </div>
        <div style="display:flex;flex-direction:column;align-items:flex-end;gap:4px;flex-shrink:0">
          <span class="vlog-time"><i class="bi bi-clock me-1"></i>${r.time||''}</span>
          <div class="d-flex gap-1 mt-1">
            <button class="btn-icon" onclick="Vitals.openForm('${r.id}')" title="Edit"><i class="bi bi-pencil"></i></button>
            <button class="btn-icon danger" onclick="Vitals.delete('${r.id}')" title="Delete"><i class="bi bi-trash"></i></button>
          </div>
        </div>
      </div>
    </div>`;
  },

  renderPagination(pages){
    const el=document.getElementById('vitalsPagination');
    if(pages<=1){el.innerHTML='';return;}
    let h='<ul class="pagination pagination-sm">';
    h+=`<li class="page-item ${this.currentPage===1?'disabled':''}"><a class="page-link" href="#" onclick="Vitals.currentPage=${this.currentPage-1};Vitals.render()">&laquo;</a></li>`;
    for(let i=1;i<=pages;i++)h+=`<li class="page-item ${i===this.currentPage?'active':''}"><a class="page-link" href="#" onclick="Vitals.currentPage=${i};Vitals.render()">${i}</a></li>`;
    h+=`<li class="page-item ${this.currentPage===pages?'disabled':''}"><a class="page-link" href="#" onclick="Vitals.currentPage=${this.currentPage+1};Vitals.render()">&raquo;</a></li></ul>`;
    el.innerHTML=h;
  }
};

async function bootHealth(){
  const me=await fetch('/api/auth/me',{credentials:'include'});
  if(!me.ok){location.href='/login';return;}
  try{
    const res=await fetch('/api/mothers-health',{credentials:'include'});
    if(res.status===401){location.href='/login';return;}
    if(!res.ok)throw new Error('Could not load health data');
    const parsed=await res.json();
    STORE.keys=(parsed&&parsed.keys&&typeof parsed.keys==='object')?parsed.keys:{};
    snapshotSaved();
    healthLoaded=true;
    const empty=['mht-visits','mht-medicines','mht-schedule','mht-inventory','mht-vitals'].every(k=>!Array.isArray(STORE.keys[k])||STORE.keys[k].length===0);
    const btn=document.getElementById('loadBackupBtn');
    if(btn)btn.hidden=!empty;
    App.init();
  }catch(err){
    showLoadError(err.message||'Could not load health data');
    App.init();
  }
}
bootHealth();

window.App=App;
window.Backup=Backup;
window.Visits=Visits;
window.Medicines=Medicines;
window.Schedule=Schedule;
window.Inventory=Inventory;
window.Alerts=Alerts;
window.Reports=typeof Reports!=='undefined'?Reports:undefined;
window.Vitals=Vitals;
window.Dashboard=Dashboard;
window.showTab=showTab;
window.toggleSidebar=toggleSidebar;
window.updateDoseUI=updateDoseUI;
window.AutoExport=typeof AutoExport!=='undefined'?AutoExport:undefined;

  })();
  return () => {
    root.dataset.ready = "";
  };
}
