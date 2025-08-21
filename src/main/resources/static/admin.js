// 基本配置
const API_BASE = "https://anmory.com"; // 按需修改
const FILE_SERVER = "https://anmory.com";

// 主题与时钟
let currentTheme = localStorage.getItem("theme") || "light";
function setTheme(theme) {
  currentTheme = theme;
  document.documentElement.setAttribute("data-theme", theme);
  localStorage.setItem("theme", theme);
  const t = document.getElementById("themeToggle");
  if (t) t.textContent = theme === "light" ? "🌙" : "☀️";
}
function toggleTheme() { setTheme(currentTheme === "light" ? "dark" : "light"); }
function tickClock() {
  const el = document.getElementById("clock");
  if (!el) return;
  const now = new Date();
  const pad = (n)=> String(n).padStart(2,"0");
  el.textContent = `${now.getFullYear()}-${pad(now.getMonth()+1)}-${pad(now.getDate())} ${pad(now.getHours())}:${pad(now.getMinutes())}:${pad(now.getSeconds())}`;
}

// 工具
const $ = (sel)=> document.querySelector(sel);
const $$ = (sel)=> Array.from(document.querySelectorAll(sel));
function fmtDate(s){ if(!s) return "N/A"; return new Date(s).toLocaleString(); }
function fmtBytes(n){ if(!n) return "0 Bytes"; const k=1024, u=["Bytes","KB","MB","GB","TB"]; let i=Math.floor(Math.log(n)/Math.log(k)); return (n/Math.pow(k,i)).toFixed(2)+" "+u[i]; }
function typeName(t){ return ({imgSwap:"Image Swap", videoSwap:"Video Swap", multiSwap:"Multi Swap", batchSwap:"Batch Swap", aiGenImg:"AI Generated"})[t] || t; }
function isoTrim(d){ return d.toISOString().slice(0,19); } // yyyy-MM-ddTHH:mm:ss

function note(msg, type="info"){
  const n = document.createElement("div");
  n.className = "notification";
  n.style.backgroundColor = {success:"#10b981", error:"#ef4444", warn:"#f59e0b", info:"#3b82f6"}[type] || "#3b82f6";
  n.textContent = msg;
  document.body.appendChild(n);
  requestAnimationFrame(()=> n.classList.add("show"));
  setTimeout(()=> { n.classList.remove("show"); setTimeout(()=> n.remove(), 250); }, 4200);
}

// 选项卡
function switchTab(id){
  $$(".tab-btn").forEach(b=> b.classList.toggle("active", b.dataset.tab===id));
  $$(".tab-content").forEach(c=> c.classList.toggle("active", c.id===id));
}

// 顶部 KPI
async function loadKPIs(){
  try{
    const [userCount, visits, totalSwaps, totalAiGenImg] = await Promise.all([
      fetch(`${API_BASE}/admin/users/count`).then(r=>r.json()).catch(()=>({})),
      fetch(`${API_BASE}/admin/visits`).then(r=>r.json()).catch(()=>({})),
      fetch(`${API_BASE}/admin/totalSwaps`).then(r=>r.json()).catch(()=>({})),
      fetch(`${API_BASE}/admin/totalAiGenImg`).then(r=>r.json()).catch(()=>({})),
    ]);
    $("#kpis").innerHTML = `
      <div class="kpi"><div class="num">${userCount?.data ?? 0}</div><div class="label">总用户</div></div>
      <div class="kpi"><div class="num">${visits?.data ?? 0}</div><div class="label">总访问量</div></div>
      <div class="kpi"><div class="num">${totalSwaps?.data ?? 0}</div><div class="label">总换脸次数</div></div>
      <div class="kpi"><div class="num">${totalAiGenImg?.data ?? 0}</div><div class="label">AI 生成</div></div>
    `;
  }catch(e){
    note("加载 KPI 失败","error");
  }
}

/* =========================
   轻量原生图表引擎（Canvas）
   ========================= */
