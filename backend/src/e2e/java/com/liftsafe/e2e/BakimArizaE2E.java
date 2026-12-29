package com.liftsafe.e2e;

import java.util.*;
import java.time.Duration;
import org.junit.jupiter.api.*;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.*;
import org.openqa.selenium.support.ui.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.*;
import static org.junit.jupiter.api.Assertions.*;

import java.time.*;

class BakimArizaE2E extends E2EDestek {
    private final LocalDate day = LocalDate.now(ZoneId.of("Europe/Istanbul")).plusDays(2);

    void one(String sql) {
        assertEquals(1,db.queryForObject("select count(*) from "+sql,Integer.class,company));
    }

    void plan() throws Exception {
        admin("#/bakimlar/yeni");
        page.centeredClick(By.xpath("//*[@data-testid='bakim-asansor-secimi']//button[contains(.,'BLOK')]"));
        new Select(page.testId("bakim-turu-select")).selectByValue("PERIYODIK");
        page.testId("bakim-basligi-input").sendKeys(name);
        page.firstOption("[data-testid=bakim-kontrol-listesi-secimi]");
        page.set(page.testId("bakim-planlanan-tarih"),day.toString());
        page.set(page.testId("bakim-baslangic-saati"),"10:00");
        page.set(page.testId("bakim-bitis-saati"),"11:00");
        page.css("[data-testid=bakim-personel-secimi] button").click();
    }

    void submitPlan() {
        page.css("[data-testid=bakim-musaitlik-durumu] .yp-ok");
        page.testId("bakim-planla-button").click();
        page.wait.until(ExpectedConditions.urlMatches(".*/#/bakimlar/[0-9]+$"));
        page.text(name);
    }

    @Test void talimatliPlan() throws Exception {
        plan();
        page.css("textarea[aria-label='Özel Bakım Talimatları']").sendKeys("Freni incele");
        submitPlan();
        one("bakimlar where sirket_id=? and bakim_durumu='PLANLANDI' and ozel_talimatlar='Freni incele'");
    }

    @Test void planDuzenle() throws Exception {
        plan();
        submitPlan();
        page.css("a[href$='/duzenle']").click();
        page.css("textarea[aria-label='Özel bakım talimatları']").sendKeys("Kapıyı incele");
        page.button("Değişiklikleri Kaydet");
        page.css("dialog[open] .panel-ana-dugme").click();
        page.wait.until(ExpectedConditions.urlMatches(".*/#/bakimlar/[0-9]+$"));
        one("bakimlar where sirket_id=? and ozel_talimatlar='Kapıyı incele'");
    }

    long seedPlan(LocalDate date) {
        return db.queryForObject("""
            insert into bakimlar(sirket_id,asansor_id,bakim_numarasi,bakim_turu,bakim_durumu,oncelik,
                planlanan_tarih,sorumlu_personel_id,olusturan_kullanici_id,istek_id,bakim_basligi,
                planlanan_baslangic_saati,tahmini_bitis_saati,tahmini_sure_dakika,sablon_id,sablon_kopyasi)
            select ?,?,'BK-'||cast(? as text),tur,'PLANLANDI','NORMAL',?,
                (select id from kullanicilar where eposta=?),?,gen_random_uuid(),'Kabin testi',
                '10:00','11:00',60,id,to_jsonb(s) from bakim_sablonlari s where ad=? returning id
            """, Long.class,company,tower(),company,date,tech,id,name);
    }

    void template() {
        db.update("""
            insert into bakim_sablonlari(ad,surum,tur,kategoriler)
            values (?,1,'PERIYODIK','[{"ad":"Kabin","maddeler":["Kapı hareketi"]}]')
            """,name);
    }

    @Test void personelCakismasi() throws Exception {
        plan();
        template();
        seedPlan(day);
        page.set(page.testId("bakim-baslangic-saati"),"10:15");
        page.css("[data-testid=bakim-musaitlik-durumu] .yp-hata");
        page.testId("bakim-planla-button").click();
        page.text("Eksik alanları ve müsaitlik kontrollerini gözden geçirin.");
        one("bakimlar where sirket_id=?");
        page.set(page.testId("bakim-bitis-saati"),"12:00");
        page.set(page.testId("bakim-baslangic-saati"),"11:00");
        submitPlan();
        one("bakimlar b join kullanicilar u on u.id=b.sorumlu_personel_id where b.sirket_id=? and b.planlanan_baslangic_saati='11:00' and u.ad='Teknik'");
    }

    @Test void bakimTamamla() throws Exception {
        prepareCompany();
        template();
        long plan = seedPlan(day.minusDays(2));
        db.update("update kullanicilar set parola=? where eposta=?",encoder.encode(password),tech);
        page.open("#/bakimlar/"+plan);
        page.login(tech,password);
        page.button("Başlat");
        page.css("input[name=kontrol]");
        page.wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//label[contains(.,'Sorun yok')]"))).click();
        page.css("#islemler").sendKeys("Kapı ayarı yapıldı");
        page.css("#genel").sendKeys("Kapı normal çalışıyor");
        page.button("Taslağı Kaydet");
        page.button("Bakımı Tamamla");
        page.css("dialog[open] input[type=checkbox]").click();
        page.button("Onayla ve Tamamla");
        page.text("Bakım tamamlandı");
        one("bakimlar where sirket_id=? and bakim_durumu='TAMAMLANDI'");
    }

