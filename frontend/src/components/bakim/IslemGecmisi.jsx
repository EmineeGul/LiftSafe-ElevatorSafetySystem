import { useState } from 'react'
import Sayfalama from '../asansor/Sayfalama.jsx'
import { useVeri } from '../../hooks/useBakimListeleme.js'
import { Kart } from './BakimSekmeleri.jsx'
import { durum } from './BakimTablosu.jsx'

const islemAdi = tur => ({ BAKIM_PLANLANDI:'Bakım Planlandı', TEKNIK_BULGU_OLUSTURULDU:'Teknik Bulgu Oluşturuldu' })[tur] || tur
const deger = kod => durum[kod] || kod || '—'
const ilk = { sayfa:1, boyut:10 }

export default function IslemGecmisi({ id, api }) {
  const [q, ayarla] = useState(ilk)
  const { veri, hata, tekrar } = useVeri(api, `/${id}/islem-gecmisi?${new URLSearchParams(q)}`)
  const liste = veri?.[0]
  function filtrele(e) {
    e.preventDefault()
    const alanlar = [...new FormData(e.currentTarget)].filter(([,deger]) => deger)
    ayarla({ sayfa:1, boyut:q.boyut, ...Object.fromEntries(alanlar) })
  }
  return <Kart ad="İşlem Geçmişi">
    <form className="bd-filtre" onSubmit={filtrele} onReset={() => ayarla(ilk)}>
      <label>Başlangıç tarihi<input type="date" name="baslangic" /></label>
      <label>Bitiş tarihi<input type="date" name="bitis" /></label>
      <label>Kullanıcı<select name="kullanici" key={'k'+q.kullanici+!!liste} defaultValue={q.kullanici || ''}>
        <option value="">Tüm kullanıcılar</option>
        {liste?.kullanicilar.map(k => <option key={k.id} value={k.id}>{k.ad}</option>)}
      </select></label>
      <label>İşlem türü<select name="tur" key={'t'+q.tur+!!liste} defaultValue={q.tur || ''}>
        <option value="">Tüm işlemler</option>
        {liste?.turler.map(t => <option key={t} value={t}>{islemAdi(t)}</option>)}
      </select></label>
      <button type="submit">Filtrele</button><button type="reset">Temizle</button>
    </form>
    {hata ? <p role="alert">{hata} <button onClick={tekrar}>Yeniden Dene</button></p>
      : !liste ? <p role="status">İşlem geçmişi yükleniyor…</p>
      : <>
        <div className="bm-kaydir bd-gecmis" tabIndex={0}>
          <table aria-label="İşlem geçmişi">
            <thead><tr>{['İşlem Tarihi ve Saati','Kullanıcı','Kullanıcı Rolü','İşlem Türü','Açıklama','Önceki Değer','Yeni Değer']
              .map(ad => <th key={ad} scope="col">{ad}</th>)}</tr></thead>
            <tbody>{liste.kayitlar.map(r => <tr key={r.id}>
              <td>{new Date(r.tarih).toLocaleString('tr-TR',{timeZone:'Europe/Istanbul'})}</td>
              <td>{r.kullanici}</td><td>Kaydedilmedi</td><td>{islemAdi(r.tur)}</td>
              <td>{r.aciklama || '—'}</td><td>{deger(r.onceki)}</td><td>{deger(r.yeni)}</td>
            </tr>)}</tbody>
          </table>
        </div>
        {!liste.toplam && <p>{liste.turler.length ? 'Filtrelere uygun işlem yok.' : 'Bu bakım için işlem kaydı yok.'}</p>}
        <Sayfalama {...liste} kayitAdi="İşlem" boyutlar={[10,25,50]} baslangic={(liste.sayfa-1)*liste.sayfaBoyutu}
          sayfaDegistir={sayfa => ayarla({...q,sayfa})} boyutDegistir={boyut => ayarla({...q,boyut,sayfa:1})} />
      </>}
  </Kart>
}