class MiniChart {
  constructor(canvas,{type="line", data, labels, yHint="", smooth=true}){
    this.c = canvas; this.ctx = canvas.getContext("2d");
    this.type = type; this.data = data || []; this.labels = labels || [];
    this.yHint = yHint; this.smooth = smooth;
    this.padding = {t:18, r:14, b:26, l:34};
    this.font = "12px Manrope";
    this.gridColor = getComputedStyle(document.documentElement).getPropertyValue("--line") || "#e8ebf3";
    this.textColor = getComputedStyle(document.documentElement).getPropertyValue("--muted") || "#667";
    this.strokeColor = getComputedStyle(document.documentElement).getPropertyValue("--primary") || "#2f6fed";
    this.barColor = this.strokeColor;
    this.draw();
  }
  draw(){
    const ctx = this.ctx, {width:w, height:h} = this.c;
    ctx.clearRect(0,0,w,h);
    // bounds
    const left=this.padding.l, right=w-this.padding.r, top=this.padding.t, bottom=h-this.padding.b;
    const W=right-left, H=bottom-top;

    // axes + grid
    ctx.strokeStyle=this.gridColor; ctx.lineWidth=1; ctx.beginPath();
    for(let i=0;i<=4;i++){ // 5 rows
      const y=top + (H*i/4);
      ctx.moveTo(left,y); ctx.lineTo(right,y);
    }
    ctx.stroke();

    // y scale
    const max = Math.max(1, Math.max(...this.data));
    const ticks = 4;
    ctx.fillStyle=this.textColor; ctx.font=this.font;
    for(let i=0;i<=ticks;i++){
      const value = Math.round(max*(1 - i/ticks));
      const y = top + (H*i/ticks);
      ctx.fillText(String(value), 6, y+4);
    }
    if (this.yHint) ctx.fillText(this.yHint, 6, top-6);

    // x labels（最多显示 8 个避免拥挤）
    const step = Math.ceil(this.labels.length/8);
    this.labels.forEach((lb, i)=>{
      if(i%step!==0) return;
      const x = left + (W*i/Math.max(1,this.labels.length-1));
      ctx.save();
      ctx.translate(x, bottom+12);
      ctx.rotate(-Math.PI/7);
      ctx.fillText(lb, 0,0);
      ctx.restore();
    });

    if(this.type==="line"){
      // 线图
      ctx.strokeStyle=this.strokeColor; ctx.lineWidth=2; ctx.beginPath();
      this.data.forEach((v,i)=>{
        const x = left + (W*i/Math.max(1,this.data.length-1));
        const y = bottom - (v/max)*H;
        if(i===0) ctx.moveTo(x,y); else ctx.lineTo(x,y);
      });
      ctx.stroke();

      // 点
      ctx.fillStyle=this.strokeColor;
      this.data.forEach((v,i)=>{
        const x = left + (W*i/Math.max(1,this.data.length-1));
        const y = bottom - (v/max)*H;
        ctx.beginPath(); ctx.arc(x,y,2.75,0,Math.PI*2); ctx.fill();
      });
    } else if(this.type==="bar"){
      // 柱状
      const n = this.data.length;
      const bw = Math.min(34, W / (n*1.6));
      ctx.fillStyle=this.barColor;
      this.data.forEach((v,i)=>{
        const x = left + (W*(i+0.5)/n) - bw/2;
        const hval = (v/max)*H;
        ctx.fillRect(x, bottom - hval, bw, hval);
      });
      // x 轴标签（居中）
      const step2 = Math.ceil(this.labels.length/8);
      this.labels.forEach((lb, i)=>{
        if(i%step2!==0) return;
        const x = left + (W*(i+0.5)/this.labels.length);
        ctx.save(); ctx.translate(x, bottom+12); ctx.rotate(-Math.PI/7); ctx.fillText(lb,0,0); ctx.restore();
      });
    }
  }
}

/* =========================
   自动图表数据拉取
   ========================= */
