---
trigger: model_decision
description: Peraturan wajib sebelum menjalankan git commit — mesti melalui semakan ponytail-review terlebih dahulu.
---

# Semakan Ponytail Sebelum Commit

- Sebelum menjalankan sebarang arahan `git commit`, **mesti** baca dan ikuti skill `ponytail-review` (`.agents/skills/ponytail-review/SKILL.md`) untuk menyemak semua perubahan yang bakal dikomit (`git diff --cached` atau perubahan belum dikomit).
- Jika terdapat dapatan **Must fix**, baiki isu tersebut dahulu sebelum membuat komit.
- Jika tiada dapatan kritikal (`Looks good. Ship.`), barulah teruskan dengan `git commit`.
