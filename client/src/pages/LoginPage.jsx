import { useState } from 'react';

export default function LoginPage({ onLogin, onRegister }) {
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);

  async function submit(event) {
    event.preventDefault();
    setBusy(true);
    setError('');
    try {
      await onLogin(email, password);
    } catch (e) {
      setError(e.message);
      setBusy(false);
    }
  }

  return (
    <form className="gate-card" onSubmit={submit}>
      <h1>השאלת ציוד ממחסן המכללה</h1>
      <p className="lead">התחברו עם חשבון המכללה כדי להזמין ציוד או לנהל את המחסן.</p>
      <label>
        דוא"ל
        <input type="email" dir="ltr" autoComplete="username" required autoFocus
          value={email} onChange={(e) => setEmail(e.target.value)} />
      </label>
      <label>
        סיסמה
        <input type="password" dir="ltr" autoComplete="current-password" required
          value={password} onChange={(e) => setPassword(e.target.value)} />
      </label>
      {error && <p className="problem" role="alert">{error}</p>}
      <button className="button primary" disabled={busy}>{busy ? 'מתחבר…' : 'התחברות'}</button>
      <p className="switch">
        סטודנטים בלי חשבון? <button type="button" className="link" onClick={onRegister}>הרשמה</button>
      </p>
    </form>
  );
}
