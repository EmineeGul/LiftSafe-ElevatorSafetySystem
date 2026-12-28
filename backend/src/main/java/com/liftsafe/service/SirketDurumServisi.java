package com.liftsafe.service;

import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.exception.AsansorApiException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static com.liftsafe.config.GelistirmeVerisiYukleyicisi.*;
import static org.springframework.http.HttpStatus.*;

@Service
public class SirketDurumServisi {
    public record Degisiklik(String eski, String yeni, String gerekce, Boolean onay, Long surum) {}
    private final JdbcTemplate db;

    public SirketDurumServisi(JdbcTemplate db) { this.db = db; }

    private static final String KRITIK = """
        select exists (
            select 1 from arizalar where sirket_id=? and durum not in ('COZUMLENDI','IPTAL_EDILDI')
              and (oncelik='KRITIK' or bildirilen_guvenlik_riski='RISK_BILDIRILDI'
                   or kabinde_mahsur_kalan_var or yaralanma_bildirildi)
            union all select 1 from ariza_teknik_bulgulari where sirket_id=?
              and oncelik='KRITIK' and kapanis_zamani is null
            union all select 1 from denetim_bulgulari where sirket_id=? and kritik and kapanis_tarihi is null
            union all select 1 from bakimlar b where b.sirket_id=?
              and b.bakim_durumu in ('PLANLANDI','DEVAM_EDIYOR')
              and (b.oncelik='KRITIK' or exists (select 1 from bakim_bulgulari f
                  where f.sirket_id=b.sirket_id and f.bakim_id=b.id and f.oncelik='KRITIK'))
        )
        """;

    @Transactional
    public void degistir(OturumBilgisi oturum, long id, Degisiklik istek) {
        PlatformSirketServisi.yetki(oturum);
        String neden = istek.gerekce() == null ? "" : istek.gerekce().strip();
        String yeni = istek.yeni();
        if (!Boolean.TRUE.equals(istek.onay()) || neden.isBlank() || neden.length() > 500
                || istek.surum() == null || yeni == null || !List.of("Aktif","Pasif","Askıya alındı").contains(yeni)) {
            throw new AsansorApiException(BAD_REQUEST, "Hedef durum, gerekçe ve açık onay gerekli.");
        }
        if (!PlatformSirketServisi.auditVar(db)) {
            throw new AsansorApiException(SERVICE_UNAVAILABLE, "Durum geçmişi altyapısı hazır değil.");
        }
        if (oturum.sirket() != null && oturum.sirket().id() == id) {
            com.liftsafe.izleme.TeknikKayitlar.izolasyonEngeli();
            throw new AsansorApiException(CONFLICT, "Kendi şirketinizin durumunu değiştiremezsiniz.");
        }
        var satir = db.query("""
            select aktif from sirketler where id=? and not (ad=? and vergi_no=?) for update
            """, (r,i) -> r.getBoolean(1), id, TEST_SIRKETI, TEST_VERGI_NO);
        if (satir.isEmpty()) throw new AsansorApiException(NOT_FOUND, "Şirket bulunamadı.");
        db.update("insert into platform_sirket_profili(sirket_id) values (?) on conflict do nothing", id);
        var profil = db.queryForMap("""
            select teknik_kayit,durum_detayi from platform_sirket_profili where sirket_id=? for update
            """, id);
        if (Boolean.TRUE.equals(profil.get("teknik_kayit"))) {
            throw new AsansorApiException(NOT_FOUND, "Şirket bulunamadı.");
        }
        boolean aktif = satir.get(0);
        Object detay = profil.get("durum_detayi");
        String eski = aktif ? ("DENEME".equals(detay) ? "Deneme" : "Aktif")
                : ("ASKIDA".equals(detay) ? "Askıya alındı" : "Pasif");
        Long surum = db.queryForObject("select coalesce(max(id),0) from sirket_durum_audit where sirket_id=?", Long.class,id);
        if (!eski.equals(istek.eski()) || !surum.equals(istek.surum())) {
            throw new AsansorApiException(CONFLICT, "Şirket durumu değişti. Listeyi yenileyin.");
        }
        if (yeni.equals(eski) || (!aktif && "Askıya alındı".equals(yeni))) {
            throw new AsansorApiException(CONFLICT, "Bu durum geçişi kullanılamıyor.");
        }
        boolean ac = "Aktif".equals(yeni);
        if (!ac && Boolean.TRUE.equals(db.queryForObject(KRITIK, Boolean.class, id,id,id,id))) {
            throw new AsansorApiException(CONFLICT, "Açık kritik kayıtlar nedeniyle şirket erişimi kapatılamaz.");
        }
        db.update("update sirketler set aktif=? where id=?", ac,id);
        db.update("update platform_sirket_profili set durum_detayi=? where sirket_id=?",
                "Askıya alındı".equals(yeni) ? "ASKIDA" : null,id);
        if (aktif && !ac) {
            db.update("update kullanicilar set oturum_surumu=oturum_surumu+1 where sirket_id=?",id);
        }
        db.update("""
            insert into sirket_durum_audit(sirket_id,eski_durum,yeni_durum,gerekce,islem_sahibi)
            values (?,?,?,?,?)
            """,id,eski,yeni,neden,oturum.kullaniciId());
    }
}
