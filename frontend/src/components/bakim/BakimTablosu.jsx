import Sayfalama from '../asansor/Sayfalama.jsx'
import { turler, oncelikler } from './BakimFiltreleri.jsx'

export const durum = { PLANLANDI:'Planlandı', DEVAM_EDIYOR:'Devam Ediyor', TAMAMLANDI:'Tamamlandı', GECIKTI:'Gecikti', IPTAL_EDILDI:'İptal Edildi' }
export const sonuc = { SORUN_TESPIT_EDILMEDI:'Sorun Tespit Edilmedi', DUZELTICI_ISLEM_GEREKLI:'Düzeltici İşlem Gerekli', KRITIK_BULGU_TESPIT_EDILDI:'Kritik Bulgu Tespit Edildi' }
const atama = 'Personel Ata / Değiştir'
const islemler = {
  PLANLANDI: ['Düzenle', atama, 'Bakımı Başlat', 'Yeniden Planla', 'Bakımı İptal Et'],
  DEVAM_EDIYOR: ['Bakım İşlemine Devam Et', 'Kontrol Listesini Görüntüle'],
  TAMAMLANDI: ['Bakım Raporunu Görüntüle', 'Bakım Raporunu İndir'],
  GECIKTI: ['Yeniden Planla', atama, 'Bakımı Başlat'],
  IPTAL_EDILDI: ['İptal Gerekçesini Görüntüle'],
}
const sutunlar = [['Bakım No','numara'],['Asansör / Bina'],['Bakım Türü'],['Planlanan','tarih'],['Gerçekleşme'],['Personel'],['Öncelik','oncelik'],['Sonuç'],['Durum','durum'],['İşlemler']]
export const tarih = gun => gun?.split('-').reverse().join('.') || '—'

function BakimIslemMenusu({ kayit }) {
  const id = 'islem-' + kayit.id
  return <>
    <button popoverTarget={id} aria-label={kayit.numara + ' işlemleri'} onClick={e => {
      const konum = e.currentTarget.getBoundingClientRect()
      const stil = document.getElementById(id).style
      stil.right = Math.max(8, innerWidth-konum.right) + 'px'
      stil.top = Math.max(8, Math.min(innerHeight-280, konum.bottom)) + 'px'
    }}>⋮</button>
    <div id={id} popover="auto" className="bm-menu">
      <strong>{kayit.numara}</strong>
      <a href={`#/bakimlar/${kayit.id}`}>Detayı Görüntüle</a>
      {islemler[kayit.durum].map(ad => <button key={ad} disabled>{ad}</button>)}
      <small>Diğer işlemler henüz kullanıma açık değil.</small>
    </div>
  </>
}

function Satir({ r }) {
  const gec = r.gun < 0 && ['GECIKTI','DEVAM_EDIYOR'].includes(r.durum)
  const yakin = r.durum === 'PLANLANDI' && r.gun < 7
  return <tr>
    <td><strong>{r.numara}</strong></td>
    <td><b>{r.kod}</b><small>{r.bina}{r.arsiv && ' · Arşivlenmiş'}</small></td>
    <td>{turler[r.tur]}</td>
    <td className={gec ? 'GECIKTI' : yakin ? 'YUKSEK' : ''}>{tarih(r.tarih)}
      {gec && <small>{-r.gun} gün gecikti</small>}{yakin && !r.gun && <small>Bugün</small>}</td>
    <td>{tarih(r.gerceklesme)}</td><td>{r.personel || '—'}</td>
    <td><span className={'bm-rozet '+r.oncelik}>{oncelikler[r.oncelik]}</span></td>
    <td className={r.sonuc}>{sonuc[r.sonuc] || '—'}</td>
    <td><span className={'bm-rozet '+r.durum}>{durum[r.durum]}</span></td>
    <td><BakimIslemMenusu kayit={r} /></td>
  </tr>
}

export default function BakimTablosu({ model, sirket, toplam }) {
  const { q, degistir, liste, hata, tekrar, hatali } = model
  if (hatali) return null
  if (hata) return <p role="alert">{hata} <button onClick={tekrar}>Yeniden Dene</button></p>
  if (!liste) return <p role="status">Bakım kayıtları yükleniyor…</p>
  const bos = !toplam ? 'Henüz bakım kaydı oluşturulmamış.' : q.arama?.trim()
    ? 'Arama kriterlerinize uygun bakım kaydı bulunamadı.' : 'Filtrelerinize uygun bakım kaydı bulunamadı.'
  return <section className="panel-kutu">
    <div className="bm-satir"><h2>Bakım Kayıtları</h2>{liste.toplam} kayıt <span className="bm-sag">Şirket kapsamı · {sirket}</span></div>
    <div className="bm-kaydir" tabIndex={0}>
      <table data-testid="bakim-tablosu">
        <thead><tr>{sutunlar.map(([ad,sira]) => <th key={ad}>{sira
          ? <button onClick={() => degistir({ sira, yon:q.sira === sira && q.yon === 'ASC' ? 'DESC' : 'ASC' })}>
            {ad} {q.sira === sira ? q.yon === 'ASC' ? '↑' : '↓' : '↕'}</button> : ad}</th>)}</tr></thead>
        <tbody>{liste.kayitlar.map(r => <Satir key={r.id} r={r} />)}</tbody>
      </table>
    </div>
    {!liste.kayitlar.length && <p className="bm-bos">{bos} {!!toplam && <button onClick={model.temizle}>Filtreleri Temizle</button>}</p>}
    <div data-testid="bakim-sayfalama"><Sayfalama {...liste} kayitAdi="Bakım" boyutlar={[10,25,50]}
      baslangic={(q.sayfa-1)*q.boyut} sayfaDegistir={sayfa => degistir({sayfa})} boyutDegistir={boyut => degistir({boyut})} /></div>
  </section>
}
