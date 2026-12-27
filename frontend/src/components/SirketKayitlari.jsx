import { useEffect, useRef, useState } from 'react'
import { Etiket, Kota, tarih, yaz } from './SirketGostergeleri.jsx'
import { ZamanGrafigi } from './SirketAnalizi.jsx'
import { Islem } from './SirketIslemleri.jsx'

const roller = {SIRKET_ADMIN:'Şirket Yöneticisi', TEKNISYEN:'Teknisyen', DENETCI:'Denetçi'}
const moduller = {GUVENLIK:'Güvenlik', AUDIT:'Audit Log', ASANSOR:'Asansör Yönetimi', BAKIM:'Bakım Yönetimi',
  ARIZA:'Arıza Yönetimi', KULLANICI:'Kullanıcı Yönetimi', MUSTERI:'Müşteri', STOK:'Stok', BELGE:'Belgeler', BILDIRIM:'Bildirimler'}
const dogrulama = {BEKLIYOR:'Bekliyor', DOGRULANDI:'Doğrulandı', REDDEDILDI:'Reddedildi'}
export const para = n => Number.isFinite(n) ? n.toLocaleString('tr-TR',{style:'currency',currency:'TRY'}) : '—'
export const zaman = x => x ? new Date(x).toLocaleString('tr-TR',{dateStyle:'short',timeStyle:'short',timeZone:'Europe/Istanbul'}) : '—'
export const depolama = s => ({kullanim:s.depolanan, limit:s.depolama == null ? null : s.depolama*1e9})

function boyut(n) {
  if (n == null) return '—'
  const i = n >= 1e9 ? 3 : n >= 1e6 ? 2 : n >= 1000 ? 1 : 0
  return yaz(n/1000**i)+' '+['B','KB','MB','GB'][i]
}

function Tablo({ baslik, satirlar, bos }) {
  if (!satirlar?.length) return <p className="sd-bos">{bos}</p>
  return <div className="sd-tablo" tabIndex={0}><table>
    <thead><tr>{baslik.map(x => <th key={x}>{x}</th>)}</tr></thead>
    <tbody>{satirlar.map((satir,i) => <tr key={i}>{satir.map((x,j) =>
      <td key={j}>{x ?? '—'}</td>)}</tr>)}</tbody>
  </table></div>
}

export function Yoneticiler({ s, y }) {
  const aktif = s.yoneticiler?.filter(h => h.aktif).length
  return <Tablo baslik={['Kullanıcı','No','Rol','E-posta','Hesap','Aktivasyon','Son giriş','İşlemler']}
    bos="Şirket yöneticisi kaydı yok." satirlar={s.yoneticiler?.map(h => [
      h.ad,h.id,h.roller.map(r => roller[r] ?? r).join(', '),h.eposta,
      <Etiket deger={h.aktif ? 'Aktif' : 'Pasif'}/>,h.aktivasyon ?? 'Bilinmiyor',zaman(h.giris),
      <div className="sd-islem">
        <Islem y={y} tur={h.aktif?'KAPAT':'AC'} hedef={h} neden={h.aktif && aktif===1 ? 'Son aktif yönetici korunur.' : ''}/>
        <Islem y={y} tur="SIFIRLA" hedef={h} neden={!h.aktif ? 'Hesap pasif.' : ''}/>
      </div>
    ])}/>
}

export function Kotalar({ s }) {
  return <div className="sd-kotalar">
    {['Kullanıcı','Asansör','Dosya depolama'].map((ad,i) => {
      const veri = [s.kullanici,s.asansor,depolama(s)][i]
      const goster = i === 2 ? boyut : yaz
      const kalan = veri.limit == null ? null : veri.limit-veri.kullanim
      return <div key={ad}><h3>{ad}</h3><Kota veri={veri} goster={goster}/>
        <small>{kalan == null ? 'Limit tanımlanmamış' : 'Kalan '+goster(Math.max(0,kalan))}</small>
        {kalan < 0 && <small className="sa-sari">Aşım {goster(-kalan)}</small>}
      </div>
    })}
  </div>
}

export function Moduller({ s }) {
  const liste = s.moduller?.filter(k => Object.hasOwn(moduller,k))
  return liste?.length ? <div className="sd-moduller">{liste.map(k =>
    <span key={k}>✓　{moduller[k]}</span>)}</div> : <p>Etkin modül bilgisi bulunmuyor.</p>
}

