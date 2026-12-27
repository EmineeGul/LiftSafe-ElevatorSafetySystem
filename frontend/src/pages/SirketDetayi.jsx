import { Islem, Menu, Rapor, IslemFormu } from '../components/SirketIslemleri.jsx'
import { Yoneticiler, Kotalar, Moduller, Finans, Belgeler, para, zaman, depolama } from '../components/SirketKayitlari.jsx'
import { useState, useEffect } from 'react'
import { Dagilim, ZamanGrafigi, Donem } from '../components/SirketAnalizi.jsx'
import { Etiket, oran, tarih, yaz } from '../components/SirketGostergeleri.jsx'
import '../styles/sirket-detayi.css'

const sekmeler = ['Genel Bakış','Şirket Bilgileri','Kullanıcılar ve Yöneticiler','Abonelik ve Paket',
  'Kullanım ve Kotalar','Finans ve Ödemeler','Operasyonel İstatistikler','Belgeler','İşlem Geçmişi']
function Kart({ ad, eylem, children, id }) {
  return <section id={id} tabIndex={id ? -1 : undefined}>
    <header><h2>{ad}</h2>{typeof eylem==='string' ? <button disabled title="Bu işlem için ayrı bir yönetim ekranı yok.">{eylem}</button> : eylem}</header>
    {children || <p className="sd-bos">Veri bulunmuyor.</p>}
  </section>
}

function Alanlar({ liste, grid = false }) {
  return <dl className={grid ? 'sd-grid' : ''}>{liste.map(([ad,deger]) =>
    <div key={ad}><dt>{ad}</dt><dd>{deger ?? '—'}</dd></div>)}</dl>
}

function Gostergeler({ s }) {
  const veriler = [
    ['Toplam Kullanıcı',s.kullanici?.kullanim,'Kullanıcı kotası','M3 20v-2a6 6 0 0 1 12 0v2 M13 7a4 4 0 1 1-8 0 4 4 0 1 1 8 0 M17 4q6 3 0 6m0 3q5 1 5 7'],
    ['Aktif Kullanıcı',s.aktif,'Etkin hesaplar','M3 20a6 6 0 0 1 12 0 M13 7a4 4 0 1 1-8 0 4 4 0 1 1 8 0 M15 11l2 2 5-6'],
    ['Teknik Personel',s.teknisyen,'Teknik ekip','M3 16h18v3H3z M5 16a7 8 0 0 1 14 0 M12 5v7'],
    ['Kayıtlı Asansör',s.asansor?.kullanim,'Asansör kotası','M4 3h16v18H4z M9 10l3-4 3 4m-6 4 3 4 3-4'],
    ['Tamamlanan Bakım',s.bakim,'Bu ay','M4 4h16v16H4z M8 2v4m8-4v4M4 9h16m-11 5 2 2 4-4'],
    ['Açık Arıza',s.acik,'Çözüm bekleyen','M12 3 2 21h20z M12 10v4m0 3v.2'],
    ['Güvenlik Denetimi',s.tamamlanan,'Tamamlanan','M12 2 3 6v5q0 7 9 11 9-4 9-11V6z M8 12l3 3 5-6'],
    ['Abonelik Bedeli',s.aylik,'Aylık · KDV hariç','M2 5h20v14H2z M2 10h20 M6 15h3']
  ]
  return <div className="sa-kpi">{veriler.map(([ad,n,aciklama,yol]) =>
    <section key={ad}><div className="sa-satir">{ad}<svg aria-hidden="true" viewBox="0 0 24 24"><path d={yol}/></svg></div>
      <strong>{ad==='Abonelik Bedeli' ? para(n) : yaz(n)}</strong><small>{aciklama}</small></section>)}</div>
}

