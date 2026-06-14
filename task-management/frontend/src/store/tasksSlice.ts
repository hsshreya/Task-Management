import { createSlice, createAsyncThunk, PayloadAction } from '@reduxjs/toolkit';
import { Task, CreateTaskRequest, UpdateTaskRequest } from '../types';
import { RootState } from './index';

interface TasksState {
  items: Task[];
  loading: boolean;
  saving: boolean;
  error: string | null;
  filter: { status: string; search: string };
}

const initialState: TasksState = {
  items:   [],
  loading: false,
  saving:  false,
  error:   null,
  filter:  { status: '', search: '' },
};

const authHeader = (token: string) => ({
  'Content-Type': 'application/json',
  Authorization: `Bearer ${token}`,
});

export const fetchTasks = createAsyncThunk(
  'tasks/fetchAll',
  async (params: { status?: string; assigneeId?: string } = {}, { getState }) => {
    const token = (getState() as RootState).auth.token!;
    const qs = new URLSearchParams(
      Object.fromEntries(Object.entries(params).filter(([, v]) => v))
    ).toString();
    const res = await fetch(`/api/tasks${qs ? '?' + qs : ''}`, { headers: authHeader(token) });
    if (!res.ok) throw new Error('Failed to fetch tasks');
    return res.json() as Promise<Task[]>;
  }
);

export const createTask = createAsyncThunk(
  'tasks/create',
  async (data: CreateTaskRequest, { getState, rejectWithValue }) => {
    const token = (getState() as RootState).auth.token!;
    const res = await fetch('/api/tasks', {
      method: 'POST',
      headers: authHeader(token),
      body: JSON.stringify(data),
    });
    if (!res.ok) return rejectWithValue('Failed to create task');
    return res.json() as Promise<Task>;
  }
);

export const updateTask = createAsyncThunk(
  'tasks/update',
  async ({ id, data }: { id: string; data: UpdateTaskRequest }, { getState, rejectWithValue }) => {
    const token = (getState() as RootState).auth.token!;
    const res = await fetch(`/api/tasks/${id}`, {
      method: 'PUT',
      headers: authHeader(token),
      body: JSON.stringify(data),
    });
    if (!res.ok) return rejectWithValue('Failed to update task');
    return res.json() as Promise<Task>;
  }
);

export const deleteTask = createAsyncThunk(
  'tasks/delete',
  async (id: string, { getState }) => {
    const token = (getState() as RootState).auth.token!;
    await fetch(`/api/tasks/${id}`, {
      method: 'DELETE',
      headers: { Authorization: `Bearer ${token}` },
    });
    return id;
  }
);

const tasksSlice = createSlice({
  name: 'tasks',
  initialState,
  reducers: {
    setFilter(state, action: PayloadAction<Partial<TasksState['filter']>>) {
      state.filter = { ...state.filter, ...action.payload };
    },
    clearError(state) { state.error = null; },
  },
  extraReducers: (builder) => {
    builder
      .addCase(fetchTasks.pending,    (s) => { s.loading = true;  s.error = null; })
      .addCase(fetchTasks.fulfilled,  (s, a) => { s.loading = false; s.items = a.payload; })
      .addCase(fetchTasks.rejected,   (s, a) => { s.loading = false; s.error = a.error.message ?? null; })

      .addCase(createTask.pending,    (s) => { s.saving = true;  s.error = null; })
      .addCase(createTask.fulfilled,  (s, a) => { s.saving = false; s.items.unshift(a.payload); })
      .addCase(createTask.rejected,   (s, a) => { s.saving = false; s.error = a.payload as string; })

      .addCase(updateTask.pending,    (s) => { s.saving = true; })
      .addCase(updateTask.fulfilled,  (s, a) => {
        s.saving = false;
        const idx = s.items.findIndex(t => t.id === a.payload.id);
        if (idx !== -1) s.items[idx] = a.payload;
      })
      .addCase(updateTask.rejected,   (s, a) => { s.saving = false; s.error = a.payload as string; })

      .addCase(deleteTask.fulfilled,  (s, a) => {
        s.items = s.items.filter(t => t.id !== a.payload);
      });
  },
});

export const { setFilter, clearError } = tasksSlice.actions;
export default tasksSlice.reducer;
