# PDD-066-F — Denetim güvenliği ve bütünlüğü

[Özgün ortak prompt](../prompts/066-F-denetim-butunlugu.md) · 2026-12-28

V42, V40/V41 merkezi görünümündeki kayıtlar için SHA-256 özeti saklar. Geçmiş kayıtların güven başlangıcı geçiş anıdır. Kaynak geçmişlerini ve özetleri tetikleyiciler korur. Veritabanı sahibi yetkileriyle yapılan müdahalelere karşı bağımsız bir güven kaynağı yoktur.

Liste isteği seçilen şirketin tüm dönemlerini kontrol eder. Eksik, fazladan veya değişmiş kayıtlar uyuşmazlık sayılır. Detay değerleri izin listesiyle sınırlıdır. Audit Log için süre veya otomatik arşiv tanımı yoktur. V42 olmadan kontrol pasiftir.

Backend compile ve frontend build başarılı. Vite 500 kB uyarısı sürüyor. V42 uygulanmadı. Test ve çalışma zamanı doğrulaması yapılmadı.
