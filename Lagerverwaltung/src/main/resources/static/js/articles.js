function authHeader() {
  const token = localStorage.getItem('auth');
  return token ? { 'Authorization': 'Basic ' + token, 'Content-Type':'application/json' } : {};
}

function logout() {
  localStorage.removeItem('auth'); localStorage.removeItem('user'); window.location.href = 'index.html';
}
document.getElementById('logoutBtn').addEventListener('click', logout);

async function loadArticles(q) {
  const url = q ? '/api/articles?search=' + encodeURIComponent(q) : '/api/articles';
  const res = await fetch(url, { headers: authHeader() });
  const data = await res.json();
  const tbody = document.querySelector('#articlesTable tbody');
  tbody.innerHTML='';
  data.forEach(a => {
    const tr = document.createElement('tr');
    if (a.totalStock < a.minStock) tr.classList.add('low-stock');
    tr.innerHTML = `
      <td>${a.id}</td><td>${a.name}</td><td>${a.description||''}</td>
      <td>${a.totalStock}</td><td>${a.minStock}</td>
      <td>
        <button onclick="editArticle(${a.id}, '${a.name.replace(/'/g, "\'")}', '${(a.description||'').replace(/'/g, "\'")}', ${a.minStock})">Bearbeiten</button>
        <button onclick="deleteArticle(${a.id})">Löschen</button>
        <button onclick="addStock(${a.id})">+ Bestand</button>
        <button onclick="removeStock(${a.id})">- Bestand</button>
      </td>`;
    tbody.appendChild(tr);
  });
}

document.getElementById('searchBtn').addEventListener('click', ()=>{
  loadArticles(document.getElementById('search').value.trim());
});

document.getElementById('articleForm').addEventListener('submit', async (e)=>{
  e.preventDefault();
  const id = document.getElementById('articleId').value;
  const body = JSON.stringify({
    name: document.getElementById('name').value,
    description: document.getElementById('description').value,
    minStock: parseInt(document.getElementById('minStock').value||'0')
  });
  const method = id ? 'PUT' : 'POST';
  const url = id ? '/api/articles/'+id : '/api/articles';
  await fetch(url, { method, headers: authHeader(), body });
  document.getElementById('articleForm').reset();
  document.getElementById('articleId').value = '';
  loadArticles();
});

function editArticle(id, name, description, minStock) {
  document.getElementById('articleId').value = id;
  document.getElementById('name').value = name;
  document.getElementById('description').value = description;
  document.getElementById('minStock').value = minStock;
}

async function deleteArticle(id) {
  if (!confirm('Diesen Artikel löschen?')) return;
  await fetch('/api/articles/'+id, { method:'DELETE', headers: authHeader() });
  loadArticles();
}

async function addStock(id) {
  const qty = parseInt(prompt('Anzahl einzulagernder Einheiten:' )||'0');
  if (!qty || qty<=0) return;
  const price = parseFloat(prompt('Einkaufspreis pro Einheit:')||'0');
  if (price<0) return;
  await fetch('/api/inventory/articles/'+id+'/addStock', {
    method:'POST', headers: authHeader(), body: JSON.stringify({ quantity: qty, purchasePrice: price })
  });
  loadArticles();
}

async function removeStock(id) {
  const qty = parseInt(prompt('Anzahl auszubuchender Einheiten:')||'0');
  if (!qty || qty<=0) return;
  const res = await fetch('/api/inventory/articles/'+id+'/removeStock', {
    method:'POST', headers: authHeader(), body: JSON.stringify({ quantity: qty })
  });
  if (!res.ok) {
    const j = await res.json().catch(()=>({error:'Fehler'}));
    alert('Fehler: ' + (j.error||'Unbekannt'));
  }
  loadArticles();
}

loadArticles();