function AnaBolum({ s, sec, bekle, hata, istek, y }) {
  const k = s.kurum
  return <div className="sa-kolon">
    <Kart ad="Kurumsal Şirket Bilgileri" id="sd-kurum" eylem="Bilgileri Düzenle">
      <Alanlar grid liste={[['Ticari unvan',s.ad],['Şirket kısa adı',k.kisa],['Şirket kodu',s.kod],['Şirket türü',k.tur],
        ['Vergi numarası',k.vergi],['Vergi dairesi',k.daire],['Ticaret sicil numarası',k.sicil],['MERSİS numarası',k.mersis],
        ['Kuruluş tarihi',tarih(k.kurulus)],['Web sitesi',k.web],['Kurumsal e-posta',k.eposta],['Kurumsal telefon',k.telefon],
        ['İl / İlçe',[s.sehir,k.ilce].filter(Boolean).join(' / ') || null],['Açık adres',k.adres],
        ['Mahalle / Posta kodu',[k.mahalle,k.posta].filter(Boolean).join(' · ') || null],['KEP',k.kep],
        ['Faaliyet alanı',k.sektor],['Hizmet bölgesi',k.bolge],['Platforma kayıt tarihi',tarih(s.kayit)],
        ['Kaydı oluşturan Super Admin',k.olusturan],['Son durum değişikliği',tarih(k.degisim)]]}/>
    </Kart>
    <Kart ad="Platform Kullanım Analizi">
      <Donem {...{s,sec,bekle}}/>
      {hata && <p role="alert">{hata} Önceki dönem gösteriliyor.</p>}
      <small role="status">{bekle ? 'Güncelleniyor…' : tarih(s.ilk)+' – '+tarih(s.son)}</small>
      <div className="sd-ikili">
        <ZamanGrafigi aylar={s.aylar}/>
        <Dagilim ad="Kullanıcı Rol Dağılımı" veri={s.roller} birim="rol ataması"/>
      </div>
    </Kart>
    <Kart ad="Asansör ve Güvenlik Operasyonları" id="sd-operasyon">
      <div className="sd-ikili"><Dagilim ad="Asansör Uygunluk Dağılımı" veri={s.uygunluk} birim="asansör"/>
        <ZamanGrafigi operasyon aylar={s.aylar}/></div>
      <Alanlar grid liste={[['Geciken bakım',s.geciken],['Açık kritik arıza',s.kritikAriza],
        ['Bekleyen güvenlik denetimi',s.bekleyen],['Açık kritik teknik bulgu',s.kritikBulgu]]}/>
    </Kart>
    <Kart ad="Şirket Yöneticileri" id="sd-yoneticiler" eylem={<Islem y={y} tur="EKLE"/>}>
      <Yoneticiler s={s} y={y}/>
      <button disabled title="Kullanıcı listesi yalnız şirket yöneticisine açıktır.">Tüm Kullanıcıları Görüntüle</button>
    </Kart>
    <Kart ad="Abonelik Kotaları ve Kaynak Kullanımı" id="sd-kota" eylem={<Islem y={y} tur="KOTA"/>}>
      <Kotalar s={s}/>
      <Alanlar grid liste={[['Paket varsayılanları',s.paketKotalari &&
        s.paketKotalari.kullanici+' kullanıcı · '+s.paketKotalari.asansor+' asansör · '+s.paketKotalari.gb+' GB'],
        ['Özel kotalar',s.ozel==null ? null : s.ozel ? 'Evet' : 'Hayır']]}/>
    </Kart>
    <Kart ad="Etkin Modüller ve Paket Özellikleri"><Moduller s={s}/></Kart>
    <Kart ad="Şirket Gelir ve Tahsilat Geçmişi" id="sd-finans" eylem="Finans Yönetimine Git">
      <Finans s={s}/>
      <button disabled title="Ayrı ödeme geçmişi ekranı bulunmuyor.">Tüm Ödeme Geçmişini Görüntüle</button>
    </Kart>
    <Kart ad="Şirket Belgeleri" id="sd-belgeler"><Belgeler s={s} istek={istek}/></Kart>
  </div>
}

