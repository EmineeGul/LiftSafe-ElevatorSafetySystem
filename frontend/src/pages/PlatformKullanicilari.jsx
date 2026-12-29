import { KritikIslem } from '../components/KritikIslem.jsx'
import { useEffect, useState } from 'react'
import { Belgeler } from '../components/KullaniciDetayPanelleri.jsx'
import { useMerkeziIstek, useMerkeziVeri } from '../hooks/useMerkeziKullanicilar.js'
import { Kota, Etiket, oran, yaz } from '../components/SirketGostergeleri.jsx'
import { Dagilim } from '../components/SirketAnalizi.jsx'
import { zaman } from '../components/SirketKayitlari.jsx'
import PlatformKullaniciFormu, { YetkiMatrisi, Ozet, rolAdi } from '../components/PlatformKullaniciFormu.jsx'
import '../styles/platform-kullanicilari.css'

export const kullaniciYolu = '#/super-admin/kullanicilar'
export const kullaniciRotasi = /^#\/super-admin\/kullanicilar(?:\/(yeni(?!\/)|[1-9]\d*)(\/duzenle)?)?(?:\?sirket=(LS-\d+)(?:&gorev=((?:bakim|ariza|denetim)-\d+))?)?$/
const yol = (ek, kod) => kullaniciYolu + ek + (kod ? '?sirket=' + kod : '')
const durum = h => h.aktif == null ? null : h.aktif ? 'Aktif' : 'Pasif'

function Gostergeler({ liste }) {
  const simgeler = ['M3 20v-2a6 6 0 0 1 12 0v2 M13 7a4 4 0 1 1-8 0 4 4 0 1 1 8 0 M17 4q6 3 0 6m0 3q5 1 5 7',
    'M3 12l6 6L21 5','M12 3a9 9 0 1 0 .01 0M12 7v5l4 2','M12 3l9 4v6q0 5-9 9-9-4-9-9V7zM12 9v4m0 3v1']
  return <div className={'sa-kpi '+(liste.length === 6 ? 'pk-alti' : '')}>
    {liste.map(([ad,n],i) => <section key={ad}><div className="sa-satir">{ad}
      <i><svg aria-hidden="true" viewBox="0 0 24 24"><path d={simgeler[i%4]}/></svg></i></div>
      <strong>{yaz(n)}</strong></section>)}
  </div>
}

function Grafik({ aylar, baslik }) {
  const veri = aylar?.filter(a => Number.isFinite(a.kullanici)) ?? []
  const tavan = Math.max(1,...veri.map(a => a.kullanici))
  return <section><h2>{baslik}</h2>
    <div className="sa-lejant"><span>Yeni kullanıcı</span></div>
    <div className="sa-grafik pk-grafik">{veri.length ? veri.map(a =>
      <div key={a.ay}><b>{yaz(a.kullanici)}</b><i style={{height: 72*a.kullanici/tavan+'%'}}/><small>{a.ay}</small></div>)
      : <p>Bu dönem için aylık veri yok.</p>}</div>
  </section>
}

const abonelikAdi = {AKTIF:'Aktif', DENEME:'Deneme', PLANLANDI:'Planlandı', ASKIDA:'Askıya alındı',
  PASIF:'Pasif', SURESI_DOLDU:'Süresi doldu', IPTAL:'İptal'}
const kategoriler = {'':'Tümü',aktif:'Aktif',pasif:'Pasif',kilitli:'Kilitli',bekleyen:'Aktivasyon bekleyen',
  platform:'Platform',sirket:'Şirket',giris:'Giriş yapanlar'}

function Fotograf({ hesap, istek }) {
  const [adres, ata] = useState('')
  useEffect(()=>{
    if (!hesap.foto) return
    const iptal = new AbortController()
    let url
    istek('/'+hesap.id+'/fotograf',undefined,iptal.signal).then(dosya=>{
      if (!iptal.signal.aborted && ['image/png','image/jpeg'].includes(dosya.type)) {
        url = URL.createObjectURL(dosya)
        ata(url)
      }
    }).catch(()=>{})
    return ()=>{iptal.abort(); if (url) URL.revokeObjectURL(url)}
  },[istek,hesap.id,hesap.foto])
  return adres ? <img className="pk-resim" src={adres} alt="" onError={()=>ata('')}/> :
    <b className="pk-resim">{hesap.ad.split(' ').map(a=>a[0]).slice(0,2).join('').toLocaleUpperCase('tr')}</b>
}

