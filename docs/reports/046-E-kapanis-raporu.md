# PDD-046-E · PASS

25.12.2026 · [Prompt](../prompts/046-E-kapanis.md) · PDD-046 listeleme CLOSED · PDD-045 PARTIAL

[Arayüz](046-A-denetim-listesi-raporu.md) · [Entegrasyon](046-B-denetim-entegrasyonu-raporu.md) · [Migration](046-C-canli-dogrulama-raporu.md) · [Tablo işlemleri](046-D-tablo-islemleri-raporu.md)

## Canlı doğrulama

İzole PostgreSQL 17, Spring Boot, Vite ve Chrome kullanıldı. [Masaüstü 1440 px](046-E-masaustu.jpg) ve [mobil 390 px](046-E-mobil.jpg) Stitch ile karşılaştırıldı. Grafik renkleri, yüzdeler, gösterge simgeleri ve menü düğmelerinin genişliği düzeltildi. Mobil tablo kendi içinde kayıyor.

- Altı kartta toplam 12, planlanan 4, devam eden 1, tamamlanan 6, geciken 1 ve iptal edilen 1 görüldü. Geciken kayıt planlananlara da dahildir. Altı aylık grafik, 5+1 teknik sonuç, 3 açık bulgu, 2 açık kritik bulgu, 3 yaklaşan, 1 yeniden denetim ve 2 uyarı doğrulandı.
- Arama, boş sonuç, sekmeler, 10+2 sayfalama ve satır menüleri geçti. İlk otomasyon üst menüyü seçti. Satır seçicisiyle tekrarlanan kontrol geçti. Tamamlanan ve iptal edilen satırlar salt okunur. Başlatma, devam, düzenleme ve iptal kapalı. İptal ve durum geçişi API’leri kapsam dışı bağımlılıktır.
- Şirket yöneticileri kendi 12 ve 1 kaydını gördü. Liste, özet ve CSV için oturumsuz erişim 401, teknisyen ve denetçi 403 aldı. İptal edilen kaydın açık kritik sayısı sıfırdı.
- Chrome üzerinden indirilen CSV, XLSX ve PDF içinde beklenen 12 numara doğrulandı. Asansör, tür, personel ve sonuç filtreli CSV tek kayıt içerdi.
- Doğrulama yardımcısında kapanışta zaten kapalı HTTP akışına ilişkin uyarı görüldü. Son doğrulama çıkış kodu 0.

## Süreçler

Python doğrudan java -cp … Kontrol ve node --require …/stop.cjs node_modules/vite/bin/vite.js --host localhost --port 5175 --strictPort çalıştırdı. Spring Boot 8085 kullandı.

| Üst PID | Java PID ve başlangıç | Node PID ve başlangıç | Alt PID’ler |
|---|---|---|---|
| 6632 | 7856 · 15:55:02.752 | 14900 · 15:55:02.762 | 29576, 59284 |
| 15948 | 39944 · 15:56:04.519 | 62596 · 15:56:04.530 | 6448, 61248 |

Her iki çalıştırmada süreçler kapandı. 8085 ve 5175 başlangıçta ve sonda boştu. Vite kilidi kalmadı. İzole küme ve geçici dosyalar temizlendi. Mevcut PostgreSQL PID 9000 korundu.
