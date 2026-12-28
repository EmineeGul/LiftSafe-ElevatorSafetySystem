package com.liftsafe.service;

import com.liftsafe.dto.OturumBilgisi;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ErisimDenetimi {
    private final JdbcTemplate db;

    public ErisimDenetimi(JdbcTemplate db) { this.db=db; }

    @Transactional(propagation=Propagation.REQUIRES_NEW)
    public void ret(OturumBilgisi kim, int durum, String yol) {
        String olay=switch (durum) {
            case 401 -> "Oturum doğrulanamadı";
            case 403 -> "Erişim reddedildi";
            case 423 -> "İşlem engellendi";
            default -> "İşlem başarısız";
        };
        String alan="Oturumlar";
        if (kim!=null && durum!=401 && durum!=403) {
            if (yol.startsWith("/api/super-admin/sirketler/finans/")) alan="Finans";
            else if (yol.matches("/api/super-admin/sirketler/(abonelikler|paketler)/.*")) alan="Abonelik";
            else if (yol.startsWith("/api/super-admin/sirketler/")) alan="Şirketler";
            else if (yol.startsWith("/api/super-admin/sistem-ayarlari")) alan="Sistem";
            else if (yol.startsWith("/api/sirket-admin/kullanicilar") || yol.startsWith("/api/profil")) alan="Kullanıcılar";
            else if (yol.matches("/api/(asansorler|bakimlar|arizalar|denetimler)(/.*)?")) alan="Teknik operasyon";
        }
        db.update("""
            insert into denetim_olayi(kaynak,sirket,kullanici,olay,sonuc,alan)
            values ('GUV',?,?,?,?,?)
            """,kim==null || kim.sirket()==null ? null : kim.sirket().id(),
                kim==null ? null : kim.kullaniciId(),olay,durum==403 || durum==423 ? "Engellendi":"Başarısız",alan);
    }

    @Transactional
    public void cikis(OturumBilgisi kim,java.time.Instant baslangic) {
        db.update("""
            insert into hesap_hareketleri(kullanici_id,sirket_id,islem,cikis_baslangici)
            select id,sirket_id,'Oturum kapatıldı',? from kullanicilar where id=?
            on conflict (kullanici_id,cikis_baslangici) do nothing
            """,java.sql.Timestamp.from(baslangic),kim.kullaniciId());
    }
}
