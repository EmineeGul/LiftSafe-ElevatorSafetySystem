package com.liftsafe.service;

import com.liftsafe.dto.Bakim.*;
import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.exception.AsansorApiException;
import com.liftsafe.repository.BakimBulguRepository;
import com.liftsafe.repository.BakimRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;
import java.time.*;
import java.util.*;
import static org.springframework.http.HttpStatus.*;

@Service
public class BakimTamamlamaServisi {
    public record Eksik(Long maddeId, String alan, String mesaj) {}
    public record Bulgu(String baslik, String oncelik) {}
    public record Ozet(String version, List<Eksik> eksikler, BakimTaslakServisi.Oneri oneri,
                       long saniye, long kontrol, long kanit, List<Bulgu> bulgular,
                       long taslakVersion, List<Long> surumler) {}
    public record Onay(boolean onay, String version, Sonuc sonuc) {}
    public record Bitis(long id, Durum durum, Sonuc sonuc, OffsetDateTime bitis, long saniye) {}
    private final BakimServisi bakim;
    private final BakimTaslakServisi taslak;
    private final BakimRepository repo;
    private final BakimBulguRepository bulgular;
    private final JdbcTemplate db;
    private final Clock saat;

    public BakimTamamlamaServisi(BakimServisi bakim, BakimTaslakServisi taslak, BakimRepository repo,
                                 BakimBulguRepository bulgular, JdbcTemplate db, Clock saat) {
        this.bakim = bakim;
        this.taslak = taslak;
        this.repo = repo;
        this.bulgular = bulgular;
        this.db = db;
        this.saat = saat;
    }

    @Transactional(readOnly=true,isolation=Isolation.REPEATABLE_READ)
    public Ozet denetle(OturumBilgisi o, long id) {
        return incele(o,id,bakim.teknisyenSirketi(o));
    }

    private Ozet incele(OturumBilgisi o, long id, long s) {
        var t = taslak.getir(o,id);
        var b = bakim.gorevDetayi(o,id);
        var maddeler = repo.maddeler(s,id,null);
        var kayitlar = bulgular.findBySirketIdAndBakimId(s,id);
        var oneri = taslak.hesapla(maddeler,kayitlar);
        var eksik = new ArrayList<Eksik>();
        var an = OffsetDateTime.now(saat);
        long sure = b.baslamaIslemi()==null ? -1 : Duration.between(b.baslamaIslemi(),an).getSeconds();
        if (b.baslama()==null || sure<0) eksik.add(new Eksik(null,null,"Geçerli başlangıç kaydı yok."));
        // Tüm yazma yolları aynı bakım kilidini alır. Onay, alt kayıtların sürümlerini de kapsar.
        String temel = db.queryForObject("""
            select concat(b.id,':',b.version,':',a.surum,':',
                (select string_agg(k.id::text || '.' || k.version,',' order by k.id)
                 from bakim_kanitlari k where k.sirket_id=b.sirket_id and k.bakim_id=b.id))
            from bakimlar b join asansorler a on a.id=b.asansor_id and a.sirket_id=b.sirket_id
            where b.sirket_id=? and b.id=?
            """,String.class,s,id);
        Integer toplam = db.queryForObject("""
            select coalesce(sum(jsonb_array_length(k->'maddeler')),0)
            from bakimlar b cross join lateral jsonb_array_elements(b.sablon_kopyasi->'kategoriler') k
            where b.sirket_id=? and b.id=?
            """,Integer.class,s,id);
        if (maddeler.isEmpty() || toplam!=maddeler.size())
            eksik.add(new Eksik(null,null,"Kontrol listesi eksik."));
        var bulunan = new HashSet<Long>();
        kayitlar.forEach(k -> bulunan.add(k.getMaddeId()));
        for (var m : maddeler) {
            String ad = m.madde()+" · ";
            if (!taslak.gecerli(m) && !(m.uygulanamazIzni() && "DEGERLENDIRILMEDI".equals(m.sonuc())))
                eksik.add(new Eksik(m.id(),"kontrol",ad+"Geçerli değerlendirme ve gerekiyorsa gerekçe girin."));
            if ("UYGUN_DEGIL".equals(m.sonuc()) && !bulunan.contains(m.id()))
                eksik.add(new Eksik(m.id(),"bulgu",ad+"Teknik bulgu ekleyin."));
            if (m.fotografZorunlu() && m.fotograf()==0)
                eksik.add(new Eksik(m.id(),"kanit",ad+"Fotoğraf yükleyin."));
            if (m.belgeZorunlu() && m.belge()==0)
                eksik.add(new Eksik(m.id(),"kanit",ad+"PDF yükleyin."));
            if (m.kanitZorunlu() && m.fotograf()+m.belge()==0 && !m.fotografZorunlu() && !m.belgeZorunlu())
                eksik.add(new Eksik(m.id(),"kanit",ad+"Kanıt yükleyin."));
        }
        if (t.alanlar().islemler().isBlank()) eksik.add(new Eksik(null,"islemler","Gerçekleştirilen işlemleri girin."));
        if (t.alanlar().genel().isBlank()) eksik.add(new Eksik(null,"genel","Genel açıklamayı girin."));
        if (oneri.sonuc()==null) eksik.add(new Eksik(null,"kontrol","Bakım sonucu henüz hesaplanamıyor."));
        var surumler = maddeler.stream().map(KontrolMaddesi::version).toList();
        String version = temel+":"+t.version()+":"+surumler+":"
                +kayitlar.stream().map(k -> k.getId()+"."+k.getVersion()).sorted().toList();
        return new Ozet(version,eksik,oneri,sure,maddeler.stream().filter(taslak::gecerli).count(),
                maddeler.stream().mapToLong(m -> m.fotograf()+m.belge()).sum(),
                kayitlar.stream().map(k -> new Bulgu(k.getBaslik(),k.getOncelik())).toList(),t.version(),surumler);
    }

