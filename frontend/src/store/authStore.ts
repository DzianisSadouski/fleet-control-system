import { create } from 'zustand';
import { api } from '../api/client';
import type { AuthResponse, User } from '../types';

type AuthState = {
  user: User | null;
  accessToken: string | null;
  refreshToken: string | null;
  isAuthenticated: boolean;
  hydrate: () => void;
  login: (email: string, password: string) => Promise<void>;
  logout: () => void;
};

export const useAuthStore = create<AuthState>((set) => ({
  user: null,
  accessToken: null,
  refreshToken: null,
  isAuthenticated: false,
  hydrate: () => {
    const accessToken = localStorage.getItem('fleet_access_token');
    const refreshToken = localStorage.getItem('fleet_refresh_token');
    const userRaw = localStorage.getItem('fleet_user');
    set({
      accessToken,
      refreshToken,
      user: userRaw ? JSON.parse(userRaw) : null,
      isAuthenticated: Boolean(accessToken)
    });
  },
  login: async (email, password) => {
    const { data } = await api.post<AuthResponse>('/auth/login', { email, password });
    localStorage.setItem('fleet_access_token', data.accessToken);
    localStorage.setItem('fleet_refresh_token', data.refreshToken);
    localStorage.setItem('fleet_user', JSON.stringify(data.user));
    set({ user: data.user, accessToken: data.accessToken, refreshToken: data.refreshToken, isAuthenticated: true });
  },
  logout: () => {
    localStorage.removeItem('fleet_access_token');
    localStorage.removeItem('fleet_refresh_token');
    localStorage.removeItem('fleet_user');
    set({ user: null, accessToken: null, refreshToken: null, isAuthenticated: false });
  }
}));
