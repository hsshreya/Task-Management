import { createSlice, createAsyncThunk } from '@reduxjs/toolkit';
import { AuthResponse } from '../types';

interface AuthState {
  token: string | null;
  user: Omit<AuthResponse, 'token' | 'expiresIn'> | null;
  loading: boolean;
  error: string | null;
}

const stored = (() => {
  try {
    const t = localStorage.getItem('tm_token');
    const u = localStorage.getItem('tm_user');
    return { token: t, user: u ? JSON.parse(u) : null };
  } catch { return { token: null, user: null }; }
})();

const initialState: AuthState = {
  token: stored.token,
  user:  stored.user,
  loading: false,
  error: null,
};

export const login = createAsyncThunk(
  'auth/login',
  async (creds: { email: string; password: string }, { rejectWithValue }) => {
    const res = await fetch('/api/auth/login', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(creds),
    });
    if (!res.ok) return rejectWithValue('Invalid email or password');
    return res.json() as Promise<AuthResponse>;
  }
);

export const register = createAsyncThunk(
  'auth/register',
  async (data: { email: string; password: string; fullName: string }, { rejectWithValue }) => {
    const res = await fetch('/api/auth/register', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(data),
    });
    if (!res.ok) {
      const err = await res.json().catch(() => ({}));
      return rejectWithValue((err as { message?: string }).message ?? 'Registration failed');
    }
    return res.json() as Promise<AuthResponse>;
  }
);

const authSlice = createSlice({
  name: 'auth',
  initialState,
  reducers: {
    logout(state) {
      state.token = null;
      state.user  = null;
      localStorage.removeItem('tm_token');
      localStorage.removeItem('tm_user');
    },
    clearError(state) { state.error = null; },
  },
  extraReducers: (builder) => {
    const handleAuth = (state: AuthState, action: { payload: AuthResponse }) => {
      const { token, expiresIn: _exp, ...user } = action.payload;
      state.loading = false;
      state.token   = token;
      state.user    = user;
      state.error   = null;
      localStorage.setItem('tm_token', token);
      localStorage.setItem('tm_user', JSON.stringify(user));
    };
    builder
      .addCase(login.pending,    (s) => { s.loading = true;  s.error = null; })
      .addCase(login.fulfilled,  handleAuth)
      .addCase(login.rejected,   (s, a) => { s.loading = false; s.error = a.payload as string; })
      .addCase(register.pending,   (s) => { s.loading = true;  s.error = null; })
      .addCase(register.fulfilled, handleAuth)
      .addCase(register.rejected,  (s, a) => { s.loading = false; s.error = a.payload as string; });
  },
});

export const { logout, clearError } = authSlice.actions;
export default authSlice.reducer;
