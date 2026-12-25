# PDD-046-C · PASS

25.12.2026 · [Prompt](../prompts/046-C-canli-dogrulama.md) · [PDD-046-B](046-B-denetim-entegrasyonu-raporu.md) · PDD-045 PARTIAL · PDD-046 AÇIK

- İzole PostgreSQL 17 üzerinde V15 → V16 geçişi iki asansör kaydını korudu. API ve Chrome kontrolleri bu kümede yapıldı.
- Liste ve özet, iki şirket yöneticisine kendi 12 ve 1 kaydını döndürdü. Oturumsuz istekler 401, teknisyen 403 aldı.
- 9 planlı, 1 devam eden, 1 tamamlanan ve 1 iptal edilmiş denetim doğrulandı. 1 geciken kayıt, 3 açık bulgu, 2 açık kritik bulgu, 8 yaklaşan denetim, 1 yeniden denetim ve 2 uyarı görüldü. Kapalı, iptal edilmiş denetime bağlı ve diğer şirkete ait kritik bulgular sayılmadı.
- API filtreleri, durumlar, asansör tarihleri ve 5/5/2 benzersiz sayfalama geçti. Chrome’da boş ve dolu liste, altı aylık grafik, sonuç halkası, uyarılar, ikinci sayfa, geciken sekmesi ve arama doğrulandı.
- Ardından yerel liftsafe_db üzerinde yalnızca V16 uygulandı. Flyway 16 migration doğruladı. Asansör, kullanıcı, şirket, arıza ve bakım sayıları değişmedi. İki yeni tablo boş. Uygulama kodunda düzeltme gerekmedi.
- Başlangıçta ve bitişte 8085 ve 5175 boştu. Python 18320 doğrudan Java 33508 (15:39:30.168, Dogrula serve) ve Node 60868 (15:39:30.180, vite.js --host localhost --port 5175 --strictPort) başlattı. Java normal kapandı. Vite normal kapanış denemesinden sonra kimliği doğrulanarak kapatıldı. Alt süreçler 15020 ve 49092 sonlandı. Eski Vite kilidi ve geçici ortam temizlendi. Yerel PostgreSQL PID 9000 korundu.
