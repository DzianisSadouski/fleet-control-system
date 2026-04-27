import { FormEvent, useState } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { api, apiError } from '../api/client';
import { PageHeader } from '../components/PageHeader';
import type { PageResponse, RoleName, User } from '../types';

type UserForm = {
  email: string;
  fullName: string;
  password: string;
  role: RoleName;
  active: boolean;
};

const roles: RoleName[] = ['ROLE_ADMIN', 'ROLE_DISPATCHER', 'ROLE_ANALYST', 'ROLE_DRIVER'];
const emptyUserForm: UserForm = { email: '', fullName: '', password: '', role: 'ROLE_DISPATCHER', active: true };

export function UsersPage() {
  const queryClient = useQueryClient();
  const [q, setQ] = useState('');
  const [role, setRole] = useState('');
  const [active, setActive] = useState('');
  const [editingId, setEditingId] = useState<number | null>(null);
  const [form, setForm] = useState<UserForm>(emptyUserForm);
  const [error, setError] = useState('');

  const { data } = useQuery({
    queryKey: ['users', q, role, active],
    queryFn: async () => (await api.get<PageResponse<User>>('/users', { params: { q, role: role || undefined, active: active || undefined, size: 50 } })).data
  });

  const save = useMutation({
    mutationFn: async () => {
      const payload = { ...form, password: form.password || null };
      return editingId ? (await api.put(`/users/${editingId}`, payload)).data : (await api.post('/users', payload)).data;
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['users'] });
      setForm(emptyUserForm);
      setEditingId(null);
      setError('');
    },
    onError: (err) => setError(apiError(err))
  });

  const deactivate = useMutation({
    mutationFn: async (id: number) => (await api.delete(`/users/${id}`)).data,
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['users'] }),
    onError: (err) => setError(apiError(err))
  });

  function submit(event: FormEvent) {
    event.preventDefault();
    save.mutate();
  }

  function edit(user: User) {
    setEditingId(user.id);
    setForm({ email: user.email, fullName: user.fullName, password: '', role: user.role as RoleName, active: user.active });
    setError('');
  }

  function cancelEdit() {
    setEditingId(null);
    setForm(emptyUserForm);
    setError('');
  }

  return (
    <>
      <PageHeader title="Пользователи" description="Администрирование учетных записей, ролей RBAC и активности пользователей." />
      <section className="two-column wide-form">
        <div className="card">
          <div className="toolbar">
            <input placeholder="Поиск по email или ФИО" value={q} onChange={(e) => setQ(e.target.value)} />
            <select value={role} onChange={(e) => setRole(e.target.value)}>
              <option value="">Все роли</option>
              {roles.map((item) => <option key={item} value={item}>{item}</option>)}
            </select>
            <select value={active} onChange={(e) => setActive(e.target.value)}>
              <option value="">Все</option><option value="true">Активные</option><option value="false">Отключенные</option>
            </select>
          </div>
          <div className="table-wrap">
            <table>
              <thead><tr><th>Email</th><th>ФИО</th><th>Роль</th><th>Активность</th><th></th></tr></thead>
              <tbody>{data?.content.map((user) => <tr key={user.id}>
                <td><b>{user.email}</b></td>
                <td>{user.fullName}</td>
                <td><span className="badge">{user.role}</span></td>
                <td>{user.active ? <span className="status-ok">Активен</span> : <span className="status-off">Отключен</span>}</td>
                <td className="row-actions">
                  <button className="secondary" onClick={() => edit(user)}>Редактировать</button>
                  <button className="danger" onClick={() => window.confirm('Деактивировать пользователя?') && deactivate.mutate(user.id)}>Деактивировать</button>
                </td>
              </tr>)}</tbody>
            </table>
          </div>
        </div>
        <form className="card form-card" onSubmit={submit}>
          <h2>{editingId ? 'Редактирование пользователя' : 'Новый пользователь'}</h2>
          {error && <div className="error">{error}</div>}
          <label>Email<input type="email" value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} required /></label>
          <label>ФИО<input value={form.fullName} onChange={(e) => setForm({ ...form, fullName: e.target.value })} required /></label>
          <label>{editingId ? 'Новый пароль, если нужно' : 'Пароль'}<input type="password" minLength={6} value={form.password} onChange={(e) => setForm({ ...form, password: e.target.value })} required={!editingId} /></label>
          <label>Роль<select value={form.role} onChange={(e) => setForm({ ...form, role: e.target.value as RoleName })}>{roles.map((item) => <option key={item} value={item}>{item}</option>)}</select></label>
          <label className="checkbox-label"><input type="checkbox" checked={form.active} onChange={(e) => setForm({ ...form, active: e.target.checked })} /> Активен</label>
          <div className="form-actions">
            <button disabled={save.isPending}>{editingId ? 'Сохранить' : 'Добавить'}</button>
            {editingId && <button type="button" className="secondary" onClick={cancelEdit}>Отмена</button>}
          </div>
        </form>
      </section>
    </>
  );
}
