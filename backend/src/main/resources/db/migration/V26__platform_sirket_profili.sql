-- İsteğe bağlı şirket metadatası. Mevcut hesapları veya teknik kayıtları değiştirmez.
CREATE TABLE platform_sirket_profili (
    sirket_id bigint PRIMARY KEY REFERENCES sirketler(id),
    teknik_kayit boolean NOT NULL DEFAULT false,
    il varchar(80),
    -- Aktif şirketin deneme veya pasif şirketin askı ayrıntısı.
    durum_detayi varchar(12) CHECK (durum_detayi IN ('DENEME','ASKIDA')),
    paket varchar(100) CHECK (btrim(paket) <> ''),
    abonelik_durumu varchar(20) CHECK (abonelik_durumu IN ('AKTIF','DENEME','PASIF','SURESI_DOLDU','IPTAL')),
    abonelik_bitisi date,
    kullanici_limiti integer CHECK (kullanici_limiti > 0),
    asansor_limiti integer CHECK (asansor_limiti > 0)
);
