import { Islemler, Belgeler, Hareketler, Notlar, zaman } from '../components/KullaniciDetayPanelleri.jsx'
import { useMemo, useState } from 'react'
import IstatistikKarti from '../components/dashboard/IstatistikKarti.jsx'
import Yetkiler from '../components/KullaniciYetkileri.jsx'
import { useVeri } from '../hooks/useBakimListeleme.js'
import { kullaniciYonetimiServisi } from '../services/KullaniciYonetimiServisi.js'
import { roller } from '../utils/kullaniciAlanlari.js'
import '../styles/kullanici-detay.css'

const sekmeler = ['Genel Bakış', 'Kişisel Bilgiler', 'Atanmış Görevler', 'Operasyonel Performans',
  'Rol ve Erişim Yetkileri', 'Belgeler ve Yeterlilikler', 'Hesap ve Güvenlik', 'İşlem Geçmişi']

function Kart({ ad, children }) {
  return <section className="panel-kutu kd-kart"><h2>{ad}</h2>
    {children ?? <small>Bu bilgi kullanıcı listesinde sunulmuyor.</small>}
  </section>
}

function Bilgiler({ alanlar }) {
  return <dl>{Object.entries(alanlar).map(([ad, deger]) =>
    <div key={ad}><dt>{ad}</dt><dd>{deger ?? '—'}</dd></div>)}</dl>
}


const tarih = d => d ? d.split('-').reverse().join('.') : '—'
const durumlar = ['Aktif', 'Bekleyen', 'Geciken', 'Tamamlanan']
const turler = ['Bakım', 'Arıza', 'Denetim']
const tamam = g => g.durum === 'Tamamlanan'

function oran(isler) {
  const olculebilir = isler.filter(g => tamam(g) && g.zamaninda != null)
  return olculebilir.length ? (olculebilir.filter(g => g.zamaninda).length / olculebilir.length)
    .toLocaleString('tr-TR', { style:'percent', maximumFractionDigits:1 }) : '—'
}

function Gorevler({ isler }) {
  if (!isler.length) return <small>Görev bulunamadı.</small>
  return <div className="yk-tablo"><table>
    <thead><tr>{['Görev', 'Asansör / Bina', 'Plan', 'Bitiş', 'Durum', 'Rapor'].map(ad => <th key={ad}>{ad}</th>)}</tr></thead>
    <tbody>{isler.map(g => <tr key={g.tur + g.id}>
      <th scope="row">{g.tur === 'Denetim'
        ? <details><summary>{g.numara}</summary>{g.denetimTuru}<small>{g.baslik}</small>
          <small>Teknik sonuç · {g.teknikSonuc || '—'}</small></details>
        : <a href={'#/' + (g.tur === 'Bakım' ? 'bakimlar' : 'arizalar') + '/' + g.id}>{g.numara}</a>}
        <small>{g.tur}</small></th>
      <td><a href={'#/asansorler/'+g.asansorId}>{g.kod}</a><small>{g.bina}</small></td>
      <td>{tarih(g.plan)}</td><td>{tarih(g.bitis)}</td>
      <td><span className={'panel-rozet renk-' + (tamam(g) ? 'yesil' : g.durum === 'Geciken' ? 'turuncu' : 'mavi')}>{g.durum}</span>
        {g.devam && g.durum === 'Geciken' && <small>Devam ediyor</small>}
        {g.zamaninda != null && <small>{g.zamaninda ? 'Zamanında' : 'Geç'}</small>}</td>
      <td>{tamam(g) && g.tur === 'Arıza' ? <a href={'#/arizalar/'+g.id+'/rapor'}>Çözüm raporu</a> : '—'}</td>
    </tr>)}</tbody>
  </table></div>
}

