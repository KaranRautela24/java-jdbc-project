"use strict";
const el = id => document.getElementById(id);
const token = document.querySelector('input[name="logoutToken"]').value;
let lastActivity=Date.now();
for(const event of ["pointerdown","keydown","scroll"]) {
    window.addEventListener(event,()=>lastActivity=Date.now(),{passive:true});
}
setInterval(()=>{
    if(Date.now()-lastActivity>=1800000) document.querySelector('form[action$="/logout"]').requestSubmit();
},15000);
async function api(action, params={}, post=false) {
    const data = new URLSearchParams({action,...params});
    const response = await fetch("operations"+(post?"":"?"+data),post ? {
        method:"POST",body:data,headers:{"X-CSRF-Token":token}
    } : {});
    if (response.status===401) location.replace("login");
    if (!response.ok) throw Error("Request failed");
    if (!post) return response.json();
}
function node(tag,text) {
    const item=document.createElement(tag);
    item.textContent=text;
    return item;
}
function readable(value) {
    return value.toLowerCase().replaceAll("_"," ").replace(/^./,letter=>letter.toUpperCase());
}
function badge(value) {
    const tag=node("span",readable(value));
    tag.className="badge";
    tag.dataset.kind=value;
    return tag;
}
function recentIncidents(incidents) {
    const list=el("recent");
    list.replaceChildren();
    if(!incidents.length) list.append(node("p","No incidents recorded."));
    for(const [id,time,user,type,severity] of incidents.slice(0,4)) {
        const link=node("a","");
        link.href="#cases";
        const title=node("div",readable(type));
        title.append(node("small",user+" · "+time.slice(5,16)));
        link.append(title,badge(severity));
        link.onclick=()=>{
            el("caseId").value=id;
            el("caseId").dispatchEvent(new Event("change"));
        };
        list.append(link);
    }
}
function table(id,headers,rows) {
    const grid=node("table","");
    const head=grid.createTHead().insertRow();
    headers.forEach(h=>head.append(node("th",h)));
    const body=grid.createTBody();
    for (const values of rows) {
        const row=body.insertRow();
        for (const value of values) row.insertCell().append(value);
    }
    const wrap=node("div","");
    wrap.className="scroll";
    wrap.append(grid);
    el(id).replaceChildren(rows.length ? wrap : node("p","No records yet."));
    return body;
}
let deviceVersion=0;
async function devices() {
    const version=++deviceVersion;
    try {
        const rows=await api("devices");
        if(version!==deviceVersion) return;
        for (const row of rows) {
            const id=row.shift();
            if(row[0]==="Remote") {
                const button=node("button","Sign out");
                button.onclick=async()=>{
                    try {await api("revoke",{id},true);await devices();}
                    catch {el("deviceMessage").textContent="Could not sign out this device.";}
                };
                row.push(button);
            } else row.push("Current");
        }
        table("sessionList",["Session","Device","Address","Signed in","Last seen","Access"],rows);
        el("deviceMessage").textContent="";
    } catch {
        if(version===deviceVersion) el("deviceMessage").textContent="Could not load sessions.";
    }
}
devices();
let chart, overview, replay, newest=0;
function traffic(data) {
    const days={};
    for(let n=6;n>=0;n--) {
        const date=new Date(data.generated.slice(0,10)+"T00:00:00Z");
        date.setUTCDate(date.getUTCDate()-n);
        days[date.toISOString().slice(0,10)]=[0,0,...Array(24).fill(0)];
    }
    for(const [day,hour,ok,failed] of data.activity) {
        if(!days[day]) continue;
        days[day][0]+=Number(ok);
        days[day][1]+=Number(failed);
        days[day][2+Number(hour)]=Number(failed);
    }
    const heat=el("heat");
    heat.replaceChildren();
    const hours=node("div","");
    hours.append(node("span","Hour"));
    for(let h=0;h<24;h++) hours.append(node("span",h));
    heat.append(hours);
    const peak=Math.max(1,...Object.values(days).flatMap(day=>day.slice(2)));
    for(const [day,values] of Object.entries(days)) {
        const line=node("div","");
        line.append(node("span",day));
        values.slice(2).forEach((count,h)=>{
            const cell=node("button","");
            cell.title=day+" · "+h+":00 · "+count+" failed";
            cell.setAttribute("aria-label",cell.title);
            cell.onclick=()=>el("cellInfo").textContent=cell.title;
            cell.style.background=count?"rgba(191,70,37,"+(.25+.75*count/peak)+")":"#e9eef3";
            line.append(cell);
        });
        heat.append(line);
    }
    chart?.destroy();
    chart=new Chart(el("trend"),{type:"bar",data:{labels:Object.keys(days).map(d=>new Date(d+"T00:00:00Z").toLocaleDateString("en-US",
            {month:"short",day:"numeric",timeZone:"UTC"})),
        datasets:["Successful","Failed"].map((label,i)=>({label,data:Object.values(days).map(v=>v[i]),
        backgroundColor:i?"#db7751":"#108779",borderRadius:4,maxBarThickness:26}))},
        options:{
            animation:false,maintainAspectRatio:false,color:"#45596c",
            plugins:{legend:{position:"bottom",labels:{usePointStyle:true,pointStyle:"rectRounded",padding:18}}},
            scales:{
                x:{grid:{display:false},ticks:{color:"#53677a"}},
                y:{beginAtZero:true,ticks:{precision:0,color:"#53677a"},border:{display:false},grid:{color:"#e9eef3"}}
            }
        }});
}
let timelineVersion=0, refreshVersion=0;
async function timeline() {
    const version=++timelineVersion;
    clearInterval(replay);
    const id=el("caseId").value;
    el("caseBody").hidden=true;
    if(!id) return;
    const row=overview.incidents.find(i=>i[0]===id);
    const events=await api("timeline",{id});
    if(version!==timelineVersion || el("caseId").value!==id) return;
    el("caseBody").hidden=false;
    el("caseDetails").textContent=row.slice(4).join(" · ");
    el("investigate").elements.status.value=row[5];
    const body=table("history",["Time","Event","Details"],events);
    el("replay").onclick=()=>{
        clearInterval(replay);
        const rows=Array.from(body.rows);
        rows.forEach(r=>r.hidden=true);
        replay=setInterval(()=>{
            const row=rows.shift();
            if(row) {row.hidden=false;body.closest(".scroll").scrollTop=row.offsetTop;}
            if(!rows.length) clearInterval(replay);
        },650);
    };
}
function message(text,warn=false) {
    el("feed").textContent=text;
    el("feed").classList.toggle("warn",warn);
}
async function refresh() {
    const version=++refreshVersion;
    try {
        const result=await api("overview");
        if(version!==refreshVersion) return;
        overview=result;
        for (const card of document.querySelectorAll("[data-stat]")) {
            card.textContent = overview.stats[card.dataset.stat];
        }
        newest=Number(overview.incidents[0]?.[0]||0);
        const open=overview.incidents.filter(i=>i[5]!=="RESOLVED");
        message(open.length+" unresolved · "+(open.length ? readable(open[0][3]) : "No open alerts")+" · "+overview.generated,open.length>0);
        recentIncidents(overview.incidents);
        table("scores",["ID","Account","Score / 100","Failures","IPs","Last minute","State"],overview.risks);
        table("sources",["IP address","Attempts","Failures"],overview.sources);
        const select=el("caseId"), old=select.value;
        select.replaceChildren(...overview.incidents.map(i=>new Option("#"+i.slice(0,6).join(" · "),i[0])));
        if(!select.options.length) select.add(new Option("No incidents",""));
        if(overview.incidents.some(i=>i[0]===old)) select.value=old;
        traffic(overview);
        if(old!==select.value || !el("investigate").elements.note.value) await timeline();
    } catch {if(version===refreshVersion) message("Could not refresh security data. Try Refresh.",true);}
}
if(el("operations")) {
    const panels=document.querySelectorAll("[data-panel]");
    const picker=document.createElement("select");
    picker.id="sectionPicker";
    picker.setAttribute("aria-label","Dashboard section");
    for(const link of panels) picker.add(new Option(link.textContent,link.hash));
    picker.onchange=()=>location.hash=picker.value;
    document.querySelector("aside").append(picker);
    function navigate() {
        const current=Array.from(panels).find(a=>a.hash===location.hash)||panels[0];
        for(const link of panels) {
            el(link.dataset.panel).hidden=link!==current;
            if(link===current) link.setAttribute("aria-current","page");
            else link.removeAttribute("aria-current");
        }
        picker.value=current.hash;
        el("title").textContent=current.textContent;
        document.querySelector(".stats").hidden=current!==panels[0];
        el("operations").hidden=!el("operations").contains(el(current.dataset.panel));
        document.title="CyberWatch | "+current.textContent;
        window.scrollTo(0,0);
        if(current===panels[0]) chart?.resize();
    }
    window.addEventListener("hashchange",navigate);
    navigate();
    document.querySelectorAll("#accounts td:nth-child(6), #logs td").forEach(cell=>{
        if(cell.closest("#logs")) {
            const header=cell.closest("table").tHead.rows[0].cells[cell.cellIndex].textContent;
            if(!["Login status","Status","Severity"].includes(header)) return;
        }
        const text=cell.firstChild;
        if(text?.nodeType===Node.TEXT_NODE && ["SUCCESS","FAILED","BLOCKED","ACTIVE","HIGH","MEDIUM","LOW",
            "OPEN","RESOLVED","INVESTIGATING"].includes(text.data)) text.replaceWith(badge(text.data));
    });
    el("caseId").onchange=()=>{
        el("investigate").reset();
        el("caseMessage").textContent="";
        timeline().catch(()=>message("Could not load timeline.",true));
    };
    el("refresh").onclick=()=>{
        if(!el("accounts").hidden || !el("logs").hidden) location.reload();
        else {refresh();devices();}
    };
    el("investigate").onsubmit=async e=>{
        e.preventDefault();
        const form=e.target;
        try {
            await api("note",{id:el("caseId").value,...Object.fromEntries(new FormData(form))},true);
            form.reset();
            el("caseMessage").textContent="Update saved.";
            await refresh();
        } catch {el("caseMessage").textContent="Could not save. Enter a note and retry.";}
    };
    el("decoy").onsubmit=async e=>{
        e.preventDefault();
        try {
            await api("decoy",Object.fromEntries(new FormData(e.target)),true);
            location.hash="risk";
            location.reload();
        } catch {el("decoyMessage").textContent="Choose a unique username and try again.";}
    };

    refresh();
    setInterval(async()=>{
        if(!el("investigate").elements.note.value && el("cases").hidden &&
                (!el("locations").hidden || !el("traffic").hidden)) await refresh();
    },60000);
    setInterval(async()=>{
        try {
            const alerts=await api("alerts",{id:newest});
            if(alerts.length) {
                newest=Number(alerts[0][0]);
                if(!el("investigate").elements.note.value) await refresh();
                message("New incident #"+alerts[0].join(" · ")+" · Refresh to review",true);
            }
        } catch {message("Live alerts disconnected. Retrying…",true);}
    },10000);
} else setInterval(devices,15000);