function Olaylar({ liste, hata }) {
  if (!liste?.length) return <p className="pk-bos">{hata || (liste?'Kayıt yok.':'Veriler bekleniyor…')}</p>
  return <div className="pk-olaylar">{liste.map(o=><div key={o.no} data-onem={o.onem}>
    <strong>{o.islem}</strong><small>{zaman(o.zaman)} · {o.sonuc}</small>
    <small>{o.sirket?'LS-'+o.sirket:'Platform'}{o.kullanici && ' · #'+o.kullanici}</small>
  </div>)}</div>
}

function KullaniciTablosu({ istek, filtre, guncelle, temizle, sonuc, ozet, sirketler, surum }) {
  const {veri,hata,bekle} = sonuc
  const alan = ad => ({value:filtre[ad] ?? '',onChange:e=>guncelle({[ad]:e.target.value})})
  const secenek = (ad,etiket,liste) => <label>{etiket}<select {...alan(ad)}>
    <option value="">Tümü</option>{Object.entries(liste).map(([k,v])=><option key={k} value={k}>{v}</option>)}
  </select></label>
  const son = Math.max(1,Math.ceil((veri?.toplam ?? 0)/filtre.boyut))
  const sirala = (alan,ad) => <th aria-sort={filtre.sira===alan?(filtre.yon==='asc'?'ascending':'descending'):'none'}>
    <button onClick={()=>guncelle({sira:alan,yon:filtre.sira===alan && filtre.yon==='asc'?'desc':'asc'})}>
      {ad} {filtre.sira===alan ? filtre.yon==='asc'?'↑':'↓' : '↕'}</button></th>
  return <>
    <section><div className="pk-sekme">{Object.entries(kategoriler).map(([k,ad])=>
      <button key={k} aria-pressed={filtre.kategori===k} onClick={()=>guncelle({kategori:k})}>{ad}</button>)}</div>
      <div className="pk-filtre">
        <label>Arama<input type="search" maxLength={255} placeholder="Ad, soyad, e-posta, no veya şirket" {...alan('ara')}/></label>
        {secenek('sirket','Şirket',Object.fromEntries(sirketler.map(s=>[s.kod,s.ad+' · '+s.kod])))}
        {secenek('rol','Rol',rolAdi)}
        {secenek('departman','Departman',Object.fromEntries((ozet?.departmanlar ?? []).map(d=>[d,d])))}
        {secenek('durum','Hesap durumu',{aktif:'Aktif',pasif:'Pasif',kilitli:'Kilitli'})}
        {secenek('abonelik','Abonelik',Object.fromEntries((ozet?.abonelikler ?? []).map(a=>[a,abonelikAdi[a] ?? a])))}
        {secenek('aktivasyon','Aktivasyon',{'Tamamlandı':'Tamamlandı','Bekliyor':'Bekliyor'})}
        <label>Son giriş başlangıcı<input type="date" {...alan('giris')}/></label>
        <label>Kayıt başlangıcı<input type="date" max={filtre.son} {...alan('ilk')}/></label>
        <label>Kayıt bitişi<input type="date" min={filtre.ilk} {...alan('son')}/></label>
        <button onClick={temizle}>Filtreleri temizle</button>
      </div>
    </section>
    <section aria-busy={bekle}><div className="sa-satir"><h2>Merkezi Kullanıcı Kayıtları</h2>
      <small aria-live="polite">{bekle?'Yükleniyor…':veri && yaz(veri.toplam)+' kayıt'}</small></div>
      {hata && <p role="alert">{hata}</p>}
      <div className="pk-tablo"><table><thead><tr>
        {sirala('ad','Kullanıcı')}{sirala('no','No')}{sirala('sirket','Şirket')}{sirala('departman','Departman')}
        <th>Roller</th>{sirala('durum','Hesap')}<th>Abonelik</th><th>Aktivasyon</th>
        {sirala('kayit','Kayıt')}{sirala('giris','Son giriş')}<th>İşlemler</th>
      </tr></thead><tbody>{veri?.kayitlar.map(h=><tr key={h.id}>
        <th scope="row"><div className="pk-profil"><Fotograf key={surum} hesap={h} istek={istek}/>
          <div><a href={yol('/'+h.id,h.kod)}>{h.ad}</a><small>{h.eposta}</small></div></div></th>
        <td>#{h.id}</td><td>{h.kod?<a href={'#/super-admin/sirketler/'+h.kod}>{h.sirket}</a>:'Platform'}</td>
        <td>{h.departman || '—'}</td><td>{h.roller.map(r=>rolAdi[r]).join(', ') || '—'}</td>
        <td><Etiket deger={durum(h)}/>{h.kilitli && <small className="sa-sari">Kilitli</small>}</td>
        <td><Etiket deger={abonelikAdi[h.abonelik]}/><small>{h.paket}</small></td>
        <td>{h.aktivasyon ?? '—'}</td><td>{zaman(h.kayit)}</td><td>{zaman(h.giris)}</td>
        <td><a href={yol('/'+h.id,h.kod)}>Detay</a>　<a href={yol('/'+h.id+'/duzenle',h.kod)}>Düzenle</a></td>
      </tr>)}</tbody></table></div>
      {veri && !veri.kayitlar.length && <p className="pk-bos">Eşleşen kullanıcı yok.</p>}
      <div className="sa-satir"><small>Toplam {yaz(veri?.toplam)} kullanıcı</small>
        <div className="sa-islemler"><select aria-label="Sayfa boyutu" value={filtre.boyut} onChange={e=>guncelle({boyut:Number(e.target.value)})}>
          {[5,10,25,50].map(n=><option key={n}>{n}</option>)}</select>
          <button disabled={bekle||filtre.sayfa<=1} onClick={()=>guncelle({sayfa:filtre.sayfa-1})}>Önceki</button>
          {filtre.sayfa} / {veri?son:'—'}
          <button disabled={!veri||filtre.sayfa>=son} onClick={()=>guncelle({sayfa:filtre.sayfa+1})}>Sonraki</button>
        </div></div>
    </section>
  </>
}