    @Transactional(isolation=Isolation.READ_COMMITTED)
    public Bitis tamamla(OturumBilgisi o, long id, Onay p) {
        long s = bakim.teknisyenSirketi(o);
        long kim = o.kullaniciId();
        if (!p.onay()) throw new AsansorApiException(BAD_REQUEST,"Tamamlama onayı gerekli.");
        if (bakim.gorev(s,kim,id,true)!=Durum.DEVAM_EDIYOR)
            throw new AsansorApiException(CONFLICT,"Bakım devam etmiyor.");
        var veri = incele(o,id,s);
        Sonuc sonuc = veri.oneri().sonuc();
        if (!veri.eksikler().isEmpty() || !veri.version().equals(p.version()) || sonuc!=p.sonuc())
            throw new AsansorApiException(CONFLICT,"Kayıtlar değişti veya eksik. Özeti yeniden inceleyin.");
        var b = bakim.gorevDetayi(o,id);
        var an = OffsetDateTime.now(saat).atZoneSameInstant(ZoneId.of("Europe/Istanbul")).toOffsetDateTime();
        long sure = Duration.between(b.baslamaIslemi(),an).getSeconds();
        var gun = an.toLocalDate();
        int adet = db.update("""
            update bakimlar set bakim_durumu='TAMAMLANDI',tamamlanma_tarihi=?,bakim_sonucu=?,
                guncelleme_tarihi=?,guncelleyen_kullanici_id=?,version=version+1
            where sirket_id=? and id=? and sorumlu_personel_id=? and bakim_durumu='DEVAM_EDIYOR'
            """,gun,sonuc.name(),an,kim,s,id,kim);
        if (adet!=1) throw new AsansorApiException(CONFLICT,"Bakım güncellenemedi.");
        adet = db.update("""
            update asansorler set son_bakim=?, sonraki_bakim=case
                when bakim_periyodu is null then case when sonraki_bakim>? then sonraki_bakim end
                else cast(cast(? as date)+make_interval(months => case bakim_periyodu
                    when 'Aylık' then 1 when 'İki Aylık' then 2 when 'Üç Aylık' then 3
                    when 'Altı Aylık' then 6 when 'Yıllık' then 12 end) as date) end,
                surum=surum+1,guncelleyen_id=?,guncelleme_tarihi=?
            where sirket_id=? and id=? and arsiv_tarihi is null
            """,gun,gun,gun,kim,an,s,b.asansorId());
        if (adet!=1) throw new AsansorApiException(CONFLICT,"Asansör güncellenemedi.");
        db.update("""
            insert into bakim_islem_gecmisi(sirket_id,bakim_id,kullanici_id,islem_turu,islem_tarihi,
                onceki_durum,yeni_durum,aciklama)
            values (?,?,?,'BAKIM_TAMAMLANDI',?,'DEVAM_EDIYOR','TAMAMLANDI',?)
            """,s,id,kim,an,sonuc.name()+" · "+sure+" saniye");
        return new Bitis(id,Durum.TAMAMLANDI,sonuc,an,sure);
    }
}