function Performans({ isler, ilk, son }) {
  const [yil, ay] = son.split('-').map(Number)
  const aylar = Array.from({ length:6 }, (_,i) => new Date(Date.UTC(yil,ay-6+i,1)).toISOString().slice(0,7))
  const bas = ilk > aylar[0]+'-01' ? ilk : aylar[0]+'-01'
  const donem = isler.filter(g => {
    const gun = g.bitis || g.plan
    return gun && gun <= son && aylar.includes(gun.slice(0,7))
  })
  const sayilar = aylar.map(a => donem.filter(g => tamam(g) && g.bitis?.startsWith(a)).length)
  if (bas > son) return <Kart ad="Operasyonel Performans"><small>Seçilen dönem henüz başlamadı.</small></Kart>
  const dagilim = turler.map(t => donem.filter(g => g.tur === t).length)
  const pay = n => 100*n/(donem.length || 1)+'%'
  const halka = 'conic-gradient(#00796f '+pay(dagilim[0])+',#153952 0 '+pay(dagilim[0]+dagilim[1])+',#659cf2 0)'
  return <Kart ad="Operasyonel Performans">
    <div className="kd-grafik">
      <div><b>Aylık tamamlanan görevler</b>
        <ol className="kd-aylar">
          {aylar.map((a,i) => <li key={a} title={a}>
            {a < bas.slice(0,7) ? '—' : <>{sayilar[i]}
              <span style={{ height:100*sayilar[i]/Math.max(1,...sayilar)+'px' }} />
            </>}
            <time dateTime={a}>{a.slice(5)}/{a.slice(2,4)}</time>
          </li>)}
        </ol>
      </div>
      <div><b>Görev türü dağılımı</b>
        <strong style={{ '--halka':donem.length ? halka : '#dbe5ef' }}>{donem.length}</strong>
        {turler.map((t,i) => <small key={t}>{t} · {dagilim[i]}</small>)}
        <p>Zamanında tamamlama <b>{oran(donem)}</b></p>
      </div>
    </div>
    <small>Son 6 ay · {tarih(bas)} – {tarih(son)}. Tamamlananlarda bitiş, açık işlerde plan tarihi esas alınır. Hedefi olmayan işler orana katılmaz.</small>
  </Kart>
}

export default function KullaniciDetaySayfasi({ planla, benimId, id, token, cikisYap, geri }) {
  const api = useMemo(() => kullaniciYonetimiServisi(token, cikisYap), [token, cikisYap])
  const [mesaj, bildir] = useState('')
  const kaynak = useVeri(api, '/'+id)
  const yetki = useVeri(api, '/yeni')
  if (!kaynak.veri) return <div className="panel-kutu kd-kart">
    <p role="status">{kaynak.hata || 'Kullanıcı yükleniyor…'}</p>
    <button onClick={geri}>Kullanıcı Yönetimi</button>
    {kaynak.hata && <button onClick={kaynak.tekrar}>Yeniden dene</button>}
  </div>
  return <Detay planla={planla} benimId={benimId} mesaj={mesaj} yenile={m => { bildir(m); kaynak.tekrar() }} key={id} api={api} {...kaynak.veri[0]} yetki={yetki} geri={geri} />
}

