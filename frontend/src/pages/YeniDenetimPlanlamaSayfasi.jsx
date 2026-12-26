import { useRef, useEffect, useState } from 'react'
import DenetimKontrolListesi from '../components/DenetimKontrolListesi.jsx'
import { useVeri } from '../hooks/useBakimListeleme.js'
import { gun, saat, dakika, zamanHatalari, useMusaitlik } from '../hooks/useBakimPlanlama.js'
import { AsansorSecimi, PersonelSecimi, Hata } from '../components/bakim/PlanSecimleri.jsx'
import { AsansorOzeti, uygunluk } from '../components/bakim/PlanOzetleri.jsx'
import { Bekleme } from '../components/ArizaOrtak.jsx'
import { oncelikler } from '../components/bakim/BakimFiltreleri.jsx'
import { Belge } from '../components/bakim/PlanBelgeleri.jsx'
import '../styles/yeni-bakim-planlama.css'
import '../styles/yeni-denetim.css'

function Bolum({ ad, children }) {
  return <section className="panel-kutu"><h2>{ad}</h2>{children}</section>
}

function Ozet({ bilgiler }) {
  return <dl>{Object.entries(bilgiler).map(([ad,deger])=>
    <div key={ad}><dt>{ad}</dt><dd>{deger || '—'}</dd></div>)}</dl>
}

