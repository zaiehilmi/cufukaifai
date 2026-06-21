CREATE TABLE IF NOT EXISTS kategori_pengecualian (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tahun_id UUID REFERENCES tahun_taksiran(id) ON DELETE CASCADE,
    nama TEXT NOT NULL,
    aktif BOOLEAN DEFAULT TRUE,
    susunan INT DEFAULT 0,
    deskripsi_ringkas TEXT,
    created_at TIMESTAMPTZ DEFAULT NOW()
);
