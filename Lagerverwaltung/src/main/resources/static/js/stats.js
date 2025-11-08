function authHeader() {
  const token = localStorage.getItem('auth');
  return token ? { 'Authorization': 'Basic ' + token } : {};
}
function logout() { localStorage.removeItem('auth'); localStorage.removeItem('user'); window.location.href='index.html'; }
document.getElementById('logoutBtn').addEventListener('click', logout);

async function loadTopSelling() {
  const res = await fetch('/api/stats/top-selling', { headers: authHeader() });
  const data = await res.json();
  const tbody = document.querySelector('#topSelling tbody');
  tbody.innerHTML='';
  data.forEach(r => {
    const tr = document.createElement('tr');
    tr.innerHTML = `<td>${r.articleName}</td><td>${r.soldQuantity}</td>`;
    tbody.appendChild(tr);
  });
}

async function loadAging() {
  const res = await fetch('/api/stats/aging-stock', { headers: authHeader() });
  const data = await res.json();
  const tbody = document.querySelector('#agingStock tbody');
  tbody.innerHTML='';
  data.forEach(r => {
    const dateStr = new Date(r.entryTime).toLocaleDateString('de-DE');
    const tr = document.createElement('tr');
    tr.innerHTML = `<td>${r.articleName}</td><td>${r.quantity}</td><td>${dateStr}</td><td>${r.ageDays}</td>`;
    tbody.appendChild(tr);
  });
}

function isAdmin() {
  const u = (localStorage.getItem('user')||'').toLowerCase();
  return u === 'admin';
}

async function doExport() {
  const res = await fetch('/api/export/inventory', { headers: authHeader() });
  if (!res.ok) {
    document.getElementById('exportMsg').style.display='block';
    document.getElementById('exportMsg').innerText='Export fehlgeschlagen oder nicht erlaubt.';
    return;
  }
  const blob = await res.blob();
  const url = URL.createObjectURL(blob);
  const a = document.createElement('a');
  a.href = url; a.download = 'Lagerbestand.xlsx'; a.click();
  URL.revokeObjectURL(url);
}

window.addEventListener('DOMContentLoaded', ()=>{
  if (isAdmin()) {
    const btn = document.getElementById('exportBtn');
    btn.style.display='inline-block';
    btn.addEventListener('click', doExport);
  }
  loadTopSelling();
  loadAging();
});
