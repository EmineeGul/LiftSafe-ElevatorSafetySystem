CREATE OR REPLACE FUNCTION ariza_islemini_kaydet() RETURNS trigger LANGUAGE plpgsql AS $$
DECLARE
    duzenleme jsonb;
    farklar text;
    notlar text;
BEGIN
    IF NEW.sorumlu_personel_id IS NOT NULL AND
       (TG_OP='INSERT' OR NEW.sorumlu_personel_id IS DISTINCT FROM OLD.sorumlu_personel_id) THEN
        PERFORM 1 FROM kullanici_rolleri kr JOIN roller r ON r.id=kr.rol_id
        WHERE kr.kullanici_id=NEW.sorumlu_personel_id AND r.ad='TEKNISYEN' FOR SHARE;
        IF NOT FOUND THEN RAISE EXCEPTION 'Sorumlu personel teknisyen olmalıdır.'; END IF;
    END IF;
    IF TG_OP='UPDATE' AND NEW.guncelleyen_kullanici_id IS NULL THEN
        RAISE EXCEPTION 'Güncelleyen kullanıcı gereklidir.';
    END IF;
    -- Diğer akışların açıklamasını ve tek geçmiş satırı davranışını koru.
    notlar := COALESCE(NEW.cozum_aciklamasi, NEW.iptal_gerekcesi, NEW.aciklama);
    IF TG_OP='UPDATE' THEN
        duzenleme := nullif(current_setting('liftsafe.ariza_duzenleme', true), '')::jsonb;
        IF (duzenleme->>'id')::bigint = NEW.id THEN
            SELECT string_agg(format('%s: %s → %s', eski.key, eski.value, yeni.value), E'\n' ORDER BY eski.key)
              INTO farklar
              FROM jsonb_each(to_jsonb(OLD)) eski
              JOIN jsonb_each(to_jsonb(NEW)) yeni ON eski.key=yeni.key
             WHERE eski.value IS DISTINCT FROM yeni.value
               AND eski.key NOT IN ('version','guncelleyen_kullanici_id','guncelleme_tarihi');
            notlar := concat_ws(E'\n', 'Güncelleme gerekçesi: ' || (duzenleme->>'gerekce'),
                CASE WHEN OLD.oncelik IS DISTINCT FROM NEW.oncelik
                     THEN 'Öncelik gerekçesi: ' || NEW.oncelik_gerekcesi END,
                CASE WHEN OLD.sorumlu_personel_id IS DISTINCT FROM NEW.sorumlu_personel_id
                     THEN 'Personel gerekçesi: ' || (duzenleme->>'personel') END,
                farklar, 'İstek: ' || (duzenleme->>'istek'));
        END IF;
    END IF;
    INSERT INTO ariza_islem_gecmisi
        (sirket_id,ariza_id,kullanici_id,islem_turu,onceki_durum,yeni_durum,onceki_personel_id,yeni_personel_id,aciklama)
    VALUES (NEW.sirket_id,NEW.id,
        CASE WHEN TG_OP='INSERT' THEN NEW.olusturan_kullanici_id ELSE NEW.guncelleyen_kullanici_id END,
        CASE WHEN TG_OP='INSERT' THEN 'OLUSTURMA'
             WHEN OLD.durum<>NEW.durum THEN 'DURUM_DEGISIKLIGI'
             WHEN OLD.sorumlu_personel_id IS DISTINCT FROM NEW.sorumlu_personel_id THEN 'PERSONEL_DEGISIKLIGI'
             ELSE 'GUNCELLEME' END,
        OLD.durum,NEW.durum,OLD.sorumlu_personel_id,NEW.sorumlu_personel_id,
        notlar);
    RETURN NEW;
END;
$$;