async function fetchDailyVisits(days=30){
  // 优先尝试 /admin/visits/daily?days=30
  const now = new Date();
  const endIso = isoTrim(now);
  const start = new Date(now.getTime() - days*24*60*60*1000);
  const startIso = isoTrim(start);

  // 1) 官方每日访问量
  try{
    const r = await fetch(`${API_BASE}/admin/visits/daily?days=${days}`);
    if(r.ok){
      const j = await r.json();
      if(j?.data?.length){
        return { labels: j.data.map(x=>x.date?.slice(5) || ""), values: j.data.map(x=>x.visits||0), note:"数据来源：/admin/visits/daily" };
      }
    }
  }catch(e){ /* ignore */ }

  // 2) 兜底：用 DAU 趋势近似访问活跃趋势
  try{
    const r = await fetch(`${API_BASE}/admin/stats/dau/trend?startTime=${startIso}&endTime=${endIso}`);
    if(r.ok){
      const j = await r.json();
      if(j?.status==="success" && Array.isArray(j.data)){
        const labels = j.data.map(x=> new Date(x.activeDate).toISOString().slice(5,10));
        const vals = j.data.map(x=> x.dau || 0);
        return { labels, values: vals, note:"未提供 visits/daily，使用 DAU 趋势近似" };
      }
    }
  }catch(e){ /* ignore */ }

  // 3) 最终兜底
  return { labels: Array.from({length:days},(_,i)=>`D-${days-i}`), values: Array.from({length:days},()=>0), note:"暂无数据，显示占位" };
}

async function fetchDAUTrend(days=14){
  const now = new Date();
  const endIso = isoTrim(now);
  const start = new Date(now.getTime() - days*24*60*60*1000);
  const startIso = isoTrim(start);
  const r = await fetch(`${API_BASE}/admin/stats/dau/trend?startTime=${startIso}&endTime=${endIso}`);
  const j = await r.json().catch(()=> ({}));
  if(j?.status==="success" && Array.isArray(j.data)){
    const labels = j.data.map(x=> new Date(x.activeDate).toISOString().slice(5,10));
    const vals = j.data.map(x=> x.dau || 0);
    return { labels, values: vals };
  }
  return { labels: [], values: [] };
}

async function fetchReqType(days=7){
  // 使用现有 frequency 接口，按时间段统计
  const end = new Date();
  const start = new Date(end.getTime() - days*24*60*60*1000);
  const qs = `startTime=${isoTrim(start)}&endTime=${isoTrim(end)}`;
  const r = await fetch(`${API_BASE}/admin/requests/frequency?${qs}`);
  const j = await r.json().catch(()=> ({}));
  if(j?.status==="success" && Array.isArray(j.data)){
    const dict = {};
    j.data.forEach(row=>{
      dict[row.type] = (dict[row.type]||0) + (row.requestCount||0);
    });
    const labels = Object.keys(dict).map(typeName);
    const values = Object.values(dict);
    return { labels, values };
  }
  return { labels:[], values:[] };
}

/* =========================
   自动图表渲染
   ========================= */
async function renderOverview(){
  // 访问量 30 天
  const v = await fetchDailyVisits(30);
  if($("#visits30Note")) $("#visits30Note").textContent = v.note || "";
  new MiniChart($("#visits30Canvas"), { type:"line", labels:v.labels, data:v.values, yHint:"访问量" });

  // DAU 14 天
  const d = await fetchDAUTrend(14);
  new MiniChart($("#dau14Canvas"), { type:"line", labels:d.labels, data:d.values, yHint:"DAU" });

  // 近 7 天请求类型
  const rq = await fetchReqType(7);
  new MiniChart($("#reqType7Canvas"), { type:"bar", labels:rq.labels, data:rq.values, yHint:"请求数" });
}

/* =========================
   用户与换脸管理（列表）
   ========================= */
