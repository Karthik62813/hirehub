import { useEffect, useState } from 'react';
import { api } from './api';
import { useAuth } from './auth';

// ---------- Login / Register ----------
export function AuthPage() {
  const { loginWith } = useAuth();
  const [mode, setMode] = useState('login');
  const [form, setForm] = useState({ email: '', password: '', fullName: '', role: 'CANDIDATE' });
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);
  const upd = (k, v) => setForm({ ...form, [k]: v });

  async function submit(e) {
    e.preventDefault();
    setError(''); setBusy(true);
    try {
      const res = mode === 'login'
        ? await api.login({ email: form.email, password: form.password })
        : await api.register(form);
      loginWith(res);
    } catch (err) { setError(err.message); }
    finally { setBusy(false); }
  }

  return (
    <div className="auth-wrap">
      <div className="card auth-card">
        <h1 className="brand">Hire<span>Hub</span></h1>
        <p className="muted">Recruitment / Applicant Tracking System</p>
        <div className="tabs">
          <button className={mode === 'login' ? 'active' : ''} onClick={() => setMode('login')}>Login</button>
          <button className={mode === 'register' ? 'active' : ''} onClick={() => setMode('register')}>Register</button>
        </div>
        <form onSubmit={submit}>
          {mode === 'register' &&
            <input placeholder="Full name" value={form.fullName} onChange={e => upd('fullName', e.target.value)} required />}
          <input type="email" placeholder="Email" value={form.email} onChange={e => upd('email', e.target.value)} required />
          <input type="password" placeholder="Password (min 6)" value={form.password} onChange={e => upd('password', e.target.value)} required />
          {mode === 'register' &&
            <select value={form.role} onChange={e => upd('role', e.target.value)}>
              <option value="CANDIDATE">I'm a Candidate</option>
              <option value="RECRUITER">I'm a Recruiter</option>
            </select>}
          {error && <div className="error">{error}</div>}
          <button className="primary" disabled={busy}>{busy ? '…' : (mode === 'login' ? 'Login' : 'Create account')}</button>
        </form>
        <p className="muted small">Tip: open two browser windows — one recruiter, one candidate — to see realtime notifications.</p>
      </div>
    </div>
  );
}

function StatusBadge({ status }) {
  return <span className={'badge badge-' + status}>{status}</span>;
}

