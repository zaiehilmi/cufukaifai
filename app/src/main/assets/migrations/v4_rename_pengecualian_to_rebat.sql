ALTER TABLE kategori_pengecualian RENAME TO kategori_rebat;
ALTER TABLE resit RENAME COLUMN kategori_pengecualian_id TO kategori_rebat_id;