const ilkFiltre = {sayfa:1,boyut:10,sira:'ad',yon:'asc',kategori:''}

function Yonetim({ sirketler, kod, istek, platform }) {
  const [filtre, ayarla] = useState({...ilkFiltre,sirket:kod ?? ''})
  const [dosya, belirt] = useState('')
  const [mesaj, bildir] = useState('')
  const surum = platform.surum
  const sonuc = useMerkeziVeri(istek,'/liste',filtre,surum)
  const istatistik = useMerkeziVeri(istek,'/istatistik'+(filtre.sirket?'?sirket='+encodeURIComponent(filtre.sirket):''),undefined,surum)
  const ozet = istatistik.veri
  const k = ozet?.kpi
  const kpi = [['Toplam kullanıcı',k?.toplam],['Aktif hesap',k?.aktif],['Pasif hesap',k?.pasif],
    ['Kilitli hesap',k?.kilitli],['Aktivasyon bekleyen',k?.bekleyen],['Şirket yöneticisi',k?.yonetici],
    ['Teknisyen',k?.teknisyen],['Denetçi',k?.denetci]]
  const guncelle = deger => {bildir(''); ayarla(eski=>({...eski,sayfa:1,...deger}))}
  const temizle = () => {bildir(''); ayarla({...ilkFiltre})}
  async function aktar(bicim) {
    belirt(bicim)
    bildir('')
    try {
      const icerik = await istek('/aktar/'+bicim,filtre)
      const link = document.createElement('a')
      link.href = URL.createObjectURL(icerik)
      link.download = 'kullanicilar.'+bicim
      link.click()
      setTimeout(()=>URL.revokeObjectURL(link.href),30000)
      platform.yenile()
    } catch(e) { bildir(e.name==='Error'?e.message:'Rapor indirilemedi.') }
    finally { belirt('') }
  }
  return <>
    <div className="sa-satir"><div><small>PLATFORM YÖNETİMİ</small><h1>Kullanıcı Yönetimi</h1>
      <p>Hesapları, erişim durumlarını ve şirket kotalarını izleyin.</p></div>
      <div className="sa-islemler"><button disabled={sonuc.bekle||istatistik.bekle} onClick={platform.yenile}>↻ Verileri Yenile</button>
        {['xlsx','csv','pdf'].map(b=><button key={b} disabled={!!dosya||!sonuc.veri?.toplam} onClick={()=>aktar(b)}
          title="Filtrelenmiş tüm kayıtları indir">{dosya===b?'Hazırlanıyor…':b==='xlsx'?'Excel':b.toUpperCase()}</button>)}
        <a className="sa-vurgu" href={yol('/yeni',filtre.sirket)}>＋ Yeni Kullanıcı Ekle</a></div></div>
    {mesaj && <p role="alert">{mesaj}</p>}{istatistik.hata && <p role="alert">{istatistik.hata}</p>}
    <div className="sa-satir"><label>Analiz ve liste kapsamı<select value={filtre.sirket ?? ''} onChange={e=>guncelle({sirket:e.target.value})}>
      <option value="">Platform geneli</option>{sirketler.map(s=><option key={s.kod} value={s.kod}>{s.ad}</option>)}</select></label>
      <small>Diğer filtreler tablo ve raporlara uygulanır.</small></div>
    <Gostergeler liste={kpi}/>
    <div className="sa-iki"><Grafik baslik="Aylık Kullanıcı Büyümesi" aylar={ozet?.aylar}/>
      <section><Dagilim ad="Kullanıcı Rol Dağılımı" veri={ozet?.roller} birim="rol ataması"/></section></div>
    <div className="sa-iki"><section><h2>Şirket Bazlı Kullanıcı ve Kota Analizi</h2>
      <div className="pk-tablo pk-kota"><table><thead><tr><th>Şirket</th><th>Abonelik</th><th>Kullanıcı / Kota</th></tr></thead>
        <tbody>{[...sirketler].sort((a,b)=>(oran(b.kullanici)??-1)-(oran(a.kullanici)??-1)).map(s=>
          <tr key={s.kod}><th><a href={'#/super-admin/sirketler/'+s.kod}>{s.ad}</a></th>
            <td><Etiket deger={s.abonelik}/><small>{s.paket}</small></td><td><Kota veri={s.kullanici}/></td></tr>)}</tbody></table></div>
      {!sirketler.length && <p>Şirket verisi yok.</p>}</section>
      <section id="sa-uyari" tabIndex={-1}><h2>Güvenlik Uyarıları</h2><Olaylar liste={ozet?.uyarilar} hata={istatistik.hata}/></section></div>
    <KullaniciTablosu {...{istek,filtre,guncelle,temizle,sonuc,ozet,sirketler,surum}}/>
    <section><h2>Son Yönetim Hareketleri</h2><Olaylar liste={ozet?.hareketler} hata={istatistik.hata}/></section>
  </>
}

