PDD-076-B: Jenkins #70 ve PDD-076-A raporlarını esas al.

- unsafe_or_invalid_assertion reddinin nedenini incele. Groq çıktı şemasını ve güvenli assertion üretimini iyileştir. Güvenlik kurallarını gevşetme.
- Mevcut çağrı bütçesi içinde kontrollü yeniden üretim sağla.
- AI izolasyonundaki ikinci Maven package işlemini kaldır; SHA doğrulanmış JAR kullan.
- Gereksiz sabit beklemeleri koşul bazlı beklemelerle değiştir.
- Spring/Vite başlangıçlarını test ve veri izolasyonunu bozmadan azalt.
- Chrome başlangıç maliyetlerini azalt; oturum ve profil izolasyonunu koru.
- Bağımsız frontend/backend işlemlerini güvenli şekilde paralelleştir.
- 665 uygulama testi, assertion, JaCoCo, Docker, SQLite, Quality Gate ve deploy kontrollerini koru.
- Yalnız değişen bileşenleri hedefli doğrula. Önceki ve yeni süreleri ölç.
- PDD, README, rapor, indeks ve izlenebilirliği güncelle.

Şimdilik çoklu Jenkins ajanı kurma. Git, tam Jenkins build, gereksiz Groq ve deploy çalıştırma. Minimum token kullan.
