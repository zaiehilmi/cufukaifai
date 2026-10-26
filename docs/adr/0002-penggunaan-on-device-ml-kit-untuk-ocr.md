# Penggunaan Google ML Kit On-Device untuk Pengesanan Teks Resit dan Slip Gaji

Bagi mengekstrak tarikh, amaun, dan nama vendor secara automatik daripada imej resit dan slip gaji,
kami memutuskan untuk menggunakan Google ML Kit Text Recognition secara peranti (on-device)
berbanding perkhidmatan Cloud AI / LLM Vision. Keputusan ini memastikan pemprosesan berjalan
serta-merta tanpa kebergantungan capaian internet, sifar kos token/API berulang, dan menjamin
privasi maklumat kewangan pengguna tidak dihantar ke pelayan pihak ketiga.

## Considered Options

- **Cloud Vision / LLM API (cth: Gemini Vision, Supabase Edge Function)**: Lebih fleksibel untuk
  membaca format resit yang rumit, namun menelan kos langganan API berterusan, memerlukan internet
  pantas, dan menimbulkan kebimbangan privasi dokumen kewangan.
- **Google ML Kit Text Recognition On-Device (Dipilih)**: Pustaka Android natif percuma, pemprosesan
  pantas di dalam peranti pengguna, dan tiada pendedahan data ke luar.
