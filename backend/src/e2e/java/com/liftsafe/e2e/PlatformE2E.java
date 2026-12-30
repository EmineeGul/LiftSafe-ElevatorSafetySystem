package com.liftsafe.e2e;

import java.time.LocalDate;
import java.time.ZoneId;
import org.junit.jupiter.api.*;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.*;
import static org.junit.jupiter.api.Assertions.*;

class PlatformE2E extends E2EDestek {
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

    @Test void genelBakis() throws Exception {
        db.update("update sirketler set aktif=false where id=?",company);
        enter("");
        int total=db.queryForObject("select count(*) from sirketler",Integer.class);
        int active=db.queryForObject("select count(*) from sirketler where aktif",Integer.class);
        ui.kpi(1,total);
        ui.kpi(2,active);
        assertTrue(total>active);
        ui.text(firm);
    }

    @Test void sirketVeIlkYonetici() throws Exception {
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

    @Test void detayKotalari() throws Exception {
        db.update("""
            insert into asansorler(sirket_id,olusturan_id,istek_id,kod,ad,marka,model,bina,adres)
            values(?,?,gen_random_uuid(),'C4','Kule','A','B','C','D')
            """,company,id);
        enter("/sirketler/LS-"+company);
        ui.text(firm);
        ui.click("Kullanım ve Kotalar");
        ui.contains(".sd-kotalar > div:nth-child(2)","Kalan 9");
        ui.contains(".sd-kotalar > div:first-child","Kalan 5");
        one("asansorler a join platform_sirket_profili p using(sirket_id) where a.sirket_id=? and p.asansor_limiti=10",company);
    }

    @Test void askidaAudit() throws Exception {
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

    @Test void paketFiyati() throws Exception {
        contract();
        enter("/abonelikler");
        ui.menu(tariff,"Fiyat Güncelle");
        ui.change("aylik","175");
        ui.apply();
        one("platform_paket where id=? and aylik=175",pack);
        one("paket_yonetim_audit where paket_id=? and islem_sahibi=?",pack,id);
        one("sirket_yapilandirma where sirket_id=? and hesap->>'fiyat'='100'",company);
    }

    @Test void abonelikKotasi() throws Exception {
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

    @Test void faturaVergisi() throws Exception {
        finance();
        ui.click("Fatura oluştur");
        ui.field("numara","FAT-"+id);
        ui.change("donem","C4");
        ui.set(ui.css("[name=vade]"),today.plusDays(7).toString());
        ui.field("oran","20");
        ui.field("tutar","120");
        ui.submitFinance();
        ui.text("Fatura oluşturuldu");
        one("sirket_fatura where sirket_id=? and numara=? and tutar=120 and vergi=20 and vergi_orani=20",company,"FAT-"+id);
    }

    @Test void odemeTekrari() throws Exception {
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

    @Test void parolaPolitikasi() throws Exception {
        enter("/sistem-ayarlari");
        WebElement limit=ui.label("En az parola uzunluğu","input");
        ui.wait.until(ExpectedConditions.elementToBeClickable(limit));
        ui.set(limit,"11");
        ui.click("Doğrula");
        ui.text("Parola alt sınırı 12–20 karakter olmalıdır.");
        one("platform_ayarlari where minimum=12");
        assertEquals(0,db.queryForObject("select count(*) from platform_ayar_audit",Integer.class));
    }

    @Test void merkeziAudit() throws Exception {
        db.update("""
            with other_firm as (insert into sirketler(ad,vergi_no) values ('Kontrol',?) returning id)
            insert into sirket_durum_audit(sirket_id,eski_durum,yeni_durum,gerekce,islem_sahibi)
            select id,'Pasif','Aktif','Kontrol kaydı',? from other_firm
            ""","9"+id,id);
        long event=db.queryForObject("""
            insert into sirket_durum_audit(sirket_id,eski_durum,yeni_durum,gerekce,islem_sahibi)
            values(?,'Pasif','Aktif','Gizli işlem açıklaması',?) returning id
            """,Long.class,company,id);
        enter("/islem-gecmisi");
        By rows=By.xpath("//table[thead//th[text()='İşlem no']]/tbody/tr[td/button]");
        ui.wait.until(d -> d.findElements(rows).size()>=2);
        ui.field("sirket",company.toString());
        new Select(ui.css("select[name=kaynak]")).selectByValue("DRM");
        ui.click("Filtrele");
        ui.wait.until(ExpectedConditions.numberOfElementsToBe(rows,1));
        ui.centeredClick(By.xpath("//table[thead//th[text()='İşlem no']]//button[text()='DRM-"+event+"']"));
        ui.contains("#ig-detay","Şirket durumu değişti");
        ui.contains("#ig-detay","LS-"+company);
        ui.contains("#ig-detay","***");
        assertFalse(ui.css("#ig-detay").getText().contains("Gizli işlem açıklaması"));
        one("merkezi_denetim where no=? and sirket=? and kullanici=? and onem='Kritik'","DRM-"+event,company,id);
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

    void kpi(int index,int expected) {
        wait.until(ExpectedConditions.textToBe(By.cssSelector(".sa-kpi section:nth-child("+index+") strong"),String.valueOf(expected)));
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
