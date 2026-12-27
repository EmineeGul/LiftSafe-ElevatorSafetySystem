# PDD-062-G · Abonelik ve talep işlemleri

2026-12-27 · [Özgün F/G promptu](../prompts/062-G-abonelik-islemleri.md)

İşlemler `POST /api/super-admin/sirketler/abonelikler/ABN-{no}/islem` üzerinden yürür. SUPER_ADMIN kontrolü, şirket kapsamı, kendi şirketine müdahale engeli, seri hale getirilebilir transaction, satır kilidi ve sürüm denetimi kullanılır. Şirket ve ödeme durumları değiştirilmez.

Paket sıralaması tanımlı olmadığından yükseltme ve düşürme yönü aynı dönemdeki hedef liste fiyatı ile sözleşmenin indirim öncesi fiyatına göre belirlenir. Eşit fiyatlı geçiş sunulmaz. Hedef paket kotaları mevcut kullanımın altında olamaz. Mevcut sözleşme indirimi korunur. Güvenlik ve Audit Log zorunlu kalır.

Aktif sözleşme mevcut bitişten, süresi dolmuş sözleşme bugünden itibaren bir dönem yenilenir. Uzatma bitişi değiştirir. Otomatik yenileme tercihi kaydedilir. Zamanlanmış iş veya tahsilat eklenmedi. Askı, yeniden etkinleştirme ve iptal teknik geçmişi silmez.

Paket değişimi, özel kota ve uzatma doğrudan uygulanabilir veya onaya gönderilebilir. Talebin onay, ret ve uygulaması ayrı işlemlerdir. Uygulama sırasında onaylanan sürümler ve kaynak kullanımı yeniden denetlenir. V34 öncesinde hedefi veya onay sürümü kaydedilmemiş talepler yeniden oluşturulmalıdır.

F/G ortak doğrulamasında Maven compile (129 kaynak) ve Vite build (151 modül) birer kez PASS. Ana JS dosyası 673,27 kB boyut uyarısı verdi. V34 hazırlandı, uygulanmadı. Yönetim için V32–V34 gereklidir. Test ve canlı doğrulama yapılmadı.
