import { useEffect, useState } from 'react'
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
  // Liste seçenekleri yalnızca yerel ön izleme içindir.
  const [plan, ata] = useState({})
  const [belgeler, guncelle] = useState([])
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
  const sec = ad => deger => ata(eski=>({...eski,[ad]:deger,
    ...(['asansor','tur'].includes(ad) ? {arizaId:'',bakimId:'',sablonId:undefined,sablonSurumu:undefined,kategoriKodlari:[]} : {})}))
  const alan = ad => ({value:plan[ad] || '',onChange:e=>sec(ad)(e.target.value)})
  const zaman = zamanHatalari(plan)
  const gecerli = !Object.keys(zaman).length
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
  const kontroller = {Asansör:a,'Denetim türü':plan.tur,Başlık:plan.baslik?.trim(),
    Öncelik:plan.oncelik,Tarih:plan.tarih && !zaman.tarih,'Saat aralığı':gecerli,Personel:kisi,
    'Asansör müsait':veri && !veri.asansorDolu,'Personel müsait':kisi && veri && !dolu,
    'Kontrol listesi seçildi':maddeSayisi>0}
  return <div className="yp yd">
    <div className="yp-bas"><div><h1>Yeni Güvenlik Denetimi Planla</h1>
      <p>Asansörü seçin, denetim kapsamını belirleyin ve sorumlu personeli atayın.</p></div>
      <a href="#/denetimler">← Denetim listesine dön</a></div>
    <div className="yp-icerik">
      <div className="duzenleme-alanlari">
        {kaynak.veri ? <AsansorSecimi denetim m={{asansorler,a,bugun,kaynak,hatalar:{},
          degistir:(ad,id)=>sec(ad)(id)}} /> : <Bekleme sonuc={kaynak} />}
        <Bolum ad="2. Denetim Genel Bilgileri">
          <div className="yp-iki"><label>Denetim numarası<input disabled placeholder="Henüz atanmadı" /></label>
            <label>Denetim türü *<input list="denetim-turleri" maxLength={100} placeholder="Tür seçin veya yazın" {...alan('tur')} />
              <datalist id="denetim-turleri">{ozet.turler.map(t=><option key={t} value={t} />)}</datalist></label></div>
          <label>Denetim başlığı *<input placeholder="Denetim başlığını yazın" {...alan('baslik')} /></label>
          Öncelik seviyesi *
          <div className="yp-dort">{Object.values(oncelikler).map((ad,i)=>
            <button key={ad} aria-pressed={plan.oncelik===ad} onClick={()=>sec('oncelik')(ad)}>
              <span style={{color:['#64748b','#008c83','#d97706','#dc2626'][i]}}>● </span>{ad}</button>)}</div>
          <label>Denetim kapsamı<textarea {...alan('kapsam')} /></label>
        </Bolum>
        <Bolum ad="3. Denetim Gerekçesi ve İlişkili Kayıtlar">
          {!plan.tur ? <p>İlişkili kayıtlar için denetim türünü seçin.</p>
            : !detay ? bekleme : !detay.arizalar && !detay.bakimlar ? <p>Bu tür için ilişkili kayıt seçimi yok.</p>
            : <div className="yp-iki">{[['İlişkili arıza','arizaId',detay.arizalar],['İlişkili bakım','bakimId',detay.bakimlar]]
              .map(([ad,id,liste])=>liste && <label key={id}>{ad}<select {...alan(id)} disabled={!liste.length}>
                <option value="">{liste.length?'Kayıt seçin':'Kayıt bulunamadı'}</option>
                {liste.map(r=><option key={r.id} value={r.id}>{[r.numara,r.baslik].filter(Boolean).join(' · ')}</option>)}
              </select></label>)}</div>}
          <label>Denetim gerekçesi<textarea {...alan('gerekce')} /></label>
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
          <label className="yp-birak">Belge seçin · Dosyalar yalnızca bu sayfada ön izlenir.
            <input type="file" multiple accept=".pdf,.jpg,.jpeg,.png" onChange={e=>{
              const yeni = Array.from(e.target.files).filter(d=>['application/pdf','image/jpeg','image/png'].includes(d.type))
              guncelle([...belgeler,...yeni])
              e.target.value=''
            }} /></label>
          {belgeler.map((dosya,i)=><Belge key={i} belge={{dosya}} kaldir={()=>guncelle(belgeler.filter((_,j)=>i!==j))} />)}
        </Bolum>
        <Bolum ad="9. Ek Bilgiler ve Teknik Talimatlar">
          {['Teknik talimatlar','Özel güvenlik önlemleri','Ek notlar'].map(ad=>
            <label key={ad}>{ad}<textarea {...alan(ad)} /></label>)}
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
        <Bolum ad="Denetim Plan Özeti"><Ozet bilgiler={{Tür:plan.tur,Öncelik:plan.oncelik,Tarih:plan.tarih,
          Başlangıç:plan.baslangic,Bitiş:plan.bitis,Süre:sure,Personel:kisi?.ad,
          Şablon:sablon?.ad,'Kontrol listesi':kapsamOzeti,Belgeler:String(belgeler.length)}} /></Bolum>
        <Bolum ad="Planlama Kontrolleri">{Object.entries(kontroller).map(([ad,tamam])=>
          <p key={ad} className={tamam?'yp-ok':''}>{tamam?'✓':'○'} {ad}</p>)}</Bolum>
      </aside>
    </div>
    <div className="yp-alt"><div>Bu ön izlemede bilgiler kaydedilmez.</div>
      <a href="#/denetimler">Vazgeç</a><button type="submit" disabled>Denetimi Planla</button></div>
  </div>
}
