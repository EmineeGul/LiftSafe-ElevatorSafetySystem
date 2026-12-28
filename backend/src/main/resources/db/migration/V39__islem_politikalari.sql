ALTER TABLE platform_ayarlari ADD COLUMN ek jsonb NOT NULL
    DEFAULT '{"denemeGun":-1,"yenileme":true,"otomatikTercih":true,"ekGun":-1,"paketDegisimi":true,"fiyatDegisimi":true,"ozelKota":true,"kdv":-1,"vade":-1,"onEk":"","kismiOdeme":true,"dekontZorunlu":false,"iade":true,"kismiIade":true,"seriZorunlu":false,"bakimGun":0,"denetimGun":0,"mudahaleSaat":0,"yaklasanBakim":true,"gecikenBakim":true,"yeniAriza":true,"denetim":true,"uygunluk":true,"sistem":true,"dosyaMb":0,"kotaGb":0,"uzantilar":"TUMU","teknisyenIndirme":true}'::jsonb
    CHECK (jsonb_typeof(ek)='object' AND (ek->>'dosyaMb')::int BETWEEN 0 AND 10
        AND (ek->>'kotaGb')::int BETWEEN 0 AND 100000);

-- Satır eklendikten sonra aynı şirkete ait yüklemeleri sırala. Mevcut içeriği değiştirme.
CREATE FUNCTION platform_dosya_kotasi() RETURNS trigger LANGUAGE plpgsql AS $$
DECLARE
    firma bigint;
    limit_gb integer;
    kullanilan numeric;
BEGIN
    IF TG_TABLE_NAME='kullanicilar' THEN
        IF NEW.profil_fotografi IS NULL THEN RETURN NEW; END IF;
        IF TG_OP='UPDATE' AND NEW.profil_fotografi IS NOT DISTINCT FROM OLD.profil_fotografi THEN RETURN NEW; END IF;
    END IF;
    SELECT (ek->>'kotaGb')::int INTO limit_gb FROM platform_ayarlari WHERE id=1;
    IF limit_gb=0 THEN RETURN NEW; END IF;
    IF TG_TABLE_NAME IN ('asansor_fotograflari','asansor_belgeleri') THEN
        SELECT sirket_id INTO STRICT firma FROM asansorler WHERE id=NEW.asansor_id;
    ELSE
        firma:=NEW.sirket_id;
    END IF;
    IF firma IS NULL THEN RETURN NEW; END IF;
    PERFORM pg_advisory_xact_lock(hashtextextended('platform-dosya-' || firma::text,0));
    SELECT sum(bayt) INTO kullanilan FROM (
        SELECT sum(octet_length(icerik)) bayt FROM sirket_kayit_dosyasi WHERE sirket_id=firma
        UNION ALL SELECT sum(octet_length(icerik)) bayt FROM teknik_yeterlilik_belgeleri WHERE sirket_id=firma
        UNION ALL SELECT sum(octet_length(icerik)) bayt FROM bakim_belgeleri WHERE sirket_id=firma
        UNION ALL SELECT sum(octet_length(icerik)) bayt FROM bakim_kanitlari WHERE sirket_id=firma
        UNION ALL SELECT sum(octet_length(icerik)) bayt FROM denetim_belgeleri WHERE sirket_id=firma
        UNION ALL SELECT sum(octet_length(icerik)) bayt FROM finans_dekont WHERE sirket_id=firma
        UNION ALL SELECT sum(octet_length(profil_fotografi)) FROM kullanicilar WHERE sirket_id=firma
        UNION ALL SELECT sum(boyut_bayt) FROM ariza_bildirim_dosyalari WHERE sirket_id=firma
        UNION ALL SELECT sum(f.boyut) FROM asansor_fotograflari f JOIN asansorler a ON a.id=f.asansor_id WHERE a.sirket_id=firma
        UNION ALL SELECT sum(b.boyut) FROM asansor_belgeleri b JOIN asansorler a ON a.id=b.asansor_id WHERE a.sirket_id=firma
    ) dosyalar;
    IF kullanilan > limit_gb::bigint*1073741824 THEN
        RAISE EXCEPTION 'Platform depolama kotası aşıldı' USING ERRCODE='23514', CONSTRAINT='platform_dosya_siniri';
    END IF;
    RETURN NEW;
END $$;

CREATE TRIGGER platform_dosya_siniri AFTER INSERT OR UPDATE OF icerik ON sirket_kayit_dosyasi
    FOR EACH ROW EXECUTE FUNCTION platform_dosya_kotasi();
CREATE TRIGGER platform_dosya_siniri AFTER INSERT OR UPDATE OF icerik ON teknik_yeterlilik_belgeleri
    FOR EACH ROW EXECUTE FUNCTION platform_dosya_kotasi();
CREATE TRIGGER platform_dosya_siniri AFTER INSERT OR UPDATE OF icerik ON bakim_belgeleri
    FOR EACH ROW EXECUTE FUNCTION platform_dosya_kotasi();
CREATE TRIGGER platform_dosya_siniri AFTER INSERT OR UPDATE OF icerik ON bakim_kanitlari
    FOR EACH ROW EXECUTE FUNCTION platform_dosya_kotasi();
CREATE TRIGGER platform_dosya_siniri AFTER INSERT OR UPDATE OF icerik ON denetim_belgeleri
    FOR EACH ROW EXECUTE FUNCTION platform_dosya_kotasi();
CREATE TRIGGER platform_dosya_siniri AFTER INSERT OR UPDATE OF icerik ON finans_dekont
    FOR EACH ROW EXECUTE FUNCTION platform_dosya_kotasi();
CREATE TRIGGER platform_dosya_siniri AFTER INSERT OR UPDATE OF icerik ON asansor_fotograflari
    FOR EACH ROW EXECUTE FUNCTION platform_dosya_kotasi();
CREATE TRIGGER platform_dosya_siniri AFTER INSERT OR UPDATE OF icerik ON asansor_belgeleri
    FOR EACH ROW EXECUTE FUNCTION platform_dosya_kotasi();
CREATE TRIGGER platform_dosya_siniri AFTER INSERT OR UPDATE OF boyut_bayt ON ariza_bildirim_dosyalari
    FOR EACH ROW EXECUTE FUNCTION platform_dosya_kotasi();
CREATE TRIGGER platform_dosya_siniri AFTER INSERT OR UPDATE OF profil_fotografi ON kullanicilar
    FOR EACH ROW EXECUTE FUNCTION platform_dosya_kotasi();