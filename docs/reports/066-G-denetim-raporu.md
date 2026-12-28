# PDD-066-G — Denetim raporları

[Özgün ortak prompt](../prompts/066-G-denetim-raporu.md) · 2026-12-28

SUPER_ADMIN için ArizaAktarimi üzerinden Excel, CSV ve PDF eklendi. Listeyle aynı filtre ve sıralama kullanılır. Arama metni çıktıda gizlenir. Rapor numarası, zaman, yönetici kimliği, filtreler ve toplam eklenir.

93 gün ve 1.000 kayıt sınırı uygulanır. Tekil istek kimliği aynı isteğin tekrar kaydedilmesini önler. RPR olayı dosya üretimiyle aynı işlemde kaydedilir. V42 olmadan aktarım pasiftir.

Backend compile ve frontend build başarılı. Vite 500 kB uyarısı sürüyor. V42 uygulanmadı. Test ve çalışma zamanı doğrulaması yapılmadı.
