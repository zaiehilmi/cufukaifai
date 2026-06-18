-- WARNING: This schema is for context only and is not meant to be run.
-- Table order and constraints may not be valid for execution.

CREATE TABLE public.tahun_taksiran (
  tarikh_akhir_tuntutan date,
  tahun integer NOT NULL UNIQUE,
  tarikh_mula date NOT NULL,
  tarikh_akhir date NOT NULL,
  tarikh_expire date NOT NULL,
  id uuid NOT NULL DEFAULT gen_random_uuid(),
  status USER-DEFINED NOT NULL DEFAULT 'draft'::tahun_status,
  created_at timestamp with time zone DEFAULT now(),
  CONSTRAINT tahun_taksiran_pkey PRIMARY KEY (id)
);
CREATE TABLE public.pekerjaan (
  tahun_id uuid NOT NULL,
  nama_majikan text NOT NULL,
  no_pendaftaran text,
  tarikh_mula date,
  tarikh_tamat date,
  id uuid NOT NULL DEFAULT gen_random_uuid(),
  created_at timestamp with time zone DEFAULT now(),
  CONSTRAINT pekerjaan_pkey PRIMARY KEY (id),
  CONSTRAINT pekerjaan_tahun_id_fkey FOREIGN KEY (tahun_id) REFERENCES public.tahun_taksiran(id)
);
CREATE TABLE public.slip_gaji (
  pekerjaan_id uuid NOT NULL,
  bulan integer NOT NULL CHECK (bulan >= 1 AND bulan <= 12),
  dokumen_url text,
  id uuid NOT NULL DEFAULT gen_random_uuid(),
  gaji_kasar numeric DEFAULT 0,
  pcb numeric DEFAULT 0,
  kwsp numeric DEFAULT 0,
  socso numeric DEFAULT 0,
  created_at timestamp with time zone DEFAULT now(),
  CONSTRAINT slip_gaji_pkey PRIMARY KEY (id),
  CONSTRAINT slip_gaji_pekerjaan_id_fkey FOREIGN KEY (pekerjaan_id) REFERENCES public.pekerjaan(id)
);
CREATE TABLE public.kategori_pelepasan (
  is_auto_claim boolean NOT NULL DEFAULT false,
  tahun_id uuid NOT NULL,
  kod text NOT NULL,
  nama text NOT NULL,
  id uuid NOT NULL DEFAULT gen_random_uuid(),
  had_maksimum numeric DEFAULT 0,
  aktif boolean DEFAULT true,
  is_custom boolean DEFAULT false,
  susunan integer DEFAULT 0,
  created_at timestamp with time zone DEFAULT now(),
  deskripsi_ringkas text,
  contoh_item ARRAY,
  CONSTRAINT kategori_pelepasan_pkey PRIMARY KEY (id),
  CONSTRAINT kategori_pelepasan_tahun_id_fkey FOREIGN KEY (tahun_id) REFERENCES public.tahun_taksiran(id)
);
CREATE TABLE public.resit (
  kategori_id uuid NOT NULL,
  tarikh date NOT NULL,
  vendor text,
  nota text,
  gambar_url text,
  id uuid NOT NULL DEFAULT gen_random_uuid(),
  amaun numeric DEFAULT 0,
  created_at timestamp with time zone DEFAULT now(),
  CONSTRAINT resit_pkey PRIMARY KEY (id),
  CONSTRAINT resit_kategori_id_fkey FOREIGN KEY (kategori_id) REFERENCES public.kategori_pelepasan(id)
);
CREATE TABLE public.ringkasan_tahunan (
  tahun_id uuid NOT NULL,
  jumlah_pendapatan numeric DEFAULT 0,
  jumlah_pcb numeric DEFAULT 0,
  jumlah_pelepasan numeric DEFAULT 0,
  cukai_kena_bayar numeric DEFAULT 0,
  lebihan_bayaran numeric DEFAULT 0,
  dikira_pada timestamp with time zone DEFAULT now(),
  CONSTRAINT ringkasan_tahunan_pkey PRIMARY KEY (tahun_id),
  CONSTRAINT ringkasan_tahunan_tahun_id_fkey FOREIGN KEY (tahun_id) REFERENCES public.tahun_taksiran(id)
);
CREATE TABLE public.pemberitahuan (
  tajuk text NOT NULL,
  sub_tajuk text,
  kandungan text NOT NULL,
  tarikh_mula date NOT NULL,
  tarikh_akhir date NOT NULL,
  id uuid NOT NULL DEFAULT gen_random_uuid(),
  jenis USER-DEFINED NOT NULL DEFAULT 'PENGUMUMAN'::jenis_pemberitahuan,
  created_at timestamp with time zone NOT NULL DEFAULT now(),
  hantar_notifikasi_sistem boolean NOT NULL DEFAULT false,
  CONSTRAINT pemberitahuan_pkey PRIMARY KEY (id)
);
-- SETUP STORAGE
-- Copy and run these commands in your Supabase SQL Editor

-- 1. Create buckets
INSERT INTO storage.buckets (id, name, public)
VALUES ('resit', 'resit', true), ('slip_gaji', 'slip_gaji', true)
ON CONFLICT (id) DO NOTHING;

-- 2. Storage Policies (Allowing anon access for personal use)
-- Policy for 'resit' bucket
CREATE POLICY "Allow public access to resit" ON storage.objects FOR SELECT USING (bucket_id = 'resit');
CREATE POLICY "Allow public insert to resit" ON storage.objects FOR INSERT WITH CHECK (bucket_id = 'resit');
CREATE POLICY "Allow public update to resit" ON storage.objects FOR UPDATE WITH CHECK (bucket_id = 'resit');
CREATE POLICY "Allow public delete to resit" ON storage.objects FOR DELETE USING (bucket_id = 'resit');

-- Policy for 'slip_gaji' bucket
CREATE POLICY "Allow public access to slip_gaji" ON storage.objects FOR SELECT USING (bucket_id = 'slip_gaji');
CREATE POLICY "Allow public insert to slip_gaji" ON storage.objects FOR INSERT WITH CHECK (bucket_id = 'slip_gaji');
CREATE POLICY "Allow public update to slip_gaji" ON storage.objects FOR UPDATE WITH CHECK (bucket_id = 'slip_gaji');
CREATE POLICY "Allow public delete to slip_gaji" ON storage.objects FOR DELETE USING (bucket_id = 'slip_gaji');