function YanBolum({ s, durumlar, kalan, gun, y }) {
  const yoneticiler = s.yoneticiler ?? []
  const sonGiris = yoneticiler.map(h => h.giris).filter(Boolean).sort((a,b) => Date.parse(b)-Date.parse(a))[0]
  const f = s.finans
  const odeme = f?.tahsilatlar?.[0]
  const uyarilar = []
  if (s.girisHatasi?.adet>0) uyarilar.push('Son 24 saatte başarısız giriş · '+yaz(s.girisHatasi.adet))
  if (!yoneticiler.some(h => h.aktif)) uyarilar.push('Aktif şirket yöneticisi yok.')
  if (!s.erisim) uyarilar.push('Şirket erişimi kapalı.')
  for (const [n,ad] of [[s.geciken,'Geciken bakım'],[s.kritikAriza,'Açık kritik arıza'],[s.kritikBulgu,'Açık kritik bulgu'],
    [s.bekleyen,'Bekleyen denetim'],[yoneticiler.filter(h => h.aktif && h.aktivasyon==='Bekliyor').length,'Aktivasyon bekleyen yönetici']])
    if (n>0) uyarilar.push(ad+' · '+yaz(n))
  if (s.abonelik && ['Pasif','İptal','Süresi doldu'].includes(s.abonelik)) uyarilar.push('Abonelik · '+s.abonelik)
  if (f?.geciken > 0) uyarilar.push('Gecikmiş ödeme · '+para(f.geciken))
  if (gun != null && gun <= 30) uyarilar.push(kalan)
  if (s.odeme === 'Gecikti' || s.odeme === 'Bekliyor') uyarilar.push('Ödeme durumu · ' + s.odeme)
  if (['Askıya alındı','Pasif'].includes(s.durum)) uyarilar.push('Şirket durumu · ' + s.durum)
  for (const [ad,k] of [['Kullanıcı',s.kullanici],['Asansör',s.asansor],['Depolama',depolama(s)]]) {
    if (oran(k) >= 80) uyarilar.push(ad + ' kotası %' + Math.floor(oran(k)) + ' dolu')
  }
  return <aside className="sa-kolon">
    <Kart ad="Şirket Durum Özeti"><Alanlar liste={[...durumlar,['İlk yönetici aktivasyonu',s.ilkAktivasyon],['Platform erişimi',s.erisim?'Açık':'Kapalı'],
      ['Kayıt tarihi',tarih(s.kayit)],['Son başarılı giriş',zaman(s.sonEtkinlik)],['Son durum değişikliği',tarih(s.kurum.degisim)]]}/></Kart>
    <Kart ad="Mevcut Abonelik" id="sd-abonelik">
      {s.paket ? <Etiket deger={s.paket}/> : <small>Paket bilgisi yok.</small>}
      <Alanlar liste={[['Aylık paket bedeli',para(s.aylik)],['Faturalandırma dönemi',s.donem],['Başlangıç',tarih(s.baslama)],['Bitiş',tarih(s.bitis)],
        ['Yenileme',kalan],['Otomatik yenileme',s.yenile==null ? null : s.yenile ? 'Açık' : 'Kapalı'],['Kullanıcı kotası',s.kullanici?.limit],
        ['Asansör kotası',s.asansor?.limit],['Depolama kotası',s.depolama == null ? null : s.depolama+' GB']]}/>
      <div className="sd-islem"><Islem y={y} tur="ABONELIK"/><Islem y={y} tur="KOTA"/></div>
    </Kart>
    <Kart ad="Finansal Özet">
      <Alanlar liste={[['Aylık abonelik bedeli',para(s.aylik)],['Son fatura (KDV dahil)',para(f?.faturalar?.[0]?.tutar)],
        ['Son ödeme tarihi',tarih(odeme?.tarih)],['Son ödeme tutarı',para(odeme?.tutar)],
        ['Bekleyen ödeme',para(f?.bekleyen)],['Sonraki vade',tarih(f?.sonraki)],['Gecikmiş ödeme',para(f?.geciken)]]}/>
      <small>{f ? 'Açık bakiyeler tüm dönemleri kapsar.' : s.finansHazir ? 'Finans kaydı yok.' : 'Finans altyapısı hazır değil.'}</small>
    </Kart>
    <Kart ad="Dikkat Gerektiren Durumlar" id="sa-uyari">
      {uyarilar.length ? uyarilar.map(x => <p className="sd-uyari" key={x}>⚠　{x}</p>) : <p>Mevcut verilerde uyarı bulunmuyor.</p>}
    </Kart>
    <Kart ad="Hesap ve Erişim Güvenliği"><Alanlar liste={[['Aktif yönetici',yoneticiler.filter(h => h.aktif).length],
      ['Aktivasyon bekleyen yönetici',yoneticiler.filter(h => h.aktif && h.aktivasyon==='Bekliyor').length],
      ['Başarısız giriş (24 saat)',s.girisHatasi?.adet],['Son başarısız giriş',zaman(s.girisHatasi?.son)],
      ['Son yönetici girişi',zaman(sonGiris)],['Veri erişim kapsamı',s.kod],
      ['Denetim kaydı',s.hareketler?.length ? 'Kayıt var' : 'Kayıt yok']]}/>
      <small>Hesap kilidi bilgisi mevcut değil.</small>
    </Kart>
    <Kart ad="Son Şirket Hareketleri" id="sd-gecmis">
      {!!s.hareketler?.length && <ol className="sd-zaman">{s.hareketler.map((h,i) =>
        <li key={i}>{h.islem}<small>{h.yapan} · {zaman(h.zaman)}</small></li>)}</ol>}
    </Kart>
    <Kart ad="Super Admin Notları" eylem={<Islem y={y} tur="NOT"/>}>
      {s.notlar?.length ? s.notlar.map((n,i) => <div className="sd-not" key={i}>
        {n.metin}<small>{n.yapan || '—'} · {zaman(n.zaman)}</small></div>) : <small>Dahili not yok.</small>}
    </Kart>
  </aside>
}

