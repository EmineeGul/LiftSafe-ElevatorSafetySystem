# PDD-019 – AGENTS.md ve Sunucu Süreç Yönetimi

- PDD numarası: PDD-019
- Başlık: AGENTS.md ve Sunucu Süreç Yönetimi
- Arşivleme türü: Geriye dönük yeniden oluşturulmuş prompt
- Durum: Geçmiş geliştirme
- Geliştirme tarihi: Belirtilmemiş
- Arşiv notu: Bu kayıtta geçmişte verilen birden fazla süreç yönetimi talimatı birleştirilmiştir.

---

LiftSafe projesinde geliştirme ve doğrulama işlemleri sırasında başlatılan backend ve frontend süreçlerinin açık bırakılması nedeniyle port çakışmaları oluşmaktadır.

Bu sorunun tekrar yaşanmaması için proje kök dizinindeki AGENTS.md dosyasına kalıcı süreç yönetimi kuralları ekle.

Mevcut AGENTS.md dosyası varsa önceki kuralları koru.

## LiftSafe portları

- Backend: 8085
- Frontend: 5175

Port çakışmasını çözmek amacıyla proje portlarını değiştirme.

## Zorunlu süreç yönetimi

Geliştirme işlemleri sırasında backend veya frontend başlatmadan önce ilgili portun durumunu kontrol et.

Başlattığın süreçlerin PID bilgilerini takip et.

Başlatılan Maven, Java, npm, Node.js ve Vite alt süreçlerini gerektiğinde takip et.

Geliştirme veya doğrulama işlemleri tamamlandığında yalnızca kendi başlattığın süreçleri kapat.

İşlem başarılı olmasa bile kendi başlattığın süreçleri açık bırakma.

Sonuç raporu hazırlamadan önce 8085 ve 5175 portlarının durumunu kontrol et.

## Kullanıcı süreçlerinin korunması

Kullanıcı tarafından başlatılmış backend veya frontend süreçlerini izinsiz kapatma.

Başka projelere ait süreçleri kapatma.

Jenkins ve PostgreSQL süreçlerine müdahale etme.

Bir sürecin LiftSafe projesine ait olduğunu ve kapatılmasının güvenli olduğunu doğrulamadan sonlandırma işlemi gerçekleştirme.

## Frontend Vite kilit sorunu

Frontend başlatılırken mevcut Vite veya npm süreçlerinden kaynaklanan command-lock hatası oluşursa:

- İlgili PID bilgisini incele.
- Sürecin hangi projeye ait olduğunu doğrula.
- Yalnızca kendi başlattığın ve artık gerekli olmayan süreçleri kapat.
- Aktif süreç bulunmadığını doğrulamadan kilit dosyalarını silme.
- Kilit mekanizmasını devre dışı bırakma.
- --bypass-lock kullanarak sorunu gizleme.
- Frontend portunu değiştirme.

Gerekirse npm.cmd run dev komutuyla frontend başlangıcını doğrula.

Doğrulama sonrasında kendi başlattığın frontend sürecini ve ilgili alt süreçleri kapat.

## Sonuç raporu

Her geliştirme görevinin sonunda:

- Backend başlatıldı mı?
- Frontend başlatıldı mı?
- Başlatılan süreçler kapatıldı mı?
- 8085 portunun durumu nedir?
- 5175 portunun durumu nedir?

bilgilerini kısa şekilde raporla.

Bu kurallar gelecekteki bütün Codex geliştirme görevlerinde uygulanmalıdır.

Bu görev kapsamında uygulama tasarımını, iş mantığını veya veritabanı yapısını değiştirme.

Not: Bu arşiv kaydı geçmişte verilen kalıcı süreç yönetimi ve Vite kilit sorunu çözümü talimatlarının birleştirilmiş halidir.