function Detay({ planla, benimId, mesaj, yenile, api, guvenlik, hareketler, notlar, kisi, sirket, bugun, gorevler, belgeler, yetki, geri }) {
  const [sekme, sec] = useState(0)
  const [ilk, baslat] = useState('')
  const [son, bitir] = useState('')
  const [tur, turSec] = useState('')
  const [durum, durumSec] = useState('')
  const { ad, soyad, departman, unvan, eposta, telefon } = kisi
  const rol = (kisi.roller || '').split(',').filter(kod => roller[kod])
  const hesap = kisi.aktif ? 'Aktif' : 'Pasif'
  const giris = kisi.giris ? new Date(kisi.giris).toLocaleString('tr-TR',{ timeZone:'Europe/Istanbul' }) : 'Kayıt yok'
  const devam = gorevler.filter(g => g.devam)
  const acik = gorevler.filter(g => !tamam(g))
  const hatali = ilk && son && ilk > son
  const liste = gorevler.filter(g => {
    const gun = g.bitis || g.plan
    return (!ilk || gun >= ilk) && (!son || (gun && gun <= son))
  })
  const kartlar = [
    ['Toplam görev', liste.length, 'Tüm türler', 'mavi', '▤'],
    ...durumlar.map((d,i) => [d,liste.filter(g => g.durum === d).length,
      ['Gecikmemiş','Planlı / sırada','Açık görev','Biten görev'][i],['yesil','mavi','turuncu','yesil'][i],['▶','◷','⚠','✓'][i]]),
    ['Zamanında', oran(liste), 'Tamamlama oranı', 'yesil', '◴'],
  ]
  return <div className="kd yk">
    <div className="kd-ust"><div><h1>Kullanıcı Detayı</h1><small>Kullanıcı bilgileri, görevler ve erişim yetkileri</small></div>
      <div className="kd-filtre"><button className="panel-ana-dugme" onClick={geri}>← Kullanıcı Yönetimi</button>
        <Islemler {...{ kisi, api, benimId, yenile, planla, sec }} acik={acik.length} teknik={rol.includes('TEKNISYEN')} />
      </div></div>
    {mesaj && <small role="status">{mesaj}</small>}
    <section className="panel-kutu kd-kimlik">
      <div className="yk-kisi">{kisi.fotograf ? <img className="panel-avatar" alt="" src={kisi.fotograf} />
        : <span className="panel-avatar">{(ad[0]+soyad[0]).toLocaleUpperCase('tr-TR')}</span>}
        <div><small>Personel #{kisi.id}</small><h2>{ad} {soyad}</h2>
          {rol.map(r => <span key={r} className="panel-rozet renk-mavi">{roller[r]}</span>)}</div>
      </div>
      <Bilgiler alanlar={{ Şirket:sirket, Departman:departman, Ünvan:unvan, 'E-posta':eposta, Telefon:telefon, 'Son giriş':giris }} />
      <span className={'panel-rozet renk-'+(kisi.aktif ? 'yesil':'turuncu')}>{hesap}</span>
    </section>
    <div className="kd-filtre">
      <label>Görev başlangıcı <input type="date" value={ilk} max={son} onChange={e => baslat(e.target.value)} /></label>
      <label>Görev bitişi <input type="date" min={ilk} value={son} onChange={e => bitir(e.target.value)} /></label>
      <button onClick={() => { baslat(''); bitir(''); turSec(''); durumSec('') }}>Filtreleri temizle</button>
      <small>Görevlerde plan, tamamlananlarda bitiş tarihi kullanılır. Müsaitlik günceldir.</small>
    </div>
    {hatali ? <p role="alert">Başlangıç bitişten sonra olamaz.</p> :
      <div className="ky-kartlar">{kartlar.map(([ad, adet, aciklama, renk, simge]) =>
        <IstatistikKarti key={ad} {...{ ad, adet, aciklama, renk, simge }} />)}</div>}
    <div className="panel-kutu kd-sekme" role="group" aria-label="Kullanıcı detayı">
      {sekmeler.map((s,i) => <button key={s} aria-pressed={sekme===i} onClick={() => sec(i)}>{s}</button>)}
    </div>
    <div className="kd-paneller">
      <div>
        {sekme<=1 && <Kart ad="Kişisel ve Kurumsal Bilgiler">
          <Bilgiler alanlar={{ Ad:ad, Soyad:soyad, 'E-posta':eposta, Telefon:telefon, 'Doğum tarihi':tarih(kisi.dogum),
            Şirket:sirket, Departman:departman, Ünvan:unvan, 'Çalışma bölgesi':kisi.bolge, 'İşe başlama':tarih(kisi.baslangic),
            Roller:rol.map(r => roller[r]).join(', ') || '—', Açıklama:kisi.aciklama }} />
        </Kart>}
        {!hatali && (sekme===0 || sekme===3) && <Performans ilk={ilk} isler={liste} son={son && son<bugun ? son : bugun} />}
        {!hatali && sekme===0 && <>
          <Kart ad="Aktif ve Yaklaşan Görevler"><Gorevler isler={liste.filter(g => !tamam(g)).sort((a,b) => (a.plan || '9').localeCompare(b.plan || '9')).slice(0,5)} /></Kart>
          <Kart ad="Son Tamamlanan Görevler"><Gorevler isler={liste.filter(tamam).slice(0,5)} /></Kart>
          <button onClick={() => { turSec(''); durumSec(''); sec(2) }}>Tüm atamaları göster</button>
        </>}
        {!hatali && sekme===2 && <Kart ad="Atanmış Görevler">
          <div className="kd-filtre">
            <select aria-label="Görev türü" value={tur} onChange={e => turSec(e.target.value)}><option value="">Tüm türler</option>{turler.map(t => <option key={t}>{t}</option>)}</select>
            <select aria-label="Görev durumu" value={durum} onChange={e => durumSec(e.target.value)}><option value="">Tüm durumlar</option>{durumlar.map(d => <option key={d}>{d}</option>)}</select>
          </div>
          <Gorevler isler={liste.filter(g => (!tur || g.tur===tur) && (!durum || g.durum===durum))} />
        </Kart>}
        {!hatali && sekme===3 && <Kart ad="Seçilen dönemde tamamlanan görevler">
          <small>Bakım ve denetimde plan günü, arızada planlanan müdahale saati ve tahmini süre esas alınır.</small>
          <Gorevler isler={liste.filter(tamam)} />
        </Kart>}
        {(sekme<=1 || sekme===5) && <Kart ad="Teknik Uzmanlıklar ve Belgeler">
          <Bilgiler alanlar={{ Uzmanlıklar:kisi.uzmanliklar || '—', 'Deneyim (yıl)':kisi.deneyim,
            'Çalışma bölgesi':kisi.bolge, Yeterlilik:kisi.yeterlilik, Sertifika:kisi.sertifika, Geçerlilik:tarih(kisi.gecerlilik) }} />
          <Belgeler api={api} id={kisi.id} belgeler={belgeler} bugun={bugun} />
        </Kart>}
        {sekme===6 && <Kart ad="Hesap ve Güvenlik">
          <Bilgiler alanlar={{ 'Hesap durumu':hesap, 'Kilit durumu':'İzlenmiyor',
            'Son başarılı giriş':giris, 'Son başarısız giriş':zaman(guvenlik.sonHata),
            'Son parola değişikliği':zaman(guvenlik.degisim), 'İlk başarılı giriş':zaman(guvenlik.ilkGiris),
            'Parola değişikliği':guvenlik.degisimGerekli ? 'Gerekli' : 'Gerekmiyor' }} />
        </Kart>}
        {sekme===7 && <Kart ad="İşlem Geçmişi"><Hareketler hareketler={hareketler} /></Kart>}
        {(sekme===0 || sekme===4) && <Kart ad="Rol ve Erişim Yetkileri">
          <Bilgiler alanlar={{ 'Şirket kapsamı':sirket, Roller:rol.map(r => roller[r]).join(', ') || '—' }} />
          <p>Rol bazlı yetkiler · Salt okunur</p>
          {!kisi.aktif && <small>Hesap pasif olduğu için bu yetkiler kullanılamaz.</small>}
          {yetki.hata ? <p role="alert">{yetki.hata}</p> : yetki.veri
            ? <Yetkiler yetkiler={yetki.veri[0].yetkiler} rol={rol} /> : <small>Yetkiler yükleniyor…</small>}
        </Kart>}
      </div>
      <aside>
        <Kart ad="Hesap Durumu"><Bilgiler alanlar={{ Durum:hesap, 'Kullanıcı ID':kisi.id }} /></Kart>
        <Kart ad="Personel Müsaitliği"><Bilgiler alanlar={{ 'Görev durumu':devam.length ? 'Görevde' : acik.length ? 'Bekleyen işi var' : 'Açık görev yok',
          'Devam eden':devam.length, 'Açık görev':acik.length }} />{devam.map(g => <small key={g.tur+g.id}>{g.tur} · {g.numara}</small>)}</Kart>
        <Kart ad="Hesap Güvenliği"><Bilgiler alanlar={{ 'Son giriş':giris, 'Son başarısız giriş':zaman(guvenlik.sonHata),
          'Parola değişikliği':guvenlik.degisimGerekli ? 'Gerekli' : 'Gerekmiyor' }} /></Kart>
        <Kart ad="Teknik Yeterlilik"><Bilgiler alanlar={{ Yeterlilik:kisi.yeterlilik, Uzmanlıklar:kisi.uzmanliklar || '—',
          Belgeler:belgeler.length, Doğrulanmış:belgeler.filter(b => b.dogrulamaZamani).length,
          'Süresi dolmuş':belgeler.filter(b => b.gecerlilik && b.gecerlilik<bugun).length }} /></Kart>
        <Kart ad="Son Hareketler"><Hareketler hareketler={hareketler} ozet /></Kart>
        <Kart ad="Yönetici Notları"><Notlar api={api} id={kisi.id} notlar={notlar} /></Kart>
      </aside>
    </div>
  </div>
}

