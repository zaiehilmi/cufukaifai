---
trigger: model_decision
description: Peraturan wajib apabila memasang skill, MCP server, atau sebarang pakej ejen — sentiasa utamakan guna APM (`apm`).
---

# Utamakan APM Untuk Pemasangan Skill & MCP

- Untuk sebarang pemasangan **skill**, **MCP server**, **LSP**, atau apa-apa pakej yang disokong oleh **APM (Agent Package Manager)**, **mesti utamakan guna `apm`** berbanding alat lain (seperti `npx skills add` atau salin manual).
- Contoh arahan:
  - Skill: `apm install <owner/repo> --skill <nama-skill>`
  - MCP: `apm mcp install <nama-mcp>`
- Pastikan perubahan direkodkan dalam `apm.yml` dan dikunci dalam `apm.lock.yaml`.
- Jika `apm` memerlukan input interaktif (contohnya API token / environment variable), jangan langkau guna cara lain — hentikan dan beritahu pengguna arahan `apm` untuk dijalankan sendiri.
- Hanya guna kaedah alternatif jika disahkan `apm` tidak menyokong pakej tersebut dan selepas mendapat persetujuan pengguna.
