import { useState } from 'react'
import { gun } from '../../hooks/useBakimPlanlama.js'

export function Hata({ metin }) {
  return metin ? <small className="yp-hata" role="alert">{metin}</small> : null
}

export function durum(a,bugun) {
  if (!a.periyot) return 'Tarih yok'
  const fark = (Date.parse(a.periyot)-Date.parse(bugun))/86400000
  return fark<0 ? 'Gecikmiş' : fark<=7 ? 'Yaklaşan' : 'Güncel'
}

const eslesir = (metin,ara) => metin.toLocaleLowerCase('tr').includes(ara.trim().toLocaleLowerCase('tr'))

export function AsansorSecimi({ m, denetim = false }) {
  const [ara,arama] = useState('')
  const bulunan = m.asansorler.filter(a=>eslesir([a.kod,a.ad,a.bina,a.marka,a.model].join(' '),ara))
  return <section className="panel-kutu" data-testid="bakim-asansor-secimi">
    <h2>{denetim ? '1. Denetim Yapılacak Asansör' : 'Bakım Yapılacak Asansör'} <em>*</em><small>Aktif asansörler</small></h2>
    <input type="search" aria-label="Asansör ara" placeholder="Asansör kodu, adı, bina, marka veya model ara…" value={ara} onChange={e=>arama(e.target.value)} />
    <div className="yp-liste">{bulunan.map(a=><button key={a.id} type="button" aria-pressed={m.a?.id===a.id}
      onClick={()=>m.a?.id!==a.id && m.degistir('asansor',a.id)}>
      <span><b>{a.kod} · {a.ad}</b><small>{[a.bina,a.marka+' '+a.model,a.ilce,a.il].filter(Boolean).join(' · ')}</small></span>
      <span className="yp-etiket" data-durum={durum(a,m.bugun)}>{denetim && "Bakım · "}{durum(a,m.bugun)}</span></button>)}</div>
    {!bulunan.length && m.kaynak.veri && <p>Seçilebilecek aktif asansör bulunamadı.</p>}
    {m.a && <div className="yp-secili"><b>{m.a.kod} · {m.a.ad}</b><span>{m.a.bina}</span><span>Son bakım · {gun(m.a.son)}</span><span>İlk açık görev · {gun(m.a.gorev)}</span></div>}
    <Hata metin={m.hatalar.asansor} />
  </section>
}

export function PersonelSecimi({ m, denetim = false }) {
  const [ara,arama] = useState('')
  const bulunan = m.personeller.filter(k=>eslesir(k.ad,ara))
  return <section className="panel-kutu" data-testid="bakim-personel-secimi">
    <h2>{denetim && '5. '}Teknik Personel Atama <em>*</em><small>Bir sorumlu seçin</small></h2>
    <input type="search" aria-label="Teknisyen ara" placeholder="Teknik personel adı veya soyadı ara…" value={ara} onChange={e=>arama(e.target.value)} />
    <div className="yp-liste yp-iki">{bulunan.map(k=>{
      const dolu = m.veri?.doluPersonel.includes(k.id)
      return <button type="button" key={k.id} aria-pressed={m.kisi?.id===k.id} onClick={()=>m.degistir('personel',k.id)}>
        <i>{k.ad.split(' ').map(x=>x[0]).slice(0,2).join('')}</i>
        <span><b>{k.ad}</b><small>Teknisyen · {k.acik} açık görev</small></span>
        <span className="yp-etiket" data-durum={dolu?'Dolu':m.veri?'Müsait':'Bekliyor'}>{!m.veri?'—':dolu?'Dolu':'Müsait'}</span>
      </button>
    })}</div>
    {!bulunan.length && m.kaynak.veri && <p>Uygun aktif teknisyen bulunamadı.</p>}
    <Hata metin={m.hatalar.personel} />
  </section>
}

export function KontrolListesi({ m }) {
  const kategoriler = m.sablon?.kategoriler || []
  const hazir = m.a && m.p.tur
  return <section className="panel-kutu">
    <h2>Bakım Kapsamı ve Kontrol Listesi <em>*</em><small>{kategoriler.length} kategori · {kategoriler.reduce((n,k)=>n+k.maddeler.length,0)} madde</small></h2>
    <label>Kontrol listesi şablonu
      <select disabled={!hazir || m.kapsamKilitli} data-testid="bakim-kontrol-listesi-secimi" value={m.p.sablon || ''} onChange={e=>m.degistir('sablon',Number(e.target.value))}>
        <option value="">{!hazir?'Önce asansör ve bakım türü seçin':!m.listeler.veri?'Şablonlar bekleniyor…':m.sablonlar.length?'Şablon seçin':'Uyumlu şablon yok'}</option>
        {m.sablonlar.map(s=><option key={s.id} value={s.id}>{s.ad} · v{s.surum}</option>)}
      </select></label>
    {m.listeler.hata && <button type="button" onClick={m.listeler.tekrar}>{m.listeler.hata} Yeniden dene</button>}
    <Hata metin={m.hatalar.sablon} />
    {kategoriler.map(k=><details key={m.p.sablon+k.ad}><summary>{k.ad}<small>{k.maddeler.length} madde</small></summary>
      <ul>{k.maddeler.map((madde,i)=><li key={i}>{madde.ad ?? madde}</li>)}</ul></details>)}
    <small>Örnek şablonlar saha kullanımından önce yetkili teknik uzman tarafından doğrulanmalıdır. Sonuçlar planlama sırasında girilmez.</small>
  </section>
}
