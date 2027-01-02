package com.liftsafe.e2e;

import java.util.*;
import org.junit.jupiter.api.*;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.*;
import org.openqa.selenium.support.ui.*;
import org.springframework.test.context.*;
import static org.junit.jupiter.api.Assertions.*;

import java.time.*;

class BakimArizaE2E extends E2EDestek {

    @Test
    void talimatliBakimPlanlanir() throws Exception {
        plan();
        page.css("textarea[aria-label='Özel Bakım Talimatları']").sendKeys("Kapı kilidini ölç");
        submitPlan();

        one("bakimlar where sirket_id=? and ozel_talimatlar='Kapı kilidini ölç'");
    }

    @Test
    void bitisSaatiDegisinceTahminiSureGuncellenir() throws Exception {
        plan();
        var sure = browser.findElement(By.xpath("//label[contains(.,'Tahmini Süre')]/input"));
        page.set(page.testId("bakim-bitis-saati"), "11:30");

        assertEquals("1 sa 30 dk", sure.getDomProperty("value"));
        assertFalse(sure.isEnabled());
    }

    @Test
    void kritikOncelikGerekceGerektirir() throws Exception {
        admin("#/arizalar/yeni");
        var gerekce = page.css("textarea[name=gerekce]");
        assertNull(gerekce.getDomAttribute("required"));

        page.centeredClick(By.cssSelector("[name=oncelik][value=Kritik]"));

        assertNotNull(gerekce.getDomAttribute("required"));
        assertEquals("Kritik Arızayı İncele", page.css("form button[type=submit]").getText());
    }

    @Test
    void normalArizaOnaysizKaydedilir() throws Exception {
        admin("#/arizalar/yeni");
        page.firstOption("[name=asansor]");
        page.firstOption("[name=tur]");
        page.css("[name=baslik]").sendKeys(name);
        page.set(page.css("[name=tespitGun]"), LocalDate.now().minusDays(1).toString());
        page.set(page.css("[name=tespitSaat]"), "12:00");
        page.css("[name=aciklama]").sendKeys("Kabin lambası yanmıyor");
        page.css("[name=kaynak]").sendKeys("Telefon");
        page.css("[name=oncelik][value=Normal]").click();
        page.css("form button[type=submit]").click();

        page.text("Arıza detayına git");
        one("arizalar where sirket_id=? and oncelik='NORMAL'");
    }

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

    @Test
    void planDuzenle() throws Exception {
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

    @Test
    void personelCakismasi() throws Exception {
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

    @Test
    void bakimTamamla() throws Exception {
        prepareCompany();
        template();
        long plan = seedPlan(day.minusDays(2));
        db.update("update kullanicilar set parola=? where eposta=?",passwordHash,tech);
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

    @Test
    void planGecmisi() throws Exception {
        plan();
        submitPlan();
        page.wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//h2[text()='"+name+"']")));
        page.button("İşlem Geçmişi");
        page.wait.until(ExpectedConditions.textToBePresentInElementLocated(
                By.cssSelector("table[aria-label='İşlem geçmişi'] tbody"),"Bakım Planlandı"));
        one("bakim_islem_gecmisi where sirket_id=? and islem_turu='BAKIM_PLANLANDI'");
    }

    @Test
    void kritikAriza() throws Exception {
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
        long ariza = db.queryForObject("select id from arizalar where sirket_id=?",Long.class,company);
        String adres = BASE + "/#/arizalar/" + ariza;
        browser.get(adres);
        page.css("nav[aria-label='Arıza detayları']");
        browser.get(adres+"/duzenle");
        page.text("Arıza Bilgilerini Düzenle");
        page.css("textarea");
        browser.get(adres+"/mudahale");
        page.text("Bölümleri tek tek veya birlikte taslağa kaydedin.");
        browser.get(adres+"/rapor");
        page.text("Çözüm raporu yalnızca çözümlenen arızalar için kullanılabilir.");
        db.update("""
                update arizalar set durum='COZUMLENDI', mudahale_baslangici=now(), cozum_zamani=now(),
                    cozum_aciklamasi='Kapı ayarı doğrulandı', guncelleyen_kullanici_id=?, guncelleme_tarihi=now()
                where sirket_id=? and id=?
                """,id,company,ariza);
        browser.get(BASE + "/#/arizalar");
        page.css(".bm.ariza");
        browser.get(adres);
        page.css("a[href$='/rapor']").click();
        page.text("Kapı ayarı doğrulandı");
        one("arizalar where sirket_id=? and oncelik='KRITIK' and oncelik_gerekcesi='Kabin hareket riski'");
    }
}
