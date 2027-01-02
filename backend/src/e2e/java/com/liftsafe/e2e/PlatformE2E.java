package com.liftsafe.e2e;

import java.time.LocalDate;
import java.time.ZoneId;
import org.junit.jupiter.api.*;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.*;
import static org.junit.jupiter.api.Assertions.*;

class PlatformE2E extends E2EDestek {

    @Test
    void sirketAskisiOnayOlmadanKaydedilemez() throws Exception {
        enter("/sirketler");
        ui.css("input[aria-label='Şirket ara']").sendKeys(firm);
        ui.css(".sy-liste [aria-busy='false'] summary[aria-label='" + firm + " işlemleri']");
        ui.menu(firm, "Askıya al");
        ui.css("dialog[open] textarea").sendKeys("Sözleşme incelemesi");

        var onay = ui.css("dialog[open] input[type=checkbox]");
        assertFalse(onay.isSelected());
        assertFalse(ui.css("dialog[open] button[type=submit]").isEnabled());
        one("sirketler where id=? and aktif", company);
    }

    @Test
    void platformSayfalari() throws Exception {
        enter("");
        page.text("Platform Genel Bakış");
        String adres = BASE + "/#/super-admin/";
        browser.get(adres+"sirketler/LS-"+company);
        page.text(firm);
        browser.get(adres+"kullanicilar");
        page.text("Yeni Kullanıcı Ekle");
        page.css("a[href*='/kullanicilar/yeni']").click();
        page.css("form.sa-kolon");
        browser.get(adres+"sistem-izleme");
        page.text("Genel sistem sağlığı");
        browser.get(adres+"islem-gecmisi");
        page.text("İşlem yoğunluğu");
        browser.get(adres+"sistem-ayarlari");
        page.text("Kritik işlemler");
    }

    PlatformPage ui;
    String firm, tariff;
    long pack;
    final LocalDate today=LocalDate.now(ZoneId.of("Europe/Istanbul"));

    @BeforeEach void fixture() {
        ui=new PlatformPage(browser);
        firm="Lift C4 "+id;
        tariff="Plan C4 "+id;
        company=db.queryForObject("insert into sirketler(ad,vergi_no) values (?,?) returning id",Long.class,firm,id.toString());
        db.update("""
            insert into platform_sirket_profili(sirket_id,paket,abonelik_durumu,abonelik_bitisi,kullanici_limiti,asansor_limiti)
            values(?,?,'AKTIF',?,5,10)
            """,company,tariff,today.plusMonths(1));
        pack=db.queryForObject("""
            insert into platform_paket(ad,aktif,aylik,kdv,kullanici,asansor,depolama_gb)
            values(?,true,100,20,5,10,2) returning id
            """,Long.class,tariff);
    }

    void enter(String path) throws Exception {
        ui.open("#/super-admin"+path);
        ui.login(email,password);
    }

    void one(String query,Object... params) {
        assertEquals(1,db.queryForObject("select count(*) from "+query,Integer.class,params));
    }

    @Test
    void sirketVeIlkYonetici() throws Exception {
        enter("/sirketler/yeni");
        String title="Atlas Servis "+id;
        ui.fill("Şirket unvanı",title);
        ui.fill("Kısa ad","Atlas");
        ui.choose("Şirket türü","Anonim");
        ui.fill("Vergi dairesi","Merkez");
        ui.fill("Vergi / T.C.","1234567890");
        ui.fill("İl *","İzmir");
        ui.fill("İlçe","Konak");
        ui.fill("Telefon *","05555555555");
        ui.fill("Kurumsal e-posta","atlas"+id+"@example.org");
        ui.label("Açık adres","textarea").sendKeys("Sokak 5");
        ui.choose("Faaliyet alanı","Montaj");
        ui.fill("Ad *","Deniz");
        ui.fill("Soyad","Can");
        ui.click("Güvenli geçici parola üret");
        ui.click(tariff);
        ui.set(ui.label("Başlangıç *","input"),today.toString());
        ui.choose("Fatura türü","E-Fatura");
        ui.choose("Ödeme yöntemi","Kredi kartı");
        ui.centeredClick(By.xpath("//label[contains(.,'Bilgileri ve belgeleri')]/input"));
        ui.click("Şirketi Oluştur");
        ui.wait.until(ExpectedConditions.urlMatches(".*/#/super-admin/sirketler$"));
        one("""
            sirketler s join kullanicilar k on k.sirket_id=s.id join kullanici_rolleri u on u.kullanici_id=k.id
            join roller r on r.id=u.rol_id join sirket_yapilandirma y on y.sirket_id=s.id
            where s.ad=? and k.ad='Deniz' and k.parola_degistirilmeli and r.ad='SIRKET_ADMIN' and y.paket_id=?
            """,title,pack);
    }

