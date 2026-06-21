-- Tambah column kategori_pengecualian_id ke table resit
ALTER TABLE resit
ADD COLUMN kategori_pengecualian_id UUID REFERENCES kategori_pengecualian(id) ON DELETE CASCADE;

-- Jadikan kategori_id nullable sebab resit boleh jadi pelepasan ATAU pengecualian
ALTER TABLE resit
ALTER COLUMN kategori_id DROP NOT NULL;