async function loadAllUsers(){
  try{
    const r = await fetch(`${API_BASE}/admin/users`);
    if(!r.ok) throw new Error("users");
    const j = await r.json();
    if(j.status==="success"){
      const tbody = $("#usersTableBody");
      tbody.innerHTML = j.data.map(u => `
        <tr>
          <td>${u.userId}</td>
          <td>${u.dailyFaceSwapLeft}</td>
          <td>${u.dailyVideoSwapLeft}</td>
          <td>${u.dailyMultiSwapLeft}</td>
          <td>${u.dailyBatchSwapLeft}</td>
          <td>${u.dailyGenImgLeft}</td>
          <td>${fmtDate(u.createAt)}</td>
          <td>
            <button class="btn" onclick="viewUserDetails(${u.userId})">查看</button>
            <button class="btn btn-primary" onclick="resetUserLimits(${u.userId})">重置</button>
            <button class="btn" onclick="enableUser(${u.userId})">启用</button>
            <button class="btn" onclick="disableUser(${u.userId})">禁用</button>
          </td>
        </tr>`).join("");
    }
  }catch(e){
    note("加载用户失败","error");
  }
}
async function searchUsers(){
  const kw = $("#userSearch").value.trim();
  if(!kw) return loadAllUsers();
  try{
    const r = await fetch(`${API_BASE}/admin/users/condition?isZeroQuota=false&isNewUser=false`);
    const j = await r.json();
    if(j.status==="success"){
      const list = j.data.filter(u => String(u.userId).includes(kw));
      const tbody = $("#usersTableBody");
      tbody.innerHTML = list.length ? list.map(u => `
        <tr>
          <td>${u.userId}</td>
          <td>${u.dailyFaceSwapLeft}</td>
          <td>${u.dailyVideoSwapLeft}</td>
          <td>${u.dailyMultiSwapLeft}</td>
          <td>${u.dailyBatchSwapLeft}</td>
          <td>${u.dailyGenImgLeft}</td>
          <td>${fmtDate(u.createAt)}</td>
          <td>
            <button class="btn" onclick="viewUserDetails(${u.userId})">查看</button>
            <button class="btn btn-primary" onclick="resetUserLimits(${u.userId})">重置</button>
            <button class="btn" onclick="enableUser(${u.userId})">启用</button>
            <button class="btn" onclick="disableUser(${u.userId})">禁用</button>
          </td>
        </tr>`).join("") : `<tr><td colspan="8" style="text-align:center;color:var(--muted)">无结果</td></tr>`;
    }
  }catch(e){ note("搜索失败","error"); }
}

async function viewUserDetails(userId){
  const end = new Date();
  const start = new Date(end.getTime() - 30*24*60*60*1000);
  try{
    const r = await fetch(`${API_BASE}/admin/users/${userId}/trace?startTime=${isoTrim(start)}&endTime=${isoTrim(end)}`);
    const j = await r.json();
    if(j.status==="success"){
      const list = j.data || [];
      const content = `
        <h2>用户详情</h2>
        <div class="grid-2">
          <div>用户ID：<b>${userId}</b></div>
          <div>最近 30 天操作：<b>${list.length}</b></div>
        </div>
        <div class="mt">
          <table class="table">
            <thead><tr><th>SwapID</th><th>类型</th><th>时间</th><th>有文件</th></tr></thead>
            <tbody>
              ${list.map(i=>`<tr><td>${i.swapId}</td><td>${typeName(i.type)}</td><td>${fmtDate(i.createAt)}</td><td>${i.swapPath?"是":"否"}</td></tr>`).join("")}
            </tbody>
          </table>
        </div>`;
      $("#modalBody").innerHTML = content;
      $("#modal").classList.add("active");
    }
  }catch(e){ note("加载用户详情失败","error"); }
}

async function resetUserLimits(userId){
  try{
    const r = await fetch(`${API_BASE}/admin/users/${userId}/limits/reset`, {method:"POST"});
    const j = await r.json();
    if(j.status==="success"){ note("已重置","success"); loadAllUsers(); }
    else note("重置失败","error");
  }catch(e){ note("重置失败","error"); }
}
async function enableUser(userId){
  try{
    const r = await fetch(`${API_BASE}/admin/users/${userId}/enable`, {method:"POST"});
    const j = await r.json();
    if(j.status==="success"){ note("已启用","success"); loadAllUsers(); }
    else note("启用失败","error");
  }catch(e){ note("启用失败","error"); }
}
async function disableUser(userId){
  try{
    const r = await fetch(`${API_BASE}/admin/users/${userId}/disable`, {method:"POST"});
    const j = await r.json();
    if(j.status==="success"){ note("已禁用","success"); loadAllUsers(); }
    else note("禁用失败","error");
  }catch(e){ note("禁用失败","error"); }
}

