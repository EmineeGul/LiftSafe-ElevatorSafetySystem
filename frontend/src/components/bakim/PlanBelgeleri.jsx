import { useEffect, useState } from 'react'
import { Hata } from './PlanSecimleri.jsx'

export const turler = { OncekiRapor:'Önceki Bakım Raporu', TeknikTalimat:'Teknik Talimat', ArizaFotografi:'Arıza Fotoğrafı',
  GuvenlikBulgusu:'Güvenlik Bulgusu Belgesi', Diger:'Diğer' }
const mime = { jpg:'image/jpeg', jpeg:'image/jpeg', png:'image/png', pdf:'application/pdf' }
const sinir = 10*1024*1024

export function Belge({ belge, kaldir }) {
  const [adres, ata] = useState('')
  const { dosya, kategori } = belge
  useEffect(()=>{
    const url = URL.createObjectURL(dosya)
    ata(url)
    return ()=>URL.revokeObjectURL(url)
  },[dosya])
  return <div className="yp-belge">
    <span><b>{dosya.name}</b><small>{turler[kategori] || dosya.type} · {Math.ceil(dosya.size/1024)} KB</small></span>
    <a href={adres} target="_blank" rel="noopener noreferrer">Ön izle</a>
    <button type="button" onClick={kaldir}>Kaldır</button>
  </div>
}

export default function PlanBelgeleri({ m, duzenleme = false }) {
  const [tur,sec] = useState('OncekiRapor')
  const liste = m.p.belgeler
  function ekle(dosyalar) {
    const yeni = [...liste,...Array.from(dosyalar,dosya=>({ dosya, kategori:tur }))]
    if (yeni.some(b=>b.dosya.size>sinir)) return m.uyar('Dosya başına en fazla 10 MB eklenebilir.')
    if (duzenleme && yeni.length>5) return m.uyar('Bir defada en fazla 5 belge eklenebilir.')
    if (!duzenleme && (yeni.length>5 || yeni.reduce((n,b)=>n+b.dosya.size,0)>sinir)) return m.uyar('En fazla 5 dosya ve toplam 10 MB eklenebilir.')
    if (yeni.some(({dosya:d})=>!d.size || !d.name.includes('.') || mime[d.name.split('.').pop().toLowerCase()]!==d.type))
      return m.uyar('Boş olmayan PDF, JPG, JPEG veya PNG dosyası seçin.')
    m.uyar('')
    m.degistir('belgeler',yeni)
  }
  return <section className="panel-kutu" data-testid="bakim-belge-yukleme">
    <h2>Ek Belgeler ve Fotoğraflar<small>Bakım öncesi referans</small></h2>
    <label>Belge türü<select value={tur} onChange={e=>sec(e.target.value)}>
      {Object.entries(turler).map(([k,v])=><option key={k} value={k}>{v}</option>)}</select></label>
    <label className="yp-birak" onDragOver={e=>e.preventDefault()} onDrop={e=>{e.preventDefault(); if (!m.kayit) ekle(e.dataTransfer.files)}}>
      <input type="file" multiple accept=".pdf,.jpg,.jpeg,.png" onChange={e=>{ekle(e.target.files);e.target.value=''}} />
      ＋ Dosya ekle veya buraya bırak<small>PDF, JPG, JPEG, PNG · En fazla 5 dosya · Dosya başına{!duzenleme && ' ve toplam'} 10 MB</small>
    </label>
    <Hata metin={m.hatalar.belgeler} />
    {m.hatalar.belgeler && <button type="button" onClick={()=>{m.uyar('');m.degistir('belgeler',liste)}}>Uyarıyı kapat</button>}
    {liste.map((b,i)=><Belge key={i} belge={b} kaldir={()=>{
      if (duzenleme && !window.confirm(b.dosya.name+' ekleme listesinden kaldırılsın mı?')) return
      m.uyar('')
      m.degistir('belgeler',liste.filter(x=>x!==b))
    }} />)}
  </section>
}
