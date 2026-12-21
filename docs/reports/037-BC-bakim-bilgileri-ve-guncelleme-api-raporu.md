# PDD-037-B/C – Bakım Bilgileri ve Güncelleme API'si

[Özgün prompt](../prompts/037-BC-bakim-bilgileri-ve-guncelleme-api.md) · 2026-12-21 · PDD-037 açık

## B – Bakım bilgileri

Mevcut detay API’si kimlik, asansör, plan ve kayıt bilgilerini sağlar. Başlık, öncelik ve talimat taslağı kayıtlı değerlerden ayrı tutulur. Yükleme, bulunamayan kayıt ve erişim hataları gösterilir. Kaydetme G aşamasına bırakıldı.

## C – Güncelleme API’si

`PUT /api/bakimlar/{id}` yalnızca `baslik` (1–160), `oncelik`, `talimat` (null veya en fazla 1000 karakter) ve `version` alanlarını birlikte kabul eder. Şirket yöneticisi yalnızca kendi şirketindeki başlatılmamış PLANLANDI ve türetilmiş GECIKTI kayıtlarını düzenleyebilir. V7’deki bakim_plan_butunlugu kısıtı nedeniyle eski başlıksız kayıtlar korunur.

Sürüm çakışmasında 409 döner. Değişiklik varsa sürüm, kullanıcı, sunucu zamanı ve değişen alanların eski/yeni değerleri aynı işlemde kaydedilir. Değişiklik yoksa yazma yapılmaz.

## Doğrulama

Maven compile ve frontend build başarılı. Testler çalıştırılmadı. Sunucu başlatılmadı, canlı API ve veritabanı doğrulaması yapılmadı. Migration eklenmedi.
