CREATE TABLE IF NOT EXISTS kategori_pengecualian (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tahun_id UUID REFERENCES tahun_taksiran(id) ON DELETE CASCADE,
    nama TEXT NOT NULL,
    aktif BOOLEAN DEFAULT TRUE,
    susunan INT DEFAULT 0,
    deskripsi_ringkas TEXT,
    created_at TIMESTAMPTZ DEFAULT NOW()
);

-- Enable RLS
ALTER TABLE kategori_pengecualian ENABLE ROW LEVEL SECURITY;

-- Setup Policy
DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_policies WHERE policyname = 'Allow all for anon' AND tablename = 'kategori_pengecualian') THEN
        CREATE POLICY "Allow all for anon" ON kategori_pengecualian FOR ALL USING (true) WITH CHECK (true);
    END IF;
END $$;
