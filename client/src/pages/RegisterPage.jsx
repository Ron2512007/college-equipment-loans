import { useState } from 'react';

export default function RegisterPage({ onRegister, onBack }) {
  const [form, setForm] = useState({ fullName: '', nationalId: '', email: '', password: '' });
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);

  const change = (event) => setForm({ ...form, [event.target.name]: event.target.value });

  async function submit(event) {
    event.preventDefault();
    setBusy(true);
    setError('');
    try {
      await onRegister(form);
    } catch (e) {
      setError(e.message);
      setBusy(false);
    }
  }

  return (
    <form className="gate-card" onSubmit={submit}>
      <h1>הרשמת סטודנט</h1>
      <label>
        שם מלא
        <input name="fullName" autoComplete="name" required maxLength={100} autoFocus
          value={form.fullName} onChange={change} />
      </label>
      <label>
        תעודת זהות (9 ספרות)
        <input name="nationalId" dir="ltr" inputMode="numeric" required pattern="[0-9]{9}" maxLength={9}
          title="9 ספרות" value={form.nationalId} onChange={change} />
      </label>
      <label>
        דוא"ל של המכללה
        <input name="email" type="email" dir="ltr" autoComplete="username" required
          placeholder="name@student.college.ac.il" value={form.email} onChange={change} />
      </label>
      <label>
        סיסמה (לפחות 8 תווים)
        <input name="password" type="password" dir="ltr" autoComplete="new-password" required minLength={8} maxLength={64}
          value={form.password} onChange={change} />
      </label>
      {error && <p className="problem" role="alert">{error}</p>}
      <button className="button primary" disabled={busy}>{busy ? 'נרשם…' : 'הרשמה'}</button>
      <p className="switch">
        כבר יש חשבון? <button type="button" className="link" onClick={onBack}>התחברות</button>
      </p>
    </form>
  );
}