// 换脸记录
async function loadAllSwaps(){
  try{
    const r = await fetch(`${API_BASE}/admin/swaps`);
    const j = await r.json();
    if(j.status==="success"){
      const tbody = $("#swapsTableBody");
      tbody.innerHTML = j.data.map(s => `
        <tr>
          <td>${s.swapId}</td>
          <td>${s.userId}</td>
          <td>${typeName(s.type)}</td>
          <td>${s.swapPath ? (s.swapPath.slice(0,50)+"…") : "N/A"}</td>
          <td>${fmtDate(s.createAt)}</td>
          <td>
            <button class="btn" onclick="viewSwapDetails(${s.swapId})">查看</button>
            ${s.swapPath? `<button class="btn btn-primary" onclick="downloadSwap('${s.swapPath}')">下载</button>` : ""}
            <button class="btn" onclick="deleteSwapRecord(${s.swapId})">删除</button>
          </td>
        </tr>`).join("");
    }
  }catch(e){ note("加载换脸记录失败","error"); }
}
async function filterSwaps(){
  const type = $("#swapTypeFilter").value;
  const date = $("#swapDateFilter").value;
  const p = new URLSearchParams();
  if(type) p.append("type", type);
  if(date){
    const d = new Date(date);
    p.append("startTime", d.toISOString());
    p.append("endTime", new Date(d.getTime()+24*60*60*1000).toISOString());
  }
  try{
    const r = await fetch(`${API_BASE}/admin/swaps?${p.toString()}`);
    const j = await r.json();
    if(j.status==="success"){
      const tbody = $("#swapsTableBody");
      tbody.innerHTML = j.data.map(s => `
        <tr>
          <td>${s.swapId}</td>
          <td>${s.userId}</td>
          <td>${typeName(s.type)}</td>
          <td>${s.swapPath ? (s.swapPath.slice(0,50)+"…") : "N/A"}</td>
          <td>${fmtDate(s.createAt)}</td>
          <td>
            <button class="btn" onclick="viewSwapDetails(${s.swapId})">查看</button>
            ${s.swapPath? `<button class="btn btn-primary" onclick="downloadSwap('${s.swapPath}')">下载</button>` : ""}
            <button class="btn" onclick="deleteSwapRecord(${s.swapId})">删除</button>
          </td>
        </tr>`).join("");
    }
  }catch(e){ note("筛选失败","error"); }
}
async function viewSwapDetails(swapId){
  try{
    const r = await fetch(`${API_BASE}/admin/swaps/${swapId}`);
    const j = await r.json();
    if(j.status==="success"){
      const s = j.data;
      const full = s.swapPath && !/^https?:/.test(s.swapPath) ? `${FILE_SERVER}${s.swapPath}` : s.swapPath;
      const html = `
        <h2>换脸详情</h2>
        <div class="grid-2">
          <div>SwapID：<b>${s.swapId}</b></div>
          <div>UserID：<b>${s.userId}</b></div>
          <div>类型：<b>${typeName(s.type)}</b></div>
          <div>创建：${fmtDate(s.createAt)}</div>
          <div>更新：${fmtDate(s.updateAt)}</div>
          <div style="grid-column:1/-1">路径：<span style="color:var(--muted)">${s.swapPath||"N/A"}</span></div>
        </div>
        ${full? `<div class="mt"><img src="${full}" style="max-width:100%;max-height:320px;object-fit:contain"/></div>`:""}
        <div class="mt flex-row">
          ${full? `<button class="btn btn-primary" onclick="downloadSwap('${full}')">下载</button>`:""}
          <button class="btn" onclick="deleteSwapRecord(${s.swapId}); closeModal();">删除</button>
          <button class="btn" onclick="closeModal()">关闭</button>
        </div>`;
      $("#modalBody").innerHTML = html;
      $("#modal").classList.add("active");
    }
  }catch(e){ note("加载详情失败","error"); }
}
function downloadSwap(path){
  const url = /^https?:/.test(path) ? path : `${FILE_SERVER}${path}`;
  const a = document.createElement("a"); a.href = url; a.download = url.split("/").pop(); document.body.appendChild(a); a.click(); a.remove();
}
async function deleteSwapRecord(id){
  try{
    const r = await fetch(`${API_BASE}/admin/swaps/${id}`, {method:"DELETE"});
    const j = await r.json();
    if(j.status==="success"){ note("已删除","success"); loadAllSwaps(); }
    else note("删除失败","error");
  }catch(e){ note("删除失败","error"); }
}

/* =========================
   手动分析（复用你已有接口）
   ========================= */