function Bilgiler({ alanlar }) {
  return <div className="pk-alanlar">{Object.entries(alanlar).map(([ad,v])=>
    <div key={ad}><small>{ad}</small>{v ?? '—'}</div>)}</div>
}

function Gorevler({ liste, hesap, hedef }) {
  const anahtar = g => ({'Bakım':'bakim','Arıza':'ariza','Denetim':'denetim'}[g.tur]+'-'+g.id)
  const secilen = liste.find(g=>anahtar(g)===hedef)
  const adres = yol('/'+hesap.id,hesap.kod)
  return <>{hedef && <section><h2>Görev Detayı</h2>{secilen ? <Bilgiler alanlar={{
    'Görev':secilen.numara,'Başlık':secilen.baslik,'Asansör':secilen.kod,'Durum':secilen.durum,
    'Plan':secilen.plan,'Tamamlanma':secilen.bitis,'Denetim türü':secilen.denetimTuru,'Teknik sonuç':secilen.teknikSonuc
  }}/> : <p>Bu hesaba ait görev bulunamadı.</p>}</section>}
  {[false,true].map(bitti=><section key={String(bitti)}><h2>{bitti?'Tamamlanan görevler':'Açık görevler'}</h2>
    {liste.filter(g=>(g.durum==='Tamamlanan')===bitti).map(g=><div className="sa-satir pk-is" key={anahtar(g)}>
      <a href={adres+'&gorev='+anahtar(g)}>{g.numara} · {g.tur}</a>
      <span>{g.durum}</span><small>{g.bitis ?? g.plan}</small></div>)}
    {!liste.some(g=>(g.durum==='Tamamlanan')===bitti) && <small>Görev kaydı yok.</small>}</section>)}</>
}

