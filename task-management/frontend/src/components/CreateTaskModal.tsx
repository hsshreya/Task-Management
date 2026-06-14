import React, { useState } from 'react';
import { useAppDispatch, useAppSelector } from '../hooks/useTypedRedux';
import { createTask } from '../store/tasksSlice';
import { Priority } from '../types';

interface Props {
  onClose: () => void;
}

const CreateTaskModal: React.FC<Props> = ({ onClose }) => {
  const dispatch = useAppDispatch();
  const saving   = useAppSelector(s => s.tasks.saving);

  const [title,    setTitle]    = useState('');
  const [desc,     setDesc]     = useState('');
  const [priority, setPriority] = useState<Priority>('MEDIUM');
  const [assignee, setAssignee] = useState('');
  const [dueDate,  setDueDate]  = useState('');

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    const result = await dispatch(createTask({
      title,
      description: desc || undefined,
      priority,
      assigneeName: assignee || undefined,
      dueDate:      dueDate || undefined,
    }));
    if (createTask.fulfilled.match(result)) onClose();
  };

  return (
    <div style={overlay} onClick={e => e.target === e.currentTarget && onClose()}>
      <div style={modal}>
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 24 }}>
          <h2 style={{ fontSize: '1.1rem', fontWeight: 700 }}>New Task</h2>
          <button onClick={onClose} style={closeBtn}>✕</button>
        </div>

        <form onSubmit={handleSubmit} style={{ display: 'flex', flexDirection: 'column', gap: 16 }}>
          <div>
            <label style={label}>Title *</label>
            <input value={title} onChange={e => setTitle(e.target.value)}
              style={input} placeholder="What needs to be done?" required />
          </div>

          <div>
            <label style={label}>Description</label>
            <textarea value={desc} onChange={e => setDesc(e.target.value)}
              style={{ ...input, minHeight: 80, resize: 'vertical' }}
              placeholder="Optional details…" />
          </div>

          <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 12 }}>
            <div>
              <label style={label}>Priority</label>
              <select value={priority} onChange={e => setPriority(e.target.value as Priority)} style={input}>
                <option value="LOW">Low</option>
                <option value="MEDIUM">Medium</option>
                <option value="HIGH">High</option>
                <option value="URGENT">Urgent</option>
              </select>
            </div>
            <div>
              <label style={label}>Due Date</label>
              <input type="date" value={dueDate} onChange={e => setDueDate(e.target.value)} style={input} />
            </div>
          </div>

          <div>
            <label style={label}>Assignee Name</label>
            <input value={assignee} onChange={e => setAssignee(e.target.value)}
              style={input} placeholder="e.g. Bob Smith" />
          </div>

          <div style={{ display: 'flex', gap: 10, justifyContent: 'flex-end', marginTop: 8 }}>
            <button type="button" onClick={onClose} style={cancelBtn}>Cancel</button>
            <button type="submit" disabled={saving || !title.trim()} style={submitBtn}>
              {saving ? 'Creating…' : 'Create Task'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};

const overlay: React.CSSProperties = {
  position: 'fixed', inset: 0, background: 'rgba(0,0,0,0.7)',
  display: 'flex', alignItems: 'center', justifyContent: 'center', zIndex: 100, padding: 16,
};
const modal: React.CSSProperties = {
  background: '#1a1f2e', border: '1px solid #1e2533', borderRadius: 16,
  padding: 28, width: '100%', maxWidth: 520,
};
const label: React.CSSProperties = {
  display: 'block', fontSize: '0.8rem', color: '#94a3b8', marginBottom: 5, fontWeight: 500,
};
const input: React.CSSProperties = {
  width: '100%', background: '#0f1117', border: '1px solid #1e2533', color: '#f1f5f9',
  padding: '9px 12px', borderRadius: 8, fontSize: '0.875rem', outline: 'none',
};
const closeBtn: React.CSSProperties = {
  background: 'none', border: 'none', color: '#64748b', cursor: 'pointer', fontSize: '1rem',
};
const cancelBtn: React.CSSProperties = {
  background: 'none', border: '1px solid #1e2533', color: '#94a3b8',
  padding: '8px 18px', borderRadius: 8, cursor: 'pointer',
};
const submitBtn: React.CSSProperties = {
  background: '#3b82f6', color: '#fff', border: 'none',
  padding: '8px 20px', borderRadius: 8, fontWeight: 600, cursor: 'pointer',
};

export default CreateTaskModal;
