function authHeader() {
  const token = localStorage.getItem('auth');
  return token ? { 'Authorization': 'Basic ' + token } : {};
}

document.getElementById('loginForm').addEventListener('submit', async (e) => {
  e.preventDefault();
  const u = document.getElementById('username').value.trim();
  const p = document.getElementById('password').value.trim();
  const token = btoa(u + ':' + p);
  try {
    const res = await fetch('/api/articles', { headers: { 'Authorization': 'Basic ' + token } });
    if (res.ok) {
      localStorage.setItem('auth', token);
      localStorage.setItem('user', u);
      window.location.href = 'articles.html';
    } else {
      document.getElementById('loginError').style.display = 'block';
    }
  } catch (e) {
    document.getElementById('loginError').style.display = 'block';
  }
});