function Detay({ hesap, kod, veri, istek, hedef, yenile, kendisi }) {
  const [sekme,sec] = useState(hedef?3:0)
  const sekmeler = ['Genel Bilgiler','Rol ve Yetkiler','Performans','Görevler','Oturum Güvenliği','Belgeler','Audit Log']
  const {profil:p,gorevler,belgeler,sayilar:n} = veri
  const platform = hesap.tur==='Platform'
  const operasyon = !platform && hesap.roller.some(r=>['TEKNISYEN','DENETCI'].includes(r))
  const tamam = gorevler.filter(g=>g.durum==='Tamamlanan')
  const ortak = [['Başarılı giriş',n.giris],['Giriş hatası / engel',n.hata]]
  const metrik = platform ? [['Şirket işlemi',n.sirket],['Kullanıcı ve rol olayı',n.hesap],['Sistem olayı',n.sistem],['Kritik olay',n.kritik]]
    : operasyon ? [['Açık görev',gorevler.length-tamam.length],['Tamamlanan',tamam.length],
      ['Geciken',gorevler.filter(g=>g.durum==='Geciken').length],['Teknik belge',belgeler.length]]
    : [['Hesap ve rol olayı',n.hesap],['Teknik işlem',n.teknik],['Kritik olay',n.kritik],['Denetim kaydı',n.toplam]]
  const grafik = operasyon ? ['Bakım','Arıza','Denetim'].map(t=>[t,tamam.filter(g=>g.tur===t).length]) : metrik
  const tarih = x=>x?zaman(x):'—'
  const sirket = kod?<a href={'#/super-admin/sirketler/'+kod}>{hesap.sirket} · {kod}</a>:'Platform'
  const bildirim = Object.entries({yaklasan_bakim:'Yaklaşan bakım',geciken_bakim:'Geciken bakım',yeni_ariza:'Yeni arıza',
    kritik_ariza:'Kritik arıza',kritik_bulgu:'Kritik bulgu',denetim:'Denetim',uygunluk:'Uygunluk',sistem:'Sistem'})
    .filter(([k])=>p[k]).map(([,ad])=>ad).join(', ')
  return <>
    <div className="sa-satir"><h1>Kullanıcı Detayı</h1><a href={yol('',kod)}>← Kullanıcı yönetimi</a></div>
    <section><div className="sa-satir"><Ozet hesap={hesap} resim={<Fotograf hesap={hesap} istek={istek}/>}/>
      <Etiket deger={durum(hesap)}/><a className="sa-vurgu" href={yol('/'+hesap.id+'/duzenle',kod)}>Bilgileri Düzenle</a></div></section>
    <Gostergeler liste={[...metrik,...ortak]}/>
    <div className="pk-duzen"><div className="sa-kolon">
      <div className="pk-sekme">{sekmeler.map((s,i)=><button key={s} aria-pressed={i===sekme} onClick={()=>sec(i)}>{s}</button>)}</div>
      {sekme===0 && <>
        <section><h2>Kişisel ve Kurumsal Bilgiler</h2><Bilgiler alanlar={{
          'Ad soyad':hesap.ad,'E-posta':hesap.eposta,'Telefon':p.telefon,'Doğum yılı':p.yil,
          'Kullanıcı no':hesap.id,'Hesap türü':hesap.tur,'Şirket':sirket,'Abonelik':abonelikAdi[hesap.abonelik],
          'Departman':hesap.departman,'Unvan':p.unvan,'Kayıt':tarih(hesap.kayit),'İşe giriş':p.baslangic,
          'Çalışma bölgesi':p.bolge,'Bildirimler':bildirim}}/></section>
        {hesap.roller.includes('TEKNISYEN') && <section><h2>Teknik Bilgiler</h2>
          <Bilgiler alanlar={{'Uzmanlık':p.uzmanlik,'Deneyim (yıl)':p.deneyim,'Yeterlilik':p.yeterlilik,
            'Sertifika':p.sertifika,'Geçerlilik':p.gecerlilik}}/></section>}
        <YetkiMatrisi secim={hesap.roller}/>
      </>}
      {sekme===1 && <YetkiMatrisi secim={hesap.roller}/>}
      {sekme===2 && <section><h2>{operasyon?'Tamamlanan Görevler':'Yönetim ve Denetim Olayları'}</h2>
        {grafik.map(([ad,sayi])=><div key={ad} className="pk-is">{ad} · {yaz(sayi)}
          <progress aria-label={ad} max={Math.max(1,...grafik.map(([,v])=>v))} value={sayi}/></div>)}
        {operasyon && <Bilgiler alanlar={{'Zamanında':tamam.filter(g=>g.zamaninda===true).length,
          'Geç tamamlanan':tamam.filter(g=>g.zamaninda===false).length,'Süre bilgisi yok':tamam.filter(g=>g.zamaninda==null).length}}/>}</section>}
      {sekme===3 && <Gorevler liste={gorevler} hesap={hesap} hedef={hedef} yenile={platform.yenile} kendisi={hesap.id===kullanici.kullaniciId}/>}
      {sekme===4 && <section><h2>Oturum Güvenliği</h2><Bilgiler alanlar={{
        'İlk giriş':tarih(p.ilk),'Son giriş':tarih(hesap.giris),'Son parola değişimi':tarih(p.degisim),
        'Parola değişimi':p.zorunlu?'Gerekli':'Zorunlu değil','Giriş kilidi':hesap.kilitli?'Kilitli':'Kilit yok','Aktivasyon':hesap.aktivasyon}}/>
        <h3>Son 30 oturum olayı</h3><Olaylar liste={veri.oturumlar}/></section>}
      {sekme===5 && <section><h2>Teknik Belgeler</h2><Belgeler id={hesap.id} belgeler={belgeler}
        bugun={veri.bugun} api={(adres,signal)=>istek(adres,undefined,signal)}/></section>}
      {sekme===6 && <section><h2>Audit Log · Son 50 olay</h2><Olaylar liste={veri.audit}/></section>}
    </div><section className="pk-yan" id="sa-uyari" tabIndex={-1}><h2>Hesap Yönetimi</h2>
      <p>{sirket}</p><p>Son giriş · {tarih(hesap.giris)}</p>
      <button onClick={()=>sec(4)}>Oturum geçmişi</button><button onClick={()=>sec(6)}>İşlem geçmişi</button>
      <KritikIslem {...{hesap,istek,yenile,kendisi}} surum={veri.profil.surum}/></section></div>
  </>
}

