# PDD-066-B — Merkezi denetim API’si

[Özgün ortak prompt](../prompts/066-B-merkezi-denetim.md) · 2026-12-28

V40, on mevcut kaynağı merkezi_denetim görünümünde birleştirir. Kayıt taşıma ve yeni geçmiş tablosu yok. Şirket durumu, oluşturma, yönetim, paket, ayar, hesap, asansör, bakım, arıza ve abonelik hareketleri okunur. Abonelik tetikleyicisinin BAZ dışındaki görüntüleri sistem hareketi sayılır. Bir iş adımı birden fazla kaynak kaydı üretebilir. Teknik izleme verileri alınmaz.

GET /api/super-admin/islem-gecmisi ve GET /api/super-admin/islem-gecmisi/{no} güvenlik ve servis katmanlarında SUPER_ADMIN denetiminden geçer. Liste ve detay teknik şirketleri ve geliştirme şirketini dışlar. Sınırlar 93 gün, 80 arama karakteri, 100 satır, 100.000 ofset ve 20 saniyelik işlem süresidir. Zaman ve şirket indeksleri eklendi.

Kilitli hesap girişleri mevcut hesap hareketlerinde engellenen olarak kaydedilir. Eski kayıtlar geriye dönük değiştirilmez. Önem kural tabanlıdır. Engellenen işlemler, rol hareketleri ve şirket durum değişiklikleri kritiktir. Kaynak istek UUID’si varsa korelasyon alanına aktarılır. Güncel rol geçmiş rol yerine varsayılmaz. Serbest metin gerekçeleri gizlenir. Yalnızca izinli değerler aktarılır. IP alınmaz.

Maven compile başarılı. V40 uygulanmadı. SQL, yetki ve çalışma zamanı doğrulaması yapılmadı.
