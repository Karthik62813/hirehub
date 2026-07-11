// Tiny REST client for the HireHub backend. Adds the JWT automatically.
const BASE = 'http://localhost:8080';

// sessionStorage is PER-TAB (unlike localStorage, which is shared across all tabs of the same
// browser). This lets you be logged in as a RECRUITER in one tab and a CANDIDATE in another at
// the same time — without the two sessions overwriting each other on refresh.
export function setToken(t) { sessionStorage.setItem('hh_token', t || ''); }
export function getToken() { return sessionStorage.getItem('hh_token') || ''; }

async function request(path, { method = 'GET', body, auth = true } = {}) {
  const headers = { 'Content-Type': 'application/json' };
  const token = getToken();
  if (auth && token) headers.Authorization = 'Bearer ' + token;

  const res = await fetch(BASE + path, {
    method,
    headers,
    body: body ? JSON.stringify(body) : undefined,
  });

  const text = await res.text();
  let data; try { data = text ? JSON.parse(text) : null; } catch { data = text; }

  if (!res.ok) {
    throw new Error((data && data.message) ? data.message : `Request failed (${res.status})`);
  }
  return data;
}

export const api = {
  register: (b) => request('/api/auth/register', { method: 'POST', body: b, auth: false }),
  login:    (b) => request('/api/auth/login',    { method: 'POST', body: b, auth: false }),

  searchJobs: (q) => request('/api/jobs?size=20&q=' + encodeURIComponent(q || '')),
  postJob:    (b) => request('/api/jobs', { method: 'POST', body: b }),
  myJobs:     () => request('/api/jobs/mine?size=50'),

  apply:            (b)     => request('/api/applications', { method: 'POST', body: b }),
  myApplications:   ()      => request('/api/applications/mine?size=50'),
  applicantsForJob: (jobId) => request('/api/applications/job/' + jobId + '?size=50'),
  updateStatus:     (id, status) =>
    request('/api/applications/' + id + '/status', { method: 'PATCH', body: { status } }),
};

export { BASE };
