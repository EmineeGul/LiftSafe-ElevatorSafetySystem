import { KontrolListesi } from '../components/bakim/PlanSecimleri.jsx'
import { BakimBelgeleri } from '../components/bakim/BakimKayitlari.jsx'
import PlanBelgeleri from '../components/bakim/PlanBelgeleri.jsx'
import { useVeri } from '../hooks/useBakimListeleme.js'
import { dakika, zamanHatalari, useMusaitlik } from '../hooks/useBakimPlanlama.js'
import { useState, useEffect, useRef } from 'react'
import { Genel, TarihSaat } from './YeniBakimPlanlamaSayfasi.jsx'
import { Kimlik } from './BakimDetaySayfasi.jsx'
import { tarih } from '../components/bakim/BakimTablosu.jsx'
import { turler, oncelikler } from '../components/bakim/BakimFiltreleri.jsx'
import './BakimDuzenlemeSayfasi.css'

function Kart({ ad, alanlar, children }) {
  return <section className="panel-kutu">
    <h2>{ad}</h2>
    {alanlar && <dl>{Object.entries(alanlar).map(([etiket, deger]) =>
      <div key={etiket}><dt>{etiket}</dt><dd>{deger || '—'}</dd></div>)}</dl>}
    {children}
  </section>
}

const zaman = an => an ? new Date(an).toLocaleString('tr-TR') : '—'
const alanlar = { baslik:'Bakım başlığı', oncelik:'Öncelik', talimat:'Özel bakım talimatları',
  tarih:'Planlanan tarih', baslangic:'Başlangıç saati', bitis:'Bitiş saati', personel:'Teknik personel',
  tur:'Bakım türü', sablon:'Kontrol listesi şablonu' }

function Farklar({ liste }) {
  if (!liste.length) return <p>Henüz değişiklik yapılmadı.</p>
  return <ul className="plan-farklari">{liste.map(([ad,eski,yeni],i) =>
    <li key={i}><strong>{ad}</strong><div><del>{eski || '—'}</del> → <ins>{yeni || '—'}</ins></div></li>)}</ul>
}

