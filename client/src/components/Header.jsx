import { ROLE } from '../format.js';

export default function Header({ user, onLogout }) {
  return (
    <header className="topbar">
      <strong className="brand">מחסן המכללה</strong>
      <span className="who">{user.fullName} · {ROLE[user.role]}</span>
      <button type="button" className="button on-dark" onClick={onLogout}>התנתקות</button>
    </header>
  );
}