// ---------- Candidate ----------
export function CandidateView({ lastMessage }) {
  const [q, setQ] = useState('');
  const [jobs, setJobs] = useState([]);
  const [apps, setApps] = useState([]);
  const [msg, setMsg] = useState('');

  async function loadJobs() { try { const p = await api.searchJobs(q); setJobs(p.content || []); } catch (e) { setMsg(e.message); } }
  async function loadApps() { try { const p = await api.myApplications(); setApps(p.content || []); } catch { /* not fatal */ } }
  useEffect(() => { loadJobs(); loadApps(); /* eslint-disable-next-line */ }, []);

  // REALTIME: when a status-change notification arrives, refresh "My Applications" so the
  // badge updates live (same WebSocket event that popped the toast).
  useEffect(() => {
    if (lastMessage?.type === 'STATUS_CHANGE') loadApps();
    // eslint-disable-next-line
  }, [lastMessage]);

  async function apply(jobId) {
    setMsg('');
    try { await api.apply({ jobId }); setMsg('Applied!'); loadApps(); }
    catch (e) { setMsg(e.message); }
  }

  const appliedJobIds = new Set(apps.map(a => a.jobId));

  return (
    <div className="grid">
      <div className="card">
        <h2>Find jobs</h2>
        <div className="row">
          <input placeholder="Search title, location, skills…" value={q}
                 onChange={e => setQ(e.target.value)} onKeyDown={e => e.key === 'Enter' && loadJobs()} />
          <button className="primary" onClick={loadJobs}>Search</button>
        </div>
        {msg && <div className="info">{msg}</div>}
        {jobs.length === 0 && <p className="muted">No jobs found.</p>}
        {jobs.map(j => (
          <div className="job" key={j.id}>
            <div>
              <strong>{j.title}</strong> <span className="muted">· {j.location}</span>
              {j.skills && <div className="muted small">{j.skills}</div>}
              <div className="muted small">by {j.recruiterName}</div>
            </div>
            {appliedJobIds.has(j.id)
              ? <span className="muted small">✓ Applied</span>
              : <button onClick={() => apply(j.id)}>Apply</button>}
          </div>
        ))}
      </div>

      <div className="card">
        <h2>My applications</h2>
        {apps.length === 0 && <p className="muted">You haven't applied to anything yet.</p>}
        {apps.map(a => (
          <div className="job" key={a.id}>
            <div><strong>{a.jobTitle}</strong></div>
            <StatusBadge status={a.status} />
          </div>
        ))}
      </div>
    </div>
  );
}

// ---------- Recruiter ----------
const STATUSES = ['APPLIED', 'SHORTLISTED', 'INTERVIEW', 'OFFER', 'REJECTED'];

export function RecruiterView({ lastMessage }) {
  const [form, setForm] = useState({ title: '', description: '', location: '', skills: '', employmentType: 'FULL_TIME' });
  const [jobs, setJobs] = useState([]);
  const [selected, setSelected] = useState(null);
  const [applicants, setApplicants] = useState([]);
  const [msg, setMsg] = useState('');
  const upd = (k, v) => setForm({ ...form, [k]: v });

  async function loadJobs() { try { const p = await api.myJobs(); setJobs(p.content || []); } catch { /* */ } }
  useEffect(() => { loadJobs(); }, []);

  // REALTIME: if I'm viewing a job's applicants and a new candidate applies, refresh the list live.
  useEffect(() => {
    if (lastMessage?.type === 'NEW_APPLICANT' && selected) viewApplicants(selected);
    // eslint-disable-next-line
  }, [lastMessage]);

  async function post(e) {
    e.preventDefault(); setMsg('');
    try {
      await api.postJob(form);
      setMsg('Job posted ✓');
      setForm({ title: '', description: '', location: '', skills: '', employmentType: 'FULL_TIME' });
      loadJobs();
    } catch (err) { setMsg(err.message); }
  }

  async function viewApplicants(job) {
    setSelected(job);
    try { const p = await api.applicantsForJob(job.id); setApplicants(p.content || []); }
    catch { setApplicants([]); }
  }

  async function setStatus(appId, status) {
    try { await api.updateStatus(appId, status); if (selected) viewApplicants(selected); }
    catch (e) { setMsg(e.message); }
  }

  return (
    <div className="grid">
      <div className="card">
        <h2>Post a job</h2>
        <form onSubmit={post}>
          <input placeholder="Title" value={form.title} onChange={e => upd('title', e.target.value)} required />
          <textarea placeholder="Description" rows={3} value={form.description} onChange={e => upd('description', e.target.value)} required />
          <input placeholder="Location" value={form.location} onChange={e => upd('location', e.target.value)} required />
          <input placeholder="Skills (comma separated)" value={form.skills} onChange={e => upd('skills', e.target.value)} />
          {msg && <div className="info">{msg}</div>}
          <button className="primary">Post job</button>
        </form>
      </div>

      <div className="card">
        <h2>My jobs</h2>
        {jobs.length === 0 && <p className="muted">You haven't posted any jobs yet.</p>}
        {jobs.map(j => (
          <div className="job" key={j.id}>
            <div><strong>{j.title}</strong> <span className="muted">· {j.location}</span> <StatusBadge status={j.status} /></div>
            <button onClick={() => viewApplicants(j)}>Applicants</button>
          </div>
        ))}

        {selected && (
          <div className="applicants">
            <h3>Applicants for “{selected.title}”</h3>
            {applicants.length === 0 && <p className="muted">No applicants yet.</p>}
            {applicants.map(a => (
              <div className="job" key={a.id}>
                <div><strong>{a.candidateName}</strong><div className="muted small">{a.candidateEmail}</div></div>
                <select value={a.status} onChange={e => setStatus(a.id, e.target.value)}>
                  {STATUSES.map(s => <option key={s} value={s}>{s}</option>)}
                </select>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
}