export function Finans({ s }) {
  const f = s.finans
  if (!s.finansHazir) return <p>Fatura ve tahsilat altyapısı henüz hazır değil.</p>
  if (!f) return <p>Şirketin fatura veya tahsilat kaydı yok.</p>
  return <>
    <small>Son 6 ay · Fatura ve tahsilat kendi işlem ayına göre gösterilir. Açık bakiyeler fatura ayına aittir.</small>
    {f.aylar && <div className="sd-toplam">{Object.entries({fatura:'Faturalanan',tahsilat:'Tahsil edilen',
      bekleyen:'Bekleyen',geciken:'Gecikmiş'}).map(([k,ad]) =>
      <div key={k}><small>{ad}</small><strong>{para(f.aylar.reduce((n,a) => n+Math.round(a[k]*100),0)/100)}</strong></div>)}</div>}
    <ZamanGrafigi finans aylar={f.aylar}/>
    <h3>Son Faturalar</h3>
    <Tablo baslik={['Fatura No','Dönem','Tarih','Vade','Tutar','Tahsilat','Kalan','Durum']} bos="Fatura kaydı yok."
      satirlar={f.faturalar?.map(x => [x.numara,x.donem,tarih(x.tarih),tarih(x.vade),para(x.tutar),para(x.alinan),
        para(x.kalan),<Etiket deger={x.kalan===0 ? 'Ödendi' : x.vade<s.bugun ? 'Gecikti' : 'Bekliyor'}/>])}/>
    <h3>Son Tahsilatlar</h3>
    <Tablo baslik={['Fatura No','Tarih','Yöntem','Tutar']} bos="Tahsilat kaydı yok."
      satirlar={f.tahsilatlar?.map(x => [x.numara,tarih(x.tarih),x.yontem,para(x.tutar)])}/>
  </>
}

export function Belgeler({ s, istek }) {
  const [acik,goster] = useState(null)
  const [hata,bildir] = useState('')
  const [bekle,beklet] = useState(false)
  const islem = useRef(null)
  useEffect(() => () => islem.current?.abort(),[])
  useEffect(() => () => { if (acik) URL.revokeObjectURL(acik.url) },[acik])

  async function al(d,indir) {
    islem.current?.abort()
    const iptal = new AbortController()
    islem.current = iptal
    bildir('')
    beklet(true)
    if (!indir) goster(null)
    try {
      const blob = await istek('/'+s.kod.slice(3)+'/belgeler/'+d.sira+'?indir='+indir,undefined,iptal.signal)
      if (iptal.signal.aborted) return
      if (!['application/pdf','image/jpeg','image/png'].includes(blob.type) || blob.type!==d.mime)
        throw new Error('Belge biçimi doğrulanamadı.')
      const url = URL.createObjectURL(blob)
      if (!indir) return goster({...d,url})
      const link = document.createElement('a')
      link.href = url
      link.download = d.ad
      link.click()
      setTimeout(() => URL.revokeObjectURL(url),1000)
    } catch (e) { if (!iptal.signal.aborted) bildir(e.message) }
    finally { if (!iptal.signal.aborted) beklet(false) }
  }
  return <>
    {!!s.belgeler?.length && !s.finansHazir && <small>Belge türü, tarihler ve doğrulama bilgileri henüz mevcut değil.</small>}
    <Tablo baslik={['Belge adı','Tür','Yüklenme','Geçerlilik','Doğrulama','İşlemler']} bos="Şirket belgesi bulunmuyor."
      satirlar={s.belgeler?.map(d => [d.ad,d.tur ?? 'Belirtilmedi',tarih(d.yukleme),tarih(d.gecerlilik),
        dogrulama[d.dogrulama] ?? 'Bilinmiyor',<div className="sd-islem">
          <button disabled={bekle} onClick={() => al(d,false)}>Ön izle</button>
          <button disabled={bekle} onClick={() => al(d,true)}>İndir</button></div>])}/>
    {hata && <p role="alert">{hata}</p>}
    {bekle && <small role="status">Belge alınıyor…</small>}
    {acik && <div className="sd-belge"><div className="sa-satir"><strong>{acik.ad}</strong>
      <button onClick={() => goster(null)}>Ön izlemeyi kapat</button></div>
      {acik.mime==='application/pdf' ? <iframe title={acik.ad} src={acik.url} referrerPolicy="no-referrer"/> :
        <img src={acik.url} alt={acik.ad}/>}</div>}
  </>
}
