import { useEffect, useState } from 'react'
import { Kimlik } from './BakimDetaySayfasi.jsx'
import { durum, sonuc, tarih } from '../components/bakim/BakimTablosu.jsx'
import '../styles/bakim-gerceklestirme.css'

const istatistikler = ['Toplam kontrol', 'Tamamlanan', 'Bekleyen', 'Uygun', 'Uygun değil', 'Uygulanamaz']

function GecenSure({ baslama }) {
  const [simdi, ayarla] = useState(Date.now)
  useEffect(() => {
    if (!baslama) return
    const zamanlayici = setInterval(() => ayarla(Date.now()), 1000)
    return () => clearInterval(zamanlayici)
  }, [baslama])
  if (!baslama) return '—'
  const sn = Math.max(0, Math.floor((simdi - Date.parse(baslama)) / 1000))
  return [Math.floor(sn / 3600), Math.floor(sn / 60) % 60, sn % 60]
    .map(n => String(n).padStart(2, '0')).join(':')
}

function Kart({ ad, children }) {
  return <section className="panel-kutu bg-kart">
    <h2>{ad}</h2>
    {children || <p>Henüz görüntülenemiyor.</p>}
  </section>
}

export default function BakimGerceklestirmeSayfasi({ id, model, api }) {
  const b = model.veri?.[0]
  return <div className="bm bg-ekran">
    <div className="bm-baslik">
      <div><h1>Bakım Gerçekleştirme</h1></div>
      <a href={'#/bakimlar/' + id}>← Bakım Detayına Dön</a>
    </div>
    {model.hata ? <div role="alert">{model.hata}</div>
      : !b ? <p role="status">Bakım bilgileri yükleniyor…</p>
      : <>
        <Kimlik b={b} api={api} />
        <section className="panel-kutu bg-surec">
          <h2>Aktif Bakım Süreci</h2>
          <div><p>Başlangıç</p>{b.baslamaIslemi ? new Date(b.baslamaIslemi).toLocaleString('tr-TR', { timeZone:'Europe/Istanbul' }) : b.baslama ? tarih(b.baslama) : '—'}</div>
          <div><p>Geçen süre</p><GecenSure baslama={b.baslamaIslemi} /></div>
          <div><p>Durum</p>{durum[b.durum]}</div>
          <div><p>Son kayıt</p>—</div>
        </section>
        <section className="panel-kutu bg-istatistik" aria-label="Kontrol istatistikleri">
          {istatistikler.map(ad => <div key={ad}><p>{ad}</p><strong>—</strong></div>)}
          <label>Kontrol listesi ilerlemesi <span>—</span></label>
          <div className="bg-cubuk" aria-hidden="true" />
        </section>
        <div className="bg-alan">
          <Kart ad="Kontrol Kategorileri" />
          <div className="bg-sutun">
            <Kart ad="Aktif Kontrol Listesi" />
            <Kart ad="Genel Bakım Açıklaması">
              <textarea disabled rows={4} aria-label="Genel bakım açıklaması" />
            </Kart>
            <Kart ad="Bakım Sonucu">
              <div className="bg-sonuc">{Object.values(sonuc).map(ad =>
                <label key={ad}><input type="radio" disabled />{ad}</label>)}</div>
            </Kart>
          </div>
          <aside className="bg-sutun">
            <Kart ad="Bakım Özeti" />
            <Kart ad="Teknik Bulgular" />
            <Kart ad="Fotoğraflar ve Belgeler" />
            <Kart ad="Tamamlama Doğrulamaları" />
          </aside>
        </div>
        <footer className="panel-kutu bg-islem">
          <strong>{b.numara}</strong>
          <button disabled>Taslağı Kaydet</button>
          <button disabled>Bakımı Tamamla</button>
        </footer>
      </>}
  </div>
}
