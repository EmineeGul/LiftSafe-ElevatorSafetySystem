# PDD-035-G/H – Teknik Kanıtlar ve Taslak Kaydetme

[Özgün prompt](../prompts/035-GH-teknik-kanitlar-ve-taslak-kaydetme.md) · 2026-12-21 · PDD-035 açık

## G – Teknik kanıtlar

Kontrol maddesine bağlı yükleme, listeleme, ön izleme, indirme ve kaldırma eklendi. Sağ panel sayılarını ve detay listesini teknik kanıtlar besliyor. Referans belgeleri ayrı. Atanmış teknisyen devam eden bakımda değişiklik yapabilir. JPG, JPEG, PNG ve PDF için 10 MB sınırı, ad, uzantı ve içerik denetimi uygulandı. PDF denetimi yapısaldır.

V8’de ayrı açıklama sütunu bulunmadığından açıklama kanıt kimliğiyle yükleme geçmişine yazılıyor. Kaldırma da kaydediliyor ve geçmişteki açıklama korunuyor. Yeni migration yok.

## H – Taslak kaydetme

Geçerli kontrol değişiklikleri sürümlü API ile ayrı ayrı kaydediliyor. Başarısız formlar ekranda korunuyor. Çakışmada kullanıcı sürümleri inceleyebilir. Bulgu ve kanıt işlemleri kendi düğmeleriyle kaydediliyor. Açılışta kayıtlar yeniden okunuyor ve son işlem zamanı sunucu verilerinden hesaplanıyor. Bakım durumu ve başlangıcı değiştirilmiyor.

## Doğrulama

`mvn.cmd compile -q` ve `npm.cmd run build` başarılı. Testler ve canlı akış çalıştırılmadı. Gerçek veritabanına dokunulmadı. Sunucu başlatılmadı, PID yok. 8085 ve 5175 üzerinde dinleyici görülmedi. I aşamasına geçilmedi.
