import React, { useState, useRef } from 'react';
import { useAppSelector } from '../hooks/useTypedRedux';
import { UploadResponse } from '../types';

interface Props {
  taskId: string;
}

const FileUpload: React.FC<Props> = ({ taskId }) => {
  const token = useAppSelector(s => s.auth.token);
  const [uploading, setUploading]   = useState(false);
  const [uploaded,  setUploaded]    = useState<UploadResponse[]>([]);
  const [error,     setError]       = useState<string | null>(null);
  const inputRef = useRef<HTMLInputElement>(null);

  const handleFile = async (file: File) => {
    setUploading(true);
    setError(null);
    try {
      const form = new FormData();
      form.append('file',   file);
      form.append('taskId', taskId);

      const res = await fetch('/api/files/upload', {
        method: 'POST',
        headers: { Authorization: `Bearer ${token}` },
        body: form,
      });

      if (!res.ok) throw new Error('Upload failed');
      const data: UploadResponse = await res.json();
      setUploaded(prev => [...prev, data]);
    } catch (e) {
      setError('Upload failed. Max file size is 50 MB.');
    } finally {
      setUploading(false);
    }
  };

  const handleDrop = (e: React.DragEvent) => {
    e.preventDefault();
    const file = e.dataTransfer.files[0];
    if (file) handleFile(file);
  };

  const fmt = (bytes: number) =>
    bytes < 1024 * 1024
      ? `${(bytes / 1024).toFixed(1)} KB`
      : `${(bytes / (1024 * 1024)).toFixed(1)} MB`;

  return (
    <div style={{ marginTop: 12 }}>
      {/* Drop zone */}
      <div
        onDrop={handleDrop}
        onDragOver={e => e.preventDefault()}
        onClick={() => inputRef.current?.click()}
        style={dropZone}
      >
        <input
          ref={inputRef}
          type="file"
          style={{ display: 'none' }}
          onChange={e => e.target.files?.[0] && handleFile(e.target.files[0])}
        />
        {uploading
          ? <span style={{ color: '#38bdf8' }}>Uploading…</span>
          : <span style={{ color: '#64748b', fontSize: '0.82rem' }}>
              📎 Drop a file here or click to upload
            </span>
        }
      </div>

      {error && (
        <div style={{ color: '#f87171', fontSize: '0.78rem', marginTop: 6 }}>{error}</div>
      )}

      {/* Uploaded files list */}
      {uploaded.length > 0 && (
        <div style={{ marginTop: 10, display: 'flex', flexDirection: 'column', gap: 6 }}>
          {uploaded.map(f => (
            <div key={f.fileId} style={fileRow}>
              <span style={{ color: '#94a3b8', fontSize: '0.82rem' }}>📄 {f.originalName}</span>
              <div style={{ display: 'flex', gap: 10, alignItems: 'center' }}>
                <span style={{ color: '#64748b', fontSize: '0.75rem' }}>{fmt(f.sizeBytes)}</span>
                <a
                  href={f.downloadUrl}
                  download={f.originalName}
                  style={{ color: '#38bdf8', fontSize: '0.75rem', textDecoration: 'none' }}
                >↓ Download</a>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
};

const dropZone: React.CSSProperties = {
  border: '1px dashed #1e2533', borderRadius: 8, padding: '16px 20px',
  cursor: 'pointer', textAlign: 'center', background: '#0f1117',
};
const fileRow: React.CSSProperties = {
  display: 'flex', justifyContent: 'space-between', alignItems: 'center',
  background: '#0f1117', border: '1px solid #1e2533', borderRadius: 6, padding: '6px 12px',
};

export default FileUpload;