    @Test void planGecmisi() throws Exception {
        plan();
        submitPlan();
        page.wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//h2[text()='"+name+"']")));
        page.button("İşlem Geçmişi");
        page.wait.until(ExpectedConditions.textToBePresentInElementLocated(
                By.cssSelector("table[aria-label='İşlem geçmişi'] tbody"),"Bakım Planlandı"));
        one("bakim_islem_gecmisi where sirket_id=? and islem_turu='BAKIM_PLANLANDI'");
    }

    @Test void kritikAriza() throws Exception {
        admin("#/arizalar/yeni");
        page.firstOption("[name=asansor]");
        page.firstOption("[name=tur]");
        page.css("[name=baslik]").sendKeys(name);
        page.set(page.css("[name=tespitGun]"),java.time.LocalDate.now().minusDays(1).toString());
        page.set(page.css("[name=tespitSaat]"),"12:00");
        page.css("[name=aciklama]").sendKeys("Kabin kapısı kapanmıyor");
        page.css("[name=kaynak]").sendKeys("Telefon");
        page.css("[name=oncelik][value=Kritik]").click();
        page.field("gerekce","Kabin hareket riski");
        page.css("form button[type=submit]").click();
        page.button("Kritik Arızayı Kaydet");
        page.text("Arıza detayına git");
        one("arizalar where sirket_id=? and oncelik='KRITIK' and oncelik_gerekcesi='Kabin hareket riski'");
    }

    void fault(String action) throws Exception {
        prepareCompany();
        long key=db.queryForObject("""
            insert into arizalar(sirket_id,asansor_id,ariza_numarasi,baslik,aciklama,ariza_turu,
                bildirim_kaynagi,oncelik,olusturan_kullanici_id,bildirim_zamani,tespit_zamani)
            values (?,?,?,'Kapı sorunu','Kapı kapanmıyor','DIGER','Telefon','NORMAL',?,
                now()-interval '1 hour',now()-interval '2 hours') returning id
            """,Long.class,company,tower(),"AR-"+id,id);
        page.open("#/arizalar/"+key+"/"+action);
        page.login(email,password);
    }

    @Test void arizaDuzenle() throws Exception {
        fault("duzenle");
        page.field("baslik",Keys.chord(Keys.CONTROL,"a")+"Kilit sorunu");
        page.field("gerekce","Arıza kaynağı netleşti");
        page.button("Arıza Bilgilerini Güncelle");
        page.button("Değişiklikleri Onayla");
        page.wait.until(ExpectedConditions.urlMatches(".*/#/arizalar/[0-9]+$"));
        one("arizalar where sirket_id=? and baslik='Kilit sorunu'");
    }

    void intervention(boolean finding) throws Exception {
        fault("mudahale");
        page.field("teknikInceleme","Kapı kilidi incelendi");
        String action = finding?"Teknik Bulgu Ekle":"Teknik Müdahale Ekle";
        page.centeredClick(By.xpath("//button[contains(.,'"+action+"')]"));
        page.set(page.css("[name=an]"),LocalDateTime.now(ZoneId.of("Europe/Istanbul"))
                .minusMinutes(5).withSecond(0).withNano(0).toString());
        if (finding) page.firstOption("select[name=oncelik]");
        else page.field("sonucNotu","Ayar kontrol edildi");
        page.css("form[data-bolum="+(finding?"tespit":"islem")+"] textarea[name=aciklama]").sendKeys("Kilit ayarı");
    }

    @Test void teknikBulgu() throws Exception {
        intervention(true);
        page.button("Taslağı Kaydet");
        page.text("Taslak kaydedildi");
        one("ariza_teknik_bulgulari b join ariza_mudahaleleri m on m.id=b.mudahale_id where b.sirket_id=? and b.aciklama='Kilit ayarı' and m.teknik_inceleme='Kapı kilidi incelendi' and m.sonuc='TASLAK'");
    }

    void finish(boolean success) throws Exception {
        intervention(false);
        page.field("madde","Kapı kilidi");
        new Select(page.css("[name=uygun]")).selectByValue(String.valueOf(success));
        if (!success) page.css("[data-bolum=kontroller] textarea").sendKeys("Kilit takılıyor");
        String result=success?"COZUMLENDI":"COZUMLENEMEDI";
        page.centeredClick(By.cssSelector("[name=teknikSonuc][value="+result+"]"));
        page.field(success?"cozumAciklamasi":"gerekce",success?"Kilit ayarlandı":"Parça gerekli");
        page.button("Taslağı Kaydet");
        page.text("Taslak kaydedildi");
        page.button("Müdahaleyi Tamamla");
        page.button("Onayla ve Tamamla");
        page.text(success?"Arıza çözümlendi.":"Arıza açık bırakıldı.");
        one("arizalar a join ariza_mudahaleleri m on m.ariza_id=a.id where a.sirket_id=? and a.durum='"
            +(success?"COZUMLENDI":"MUDAHALE_EDILIYOR")+"' and m.teknik_sonuc='"+result+"' and m.sonuc='"+(success?"COZULDU":"BASARISIZ")+"' and a.cozum_zamani is "+(success?"not null":"null"));
    }

    @Test void acikKalir() throws Exception { finish(false); }
    @Test void cozum() throws Exception { finish(true); }
}
