package com.liftsafe.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.dto.SirketAyarlari;
import com.liftsafe.dto.SirketAyarlari.*;
import com.liftsafe.exception.AsansorApiException;
import com.liftsafe.repository.KullaniciYonetimiRepository;
import jakarta.validation.Validator;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;

import static org.springframework.http.HttpStatus.BAD_REQUEST;

@Service
public class SirketAyarServisi {
    @org.springframework.beans.factory.annotation.Autowired
    private PlatformAyarServisi platform;
    private IslemPolitikasi kurallar() {
        return platform==null ? IslemPolitikasi.TEMEL : platform.politika().ek();
    }

    private final JdbcTemplate db;
    private final KullaniciYonetimiRepository kullanicilar;
    private final Validator validator;
    private final ObjectMapper json;
    static final Set<String> SABIT = Set.of("GUVENLIK","AUDIT");

    public SirketAyarServisi(JdbcTemplate db, KullaniciYonetimiRepository kullanicilar,
                             Validator validator, ObjectMapper json) {
        this.db = db;
        this.kullanicilar = kullanicilar;
        this.validator = validator;
        this.json = json;
    }

    @Transactional(readOnly=true)
    public Katalog katalog(OturumBilgisi o) {
        PlatformSirketServisi.yetki(o);
        boolean hazir = Boolean.TRUE.equals(db.queryForObject(
                "select to_regclass('platform_paket') is not null", Boolean.class));
        List<Paket> paketler = hazir ? db.query("""
            select id,ad,aylik,yillik,kdv,kullanici,asansor,depolama_gb,deneme_gun,moduller
            from platform_paket where aktif order by id
            """, (r,i) -> new Paket(r.getLong(1),r.getString(2),r.getBigDecimal(3),r.getBigDecimal(4),
                r.getBigDecimal(5),r.getInt(6),r.getInt(7),r.getInt(8),r.getInt(9),
                Arrays.asList((String[])r.getArray(10).getArray()))) : List.of();
        var listeler = db.query("""
            select id,ad || ' · ' || asansor_turu || ' · v' || surum from bakim_sablonlari where ortak order by ad,id
            """,(r,i) -> new Liste(r.getLong(1),r.getString(2)));
        return new Katalog(hazir,paketler,kullanicilar.roller(KullaniciYonetimiServisi.ROLLER),listeler);
    }

    private static BigDecimal yuzde(BigDecimal tutar, BigDecimal oran) {
        return tutar.multiply(oran).movePointLeft(2).setScale(2,RoundingMode.HALF_UP);
    }

    private static boolean pozitif(Integer n) { return n != null && n > 0; }

    @Transactional(readOnly=true)
    public Ozet onizleme(OturumBilgisi o, SirketAyarlari a) {
        var katalog = katalog(o);
        var hata = new LinkedHashMap<String,String>();
        for (var ihlal : validator.validate(a)) {
            String alan = ihlal.getPropertyPath().toString();
            switch (alan) {
                case "indirim" -> hata.put("indirim","İndirim %0–100 arasında, en fazla iki ondalık olmalı.");
                case "gerekce" -> hata.put("kota","Gerekçe en fazla 500 karakter olabilir.");
                case "notlar" -> hata.put("notlar","Not en fazla 2000 karakter olabilir.");
                default -> hata.put("fatura","Fatura bilgileri, vade ve ödeme yöntemini kontrol edin.");
            }
        }
        if (!a.kontrol()) hata.put("kontrol","Son kontrolü tamamlayın.");
        if (a.roller()==null || !a.roller().contains("SIRKET_ADMIN") || !katalog.roller().containsAll(a.roller()))
            hata.put("roller","Varsayılan roller geçersiz.");
        if (a.listeler()==null || !katalog.listeler().stream().map(Liste::id).toList().containsAll(a.listeler())
                || (!a.listeler().isEmpty() && (a.moduller()==null || !a.moduller().contains("BAKIM"))))
            hata.put("listeler","Yalnız bakım modülünde ortak kontrol listeleri seçilebilir.");

        var p = katalog.paketler().stream().filter(x -> Objects.equals(x.id(),a.paket())).findFirst().orElse(null);
        var izin = new HashSet<>(SABIT);
        if (p!=null) izin.addAll(p.moduller());
        if (a.moduller()==null || !a.moduller().containsAll(SABIT) || !izin.containsAll(a.moduller()))
            hata.put("modul","Güvenlik ve Audit Log zorunludur. Yalnız paket modülleri seçilebilir.");
        if (p==null) {
            hata.put("paket","Etkin bir paket seçin.");
            return new Ozet(hata,null,null,null,null,null,null);
        }

        var k=kurallar();
        if (a.ozel() && !k.ozelKota()) hata.put("kota","Özel kota kullanımı kapalı.");
        if (a.yenile() && !k.otomatikTercih()) hata.put("tarih","Otomatik yenileme tercihi kapalı.");
        if (k.vade()>=0 && a.vade()>k.vade()) hata.put("fatura","Vade platform sınırını aşıyor.");
        Integer kisi = a.ozel() ? a.kullanici() : Integer.valueOf(p.kullanici());
        Integer lift = a.ozel() ? a.asansor() : Integer.valueOf(p.asansor());
        Integer gb = a.ozel() ? a.depolama() : Integer.valueOf(p.depolama());
        if (!pozitif(kisi) || !pozitif(lift) || !pozitif(gb))
            hata.put("kota","Tüm kotalar pozitif tam sayı olmalı.");
        else if (a.ozel() && (kisi!=p.kullanici() || lift!=p.asansor() || gb!=p.depolama())
                && (a.gerekce()==null || a.gerekce().isBlank()))
            hata.put("kota","Özel kota değişikliği için gerekçe girin.");

        boolean aylik = "Aylık".equals(a.donem());
        BigDecimal fiyat = aylik ? p.aylik() : "Yıllık".equals(a.donem()) ? p.yillik() : null;
        if (fiyat==null) hata.put("paket","Bu dönem için fiyat tanımlı değil.");
        LocalDate bitis = a.bitis();
        String durum = null;
        if (a.basla()==null || a.basla().getYear()<1 || a.basla().getYear()>9997
                || a.deneme()<0 || a.deneme()>p.deneme() || (k.denemeGun()>=0 && a.deneme()>k.denemeGun())) {
            hata.put("tarih","Başlangıç tarihini ve paket deneme süresini kontrol edin.");
        } else {
            var ucretli = a.basla().plusDays(a.deneme());
            if (bitis==null) bitis = ucretli.plusMonths(aylik ? 1 : 12).minusDays(1);
            if (bitis.isBefore(ucretli) || bitis.getYear()>9999)
                hata.put("tarih","Bitiş, ücretli dönemin başlangıcından önce olamaz.");
            else {
                var bugun = LocalDate.now(ZoneId.of("Europe/Istanbul"));
                durum = bugun.isBefore(a.basla()) ? "Planlandı" : bugun.isAfter(bitis) ? "Süresi doldu"
                        : bugun.isBefore(ucretli) ? "Deneme" : "Aktif";
            }
        }
        Hesap hesap = null;
        if (fiyat!=null && !hata.containsKey("indirim")) {
            var indirim = yuzde(fiyat,a.indirim());
            var net = fiyat.subtract(indirim);
            var kdv = yuzde(net,k.kdv()<0 ? p.kdv() : BigDecimal.valueOf(k.kdv()));
            hesap = new Hesap(fiyat,indirim,net,kdv,net.add(kdv),"Doğrulanmadı");
        }
        return new Ozet(hata,bitis,durum,kisi,lift,gb,hesap);
    }