export default function BakimDuzenlemeSayfasi({ b, api, bakimApi, sirket, degisiklik, islemSuruyor, tamam }) {
  const kayit = { baslik:b.baslik, oncelik:b.oncelik, talimat:b.talimat ?? '',
    tarih:b.tarih, baslangic:b.baslangic?.slice(0,5) || '', bitis:b.bitis?.slice(0,5) || '',
    personel:b.sorumluPersonelId, gerekce:'', tur:b.tur, sablon:b.sablonId,
    sablonOnayi:false, belgeler:[], kaldir:[] }
  const [form, ayarla] = useState(kayit)
  const onay = useRef(null)
  const [bekliyor, bekle] = useState(false)
  const [hata, bildir] = useState('')
  const degerler = { ...form, baslik:form.baslik.trim(), talimat:form.talimat.trim() ? form.talimat : '' }
  const degisen = Object.keys(alanlar).filter(ad => kayit[ad] !== degerler[ad])
  const [dosyaHata, uyar] = useState('')
  const listeler = useVeri(bakimApi,b.sablonDegisebilir && form.tur &&
    '/planlama/kontrol-listeleri?asansor='+b.asansorId+'&tur='+form.tur)
  const mevcut = { id:b.sablonId, ad:b.sablonAdi, surum:b.sablonSurumu, kategoriler:b.kategoriler }
  const secenekler = listeler.veri?.[0] || []
  const sablonlar = form.tur===b.tur ? [mevcut,...secenekler.filter(s => s.id!==mevcut.id)] : secenekler
  const sablon = sablonlar.find(s => s.id===form.sablon)
  const sablonDegisti = !!sablon && sablon.id!==b.sablonId
  const degistir = (ad, deger) => {
    bildir('')
    ayarla(onceki => {
    if (ad==='tur') return { ...onceki, tur:deger, sablon:deger===b.tur ? b.sablonId : null, sablonOnayi:false }
    if (ad==='sablon') return { ...onceki, sablon:deger || null, sablonOnayi:false }
    return { ...onceki, [ad]:deger }
    })
  }
  const geri = () => { window.location.hash = '/bakimlar/' + b.id }
  const [, tik] = useState(0)
  useEffect(() => {
    const id = setInterval(() => tik(x => x+1), 15000)
    return () => clearInterval(id)
  }, [])
  const kaynak = useVeri(bakimApi,'/planlama/personeller')
  const personeller = kaynak.veri?.[0] || []
  const kisi = personeller.find(k => k.id === form.personel)
  const { tarih:gun, baslangic, bitis, personel } = form
  const hatalar = zamanHatalari(form)
  const gecerli = !Object.keys(hatalar).length
  const kontrol = useMusaitlik(bakimApi, gecerli && kisi && {
    asansor:b.asansorId, tarih:gun, baslangic, bitis, personel
  }, b.id)
  const veri = kontrol.veri
  const dolu = veri?.doluPersonel.includes(personel)
  const sure = dakika(bitis)-dakika(baslangic)
  const planDegisti = degisen.some(ad => ['tarih','baslangic','bitis','personel'].includes(ad))
  const gerek = sablonDegisti || planDegisti
  if (!degerler.baslik || form.baslik.length>160) hatalar.baslik = '1–160 karakterlik başlık girin.'
  if (dosyaHata) hatalar.belgeler = dosyaHata
  if (!sablon) hatalar.sablon = 'Bakım türüne uygun bir şablon seçin.'
  const model = { p:form, degistir, uyar, listeler, sablonlar, sablon, kapsamKilitli:!b.sablonDegisebilir, sure:sure>0 ? sure+' dk' : '',
    hatalar, kontrol, veri, gecerli, a:kisi }
  const goster = (v,teknisyen,liste) => ({ ...v, tur:turler[v.tur], oncelik:oncelikler[v.oncelik],
    tarih:v.tarih && tarih(v.tarih), personel:teknisyen, sablon:liste && liste.ad+' · v'+liste.surum })
  const eski = goster(kayit,b.personel,mevcut)
  const yeni = goster(degerler,kisi?.ad,sablon)
  const farklar = degisen.map(ad => [alanlar[ad],eski[ad],yeni[ad]])
  for (const d of form.belgeler) farklar.push(['Belge ekleme',null,d.dosya.name])
  for (const d of b.referansBelgeleri || []) {
    if (form.kaldir.includes(d.id)) farklar.push(['Belge kaldırma',d.dosyaAdi,null])
  }
  const kontroller = {
    'Bakım bilgileri':!hatalar.baslik && form.talimat.length<=1000 && !!turler[form.tur] && !!oncelikler[form.oncelik],
    'Tarih ve saat':!planDegisti || (gecerli && !!veri && !veri.asansorDolu),
    'Personel ataması':!planDegisti || (!!kisi && !!veri && !dolu),
    'Kontrol listesi':!!sablon && (!sablonDegisti || (form.sablonOnayi && secenekler.some(x=>x.id===sablon.id))),
    'Referans belgeleri':!dosyaHata && form.belgeler.every(x => x.dosya.size<=10*1024*1024),
    'Değişiklik gerekçesi':form.gerekce.length<=500 && (!gerek || !!form.gerekce.trim())
  }
  const hazir = farklar.length>0 && Object.values(kontroller).every(Boolean)
  const kirli = !!(farklar.length || form.gerekce || form.baslik!==kayit.baslik || form.talimat!==kayit.talimat)
  useEffect(() => {
    degisiklik.current = kirli
    function ayril(e) { e.preventDefault(); e.returnValue = '' }
    if (kirli) window.addEventListener('beforeunload', ayril)
    return () => { degisiklik.current = false; window.removeEventListener('beforeunload', ayril) }
  },[kirli,degisiklik])

  async function kaydet() {
    if (!onay.current.open || !hazir || islemSuruyor.current) return
    islemSuruyor.current = true
    bekle(true)
    bildir('')
    try {
      const { belgeler, ...plan } = degerler
      plan.version = b.version
      plan.kategoriler = belgeler.map(d => d.kategori)
      let govde = plan
      if (belgeler.length) {
        govde = new FormData()
        govde.append('plan',new Blob([JSON.stringify(plan)],{ type:'application/json' }))
        for (const d of belgeler) govde.append('belgeler',d.dosya)
        const boyut = (await new Response(govde).blob()).size
        if (boyut>51*1024*1024) throw Error('Toplam istek 51 MB sınırını aşıyor.')
      }
      const sonuc = await bakimApi('/'+b.id,new AbortController().signal,govde,'PUT')
      if (sonuc?.id!==b.id || sonuc.version<=b.version || !Number.isInteger(sonuc.version))
        throw Error('Güncelleme doğrulanamadı. Planı kontrol edin.')
      degisiklik.current = false
      tamam()
    } catch (e) {
      bildir(e.durum===413 ? 'Dosya başına 10 MB, toplam istek için 51 MB sınırını kontrol edin.'
        : [e.message,...Object.values(e.alanlar || {})].join(' '))
      if (e.alanlar?.personel || e.alanlar?.asansor) kontrol.tekrar()
      onay.current.close()
    } finally {
      islemSuruyor.current = false
      bekle(false)
    }
  }
  return <div className="yp bakim-duzenleme">
    <div className="yp-bas">
      <div><h1>Bakım Bilgilerini Düzenle</h1><p>Mevcut bakım planını ve görev bilgilerini inceleyin.</p></div>
      <button onClick={geri}>← Bakım Detayına Dön</button>
    </div>
    <div className="bm"><Kimlik b={b} api={api} /></div>
    <div className="yp-icerik">
      <div className="duzenleme-alanlari">
        <Kart ad="Bakım Yapılacak Asansör">
          <div className="yp-secili"><b>{b.kod} · {b.bina}</b><small>Salt okunur</small></div>
          <div className="yp-iki">
            <label>Şirket<input value={sirket} readOnly /></label>
            <label>Konum<input value={[b.ilce,b.il].filter(Boolean).join(' / ')} readOnly /></label>
            <label>Marka / Model<input value={[b.marka,b.model].filter(Boolean).join(' / ')} readOnly /></label>
            <label>Asansör Türü<input value={b.asansorTuru ?? ''} readOnly /></label>
          </div>
        </Kart>
        <Genel m={model} numara={b.numara} />
        <TarihSaat m={model} />
        <Kart ad="Sorumlu Teknik Personel">
          <div className="yp-iki">
            <label>Mevcut personel<input readOnly value={b.personel || '—'} /></label>
            <label>Teknisyen<select required value={kisi?.id ?? ''} disabled={!kaynak.veri}
              onChange={e => degistir('personel',Number(e.target.value))}>
              <option disabled value="">Personel seçin</option>
              {personeller.map(k => <option key={k.id} value={k.id}>{k.ad}</option>)}
            </select></label>
            {kaynak.hata && <button onClick={kaynak.tekrar}>{kaynak.hata} Tekrar dene</button>}
            {kaynak.veri && !kisi && <p role="alert">Aktif ve yetkili bir teknisyen seçin.</p>}
          </div>
        </Kart>
        <KontrolListesi m={{ ...model, a:b.asansorId }} />
        {!b.sablonDegisebilir && <p>Teknik işlem bulunan bakımın kapsamı değiştirilemez.</p>}
        {sablonDegisti && <label className="sablon-onay">
          <input type="checkbox" required checked={form.sablonOnayi}
            onChange={e => degistir('sablonOnayi',e.target.checked)} />
          {b.sablonAdi} yerine {sablon.ad} şablonunun uygulanmasını onaylıyorum.
        </label>}
        <Kart ad="Özel Bakım Talimatları">
          <textarea aria-label="Özel bakım talimatları" rows={4} maxLength={1000} value={form.talimat}
            onChange={e => degistir('talimat', e.target.value)} />
          <small>{form.talimat.length} / 1000</small>
        </Kart>
        <BakimBelgeleri b={b} api={bakimApi} kaldir={form.kaldir} degistir={degistir} />
        <PlanBelgeleri m={model} duzenleme />
        <small>Belge değişiklikleri kaydedilene kadar bekletilir.</small>
        <Kart ad="Değişiklik Gerekçesi">
          <textarea required={gerek} maxLength={500} value={form.gerekce}
            onChange={e => degistir('gerekce',e.target.value)} aria-label="Değişiklik gerekçesi" rows={4} placeholder="Planı neden değiştirdiğinizi açıklayın." />
          <small>{gerek && 'Zorunlu · '}{form.gerekce.length}/500</small>
        </Kart>
      </div>
      <aside>
        <Kart ad="Mevcut Bakım Planı" alanlar={{
          'Bakım no':b.numara, Tür:turler[b.tur], Öncelik:oncelikler[b.oncelik],
          Tarih:tarih(b.tarih), Başlangıç:kayit.baslangic, Bitiş:kayit.bitis, Süre:b.dakika+' dk', Personel:b.personel
        }} />
        <Kart ad="Personel Müsaitliği"> 
          <strong>{kisi?.ad || '—'}</strong>
          <p role="status">{!gecerli ? 'Geçerli tarih ve saat seçin.' : !kisi ? 'Teknisyen bekleniyor.'
            : kontrol.hata ? kontrol.hata.message : !veri ? 'Kontrol ediliyor…'
            : dolu ? 'Personelin görevi çakışıyor.' : 'Personel müsait.'}</p>
          {veri?.asansorDolu && <p role="alert">Asansörde bu saatte başka görev var.</p>}
          {veri?.gorevler.map((g,i) => <p key={i}>{g.baslangic ? g.baslangic.slice(0,5)+' – '+g.bitis.slice(0,5) : 'Tüm gün'}</p>)}
        </Kart>
        <Kart ad={'Yapılan Değişiklikler ('+farklar.length+')'}><Farklar liste={farklar} /></Kart>
        <Kart ad="Güncelleme Kontrolleri">
          {Object.entries(kontroller).map(([ad,tamam]) =>
            <label key={ad}><input type="checkbox" checked={tamam} disabled /> {ad}</label>)}
        </Kart>
        <Kart ad="Kayıt Bilgileri" alanlar={{ Şirket:sirket, Planlayan:b.planlayan,
          Oluşturulma:zaman(b.olusturmaTarihi), 'Planlama tarihi':zaman(b.planIslemi),
          Güncelleyen:b.guncelleyen, Güncelleme:zaman(b.guncellemeTarihi), Sürüm:String(b.version) }} />
      </aside>
    </div>
    <div className="yp-alt panel-kutu">
      {hata && <p role="alert">{hata}</p>}
      <span>{farklar.length} değişiklik</span>
      <button onClick={geri}>Vazgeç</button>
      <button disabled={!kirli && !dosyaHata && !hata} onClick={() => {
        uyar(''); bildir(''); ayarla(kayit); kontrol.tekrar()
      }}>Değişiklikleri Geri Al</button>
      <button disabled={!hazir || bekliyor} onClick={() => onay.current.showModal()}>Değişiklikleri Kaydet</button>
    </div>
    <dialog ref={onay} className="panel-ayrinti" aria-labelledby="plan-onay" onCancel={e => { if (bekliyor) e.preventDefault() }}>
      <h2 id="plan-onay">Bakım değişikliklerini onayla</h2>
      <strong>{b.numara} · {farklar.length} değişiklik</strong>
      <Farklar liste={farklar} />
      <p>Gerekçe · {form.gerekce.trim() || '—'}</p>
      {!hazir && <p role="alert">Formu yeniden kontrol edin.</p>}
      <div className="ekleme-onay-islemleri">
        <button autoFocus disabled={bekliyor} onClick={() => onay.current.close()}>Forma dön</button>
        <button className="panel-ana-dugme" disabled={bekliyor || !hazir} onClick={kaydet}>
          {bekliyor ? 'Kaydediliyor…' : 'Onayla ve kaydet'}
        </button>
      </div>
    </dialog>
  </div>
}
