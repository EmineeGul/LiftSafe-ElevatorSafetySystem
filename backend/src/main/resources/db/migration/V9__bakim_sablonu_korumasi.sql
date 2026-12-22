CREATE OR REPLACE FUNCTION bakim_kopyasini_koru() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    IF TG_OP = 'INSERT' THEN
        PERFORM bakim_maddelerini_olustur(NEW::bakimlar);
        RETURN NEW;
    END IF;
    IF NEW.sablon_id IS NOT DISTINCT FROM OLD.sablon_id
       AND NEW.sablon_kopyasi IS NOT DISTINCT FROM OLD.sablon_kopyasi THEN
        RETURN NEW;
    END IF;

    -- AFTER UPDATE sırasında bakım satırı işlem sonuna kadar kilitlidir.
    -- Başlatma önce tamamlandıysa OLD, aynı komuttaysa NEW değişikliği engeller.
    IF OLD.bakim_durumu <> 'PLANLANDI' OR NEW.bakim_durumu <> 'PLANLANDI'
       OR OLD.baslama_tarihi IS NOT NULL OR NEW.baslama_tarihi IS NOT NULL
       OR (OLD.sirket_id, OLD.id) IS DISTINCT FROM (NEW.sirket_id, NEW.id)
       OR EXISTS (
           SELECT 1 FROM bakim_islem_gecmisi
           WHERE sirket_id = OLD.sirket_id AND bakim_id = OLD.id
             AND (yeni_durum = 'DEVAM_EDIYOR' OR islem_turu = 'BAKIM_BASLATILDI')
       ) THEN
        RAISE EXCEPTION 'Yalnızca başlatılmamış bakımın kontrol listesi değiştirilebilir.' USING ERRCODE='23514';
    END IF;

    IF NOT EXISTS (
        SELECT 1 FROM bakim_sablonlari s
        WHERE s.id = NEW.sablon_id AND s.tur = NEW.bakim_turu AND to_jsonb(s) = NEW.sablon_kopyasi
    ) THEN
        RAISE EXCEPTION 'Bakım türü, şablon ve kopyası uyuşmuyor.' USING ERRCODE='23514';
    END IF;

    -- Değerlendirme yazımlarını ve maddeye yeni FK bağlanmasını denetimden önce sırala.
    PERFORM 1 FROM bakim_degerlendirmeleri
    WHERE sirket_id = OLD.sirket_id AND bakim_id = OLD.id ORDER BY id FOR UPDATE;

    IF EXISTS (
        SELECT 1 FROM bakim_degerlendirmeleri
        WHERE sirket_id = OLD.sirket_id AND bakim_id = OLD.id
          AND (sonuc <> 'DEGERLENDIRILMEDI' OR version <> 0 OR aciklama IS NOT NULL
               OR kullanici_id <> OLD.olusturan_kullanici_id OR islem_tarihi <> OLD.olusturma_tarihi)
    ) OR EXISTS (
        SELECT 1 FROM bakim_kanitlari WHERE sirket_id = OLD.sirket_id AND bakim_id = OLD.id
    ) OR EXISTS (
        SELECT 1 FROM bakim_bulgulari WHERE sirket_id = OLD.sirket_id AND bakim_id = OLD.id
    ) OR EXISTS (
        SELECT 1 FROM bakim_taslaklari WHERE sirket_id = OLD.sirket_id AND bakim_id = OLD.id
    ) THEN
        RAISE EXCEPTION 'Teknik çalışma bulunan bakımın kontrol listesi değiştirilemez.' USING ERRCODE='23514';
    END IF;

    -- Yalnızca V8 tarafından oluşturulan boş satırları yeni kapsamla değiştir.
    DELETE FROM bakim_degerlendirmeleri WHERE sirket_id = OLD.sirket_id AND bakim_id = OLD.id;
    PERFORM bakim_maddelerini_olustur(NEW::bakimlar);
    RETURN NEW;
END;
$$;
