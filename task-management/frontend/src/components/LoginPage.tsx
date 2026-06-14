import React, { useState } from 'react';
import { useAppDispatch, useAppSelector } from '../hooks/useTypedRedux';
import { login, register, clearError } from '../store/authSlice';

const LoginPage: React.FC = () => {
  const dispatch = useAppDispatch();
  const { loading, error } = useAppSelector(s => s.auth);
  const [mode, setMode]       = useState<'login' | 'register'>('login');
  const [email, setEmail]     = useState('alice@example.com');
  const [password, setPass]   = useState('password');
  const [fullName, setName]   = useState('');

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (mode === 'login') {
      dispatch(login({ email, password }));
    } else {
      dispatch(register({ email, password, fullName }));
    }
  };

  const switchMode = (m: 'login' | 'register') => {
    setMode(m);
    dispatch(clearError());
    setEmail('');
    setPass('');
    setName('');
  };

  return (
    <div style={page}>
      <div style={card}>
        <h1 style={{ fontSize: '1.5rem', fontWeight: 700, marginBottom: 6 }}>✅ Task Management</h1>
        <p style={{ color: '#64748b', fontSize: '0.85rem', marginBottom: 28 }}>
          Microservices · Spring Boot · React
        </p>

        {/* Tab switcher */}
        <div style={{ display: 'flex', borderBottom: '1px solid #1e2533', marginBottom: 24 }}>
          {(['login', 'register'] as const).map(m => (
            <button key={m} onClick={() => switchMode(m)} style={{
              ...tab, ...(mode === m ? tabActive : {})
            }}>{m === 'login' ? 'Sign In' : 'Register'}</button>
          ))}
        </div>

        <form onSubmit={handleSubmit} style={{ display: 'flex', flexDirection: 'column', gap: 14 }}>
          {mode === 'register' && (
            <div>
              <label style={label}>Full Name</label>
              <input value={fullName} onChange={e => setName(e.target.value)} style={input} required />
            </div>
          )}
          <div>
            <label style={label}>Email</label>
            <input type="email" value={email} onChange={e => setEmail(e.target.value)} style={input} required />
          </div>
          <div>
            <label style={label}>Password</label>
            <input type="password" value={password} onChange={e => setPass(e.target.value)} style={input} required />
          </div>

          {error && <div style={errBox}>{error}</div>}

          <button type="submit" disabled={loading} style={btn}>
            {loading ? 'Please wait…' : mode === 'login' ? 'Sign In' : 'Create Account'}
          </button>
        </form>

        {mode === 'login' && (
          <div style={{ marginTop: 20, padding: 14, background: '#0f172a', borderRadius: 8, fontSize: '0.78rem', color: '#64748b' }}>
            <strong style={{ color: '#94a3b8' }}>Demo credentials</strong>
            <div style={{ marginTop: 6, display: 'flex', flexDirection: 'column', gap: 2 }}>
              <span>alice@example.com / password (Admin)</span>
              <span>bob@example.com / password (User)</span>
              <span>carol@example.com / password (User)</span>
            </div>
          </div>
        )}
      </div>
    </div>
  );
};

const page: React.CSSProperties = {
  minHeight: '100vh', display: 'flex', alignItems: 'center',
  justifyContent: 'center', background: '#0f1117', padding: 16,
};
const card: React.CSSProperties = {
  background: '#1a1f2e', border: '1px solid #1e2533', borderRadius: 16,
  padding: 40, width: '100%', maxWidth: 420,
};
const label: React.CSSProperties = {
  display: 'block', fontSize: '0.8rem', color: '#94a3b8', marginBottom: 5, fontWeight: 500,
};
const input: React.CSSProperties = {
  width: '100%', background: '#0f1117', border: '1px solid #1e2533', color: '#f1f5f9',
  padding: '10px 14px', borderRadius: 8, fontSize: '0.875rem', outline: 'none',
};
const btn: React.CSSProperties = {
  background: '#3b82f6', color: '#fff', border: 'none', borderRadius: 8,
  padding: '11px', fontWeight: 600, fontSize: '0.9rem', cursor: 'pointer', marginTop: 4,
};
const errBox: React.CSSProperties = {
  background: '#450a0a', border: '1px solid #7f1d1d', color: '#fca5a5',
  padding: '10px 14px', borderRadius: 8, fontSize: '0.82rem',
};
const tab: React.CSSProperties = {
  flex: 1, padding: '8px 0', background: 'none', border: 'none',
  color: '#64748b', cursor: 'pointer', fontSize: '0.875rem', fontWeight: 500,
};
const tabActive: React.CSSProperties = {
  color: '#38bdf8', borderBottom: '2px solid #38bdf8',
};

export default LoginPage;
