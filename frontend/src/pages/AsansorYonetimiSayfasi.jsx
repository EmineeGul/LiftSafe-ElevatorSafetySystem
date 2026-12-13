import { useState } from 'react'
import AsansorIstatistikleri from '../components/asansor/AsansorIstatistikleri.jsx'
import AsansorFiltreleri from '../components/asansor/AsansorFiltreleri.jsx'
import AsansorTablosu from '../components/asansor/AsansorTablosu.jsx'
import Sayfalama from '../components/asansor/Sayfalama.jsx'
import { ornekAsansorleriGetir } from '../utils/asansorOrnekVerileri.js'
import { asansorIstatistikleriniHesapla, asansorleriFiltrele, asansorleriSirala } from '../utils/asansorKayitlari.js'
import '../styles/asansor-yonetimi.css'

export default function AsansorYonetimiSayfasi({ sirketAdi, ilkIslem }) {
  // Örnek kayıtlar ziyaret boyunca sabit kalır. Filtre, sıra ve sayfa seçimi ayrı tutulur.
  const [kayitlar] = useState(ornekAsansorleriGetir)
  const [filtreler, filtreleriAyarla] = useState({ arama: '' })
  const [siralama, siralamaAyarla] = useState({ alan: 'kod', yon: 1 })
  const [sayfa, sayfaAyarla] = useState(1)
  const [sayfaBoyutu, sayfaBoyutuAyarla] = useState(10)
  const eklemeMesaji = 'Yeni asansör kaydı oluşturma henüz kullanıma açık değil.'
  const [mesaj, mesajAyarla] = useState(ilkIslem ? eklemeMesaji : '')

  const konumlar = [...new Set(kayitlar.map(({ konum }) => konum))].sort((ilk, ikinci) => ilk.localeCompare(ikinci, 'tr'))
  const eslesenler = asansorleriSirala(asansorleriFiltrele(kayitlar, filtreler), siralama)

  // Önce filtrele ve sırala, ardından başlangıç indeksinden yalnızca bir sayfa al.
  const baslangic = (sayfa - 1) * sayfaBoyutu
  const sayfaSayisi = Math.ceil(eslesenler.length / sayfaBoyutu)
  const gorunenKayitlar = eslesenler.slice(baslangic, baslangic + sayfaBoyutu)

  function filtreDegistir(alan, deger) {
    filtreleriAyarla((onceki) => ({ ...onceki, [alan]: deger }))
    sayfaAyarla(1)
  }

  function filtreleriTemizle() {
    filtreleriAyarla({ arama: '' })
    sayfaAyarla(1)
  }

  function sirala(alan) {
    siralamaAyarla((onceki) => ({ alan, yon: onceki.alan === alan ? -onceki.yon : 1 }))
    sayfaAyarla(1)
  }

  function boyutDegistir(boyut) {
    sayfaBoyutuAyarla(boyut)
    sayfaAyarla(1)
  }

  return (
    <div className="asansor-yonetimi" data-testid="asansor-yonetimi">
      <section className="dashboard-ust">
        <div>
          <h1>Asansör Yönetimi</h1>
          <p>Şirketinize ait asansörleri, teknik bilgilerini, bakım süreçlerini ve güvenlik durumlarını tek bir ekrandan yönetin.</p>
        </div>
        <div className="asansor-ust-islemler">
          <button type="button" className="asansor-ikincil-dugme" data-testid="asansor-disa-aktar"
            onClick={() => mesajAyarla('Dışa aktarma henüz kullanıma açık değil.')}><span aria-hidden="true">↓</span> Dışa Aktar</button>
          <button type="button" className="panel-ana-dugme" data-testid="yeni-asansor-ekle"
            onClick={() => mesajAyarla(eklemeMesaji)}><span aria-hidden="true">+</span> Yeni Asansör Ekle</button>
        </div>
      </section>
      <AsansorIstatistikleri sayilar={asansorIstatistikleriniHesapla(kayitlar)} />
      <AsansorFiltreleri filtreler={filtreler} konumlar={konumlar}
        filtreDegistir={filtreDegistir} temizle={filtreleriTemizle} />
      <section className="panel-kutu panel-tablo asansor-kayitlar" aria-labelledby="asansor-kayitlar-baslik">
        <div className="panel-bolum-baslik">
          <h2 id="asansor-kayitlar-baslik">Asansör Kayıtları <span className="panel-rozet renk-slate">{eslesenler.length} kayıt</span></h2>
          <small>Şirket kapsamı: {sirketAdi} · Örnek veriler</small>
        </div>
        <p className="asansor-islem-mesaji" role="status" data-testid="asansor-islem-mesaji">{mesaj}</p>
        <AsansorTablosu kayitlar={gorunenKayitlar} siralama={siralama} sirala={sirala}
          detayAc={({ kod }) => mesajAyarla(`${kod} asansörünün detay sayfası henüz kullanıma açık değil.`)} />
        <Sayfalama sayfa={sayfa} sayfaSayisi={sayfaSayisi} sayfaBoyutu={sayfaBoyutu} toplam={eslesenler.length}
          baslangic={baslangic} sayfaDegistir={sayfaAyarla} boyutDegistir={boyutDegistir} />
      </section>
    </div>
  )
}
