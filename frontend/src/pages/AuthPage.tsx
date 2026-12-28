import { useState } from 'react';
import type { SyntheticEvent } from 'react';
import { api } from '../api/client';
import { useAuth } from '../context/AuthContext';

export default function AuthPage() {
  const { login } = useAuth();
  const [isNew, setIsNew] = useState(false);
  const [name, setName] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);

  async function submit(e: SyntheticEvent) {
    e.preventDefault();
    setError('');
    setBusy(true);
    try {
      if (isNew) await api('/api/auth/register', 'POST', { name, email, password });
      await login(email, password);
    } catch (err) {
      setError((err as Error).message);
    } finally {
      setBusy(false);
    }
  }

  return (
    <div className="auth">
      <form className="panel" onSubmit={submit}>
        <h1>WorkBoard</h1>
        <p>{isNew ? 'Create your account' : 'Welcome back'}</p>
        {isNew && <input placeholder="Name" value={name} onChange={e => setName(e.target.value)} required />}
        <input type="email" placeholder="Email" value={email} onChange={e => setEmail(e.target.value)} required />
        <input type="password" placeholder="Password (8+ characters)" value={password}
          onChange={e => setPassword(e.target.value)} minLength={8} required />
        {error && <p className="error">{error}</p>}
        <button disabled={busy}>{busy ? 'Please wait…' : isNew ? 'Sign up' : 'Log in'}</button>
        <button type="button" className="link" onClick={() => { setIsNew(!isNew); setError(''); }}>
          {isNew ? 'I already have an account' : 'Create an account'}
        </button>
      </form>
    </div>
  );
}