export default function SirketDetayi({ kod, istek, kendi }) {
  const [secim,ac]=useState(null)
  const [mesaj,yazMesaj]=useState('')
  const [s,kaydet] = useState(null)
  const [yukleniyor,beklet] = useState(true)
  const [hata,bildir] = useState('')
  const [sorgu,degistir] = useState({aralik:''})
  const sec = aralik => degistir({aralik})
  useEffect(() => {
    const iptal = new AbortController()
    beklet(true)
    bildir('')
    istek('/'+kod.slice(3)+'/detay'+sorgu.aralik,undefined,iptal.signal)
      .then(veri => {
        if (veri?.kod !== kod) throw new Error('Şirket bulunamadı.')
        if (!iptal.signal.aborted) kaydet(veri)
      })
      .catch(e => { if (!iptal.signal.aborted) bildir(e.message) })
      .finally(() => { if (!iptal.signal.aborted) beklet(false) })
    return () => iptal.abort()
  },[kod,istek,sorgu])
  const geri = <button onClick={() => { window.location.hash = '#/super-admin/sirketler'; window.scrollTo(0,0) }}>← Şirket Listesine Dön</button>
  if (!s) return <main className="sd"><section id="sa-uyari" tabIndex={-1}>
    <h1>Şirket Detayı</h1><p role="status">{yukleniyor ? 'Yükleniyor…' : hata || 'Şirket bulunamadı.'}</p>{hata && <button onClick={() => sec('')}>Tekrar dene</button>}{geri}
  </section></main>
  const y = {s,ac,engel:kendi ? 'Kendi şirketiniz için kullanılamaz.' : hata ? 'Önce şirketi yenileyin.' :
    secim || yukleniyor ? 'Önce mevcut işlemi tamamlayın.' : ''}
  function tamam(metin) {
    ac(null)
    yazMesaj(metin)
    sec(sorgu.aralik)
    window.scrollTo(0,0)
  }
  const bugun = s.bugun
  const gun = s.bitis ? (Date.parse(s.bitis) - Date.parse(bugun)) / 86400000 : null
  const kalan = !Number.isFinite(gun) ? '—' : gun < 0 ? 'Süre doldu' : gun === 0 ? 'Bugün sona eriyor' : 'Yenilemeye ' + gun + ' gün kaldı'
  const durumlar = [['Şirket durumu',s.durum],['Abonelik durumu',s.abonelik],['Ödeme durumu',s.odeme]]
    .map(([ad,deger]) => [ad,deger ? <Etiket deger={deger}/> : <span className="sy-etiket" data-renk="gri">—</span>])
  return <main className="sd">
    <div className="sa-satir">
      <div><h1>Şirket Detayı</h1><p>Kurumsal bilgileri, aboneliği, kullanım kapasitesini ve platform faaliyetlerini görüntüleyin.</p></div>
      <div className="sd-islem">{geri}<Rapor s={s} istek={istek}/>
        <button disabled title="Şirket düzenleme ekranı bulunmuyor." className="sa-vurgu">✎ Şirketi Düzenle</button>
        <Menu y={y} kendi={kendi}/>
      </div>
    </div>
    {mesaj && <div role="status">{mesaj}</div>}
    {hata && <div role="alert">Görüntülenen bilgiler güncel olmayabilir. <button onClick={() => sec('')}>Şirketi yenile</button></div>}
    {s.yonetimSurumu==null && <small>Not ekleme, yönetici, paket ve kota işlemleri için V31 gerekli.</small>}
    {secim && <IslemFormu {...{s,istek,secim,tamam}} kapat={() => ac(null)}/>}
    <section id="sd-kimlik" tabIndex={-1} className="sd-kimlik">
      <b aria-hidden="true">{s.ad.trim().split(/\s+/).slice(0,2).map(x=>x[0]).join('').toLocaleUpperCase('tr')}</b>
      <div><small>{s.kod}</small><h2>{s.ad}</h2><p>{[s.sehir,s.kurum.ilce].filter(Boolean).join(' / ') || '—'}</p><small>{[s.kurum.tur,s.kurum.sektor].filter(Boolean).join(' · ')}</small></div>
      <Alanlar grid liste={[['Şirket yöneticisi',s.yonetici],['Katılım tarihi',tarih(s.kayit)],['Kurumsal e-posta',s.kurum.eposta],['Telefon',s.kurum.telefon]]}/>
      <div><Alanlar liste={[['Paket',<Etiket deger={s.paket}/>],...durumlar]}/><strong>{kalan}</strong></div>
    </section>
    <Gostergeler s={s}/>
    <nav tabIndex={0} aria-label="Şirket detayı bölümleri">{sekmeler.map((ad,i) => {
      const hedef=['sd-kimlik','sd-kurum','sd-yoneticiler','sd-abonelik','sd-kota','sd-finans','sd-operasyon','sd-belgeler','sd-gecmis'][i]
      return <button key={ad} aria-current={i===0 ? 'page' : undefined} onClick={() => {
        const bolum=document.getElementById(hedef)
        bolum?.focus({preventScroll:true})
        bolum?.scrollIntoView()
      }}>{ad}</button>
    })}</nav>
    <div className="sd-icerik"><AnaBolum s={s} istek={istek} sec={sec} y={y} bekle={yukleniyor || !!secim} hata={hata}/><YanBolum {...{s,durumlar,kalan,gun,y}}/></div>
  </main>
}
