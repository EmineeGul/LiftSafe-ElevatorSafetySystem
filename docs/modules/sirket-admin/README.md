# Şirket yönetici paneli

Şirket yöneticisini istatistikler ve hızlı işlemler üzerinden asansör sayfalarına yönlendirir.

| Alan | Karşılık |
|---|---|
| Frontend | SirketAdminLayout, Header, Sidebar, DashboardSayfasi, IstatistikKarti |
| Backend | AsansorController, AsansorServisi |
| [Veri modeli](../../database/02-erd.md) | Oturum şirketi → asansorler.sirket_id |
| Yetki | SIRKET_ADMIN ve bağlı şirket |
| [Promptlar](../../prompts/README.md) | PDD-008, PDD-011, PDD-012, PDD-015 |
| [Testler](../../testing/02-unit-test-envanteri.md) | KullaniciServisiTest ve AsansorServisiTest dolaylıdır. |
| Sınırlama | Panel E2E testi ve tüm grafiklerin canlı verisi doğrulanmadı. |

## API

GET /api/asansorler/istatistikler panel sayaçlarını besler. Ayrı bir dashboard controller saptanmadı.