async function getRequestFrequency(){
  const s = $("#frequencyStartTime").value, e = $("#frequencyEndTime").value;
  if(!s || !e) return note("请选择起止时间","warn");
  try{
    const r = await fetch(`${API_BASE}/admin/requests/frequency?startTime=${s}&endTime=${e}`);
    const j = await r.json();
    if(j.status==="success"){
      const rows = j.data.map(it=> `<tr><td>${typeName(it.type)}</td><td>${it.requestCount}</td></tr>`).join("");
      $("#frequencyResults").innerHTML = `
        <div class="table-wrap"><table class="table">
          <thead><tr><th>类型</th><th>请求数</th></tr></thead>
          <tbody>${rows}</tbody>
        </table></div>`;
    } else $("#frequencyResults").textContent = "暂无数据";
  }catch(e){ note("查询失败","error"); }
}
async function getUserTrace(){
  const uid = $("#traceUserId").value, s = $("#traceStartTime").value, e = $("#traceEndTime").value;
  if(!uid || !s || !e) return note("请填写完整","warn");
  try{
    const r = await fetch(`${API_BASE}/admin/users/${uid}/trace?startTime=${s}&endTime=${e}`);
    const j = await r.json();
    if(j.status==="success"){
      const rows = j.data.map(i=> `<tr><td>${i.swapId}</td><td>${typeName(i.type)}</td><td>${fmtDate(i.createAt)}</td><td>${i.swapPath?"是":"否"}</td></tr>`).join("");
      $("#traceResults").innerHTML = `
        <div class="table-wrap"><table class="table">
          <thead><tr><th>SwapID</th><th>类型</th><th>时间</th><th>有文件</th></tr></thead>
          <tbody>${rows}</tbody>
        </table></div>`;
    } else $("#traceResults").textContent = "暂无数据";
  }catch(e){ note("查询失败","error"); }
}
async function getDailyActiveUsers(){
  const d = $("#dauDate").value;
  if(!d) return note("请选择日期","warn");
  try{
    const r = await fetch(`${API_BASE}/admin/stats/dau?targetDate=${d}T00:00:00`);
    const j = await r.json();
    if(j.status==="success"){
      $("#dauResults").innerHTML = `<div class="kpi"><div class="num">${j.data}</div><div class="label">DAU · ${d}</div></div>`;
    } else $("#dauResults").textContent = "暂无数据";
  }catch(e){ note("查询失败","error"); }
}
async function getDauTrend(){
  const d = $("#dauDate").value || new Date().toISOString().slice(0,10);
  const end = new Date(d);
  const start = new Date(end); start.setDate(start.getDate()-7);
  try{
    const r = await fetch(`${API_BASE}/admin/stats/dau/trend?startTime=${start.toISOString().slice(0,19)}&endTime=${end.toISOString().slice(0,19)}`);
    const j = await r.json();
    if(j.status==="success"){
      const rows = j.data.map(x=> `<tr><td>${new Date(x.activeDate).toLocaleDateString()}</td><td>${x.dau}</td></tr>`).join("");
      $("#dauResults").innerHTML = `
        <div class="table-wrap"><table class="table">
          <thead><tr><th>日期</th><th>活跃数</th></tr></thead>
          <tbody>${rows}</tbody>
        </table></div>`;
    } else $("#dauResults").textContent = "暂无数据";
  }catch(e){ note("查询失败","error"); }
}

/* =========================
   弹窗与初始化
   ========================= */
function closeModal(){ $("#modal").classList.remove("active"); }

document.addEventListener("DOMContentLoaded", ()=>{
  // 主题与时钟
  setTheme(currentTheme);
  $("#themeToggle")?.addEventListener("click", toggleTheme);
  tickClock(); setInterval(tickClock, 1000);

  // tab
  $$(".tab-btn").forEach(b=> b.addEventListener("click", ()=> switchTab(b.dataset.tab)));

  // modal
  $("#modalClose")?.addEventListener("click", closeModal);
  $("#modal")?.addEventListener("click", (e)=> { if(e.target.id==="modal") closeModal(); });

  // 顶部 KPI + 列表 + 自动图表
  loadKPIs();
  loadAllUsers();
  loadAllSwaps();
  renderOverview();

  // KPI 自动刷新
  setInterval(loadKPIs, 30000);
});
