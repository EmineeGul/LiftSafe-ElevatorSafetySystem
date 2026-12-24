# Varlık ilişkileri

```mermaid
erDiagram
    bakim_sablonlari |o--o{ bakimlar : sablon_id
    bakimlar ||--o{ bakim_belgeleri : sirket_id_bakim_id
    sirketler ||--o{ bakimlar : sirket_id
    asansorler ||--o{ bakimlar : asansor_id
    kullanicilar |o--o{ bakimlar : sorumlu_personel_id
    kullanicilar ||--o{ bakimlar : olusturan_kullanici_id
    kullanicilar |o--o{ bakimlar : guncelleyen_kullanici_id
    bakimlar ||--o{ bakim_islem_gecmisi : bakim_id
    kullanicilar ||--o{ bakim_islem_gecmisi : kullanici_id
    kullanicilar |o--o{ asansorler : arsivleyen_id
    asansor_silme_denetimi {
        bigint asansor_id PK
        bigint sirket_id
        bigint kullanici_id
        timestamptz silindi
    }
    sirketler |o--o{ kullanicilar : sirket_id
    kullanicilar ||--o{ kullanici_rolleri : kullanici_id
    roller ||--o{ kullanici_rolleri : rol_id
    sirketler ||--o{ asansorler : sirket_id
    kullanicilar ||--o{ asansorler : olusturan_id
    kullanicilar |o--o{ asansorler : guncelleyen_id
    kullanicilar |o--o{ asansorler : teknisyen_id
    asansorler ||--o{ asansor_fotograflari : asansor_id
    asansorler ||--o{ asansor_belgeleri : asansor_id
    asansorler ||--o{ asansor_islem_gecmisi : asansor_id
    kullanicilar ||--o{ asansor_islem_gecmisi : kullanici_id
```

Çizgi etiketleri yabancı anahtar sütunlarıdır. Daire isteğe bağlı ilişkiyi, çatallı uç çokluğu gösterir. Kullanıcı ve rol arasındaki çoktan çoğa ilişki kullanici_rolleri üzerinden kurulur.

## Bakım gerçekleştirme (V8)

```mermaid
erDiagram
    bakimlar ||--o{ bakim_degerlendirmeleri : maddeler
    bakimlar ||--o| bakim_taslaklari : taslak
    bakim_degerlendirmeleri ||--o{ bakim_bulgulari : bulgular
    bakim_degerlendirmeleri ||--o{ bakim_kanitlari : kanitlar
    kullanicilar ||--o{ bakim_degerlendirmeleri : kaydeden
    kullanicilar ||--o{ bakim_bulgulari : kaydeden
    kullanicilar ||--o{ bakim_kanitlari : kaydeden
    kullanicilar ||--o{ bakim_taslaklari : kaydeden
    bakimlar ||--o{ bakim_islem_gecmisi : islemler
```

Tüm yeni ilişkiler şirket kimliğini içerir. Madde bağlantıları ayrıca bakım kimliğini doğrular.

## Arıza yönetimi (V10–V11)

```mermaid
erDiagram
    sirketler ||--o{ arizalar : sahip
    asansorler ||--o{ arizalar : bildirim
    bakimlar o|--o{ arizalar : ilgili_bakim
    arizalar ||--o{ ariza_bildirim_dosyalari : ek
    kullanicilar ||--o{ ariza_bildirim_dosyalari : yukleyen
    kullanicilar ||--o{ arizalar : olusturan
    kullanicilar o|--o{ arizalar : guncelleyen
    kullanicilar o|--o{ arizalar : teknisyen
    arizalar ||--|{ ariza_islem_gecmisi : islemler
    kullanicilar ||--o{ ariza_islem_gecmisi : yapan
    kullanicilar o|--o{ ariza_islem_gecmisi : onceki_personel
    kullanicilar o|--o{ ariza_islem_gecmisi : yeni_personel
```

Asansör, arıza ve kullanıcı bağlantılarında bileşik FK şirket eşleşmesini zorunlu kılar.
