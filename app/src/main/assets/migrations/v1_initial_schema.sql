-- 1. Create Tables
CREATE TABLE IF NOT EXISTS tahun_taksiran (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tahun INT NOT NULL UNIQUE,
    tarikh_mula DATE NOT NULL,
    tarikh_akhir DATE NOT NULL,
    tarikh_expire DATE NOT NULL,
    tarikh_akhir_tuntutan DATE,
    status TEXT NOT NULL DEFAULT 'draft',
    created_at TIMESTAMPTZ DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS kategori_pelepasan (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tahun_id UUID REFERENCES tahun_taksiran(id) ON DELETE CASCADE,
    kod TEXT NOT NULL,
    nama TEXT NOT NULL,
    had_maksimum DECIMAL DEFAULT 0.00,
    aktif BOOLEAN DEFAULT TRUE,
    is_auto_claim BOOLEAN DEFAULT FALSE,
    susunan INT DEFAULT 0,
    deskripsi_ringkas TEXT,
    contoh_item TEXT[],
    created_at TIMESTAMPTZ DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS resit (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    kategori_id UUID REFERENCES kategori_pelepasan(id) ON DELETE CASCADE,
    tarikh DATE NOT NULL,
    amaun DECIMAL DEFAULT 0.00,
    vendor TEXT,
    nota TEXT,
    gambar_url TEXT,
    created_at TIMESTAMPTZ DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS pekerjaan (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tahun_id UUID REFERENCES tahun_taksiran(id) ON DELETE CASCADE,
    nama_majikan TEXT NOT NULL,
    no_pendaftaran TEXT,
    tarikh_mula DATE,
    tarikh_tamat DATE,
    created_at TIMESTAMPTZ DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS slip_gaji (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tahun_id UUID REFERENCES tahun_taksiran(id) ON DELETE CASCADE,
    pekerjaan_id UUID REFERENCES pekerjaan(id) ON DELETE CASCADE,
    bulan INT NOT NULL,
    gaji_kasar DECIMAL DEFAULT 0.00,
    pcb DECIMAL DEFAULT 0.00,
    kwsp DECIMAL DEFAULT 0.00,
    socso DECIMAL DEFAULT 0.00,
    dokumen_url TEXT,
    created_at TIMESTAMPTZ DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS pemberitahuan (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tajuk TEXT NOT NULL,
    sub_tajuk TEXT,
    kandungan TEXT NOT NULL,
    tarikh_mula DATE NOT NULL,
    tarikh_akhir DATE NOT NULL,
    jenis TEXT NOT NULL DEFAULT 'PENGUMUMAN',
    hantar_notifikasi_sistem BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMPTZ DEFAULT NOW()
);

-- 2. Enable RLS and Setup Policies
-- Kita buat function bantuan untuk kurangkan redundancy
DO $$
DECLARE
    t text;
    tables text[] := ARRAY['tahun_taksiran', 'kategori_pelepasan', 'resit', 'pekerjaan', 'slip_gaji', 'pemberitahuan'];
BEGIN
    FOREACH t IN ARRAY tables LOOP
        -- Enable RLS
        EXECUTE format('ALTER TABLE %I ENABLE ROW LEVEL SECURITY', t);

        -- Drop policy if exists (supaya tak error kalau run balik)
        EXECUTE format('DROP POLICY IF EXISTS "Allow all for anon" ON %I', t);

        -- Create policy (Benarkan anon key buat semua benda: SELECT, INSERT, UPDATE, DELETE)
        EXECUTE format('CREATE POLICY "Allow all for anon" ON %I FOR ALL USING (true) WITH CHECK (true)', t);
    END LOOP;
END $$;

-- 3. Setup Storage Buckets
INSERT INTO storage.buckets (id, name, public)
VALUES ('resit', 'resit', true), ('slip_gaji', 'slip_gaji', true)
ON CONFLICT (id) DO NOTHING;

-- 3. Setup Storage Policies
-- Policies for 'resit' bucket
DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_policies WHERE policyname = 'Allow public access to resit') THEN
        CREATE POLICY "Allow public access to resit" ON storage.objects FOR SELECT USING (bucket_id = 'resit');
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_policies WHERE policyname = 'Allow public insert to resit') THEN
        CREATE POLICY "Allow public insert to resit" ON storage.objects FOR INSERT WITH CHECK (bucket_id = 'resit');
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_policies WHERE policyname = 'Allow public update to resit') THEN
        CREATE POLICY "Allow public update to resit" ON storage.objects FOR UPDATE WITH CHECK (bucket_id = 'resit');
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_policies WHERE policyname = 'Allow public delete to resit') THEN
        CREATE POLICY "Allow public delete to resit" ON storage.objects FOR DELETE USING (bucket_id = 'resit');
    END IF;
END
$$;

-- Policies for 'slip_gaji' bucket
DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_policies WHERE policyname = 'Allow public access to slip_gaji') THEN
        CREATE POLICY "Allow public access to slip_gaji" ON storage.objects FOR SELECT USING (bucket_id = 'slip_gaji');
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_policies WHERE policyname = 'Allow public insert to slip_gaji') THEN
        CREATE POLICY "Allow public insert to slip_gaji" ON storage.objects FOR INSERT WITH CHECK (bucket_id = 'slip_gaji');
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_policies WHERE policyname = 'Allow public update to slip_gaji') THEN
        CREATE POLICY "Allow public update to slip_gaji" ON storage.objects FOR UPDATE WITH CHECK (bucket_id = 'slip_gaji');
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_policies WHERE policyname = 'Allow public delete to slip_gaji') THEN
        CREATE POLICY "Allow public delete to slip_gaji" ON storage.objects FOR DELETE USING (bucket_id = 'slip_gaji');
    END IF;
END
$$;