    @Test
    void askidaAudit() throws Exception {
        enter("/sirketler");
        // The shared suite can put this company beyond the first ten rows.
        ui.css("input[aria-label='Şirket ara']").sendKeys(firm);
        ui.css(".sy-liste [aria-busy='false'] summary[aria-label='"+firm+" işlemleri']");
        ui.menu(firm,"Askıya al");
        ui.css("dialog[open] textarea").sendKeys("Sözleşme incelemesi");
        ui.css("dialog[open] input[type=checkbox]").click();
        ui.css("dialog[open] button[type=submit]").click();
        ui.text(firm+" · Aktif → Askıya alındı");
        one("""
            sirket_durum_audit a join sirketler s on s.id=a.sirket_id where a.sirket_id=? and not s.aktif
            and eski_durum='Aktif' and yeni_durum='Askıya alındı' and islem_sahibi=? and gerekce='Sözleşme incelemesi'
            """,company,id);
    }

    void contract() {
        db.update("""
            insert into sirket_yapilandirma(sirket_id,paket_id,baslangic,bitis,depolama_gb,ayarlar,hesap)
            values(?,?,?,?,2,'{"donem":"Aylık","deneme":0,"moduller":["GUVENLIK","AUDIT"],"yenile":false}',
                '{"fiyat":100,"matrah":100,"toplam":120}')
            """,company,pack,today,today.plusMonths(1));
    }

    @Test
    void abonelikKotasi() throws Exception {
        contract();
        enter("/abonelikler");
        ui.menu(firm,"Özel Kota Tanımla");
        ui.change("kullanici","8");
        ui.apply();
        one("platform_sirket_profili where sirket_id=? and kullanici_limiti=8 and asansor_limiti=10",company);
        one("sirket_yonetim_audit where sirket_id=? and islem_sahibi=?",company,id);
    }

    void finance() throws Exception {
        enter("/finans");
        ui.wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("select[aria-label='Şirket'] option[value='LS-"+company+"']")));
        new Select(ui.css("select[aria-label='Şirket']")).selectByValue("LS-"+company);
    }

    @Test
    void odemeTekrari() throws Exception {
        db.update("insert into sirket_fatura(sirket_id,numara,donem,tarih,vade,tutar) values (?,'C4-F','C4',?,?,100)",company,today,today.plusDays(7));
        db.update("""
            insert into sirket_tahsilat(sirket_id,referans,fatura_no,zaman,tutar,yontem,istek,durum)
            values(?,'C4-R','C4-F',now(),100,'EFT',gen_random_uuid(),'BEKLIYOR')
            """,company);
        finance();
        ui.click("Ödeme kaydet");
        ui.field("referans","C4-R");
        ui.field("yontem","EFT");
        ui.field("tutar","100");
        ui.submitFinance();
        ui.text("Kullanılabilir bakiye aşılıyor");
        one("sirket_tahsilat where sirket_id=?",company);
        ui.click("Ödeme Geçmişi");
        ui.centeredClick(By.xpath("//tr[contains(.,'C4-F')]//button[text()='Doğrula']"));
        ui.submitFinance();
        ui.text("Manuel ödeme doğrulandı");
        one("sirket_tahsilat where sirket_id=? and durum='DOGRULANDI' and tutar=100 and dogrulama is not null",company);
    }
}

class PlatformPage extends GirisPage {
    PlatformPage(ChromeDriver browser) { super(browser); }

    void click(String text) {
        centeredClick(By.xpath("//button[contains(.,'"+text+"')]"));
    }

    WebElement label(String title,String tag) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(
            By.xpath("//label[starts-with(normalize-space(.),'"+title+"')]/"+tag)));
    }

    void fill(String title,String value) { label(title,"input").sendKeys(value); }
    void choose(String title,String value) { new Select(label(title,"select")).selectByVisibleText(value); }

    void contains(String selector,String value) {
        wait.until(ExpectedConditions.textToBePresentInElementLocated(By.cssSelector(selector),value));
    }

    void menu(String title,String action) {
        centeredClick(By.cssSelector("summary[aria-label='"+title+" işlemleri']"));
        centeredClick(By.xpath("//details[@open]//button[normalize-space(.)='"+action+"']"));
    }

    void change(String key,String value) {
        WebElement input=css("input[name="+key+"]");
        input.sendKeys(Keys.chord(Keys.CONTROL,"a"),value);
    }

    void apply() {
        field("gerekce","Kapasite planlaması");
        css("dialog[open] button.sa-vurgu").click();
        wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector("dialog[open]")));
    }

    void submitFinance() {
        field("gerekce","Fatura kontrolü");
        centeredClick(By.cssSelector(".fn-form button[type=submit]"));
    }
}