export default function YeniDenetimPlanlamaSayfasi({ api, bakimApi, asansorApi, ozet }) {
  const kilit = useRef(false)
  const [kayit, kaydediliyor] = useState(false)
  const [hata, bildir] = useState('')
  const [plan, ata] = useState({})
  const [belgeler, guncelle] = useState([])
  const [belgeHata, hataAta] = useState('')
  const [yukleniyor, yukle] = useState(false)
  const istek = useRef(null)
  useEffect(()=>()=>istek.current?.abort(),[])

  async function ekle(dosyalar) {
    if (!plan.asansor || istek.current || !dosyalar.length) return
    const liste = [...belgeler,...dosyalar]
    if (liste.length>5 || liste.reduce((n,d)=>n+d.size,0)>10*1024*1024)
      return hataAta('En fazla 5 dosya ve toplam 10 MB eklenebilir.')
    const mime = { jpg:'image/jpeg', jpeg:'image/jpeg', png:'image/png', pdf:'application/pdf' }
    if (liste.some(d=>!d.size || !d.name.includes('.') || mime[d.name.split('.').pop().toLowerCase()]!==d.type))
      return hataAta('Boş olmayan PDF, JPG, JPEG veya PNG dosyası seçin.')
    const veri = new FormData()
    liste.forEach(d=>veri.append('belgeler',d))
    const kontrol = new AbortController()
    istek.current = kontrol
    yukle(true)
    hataAta('')
    try {
      await api('/planlama/belgeler/dogrula?asansor='+plan.asansor,kontrol.signal,veri)
      if (!kontrol.signal.aborted) guncelle(liste)
    } catch (e) {
      if (!kontrol.signal.aborted) hataAta(e.message)
    } finally {
      if (istek.current===kontrol) {
        istek.current = null
        yukle(false)
      }
    }
  }

  const kaynak = useVeri(bakimApi, '/planlama/asansorler')
  const ekip = useVeri(bakimApi, '/planlama/personeller')
  const personeller = ekip.veri?.[0] || []
  const kisi = personeller.find(k=>k.id===plan.personel)
  const [, yenile] = useState(0)
  useEffect(()=>{
    const id = setInterval(()=>yenile(n=>n+1),15000)
    return ()=>clearInterval(id)
  },[])
  const asansorler = kaynak.veri?.[0] || []
  const a = asansorler.find(x=>x.id===plan.asansor)
  const bugun = saat.format(new Date()).slice(0,10)
  const [tur, turAta] = useState('')
  useEffect(()=>{
    const zamanlayici = setTimeout(()=>turAta(plan.tur || ''),300)
    return ()=>clearTimeout(zamanlayici)
  },[plan.tur])
  const sonuc = useVeri(api, a && tur===(plan.tur || '') && '/planlama/asansorler/'+a.id+'?tur='+encodeURIComponent(tur))
  const hazir = !!(a && plan.tur?.trim())
  const listeler = useVeri(api, hazir && tur===plan.tur &&
    '/planlama/kontrol-listeleri?asansor='+a.id+'&tur='+encodeURIComponent(tur.trim()))
  const sablon = listeler.veri?.[0].find(s=>s.id===plan.sablonId && s.surum===plan.sablonSurumu)
  const secilen = sablon?.kategoriler.filter(k=>k.zorunlu || plan.kategoriKodlari?.includes(k.kod)) || []
  const maddeSayisi = secilen.reduce((toplam,k)=>toplam+k.maddeler.length,0)
  const kapsamOzeti = secilen.length+' kategori · '+maddeSayisi+' madde'
  const detay = sonuc.veri?.[0]
  const onceki = detay?.onceki
  const bekleme = a ? <Bekleme sonuc={sonuc} /> : <p>Önce asansör seçin.</p>
  // Seçim değiştiğinde eski asansörün ilişkilerini taşıma.
  const sec = ad => deger => {
    if (ad==='asansor' && deger!==plan.asansor) {
      istek.current?.abort()
      istek.current = null
      yukle(false)
      guncelle([])
      hataAta('')
    }
    ata(eski=>({...eski,[ad]:deger,
    ...(['asansor','tur'].includes(ad) ? {arizaId:'',bakimId:'',sablonId:undefined,sablonSurumu:undefined,kategoriKodlari:[]} : {})}))
  }
  const alan = ad => ({value:plan[ad] || '',onChange:e=>sec(ad)(e.target.value)})
  const zaman = zamanHatalari(plan)
  const gecerli = !Object.keys(zaman).length
  const metin = id => <><textarea maxLength={2000} {...alan(id)} />
    <small>{alan(id).value.length}/2000</small></>
  const fark = dakika(plan.bitis)-dakika(plan.baslangic)
  const sure = fark>0 ? fark+' dk' : '—'
  const kontrol = useMusaitlik(api, a && gecerli && {asansor:a.id,personel:kisi?.id,
    tarih:plan.tarih,baslangic:plan.baslangic,bitis:plan.bitis})
  const veri = kontrol.veri?.takvim
  const dolu = kisi && veri?.doluPersonel.includes(kisi.id)
  const uyari = dolu ? 'Teknisyenin başka bir göreviyle çakışıyor. Personeli veya saati değiştirin.' : ''
  const gorevler = kontrol.veri?.aktifGorevler || []
  const bas = Date.parse(plan.tarih+'T'+plan.baslangic+':00+03:00')
  const durum = !a || !gecerli ? 'Asansör ve geçerli bir zaman aralığı seçin.'
    : kontrol.hata ? 'Müsaitlik doğrulanamadı.' : !veri ? 'Kontrol ediliyor…'
    : !kisi ? 'Teknisyen seçin.' : dolu ? 'Çakışma var' : gorevler.some(g=>!g.baslangic) ? 'Zamanı belirsiz görev var. Planlı çakışma yok.' : 'Müsait'
  const kontroller = {Asansör:a,'Denetim türü':plan.tur?.trim(),Başlık:plan.baslik?.trim(),
    Öncelik:plan.oncelik,Tarih:plan.tarih && !zaman.tarih,'Saat aralığı':gecerli,Personel:kisi,
    'Asansör müsait':veri && !veri.asansorDolu,'Personel müsait':kisi && veri && !dolu,
    'Kontrol listesi seçildi':maddeSayisi>0}
  const eksik = Object.keys(kontroller).filter(ad=>!kontroller[ad])
  const engel = kayit || yukleniyor || eksik.length>0

  async function kaydet() {
    if (engel || kilit.current || istek.current) return
    kilit.current = true
    kaydediliyor(true)
    bildir('')
    try {
      const istekPlani = {...plan, baslik:plan.baslik.trim(),
        arizaId:Number(plan.arizaId) || null, bakimId:Number(plan.bakimId) || null,
        kategoriKodlari:secilen.map(k=>k.kod)}
      let govde = istekPlani
      if (belgeler.length) {
        govde = new FormData()
        govde.append('plan',new Blob([JSON.stringify(istekPlani)],{type:'application/json'}))
        belgeler.forEach(d=>govde.append('belgeler',d))
      }
      await api('',new AbortController().signal,govde)
      window.location.hash = '#/denetimler'
    } catch (e) {
      kilit.current = false
      kaydediliyor(false)
      bildir(e.durum ? e.message : 'Kayıt sonucu alınamadı. Tekrar denemeden önce listeyi kontrol edin.')
      if (e.durum===409 || !e.durum) kontrol.tekrar()
    }
  }

  return <div className="yp yd" aria-busy={kayit}>
    <div className="yp-bas"><div><h1>Yeni Güvenlik Denetimi Planla</h1>
      <p>Asansörü seçin, denetim kapsamını belirleyin ve sorumlu personeli atayın.</p></div>
      {!kayit && <a href="#/denetimler">← Denetim listesine dön</a>}</div>
    <div className="yp-icerik" inert={kayit ? true : undefined} onChange={()=>bildir('')} onClick={()=>bildir('')}>
      <div className="duzenleme-alanlari">
        {kaynak.veri ? <AsansorSecimi denetim m={{asansorler,a,bugun,kaynak,hatalar:{},
          degistir:(ad,id)=>sec(ad)(id)}} /> : <Bekleme sonuc={kaynak} />}
        <Bolum ad="2. Denetim Genel Bilgileri">
          <div className="yp-iki"><label>Denetim numarası<input disabled placeholder="Henüz atanmadı" /></label>
            <label>Denetim türü *<input list="denetim-turleri" maxLength={100} placeholder="Tür seçin veya yazın" {...alan('tur')} />
              <datalist id="denetim-turleri">{ozet.turler.map(t=><option key={t} value={t} />)}</datalist></label></div>
          <label>Denetim başlığı *<input maxLength={160} placeholder="Denetim başlığını yazın" {...alan('baslik')} /></label>
          Öncelik seviyesi *
          <div className="yp-dort">{Object.entries(oncelikler).map(([kod,ad],i)=>
            <button key={ad} aria-pressed={plan.oncelik===kod} onClick={()=>sec('oncelik')(kod)}>
              <span style={{color:['#64748b','#008c83','#d97706','#dc2626'][i]}}>● </span>{ad}</button>)}</div>
          <label>Denetim kapsamı{metin('kapsam')}</label>
        </Bolum>
        <Bolum ad="3. Denetim Gerekçesi ve İlişkili Kayıtlar">
          {!plan.tur ? <p>İlişkili kayıtlar için denetim türünü seçin.</p>
            : !detay ? bekleme : !detay.arizalar && !detay.bakimlar ? <p>Bu tür için ilişkili kayıt seçimi yok.</p>
            : <div className="yp-iki">{[['İlişkili arıza','arizaId',detay.arizalar],['İlişkili bakım','bakimId',detay.bakimlar]]
              .map(([ad,id,liste])=>liste && <label key={id}>{ad}<select {...alan(id)} disabled={!liste.length}>
                <option value="">{liste.length?'Kayıt seçin':'Kayıt bulunamadı'}</option>
                {liste.map(r=><option key={r.id} value={r.id}>{[r.numara,r.baslik].filter(Boolean).join(' · ')}</option>)}
              </select></label>)}</div>}
          <label>Denetim gerekçesi{metin('gerekce')}</label>
        </Bolum>
        <Bolum ad="4. Tarih ve Saat Planlaması">
          <div className="yp-dort">
            {[['tarih','Planlanan tarih'],['baslangic','Başlangıç'],['bitis','Tahmini bitiş']].map(([ad,etiket])=>
              <label key={ad}>{etiket} *<input type={ad==='tarih'?'date':'time'} min={ad==='tarih'?bugun:undefined}
                required {...alan(ad)} aria-invalid={!!plan[ad] && !!zaman[ad]} />
                <Hata metin={plan[ad] && zaman[ad]} /></label>)}
            <label>Tahmini süre<input disabled value={sure} /></label>
          </div>
          {gecerli && a && !veri && !kontrol.hata && <small role="status">Müsaitlik kontrol ediliyor…</small>}
          <Hata metin={veri?.asansorDolu && 'Asansörde aynı saatlerde açık görev var. Başka saat seçin.'} />
          <Hata metin={kontrol.hata?.message} />
          {(kontrol.hata || veri) && <button type="button" onClick={kontrol.tekrar}>Müsaitliği yeniden kontrol et</button>}
        </Bolum>
        {ekip.veri ? <PersonelSecimi denetim m={{personeller,kisi,veri,kaynak:ekip,
          degistir:(ad,id)=>sec(ad)(id),hatalar:{personel:uyari}}} /> : <Bekleme sonuc={ekip} />}
        <DenetimKontrolListesi hazir={hazir} kaynak={listeler} sablon={sablon} secilen={secilen}
          ozet={kapsamOzeti} degistir={alanlar=>ata(eski=>({...eski,...alanlar}))} />
        <Bolum ad="7. Önceki Teknik Bulgular">
          {!detay ? bekleme : !detay.bulgular.length ? <p>Açık bulgu bulunamadı.</p>
            : <div className="yd-bulgular"><table><thead><tr><th>Denetim</th><th>Açık bulgu</th><th>Kritiklik</th><th>Gerçekleşen tarih</th></tr></thead>
              <tbody>{detay.bulgular.map(b=><tr key={b.id}><td>{b.numara}</td><td>{b.aciklama}</td>
                <td>{b.kritik ? <em>Kritik</em> : 'Kritik değil'}</td><td>{gun(b.gerceklesen)}</td></tr>)}</tbody></table></div>}</Bolum>
        <Bolum ad="8. İlişkili Belgeler">
          <label className="yp-birak" onDragOver={e=>e.preventDefault()}
            onDrop={e=>{e.preventDefault(); if (a) ekle(e.dataTransfer.files)}}>
            <input type="file" multiple disabled={!a || yukleniyor} accept=".pdf,.jpg,.jpeg,.png"
              onChange={e=>{ekle(e.target.files);e.target.value=''}} />
            {!a ? 'Önce asansör seçin' : yukleniyor ? 'Belgeler doğrulanıyor…' : '＋ Dosya seçin veya buraya bırakın'}
            <small>PDF, JPG, JPEG, PNG · En fazla 5 dosya · Toplam 10 MB</small>
          </label>
          <Hata metin={belgeHata} />
          {belgeler.map((dosya,i)=><Belge key={i} belge={{dosya}} kaldir={()=>{
            istek.current?.abort()
            istek.current = null
            yukle(false)
            hataAta('')
            guncelle(belgeler.filter((_,j)=>i!==j))
          }} />)}
        </Bolum>
        <Bolum ad="9. Ek Bilgiler ve Teknik Talimatlar">
          {Object.entries({talimat:'Teknik talimatlar',onlemler:'Özel güvenlik önlemleri',notlar:'Ek açıklamalar'})
            .map(([id,ad])=><label key={id}>{ad}{metin(id)}</label>)}
        </Bolum>
      </div>
      <aside>
        <AsansorOzeti a={a} api={asansorApi} bugun={bugun} />
        <Bolum ad="Güvenlik Durumu">{!detay ? bekleme : <Ozet bilgiler={{
          'Kullanım uygunluğu':uygunluk[detay.guvenlik.uygunluk] || detay.guvenlik.uygunluk,
          'Son denetim tarihi':gun(detay.guvenlik.sonDenetim),'Sonraki denetim':gun(detay.guvenlik.sonrakiDenetim),
          'Açık bulgu':String(detay.bulgular.length),'Kritik bulgu':String(detay.bulgular.filter(b=>b.kritik).length)
        }} />}</Bolum>
        <Bolum ad="Önceki Denetim">{!detay ? bekleme : !onceki ? <p>Tamamlanmış denetim kaydı yok.</p>
          : <Ozet bilgiler={{Numara:onceki.numara,Tür:onceki.tur,Gerçekleşen:gun(onceki.gerceklesen),
            'Teknik sonuç':onceki.teknikSonuc,'Yeniden denetim':onceki.yenidenBekliyor?'Bekliyor':'Beklemiyor'}} />}</Bolum>
        <Bolum ad="Personel Müsaitliği">
          <Ozet bilgiler={{Personel:kisi?.ad,'Açık görev':kisi && String(veri ? gorevler.length : kisi.acik)}} />
          <b role="status" className={dolu || kontrol.hata ? 'yp-hata' : veri && kisi ? 'yp-ok' : ''}>{durum}</b>
          {kisi && veri && <div className="yd-gorevler">{gorevler.map(g=>{
            const cakisma = g.baslangic && Date.parse(g.baslangic)<bas+fark*60000 && (!g.bitis || Date.parse(g.bitis)>bas)
            return <p key={g.tur+g.id} className={cakisma?'yp-hata':''}>
              <b>{cakisma && 'Çakışma · '}{{BAKIM:'Bakım',ARIZA:'Arıza',DENETIM:'Denetim'}[g.tur]} · {g.numara}</b><br />
              {g.baslangic ? [g.baslangic,g.bitis].filter(Boolean).map(t=>new Date(t).toLocaleString('tr-TR',
                {timeZone:'Europe/Istanbul',dateStyle:'short',timeStyle:'short'})).join(' – ') : 'Zaman belirtilmemiş'}
            </p>
          })}</div>}
        </Bolum>
        <Bolum ad="Denetim Plan Özeti"><Ozet bilgiler={{Asansör:a?.kod,Başlık:plan.baslik,Tür:plan.tur,Öncelik:oncelikler[plan.oncelik],Tarih:gun(plan.tarih),
          Başlangıç:plan.baslangic,Bitiş:plan.bitis,Süre:sure,Personel:kisi?.ad,
          Şablon:sablon?.ad,'Kontrol listesi':kapsamOzeti,Belgeler:String(belgeler.length)}} /></Bolum>
        <Bolum ad="Planlama Kontrolleri">{Object.entries(kontroller).map(([ad,tamam])=>
          <p key={ad} className={tamam?'yp-ok':''}>{tamam?'✓':'○'} {ad}</p>)}</Bolum>
      </aside>
    </div>
    <form className="yp-alt" onSubmit={e=>{e.preventDefault(); kaydet()}}><div role={hata?'alert':'status'} className={hata?'yp-hata':''}>
      {hata || (kayit ? 'Kaydediliyor…' : yukleniyor ? 'Belgeler doğrulanıyor…' :
        eksik.length ? 'Bekleyen kontroller · '+eksik.join(', ') : 'Plan kayda hazır')}
      </div>
      {!kayit && <a href="#/denetimler">Vazgeç</a>}
      <button type="submit" disabled={engel}>Denetimi Planla</button></form>
  </div>
}
