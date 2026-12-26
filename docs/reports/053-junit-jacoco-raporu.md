# PDD-053 · Kullanıcı yönetimi birim testleri

[Özgün prompt](../prompts/053-junit-jacoco.md) · 26.12.2026

| Ölçüm | Önce | Sonra |
| --- | ---: | ---: |
| PASS / FAIL / ERROR / SKIP | 419 / 0 / 0 / 0 | 435 / 0 / 0 / 0 |
| Satır | 1847/3066 (%60,24) | 1894/3066 (%61,77) |
| Dal | 1016/1816 (%55,95) | 1062/1816 (%58,48) |
| Komut | 14238/23572 (%60,40) | 14715/23572 (%62,43) |

[PDD-050](050-junit-jacoco-raporu.md) komutuyla güncel üretim kodunda iki ölçüm yapıldı. JaCoCo 0.8.13 proje sayaçları backend/target/pdd053-before.xml ve backend/target/site/jacoco/jacoco.xml dosyalarından alındı.

PDD-051 için KullaniciYonetimiServisiTest 16 yeni senaryo içeriyor. Yönetici yetkisi, şirketle sınırlı erişim, liste ve aktarım filtreleri, 30 günlük eşik, geçersiz filtreler, kendi hesabı, son aktif yönetici, açık görev, rolsüz hesap, durum çakışması ve iki tarafın geçmişi doğrulandı. Mockito ile servis çağrıları sınandı. SQL izolasyonu, işlem bütünlüğü ve HTTP zinciri sınanmadı.

PDD-052 menü değişikliği için JUnit eklenmedi. Üretim kodu ve mevcut testler değişmedi.