export default function PlatformKullanicilari({ rota, kullanici, platform, token, cikisYap, kirli }) {
  const [, no, duzenle, kod, hedef] = rota.match(kullaniciRotasi)
  const izin = kullanici.roller.includes('SUPER_ADMIN')
  const istek = useMerkeziIstek(token,cikisYap)
  const adres = !no ? null : no==='yeni' ? '/form' : '/'+no+(duzenle?'/duzenle':'')
  const satir = useMerkeziVeri(istek,izin?adres:null,undefined,no==='yeni'||duzenle?0:platform.surum)
  useEffect(()=>{window.scrollTo(0,0)},[rota])
  if (!izin) return null
  const sirketler = platform.veri?.sirketler ?? []
  const kayit = satir.veri?.hesap
  const hesap = kayit && String(kayit.id)===no && (!kod || kod===kayit.kod)
    ? {...kayit,tur:kayit.roller.includes('SUPER_ADMIN')?'Platform':'Şirket'} : null
  const sirket = hesap?.kod ?? kod
  return <main className="pk">
    {!no ? <Yonetim {...{sirketler,kod,istek,platform}}/>
      : satir.bekle ? <p role="status">Bilgiler yükleniyor…</p>
      : satir.hata || (no!=='yeni' && !hesap) ? <section><h1>{satir.hata || 'Kullanıcı bulunamadı'}</h1><a href={yol('',kod)}>Listeye dön</a></section>
      : no==='yeni' || duzenle ? <PlatformKullaniciFormu {...{hesap,sirketler,istek}} kirli={kirli} resim={hesap && <Fotograf hesap={hesap} istek={istek}/>} detay={duzenle?satir.veri:null} ayar={no==='yeni'?satir.veri:satir.veri.ayar}
          yenile={platform.yenile} kod={sirket} geri={yol(hesap?'/'+no:'',sirket)}/>
      : <Detay hesap={hesap} kod={sirket} veri={satir.veri} istek={istek} hedef={hedef}/>}
  </main>
}
