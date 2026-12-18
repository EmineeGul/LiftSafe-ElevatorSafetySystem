# Mimari

Mimari kararları gerekçeleriyle birlikte kaydedin. İlgili PDD kaydına bağlantı verin.

## Belgeler

- [Genel sistem mimarisi](01-genel-sistem-mimarisi.md)
- [Backend katmanları](02-backend-katmanli-mimari.md)
- [Frontend katmanları](03-frontend-katmanli-mimari.md)
- [Kimlik doğrulama ve güvenlik](04-kimlik-dogrulama-ve-guvenlik.md)
- [Şirket izolasyonu](05-sirket-izolasyonu.md)

## [PDD-029 · Bakım Yönetimi](../modules/bakim-yonetimi/README.md)

SirketAdminLayout → BakimYonetimiSayfasi → useBakimListeleme ve useBakimOzeti → BakimServisi.js → BakimController → BakimServisi → BakimRepository. Sunucu, şirketi OturumBilgisi üzerinden çözer. NamedParameterJdbcTemplate bağlı parametrelerle DTO okur. Aynı liste isteğinin sayımı ve sayfası REPEATABLE_READ içinde alınır. Dashboard aynı özet hook'unu kullanır.
