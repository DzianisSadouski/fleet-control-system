import { FormEvent, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { apiError } from '../api/client';
import { useAuthStore } from '../store/authStore';

export function LoginPage() {
  const login = useAuthStore((state) => state.login);
  const navigate = useNavigate();
  const [email, setEmail] = useState('admin@fleet.local');
  const [password, setPassword] = useState('admin123');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  async function submit(event: FormEvent) {
    event.preventDefault();
    setError('');
    setLoading(true);
    try {
      await login(email, password);
      navigate('/');
    } catch (err) {
      setError(apiError(err));
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="login-page">
      <form className="login-card" onSubmit={submit}>
        <div className="brand login-brand"><div className="brand-mark">FC</div><div><b>Fleet Control</b><span>Курсовой проект РИС</span></div></div>
        <h1>Вход в систему</h1>
        <p>Демо: admin@fleet.local / admin123</p>
        <label>Email<input value={email} onChange={(e) => setEmail(e.target.value)} /></label>
        <label>Пароль<input type="password" value={password} onChange={(e) => setPassword(e.target.value)} /></label>
        {error && <div className="error">{error}</div>}
        <button disabled={loading}>{loading ? 'Вход...' : 'Войти'}</button>
      </form>
    </div>
  );
}