    public List<ArizaDosyaServisi.Icerik> dosyalar(OturumBilgisi o, boolean logo, List<MultipartFile> liste) {
        PlatformSirketServisi.yetki(o);
        if (liste.size() > (logo ? 1 : 5)) throw new AsansorApiException(BAD_REQUEST,"Dosya sayısı sınırı aşıldı.");
        return liste.stream().map(d -> {
            if (d.getSize() > (logo ? 2L : 5L)*1024*1024)
                throw new AsansorApiException(BAD_REQUEST,"Dosya boyutu sınırı aşıldı.");
            var veri = ArizaDosyaServisi.oku(d);
            if (logo && !veri.mime().startsWith("image/"))
                throw new AsansorApiException(BAD_REQUEST,"Logo JPG veya PNG olmalıdır.");
            return veri;
        }).toList();
    }

    // Yalnız yeni şirketin mevcut transaction'ından çağrılır.
    @Transactional(propagation=Propagation.MANDATORY)
    void kaydet(OturumBilgisi o, long id, SirketAyarlari a, List<MultipartFile> logo, List<MultipartFile> belgeler) {
        PlatformSirketServisi.yetki(o);
        if (a == null || a.paket()==null || db.queryForList(
                "select id from platform_paket where id=? and aktif for share",Long.class,a.paket()).isEmpty())
            throw new AsansorApiException(BAD_REQUEST,"Paket bulunamadı.");
        var sonuc = onizleme(o,a);
        if (!sonuc.hatalar().isEmpty()) throw new AsansorApiException(BAD_REQUEST,"Yapılandırma eksik.");
        try {
            db.update("""
                insert into sirket_yapilandirma(sirket_id,paket_id,baslangic,bitis,depolama_gb,ayarlar,hesap)
                values (?,?,?,?,?,cast(? as jsonb),cast(? as jsonb))
                """,id,a.paket(),a.basla(),sonuc.bitis(),sonuc.depolama(),
                    json.writeValueAsString(a),json.writeValueAsString(sonuc.hesap()));
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Ayarlar kaydedilemedi.",e);
        }
        profilYaz(id,a,sonuc);
        int sira = 1;
        for (var d : dosyalar(o,true,logo)) sakla(id,0,d);
        for (var d : dosyalar(o,false,belgeler)) sakla(id,sira++,d);
    }

    @Transactional(propagation=Propagation.MANDATORY)
    void profilYaz(long id, SirketAyarlari a, Ozet sonuc) {
        String durum = switch (sonuc.abonelik()) {
            case "Aktif" -> "AKTIF";
            case "Deneme" -> "DENEME";
            case "Süresi doldu" -> "SURESI_DOLDU";
            default -> "PLANLANDI";
        };
        db.update("""
            update platform_sirket_profili set paket=(select ad from platform_paket where id=?),
            kullanici_limiti=?,asansor_limiti=?,abonelik_bitisi=?,abonelik_durumu=? where sirket_id=?
            """,a.paket(),sonuc.kullanici(),sonuc.asansor(),sonuc.bitis(),durum,id);
    }

    private void sakla(long id, int sira, ArizaDosyaServisi.Icerik d) {
        db.update("insert into sirket_kayit_dosyasi(sirket_id,sira,ad,mime,icerik) values (?,?,?,?,?)",
                id,sira,d.ad(),d.mime(),d.veri());
    }
}
