package com.liftsafe.integration;

import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.UUID;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class Pdd044MigrationIT {
    @Test
    void eskiBulguZamaniVeSirketSiniriKorunur() throws Exception {
        String adres = "jdbc:postgresql://127.0.0.1:" + System.getenv("PDD_IZOLE_PORT") + "/pdd044_test";
        String parola = System.getenv("PDD_IZOLE_PAROLA");
        String sema = "pdd_" + UUID.randomUUID().toString().replace("-", "");
        try (var baglanti = DriverManager.getConnection(adres, "pdd044", parola);
             var sql = baglanti.createStatement()) {
            sql.execute("create schema " + sema);
            try {
                sql.execute("set search_path to " + sema);
                var ayar = Flyway.configure().dataSource(adres, "pdd044", parola).schemas(sema);
                ayar.target("12").load().migrate();
                sql.execute("""
                    insert into sirketler(ad,vergi_no) values ('A','1'),('B','2');
                    insert into kullanicilar(sirket_id,ad,soyad,eposta,parola)
                        values (1,'Ada','Test','a@example.org','x'),(2,'Ece','Test','b@example.org','x');
                    insert into asansorler(sirket_id,olusturan_id,istek_id,kod,ad,marka,model,bina,adres)
                        select id,id,gen_random_uuid(),ad,ad,ad,ad,ad,ad from sirketler order by id;
                    insert into arizalar(sirket_id,asansor_id,ariza_numarasi,baslik,aciklama,ariza_turu,
                        bildirim_kaynagi,oncelik,olusturan_kullanici_id)
                        select id,id,ad,ad,ad,'DIGER','Test','NORMAL',id from sirketler order by id;
                    insert into ariza_mudahaleleri(sirket_id,ariza_id,kullanici_id,sonuc) values (1,1,1,'TASLAK');
                    insert into ariza_teknik_bulgulari(sirket_id,mudahale_id,aciklama,oncelik)
                        values (1,1,'Kapı','KRITIK');
                    """);
                assertEquals("23505", assertThrows(SQLException.class, () -> sql.execute(
                        "insert into ariza_mudahaleleri(sirket_id,ariza_id,kullanici_id,sonuc) values (1,1,1,'TASLAK')")).getSQLState());
                var son = ayar.target("14").load();
                assertEquals(2, son.migrate().migrationsExecuted);
                son.validate();
                try (var r = sql.executeQuery("""
                        select b.tespit_zamani=m.kayit_zamani from ariza_teknik_bulgulari b
                        join ariza_mudahaleleri m on m.id=b.mudahale_id
                        """)) {
                    assertTrue(r.next() && r.getBoolean(1));
                }
                assertEquals("23503", assertThrows(SQLException.class, () -> sql.execute("""
                    insert into ariza_bildirim_dosyalari(sirket_id,ariza_id,dosya_turu,dosya_adi,depolama_anahtari,
                        mime_turu,boyut_bayt,yukleyen_kullanici_id,mudahale_id,kategori,bulgu_id)
                    values (2,2,'BELGE','test.pdf','test','application/pdf',1,2,1,'TEST',1)
                    """)).getSQLState());
                ayar.target("22").load().migrate();
                sql.execute("update kullanicilar set profil_fotografi=decode('010203','hex'), profil_mime='image/png' where id=1");
                var yeni = ayar.target("24").load();
                assertEquals(2, yeni.migrate().migrationsExecuted);
                yeni.validate();
                var v25 = ayar.target("25").load();
                assertEquals(1,v25.migrate().migrationsExecuted);
                v25.validate();
                assertEquals(0,v25.migrate().migrationsExecuted);
                var v26 = ayar.target("26").load();
                assertEquals(1,v26.migrate().migrationsExecuted);
                v26.validate();
                assertEquals("23514",assertThrows(java.sql.SQLException.class, () ->
                    sql.execute("insert into platform_sirket_profili(sirket_id,kullanici_limiti) values(1,0)")).getSQLState());
                var v27 = ayar.target("27").load();
                assertEquals(1,v27.migrate().migrationsExecuted);
                v27.validate();
                assertEquals(0,v27.migrate().migrationsExecuted);
                var v29 = ayar.target("29").load();
                assertEquals(2,v29.migrate().migrationsExecuted);
                v29.validate();
                assertEquals(0,v29.migrate().migrationsExecuted);
                var v31 = ayar.target("31").load();
                assertEquals(2,v31.migrate().migrationsExecuted);
                v31.validate();
                assertEquals(0,v31.info().pending().length);
                sql.execute("insert into sirket_yonetim_audit(sirket_id,islem_sahibi,istek,islem,gerekce) values(1,1,gen_random_uuid(),'NOT','Test')");
                for (String komut : java.util.List.of("update sirket_yonetim_audit set gerekce='X'",
                        "delete from sirket_yonetim_audit","truncate sirket_yonetim_audit")) {
                    assertEquals("P0001",assertThrows(java.sql.SQLException.class, () -> sql.execute(komut)).getSQLState());
                }
                sql.execute("insert into sirket_durum_audit(sirket_id,eski_durum,yeni_durum,gerekce,islem_sahibi) values(1,'Aktif','Pasif','Test',1)");
                for (String komut : java.util.List.of("update sirket_durum_audit set gerekce='X'",
                        "delete from sirket_durum_audit","truncate sirket_durum_audit")) {
                    assertEquals("P0001",assertThrows(java.sql.SQLException.class, () -> sql.execute(komut)).getSQLState());
                }
                try (var r = sql.executeQuery("""
                    select count(*) from kullanicilar where id=1 and sirket_id=1 and
                    profil_fotografi=decode('010203','hex') and kayit_istegi is null and dogum_tarihi is null and ilk_basarili_giris is null and oturum_surumu=0
                    """)) {
                    assertTrue(r.next());
                    assertEquals(1,r.getInt(1));
                }
            } finally {
                // Yalnız bu çalıştırmanın oluşturduğu rastgele şemayı kaldır.
                sql.execute("drop schema " + sema + " cascade");
            }
        }
    }
}

