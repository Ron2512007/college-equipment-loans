import { useCallback, useEffect, useState } from 'react';
import { api, setSessionEndedHandler } from './api.js';
import Header from './components/Header.jsx';
import Toast from './components/Toast.jsx';
import LoginPage from './pages/LoginPage.jsx';
import ManagerPage from './pages/ManagerPage.jsx';
import RegisterPage from './pages/RegisterPage.jsx';
import StudentPage from './pages/StudentPage.jsx';

export default function App() {
  const [user, setUser] = useState(null);
  const [checking, setChecking] = useState(true);
  const [registering, setRegistering] = useState(false);
  const [toast, setToast] = useState(null);

  const notify = useCallback((text, isError = false) => setToast({ text, isError, key: Date.now() }), []);

  // Is someone already logged in? This request also brings the CSRF token that the login needs.
  useEffect(() => {
    setSessionEndedHandler(() => setUser(null));
    api.me()
      .then(setUser)
      .catch((e) => notify(e.message, true))
      .finally(() => setChecking(false));
  }, [notify]);

  async function login(email, password) {
    await api.login(email, password);
    setUser(await api.me());
  }

  async function logout() {
    try {
      await api.logout();
      setUser(null);
      await api.me(); // a fresh CSRF token for the next login
    } catch (e) {
      notify(e.message, true);
    }
  }

  async function register(form) {
    await api.register(form);
    await login(form.email, form.password);
    setRegistering(false);
  }

  if (checking) return <p className="empty">טוען…</p>;

  let page;
  if (!user) {
    page = registering
      ? <RegisterPage onRegister={register} onBack={() => setRegistering(false)} />
      : <LoginPage onLogin={login} onRegister={() => setRegistering(true)} />;
  } else if (user.role === 'STUDENT') {
    page = <StudentPage notify={notify} />;
  } else {
    page = <ManagerPage isAdmin={user.role === 'ADMIN'} notify={notify} />;
  }

  return (
    <>
      {user && <Header user={user} onLogout={logout} />}
      <main className={user ? 'page' : 'gate'}>{page}</main>
      <Toast toast={toast} onDone={() => setToast(null)} />
    </>
  );
}
